# 壓力測試

這個資料夾放鋼彈模型店的壓力測試腳本、每次測試的結果報告，以及親手操作用的預覽環境（見[最後一節](#親手操作的預覽環境)）。

- 腳本：直接放在 `test/` 底下
- 報告：放在 `test/reports/`，每次測試開一個資料夾，命名規則是 **`測試日期(年月日)_測試方法`**，例如 `20261104_壓力測試`
- 預覽環境專用的頁面：放在 `test/preview/`

| 報告 | 內容 |
|---|---|
| [`reports/20261104_壓力測試`](reports/20261104_壓力測試/) | 現況的同時在線人數上限、爆量情境、瓶頸分析 |
| [`reports/20261104_連線池改善前後對照`](reports/20261104_連線池改善前後對照/) | `RDBConnection` 改用連線池前後的對照測試 |

## 測什麼、怎麼測

用 [Locust](https://locust.io/) 模擬真人訪客。每個虛擬使用者代表一位「此刻正在網站上」的人：

- 每次造訪是全新的 session，看 5–15 頁後離開，再換下一位新訪客進來
- 每頁之間停留 3–8 秒（閱讀時間）
- 瀏覽比例：首頁 10%、全部商品列表 20%、分類/新品/價格篩選 15%、關鍵字搜尋 10%、商品詳細頁 45%（有規格的商品會點規格，觸發 AJAX）
- 20% 的造訪是會員購物：登入（含驗證碼）→ 逛商品 → 加入 1–2 件到購物車 → 一半的人登出
- 每一頁都檢查內容，不只看 HTTP 狀態碼。例如購物車會核對「共 N 件」，因為網站加入購物車失敗時不會提示

一套完整測試（`run_suite.sh`）包含：

1. **暖機**：100 人跑 40 秒，讓 JVM 先把程式編譯最佳化
2. **零停頓爆量**（`burst`）：50 / 100 / 200 / 400 人不停頓地連續點擊，模擬限量開賣時大家狂刷
3. **真實情境**（`real`）：每頁停留 3–8 秒，500 → 4000 人逐級加人，每級全部上線後再穩定跑 60 秒

統計只取每一級「全部人數上線後 10 秒」到「結束前 3 秒」的穩定期。測試期間 `monitor.py` 每 2 秒記錄一次伺服器的 CPU、執行緒、記憶體與 MySQL 連線狀態。

## 檔案說明

| 檔案 | 用途 |
|---|---|
| `config.sh` | 共用設定（路徑、CPU 核心分配、資料庫帳密），所有 `.sh` 都會載入 |
| `setup.sh` | 一次性準備：下載 Tomcat 9、建立 Python 虛擬環境 |
| `setup_db.sh` | 重建 `gfs` 資料庫，回到固定的初始資料（預設 `Dump20250116`，可用 `DUMP=` 換別份） |
| `server.sh` | 啟動 / 停止 / 重啟 MySQL 與 Tomcat，並固定在伺服器專用的 CPU 核心；`mysql` 只啟動 MySQL |
| `build_deploy.sh` | 從指定的 git 版本建置網站並部署到測試用 Tomcat |
| `locustfile.py` | 虛擬使用者的行為情境 |
| `run_level.sh` | 執行單一等級（固定人數） |
| `run_suite.sh` | 執行一整套測試 |
| `run_ab.sh` | 改善前後對照：依序測兩個 git 版本並畫出對照圖 |
| `monitor.py` | 伺服器資源監控 |
| `analyze.py` | 統計穩定期結果，輸出總表與 `summary.json` |
| `chart.py` | 單次測試的容量圖 |
| `chart_compare.py` | 改善前後對照圖 |
| `chart_style.py` | 圖表共用樣式 |
| `bandwidth_model.py` | 估算商品圖片吃掉多少頻寬（壓測本身不下載大圖） |
| `ConnCost.java` | 量測「每次新開連線」與「重用連線」的成本差異 |
| `preview.sh` | 架設親手操作用的預覽環境 |
| `smtp_sink.py` | 預覽環境的測試收信伺服器：攔下網站寄出的信，不會真的寄出 |
| `preview/zzz_mailbox.jsp` | 預覽環境的測試信箱頁，顯示攔下來的信 |
| `preview/ROOT_index.jsp` | 預覽首頁：測試帳號與操作提醒 |

## 執行方式

需要 **Linux**（監控程式讀取 `/proc`，並用 `taskset` 分配 CPU）、Java 11 以上、Python 3.10 以上、MySQL 8。在 Windows 上可以用 WSL。

```bash
cd test
./setup.sh                      # 一次性：下載 Tomcat 9.0.98、安裝 locust、matplotlib 與 aiosmtpd
./server.sh start               # 啟動 MySQL 與 Tomcat
./setup_db.sh                   # 重建資料庫(MySQL 的 root 密碼要與 mysql_jdbc.properties 相同，預設 1234)；報告都是用預設的 Dump20250116 測的
./build_deploy.sh               # 部署目前的程式碼；也可以指定版本，例如 ./build_deploy.sh 15a23fe
./server.sh restart             # 讓 Tomcat 從乾淨的 JVM 開始
./run_suite.sh 我的測試           # 跑一整套，約 25 分鐘；結果在 results/我的測試/
.work/venv/bin/python chart.py results/我的測試 results/我的測試/chart.png --safe 2000
```

只想快速試跑時，可以縮小等級：

```bash
BURST_LEVELS="50" REAL_LEVELS="500 1000" HOLD=30 ./run_suite.sh 試跑
```

改了程式之後，想比較改善前後的效果，用 `run_ab.sh` 指定兩個 git 版本。每個版本都會從重建資料庫、重新部署、重啟 Tomcat 開始，跑完同一套測試後畫出對照圖：

```bash
./run_ab.sh 15a23fe 1acd652 連線池      # 結果在 results/連線池_before、_after、_compare
```

`config.sh` 裡的設定都可以用環境變數覆寫，例如 4 核心機器上預設是伺服器用 0–2 號核心、壓測工具用 3 號核心。要讓壓測工具用兩顆核心時：

```bash
SERVER_CPUS=0-1 LOADGEN_CPUS=2-3 LOCUST_PROCESSES=2 ./run_suite.sh 我的測試
```

## 注意事項

- `build_deploy.sh` 只修改「部署出去的那一份」，不會動到 repo 的原始碼。為了讓自動化測試能執行，部署副本會套用三個測試專用的調整：
  - 拿掉強制 HTTPS
  - session cookie 的 SameSite 改成 Lax
  - 加一個讀取驗證碼答案的 `zzz_captcha_peek.jsp`

  **這三項都不能用在正式環境。** 另外，寄信設定 `mail.properties` 不會被部署（測試環境不使用真正的寄信帳號），網站照常運作，只是不寄信。
- 壓測工具和網站在同一台機器上，用 CPU 核心隔開。如果某一級的 `locust_*.log` 出現「CPU usage above 90%」，代表壓測工具本身也忙不過來，那一級的數字會比較粗略。
- 原始的逐筆請求紀錄（`results/` 底下）很大，不進版控。報告資料夾只保存整理過的統計資料。
- 執行過 `preview.sh` 之後要做壓力測試，先執行 `build_deploy.sh` 換回壓測用的部署（`run_ab.sh` 會自動做；直接跑 `run_suite.sh` 不會）。

## 親手操作的預覽環境

`preview.sh` 會把整個網站架起來，讓人用瀏覽器實際操作：

```bash
./preview.sh                    # 重建資料庫(預設最新的 Dump20250207)、部署目前的程式碼、啟動測試收信伺服器、重啟 Tomcat
./preview.sh 64c097d            # 也可以指定 git 版本
DUMP=Dump20250116 ./preview.sh  # 換一份資料
```

打開 `http://<主機>:8080/` 是預覽首頁，列出資料庫裡的測試帳號（含能不能登入）與操作提醒；網站在 `/gfs/`。每次執行都會把資料庫與測試信箱還原成初始狀態。

網站寄出的信（例如重設密碼信、訂購成功通知信）不會真的寄出。`preview.sh` 在部署副本放一份寄信設定 `mail.properties`，把 SMTP 伺服器指到本機的 `smtp_sink.py`，信會存成 `.work/mailbox/` 裡的 `.eml` 檔。測試信箱頁 `/gfs/zzz_mailbox.jsp` 會把信顯示出來，信裡的連結可以直接點。

另外也把 `smtp.gmail.com` 指到本機（寫進 `/etc/hosts`，需要 root）。舊版本的 `MailService` 把 Gmail 的伺服器與帳密寫死在程式碼裡，預覽那些版本時，信一樣會被攔下，不會用真的帳號寄出。

跟壓測用的部署相比，預覽環境的部署副本做了這些調整（同樣不會動到 repo 的原始碼）：

- session cookie 恢復 `Secure`，並加上 `SameSite=None` 與 `Partitioned`：預覽網址是 HTTPS，畫面也可能嵌在別的網站裡顯示，瀏覽器只收這種 cookie
- 拿掉讀取驗證碼答案的 `zzz_captcha_peek.jsp`
- 加上測試信箱頁，並在共用頁尾放連結
- 放一份指向本機測試收信伺服器的寄信設定 `mail.properties`
- Tomcat 的 `ROOT` 換成預覽首頁
- Tomcat 的 8080 連接器加上 `proxyName="127.0.0.1"`：`ConvertToIPAddressFilter` 看到網址是 `localhost` 或主機名稱時，會轉址到伺服器的 IP，從預覽窗格連不到那個 IP

已知限制：信用卡付款（外部 OPay 測試站）與超商取貨（外部超商門市地圖）無法完成。
