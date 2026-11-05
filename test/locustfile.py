"""
鋼彈模型店 壓力測試情境 (Locust)

一個虛擬使用者(VU) = 一位「此刻正在網站上」的真人訪客:
  - 每次「造訪」都是全新的 session(清除 cookie)，看 5~15 頁後離開，換下一位新訪客進來(模擬人潮進出)
  - 每頁之間停留 THINK_MIN~THINK_MAX 秒(閱讀/思考時間，預設 3~8 秒；設成 0 就是不停頓的爆量測試)
  - SHOPPER_RATIO(預設 20%)的造訪是會員購物: 先登入(登入頁+驗證碼)，逛完後把 1~2 件商品加入購物車，一半的人會登出
  - 造訪的第一頁會下載 css/js/icon(瀏覽器還沒有快取)；商品大圖不下載(大圖的成本是頻寬，用 bandwidth_model.py 另外估算)
每一頁都會檢查內容，不只看 HTTP 狀態碼，例如購物車會核對「共 N 件」是否等於實際加入的數量。

登入需要部署副本裡的 zzz_captcha_peek.jsp(由 build_deploy.sh 自動加入)才能讀到驗證碼答案；
沒有這個頁面時請把 SHOPPER_RATIO 設成 0，只測不登入的瀏覽行為。
"""
import csv                                                                       # 寫出每筆請求的原始紀錄
import os                                                                        # 讀取環境變數、取得行程編號
import random                                                                    # 隨機決定使用者的行為
import re                                                                        # 用正規表示式從購物車頁抓出「共 N 件」
import time                                                                      # 取得時間戳記、模擬停留時間
from urllib.parse import quote, urlencode                                        # 把中文參數編碼成網址可以用的格式

from locust import FastHttpUser, constant, events, task                          # Locust 的高效能 HTTP 使用者類別與事件掛鉤

THINK_MIN = float(os.environ.get("THINK_MIN", "3"))                              # 每頁最短停留秒數
THINK_MAX = float(os.environ.get("THINK_MAX", "8"))                              # 每頁最長停留秒數
SHOPPER_RATIO = float(os.environ.get("SHOPPER_RATIO", "0.2"))                    # 會登入購物的造訪比例
RAW_LOG = os.environ.get("RAW_LOG")                                              # 原始紀錄的輸出路徑(由 run_level.sh 指定)

PASSWORD = "12345;Lkj"                                                           # dump 裡測試會員的共同密碼
ACCOUNTS = ["A123123123", "A123123132", "A123456798", "A223456718",
            "A223456781", "D116531707", "D116531770"]                            # 用來登入的測試帳號(A123456789 曾被忘記密碼測試改過密碼，所以不用)
SPECS = {7: ["威力型", "巨劍型", "轟擊型"], 8: ["劍鬥型", "翔翼型", "重砲型"],
         9: ["一般型", "特殊型", "隊長機"], 12: ["一般型", "特殊型"]}             # 有規格的商品，商品頁點規格時會送 AJAX 查顏色
CART_ITEMS = [                                                                   # (商品id, 規格, 顏色)：取自資料庫裡實際有庫存的組合
    (1, None, None), (2, None, None), (3, None, None), (4, None, None), (5, None, None), (6, None, None),
    (7, "威力型", None), (7, "巨劍型", None), (7, "轟擊型", None),
    (8, "劍鬥型", None), (8, "翔翼型", None), (8, "重砲型", None),
    (9, "一般型", "白"), (9, "一般型", "綠"), (9, "特殊型", "白"), (9, "特殊型", "紅"),
    (9, "特殊型", "綠"), (9, "隊長機", "橘"), (9, "隊長機", "藍"),
    (10, "", "紅"), (10, "", "藍"), (11, "", "藍"), (11, "", "黑"),
    (12, "一般型", "藍"), (12, "一般型", "黑"), (12, "特殊型", "橘"), (12, "特殊型", "紅"),
]
KEYWORDS = ["自由", "正義", "鋼彈", "薩克", "脈衝", "攻擊", "異端", "SEED", "鋼彈00"]  # 搜尋關鍵字，最後一個故意查無結果
FILTERS = [{"category": "精品"}, {"category": "景品"}, {"newest": "newsIn7Days"},
           {"priceFrom": "500", "priceTo": "3000"}]                              # 列表頁的分類、新品、價格區間篩選
STATIC = ["css/gfs_main.css", "js/jquery.js", "images/cart_icon.png"]            # 每次造訪第一頁要下載的靜態檔
FORM = {"Content-Type": "application/x-www-form-urlencoded"}                     # 送出表單時的標頭

M_LIST, M_EMPTY = "productItem".encode(), "查無商品資料".encode()                # 列表頁成功(有商品)/查無結果 的判斷字串
M_DETAIL, M_LOGIN, M_FORM = "productMain".encode(), "登入成功".encode(), "memberForm".encode()  # 商品頁、登入成功頁、登入表單 的判斷字串
QTY_RE = re.compile("共(\\d+)件")                                                # 從購物車頁抓出總件數

_raw, _marks = [], {}                                                            # _raw: 每筆請求的紀錄；_marks: 記錄人數爬升完成的時間


@events.request.add_listener                                                     # 每完成一個請求(成功或失敗)就會呼叫這個函式
def _on_request(request_type, name, response_time, response_length, exception=None, **kw):
    _raw.append((round(time.time(), 3), name, round(response_time, 1),          # 完成時間、請求名稱、耗時(毫秒)
                 0 if exception is None else 1,                                  # 是否失敗(1=失敗)
                 "" if exception is None else str(exception)[:100].replace("\n", " ")))  # 失敗原因(取前 100 字)


@events.spawning_complete.add_listener                                           # 所有虛擬使用者都上線時會呼叫這個函式
def _on_spawned(user_count, **kw):
    _marks.setdefault("spawned_at", time.time())                                 # 記下爬升完成的時間，分析時只取這之後的穩定期


@events.quitting.add_listener                                                    # Locust 結束前會呼叫這個函式
def _dump(environment, **kw):
    if RAW_LOG and _raw:                                                         # 有指定輸出路徑且有紀錄才寫檔
        path = f"{RAW_LOG}.{os.getpid()}"                                        # 檔名加上行程編號，多行程時各寫各的不會互相覆蓋
        with open(path, "w", newline="", encoding="utf-8") as f:
            w = csv.writer(f)                                                    # CSV 寫入器
            w.writerow(["#spawned_at", _marks.get("spawned_at", "")])            # 第一行：爬升完成時間
            w.writerow(["ts", "name", "ms", "fail", "err"])                      # 第二行：欄位名稱
            w.writerows(_raw)                                                    # 其餘：每筆請求一行


class Visitor(FastHttpUser):                                                     # 一個 Visitor 物件 = 一位在線訪客
    host = os.environ.get("TARGET_HOST", "http://127.0.0.1:8080")                # 被測網站的位址
    wait_time = constant(0)                                                      # 停留時間由 visit() 自己控制，任務之間不額外等待

    def think(self, lo=None, hi=None):                                           # 模擬使用者看頁面的停留時間
        time.sleep(random.uniform(THINK_MIN if lo is None else lo, THINK_MAX if hi is None else hi))

    def page(self, path, name, must=None, alt=None):                             # 開一個頁面並檢查結果
        with self.client.get("/gfs/" + path, name=name, catch_response=True) as r:  # catch_response=True：由我們決定成功或失敗
            if r.status_code != 200:                                             # HTTP 狀態不是 200 就算失敗(0 代表連線失敗，沒有收到回應)
                r.failure(f"HTTP {r.status_code}")
            elif must is not None and must not in r.content and (alt is None or alt not in r.content):
                r.failure("頁面內容不正確")                                      # 狀態 200 但內容不對，也算失敗
            else:
                r.success()

    def static(self):                                                            # 下載 css/js/icon(模擬瀏覽器第一次開網站)
        for s in STATIC:
            with self.client.get("/gfs/" + s, name="靜態檔 css/js/icon", catch_response=True) as r:
                if r.status_code != 200:
                    r.failure(f"HTTP {r.status_code}")

    def detail(self, pid, ajax_prob=0.7):                                        # 開商品詳細頁，有規格的商品有一定機率點規格
        self.page(f"product_detail.jsp?productId={pid}", "商品詳細頁", M_DETAIL)
        if pid in SPECS and random.random() < ajax_prob:
            self.think(min(1, THINK_MIN), min(3, THINK_MAX))                     # 看一下才點規格(零停頓的爆量測試時不等待)
            spec = random.choice(SPECS[pid])                                     # 隨機點一個規格
            self.page(f"get_colors_list_by_spec.jsp?productId={pid}&spec={quote(spec)}", "AJAX 規格顏色清單")

    def browse_one(self):                                                        # 依照比例隨機瀏覽一頁
        r = random.random()
        if r < 0.10:                                                             # 10%：首頁
            self.page("index.jsp", "首頁")
        elif r < 0.30:                                                           # 20%：全部商品列表
            self.page("products_list.jsp", "商品列表(全部)", M_LIST)
        elif r < 0.45:                                                           # 15%：分類/新品/價格篩選
            self.page("products_list.jsp?" + urlencode(random.choice(FILTERS)), "商品列表(分類/新品/價格)", M_LIST, M_EMPTY)
        elif r < 0.55:                                                           # 10%：關鍵字搜尋
            self.page("products_list.jsp?keyword=" + quote(random.choice(KEYWORDS)), "關鍵字搜尋", M_LIST, M_EMPTY)
        else:                                                                    # 45%：商品詳細頁
            self.detail(random.randint(1, 12))

    def login(self):                                                             # 會員登入流程，回傳是否成功
        self.page("login.jsp", "登入頁", M_FORM)                                  # 1. 開登入頁
        self.static()                                                            #    瀏覽器會一起載入 css/js/icon
        with self.client.get("/gfs/images/captcha_login.png", name="驗證碼圖片", catch_response=True) as r:
            if r.status_code != 200 or len(r.content or b"") < 100:              # 2. 載入驗證碼圖片(這時答案存進 session)
                r.failure(f"HTTP {r.status_code}")
        with self.client.get("/gfs/zzz_captcha_peek.jsp", name="[測試用] 讀驗證碼", catch_response=True) as r:
            cap = (r.content or b"").decode("utf-8", "ignore").strip()          # 3. 讀出答案(連線失敗時 content 是 None)；分析時會排除這個請求
        self.think()                                                             # 4. 輸入帳號、密碼、驗證碼的時間
        body = urlencode({"id": random.choice(ACCOUNTS), "password": PASSWORD, "captcha": cap})  # 組成表單內容
        with self.client.post("/gfs/login.do", data=body, headers=FORM, name="登入送出", catch_response=True) as r:
            ok = r.status_code == 200 and M_LOGIN in (r.content or b"")          # 5. 送出登入，頁面出現「登入成功」才算成功
            if ok:
                r.success()
            else:
                r.failure(f"登入失敗 HTTP {r.status_code}")
        return ok

    def add_to_cart(self, item, expected):                                       # 加入購物車，並核對購物車總件數
        pid, spec, color = item
        form = {"productId": pid, "quantity": 1}                                 # 每次加 1 件
        if spec is not None:
            form["spec"] = spec                                                  # 有規格的商品要帶規格
        if color is not None:
            form["color"] = color                                                # 有顏色的商品要帶顏色
        with self.client.post("/gfs/add_to_cart.do", data=urlencode(form), headers=FORM,
                              name="加入購物車(含轉到購物車頁)", catch_response=True) as r:  # 送出後網站會轉址到購物車頁
            m = QTY_RE.search((r.content or b"").decode("utf-8", "ignore")) if r.status_code == 200 else None
            if r.status_code != 200:
                r.failure(f"HTTP {r.status_code}")
            elif m is None or int(m.group(1)) != expected:                       # 網站出錯時不會提示，只會少一件，所以要核對數量
                r.failure("購物車數量不符(商品沒加進去)")
            else:
                r.success()

    @task
    def visit(self):                                                             # 一次完整的造訪(做完會自動再換下一位新訪客)
        self.client.cookiejar.clear()                                            # 清除 cookie = 全新的訪客、全新的 session
        shopper = random.random() < SHOPPER_RATIO                                # 這次造訪是不是會員購物
        first = True                                                             # 還沒下載過 css/js
        if shopper:
            if not self.login():                                                 # 登入失敗的人直接離開
                self.think()
                return
            self.think()
            first = False                                                        # 登入頁已經下載過 css/js
        for _ in range(random.randint(5, 15)):                                   # 這次造訪要看 5~15 頁
            self.browse_one()
            if first:
                self.static()
                first = False
            self.think()                                                         # 看完這頁停留一下
        if shopper:
            expected = 0                                                         # 預期購物車裡應該有幾件
            for _ in range(random.choice([1, 1, 2])):                            # 加 1 件的機率 2/3，加 2 件的機率 1/3
                item = random.choice(CART_ITEMS)
                self.detail(item[0], ajax_prob=1.0 if item[1] else 0)            # 先看商品頁(有規格就一定點規格)
                self.think()
                expected += 1
                self.add_to_cart(item, expected)
                self.think()
            if random.random() < 0.5:                                            # 一半的會員會登出
                self.page("logout.do", "登出")
