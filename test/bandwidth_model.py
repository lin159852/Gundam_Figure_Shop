"""
圖片頻寬估算：用與 locustfile.py 相同的瀏覽行為，模擬大量「新訪客」(瀏覽器沒有快取)的造訪，
計算每次造訪實際要下載多少 MB 的圖片(同一次造訪內看過的圖會被瀏覽器快取，不重複計算)，
再換算成伺服器上行頻寬能撐住多少同時在線的新訪客。
壓力測試(locustfile.py)刻意不下載商品大圖，大圖的成本由這支程式另外估算。
用法: python bandwidth_model.py      (需要 MySQL 已有 gfs 資料庫；圖片直接讀 repo 裡的檔案)
"""
import os                                                                        # 組合路徑、讀檔案大小、讀環境變數
import random                                                                    # 隨機模擬瀏覽行為
import re                                                                        # 從 index.jsp 找出首頁輪播圖片
import statistics                                                                # 平均數、中位數
import subprocess                                                                # 呼叫 mysql 指令查資料

REPO = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))            # repo 根目錄
WEBAPP = os.path.join(REPO, "VeryGoodBook_web", "src", "main", "webapp")         # 網站檔案(圖片、JSP)所在資料夾
DB = ["mysql", "--default-character-set=utf8mb4", "-u" + os.environ.get("DB_USER", "root"),
      "-p" + os.environ.get("DB_PWD", "1234"), "-N", "gfs", "-e"]                 # 查詢資料庫用的指令(後面接 SQL)
VISITS = 20000                                                                   # 模擬幾次造訪
KEYWORDS = ["自由", "正義", "鋼彈", "薩克", "脈衝", "攻擊", "異端", "SEED", "鋼彈00"]  # 與 locustfile.py 相同的搜尋關鍵字


def query(sql):                                                                  # 執行 SQL，回傳每一列(以 Tab 分隔的欄位)
    out = subprocess.run(DB + [sql], capture_output=True, text=True).stdout
    return [line.split("\t") for line in out.splitlines()]


def size(url):                                                                   # 圖片網址 → 檔案大小(bytes)；沒有圖片就是 0
    url = (url or "").strip()
    if not url or url == "NULL":
        return 0
    path = os.path.join(WEBAPP, url.replace("/gfs/", "", 1).lstrip("/"))         # 去掉 /gfs/ 前綴後對應到 webapp 底下的檔案
    return os.path.getsize(path) if os.path.exists(path) else 0


prods = {int(r[0]): {"name": r[1], "cat": r[2], "photo": r[3], "price": int(r[4]), "new": r[5] == "1"}
         for r in query("SELECT id, name, category, IFNULL(photo_url,''), ROUND(unit_price*(100-discount)/100), "
                        "release_date >= CURDATE() - INTERVAL 7 DAY FROM products")}  # 商品：名稱、分類、主圖、售價、是否 7 天內新品
specs = {}                                                                       # 商品 → [(規格小圖, 規格大圖), ...]
for r in query("SELECT product_id, IFNULL(icon_url,''), IFNULL(photo_url,'') FROM product_specs"):
    specs.setdefault(int(r[0]), []).append((r[1], r[2]))
index_src = open(os.path.join(WEBAPP, "index.jsp"), encoding="utf-8").read()     # 讀首頁 JSP
HOME = [u.replace("/gfs/", "", 1) for u in re.findall(r'src="(/gfs/images/[^"]+)"', index_src)]  # 首頁輪播用到的圖片；去掉 /gfs/ 前綴，與商品圖片網址格式一致，同一張圖才會被當成已快取


def list_imgs(ids):                                                              # 列表頁會顯示這些商品的主圖
    return [prods[i]["photo"] for i in ids]


def detail(pid, click_prob=0.7):                                                 # 商品頁：主圖 + 每個規格的小圖(沒小圖就直接用大圖) + 點規格後換上的大圖
    imgs = [prods[pid]["photo"]] + [(icon or photo) for icon, photo in specs.get(pid, [])]
    if pid in specs and random.random() < click_prob:
        imgs.append(random.choice(specs[pid])[1])
    return imgs


def page():                                                                      # 依照與 locustfile.py 相同的比例隨機瀏覽一頁，回傳要載入的圖片
    r = random.random()
    if r < 0.10:
        return HOME                                                              # 10% 首頁
    if r < 0.30:
        return list_imgs(prods)                                                  # 20% 全部商品列表
    if r < 0.45:                                                                 # 15% 分類/新品/價格篩選
        f = random.randrange(4)
        return list_imgs([i for i, p in prods.items() if (f == 0 and p["cat"] == "精品") or (f == 1 and p["cat"] == "景品")
                          or (f == 2 and p["new"]) or (f == 3 and 500 <= p["price"] <= 3000)])
    if r < 0.55:                                                                 # 10% 關鍵字搜尋
        k = random.choice(KEYWORDS).lower()
        return list_imgs([i for i, p in prods.items() if k in p["name"].lower()])
    return detail(random.randint(1, 12))                                         # 45% 商品詳細頁


random.seed(7)                                                                   # 固定亂數種子，每次執行結果相同
per_visit = []                                                                   # 每次造訪下載的 MB 數
for _ in range(VISITS):
    seen = set()                                                                 # 這次造訪已經載入過的圖(瀏覽器快取)
    for _ in range(random.randint(5, 15)):                                       # 看 5~15 頁
        seen.update(page())
    if random.random() < 0.2:                                                    # 20% 是會員，會再看 1~2 個商品頁加入購物車
        for _ in range(random.choice([1, 1, 2])):
            seen.update(detail(random.randint(1, 12), 1.0))
    per_visit.append(sum(size(u) for u in seen) / 1e6)

avg = statistics.mean(per_visit)
print(f"首頁輪播圖片合計 {sum(size(u) for u in HOME) / 1e6:.1f} MB；全部商品列表頁圖片合計 {sum(size(p['photo']) for p in prods.values()) / 1e6:.1f} MB")
print(f"每次新造訪(瀏覽器無快取)要下載的圖片：平均 {avg:.1f} MB，中位數 {statistics.median(per_visit):.1f} MB，"
      f"90 百分位 {sorted(per_visit)[int(len(per_visit) * 0.9)]:.1f} MB")
visit_s = 10 * (5.5 + 0.05) + 0.2 * (5.5 * 4)                                    # 平均造訪長度：平均 10 頁 × 每頁 5.55 秒，加上會員登入與購物多停留的時間
mbps = avg * 8 / visit_s                                                         # 每位在線新訪客平均佔用的頻寬(Mbps)
print(f"平均造訪長度約 {visit_s:.0f} 秒 → 每位在線新訪客平均佔用 {mbps:.2f} Mbps")
for bw in (100, 300, 1000):
    print(f"  伺服器上行頻寬 {bw:4d} Mbps → 約 {bw / mbps:5.0f} 位同時在線的新訪客就會塞滿")
