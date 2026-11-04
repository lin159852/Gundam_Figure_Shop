"""
伺服器資源監控：每隔 INTERVAL 秒記錄一行 CSV，直到被停止為止。
記錄內容：Tomcat / MySQL / 壓測工具各用掉幾顆 CPU、Tomcat 執行緒數與記憶體、
MySQL 連線狀態計數器，以及 3306 連接埠上處於 TIME_WAIT 的 TCP 連線數(每關掉一條 JDBC 連線就會留下一條)。
只能在 Linux 上執行(讀取 /proc)。
用法: python monitor.py <輸出CSV路徑> [間隔秒數]
"""
import os                                                                        # 讀 /proc 資料夾、環境變數
import subprocess                                                                # 呼叫 mysql 指令查狀態
import sys                                                                       # 取得命令列參數
import time                                                                      # 計時與暫停

OUT = sys.argv[1]                                                                # 輸出的 CSV 路徑
INTERVAL = float(sys.argv[2]) if len(sys.argv) > 2 else 2.0                      # 取樣間隔(秒)，預設 2 秒
TICK = os.sysconf("SC_CLK_TCK")                                                  # 系統每秒有幾個 CPU 時間單位(通常是 100)
DB_USER = os.environ.get("DB_USER", "root")                                      # MySQL 帳號
DB_PWD = os.environ.get("DB_PWD", "1234")                                        # MySQL 密碼
MYSQL_KEYS = ["Threads_connected", "Threads_running", "Max_used_connections", "Connections",
              "Aborted_connects", "Connection_errors_max_connections", "Ssl_accepts"]  # 要記錄的 MySQL 狀態：目前連線數、累計建立連線數、TLS 握手次數等


def pids(match):                                                                 # 找出命令列符合條件的所有行程編號
    out = []
    for p in os.listdir("/proc"):                                                # /proc 底下每個數字資料夾就是一個行程
        if p.isdigit():
            try:
                cmd = open(f"/proc/{p}/cmdline", "rb").read().replace(b"\0", b" ").decode("utf-8", "ignore")  # 讀出該行程的完整命令列
            except OSError:                                                      # 行程剛好結束了就跳過
                continue
            if match(cmd):
                out.append(int(p))
    return out


def cpu_ticks(pid_list):                                                         # 加總這些行程到目前為止用掉的 CPU 時間
    t = 0
    for p in pid_list:
        try:
            f = open(f"/proc/{p}/stat").read().rsplit(")", 1)[1].split()         # 跳過行程名稱(可能含空白)後再切欄位
            t += int(f[11]) + int(f[12])                                         # utime(使用者模式) + stime(核心模式)
        except OSError:
            pass
    return t


def threads(pid):                                                                # 回傳 (JVM 總執行緒數, Tomcat 處理請求的工作執行緒數)
    total = execs = 0
    try:
        for t in os.listdir(f"/proc/{pid}/task"):                                # task 底下每個資料夾是一條執行緒
            total += 1
            try:
                if open(f"/proc/{pid}/task/{t}/comm").read().startswith("http-nio-8080-e"):  # Tomcat 工作執行緒名稱是 http-nio-8080-exec-N
                    execs += 1
            except OSError:
                pass
    except OSError:
        pass
    return total, execs


def rss_mb(pid):                                                                 # 行程實際佔用的記憶體(MB)
    try:
        for line in open(f"/proc/{pid}/status"):
            if line.startswith("VmRSS:"):                                        # VmRSS 是常駐記憶體大小(KB)
                return int(line.split()[1]) // 1024
    except OSError:
        pass
    return 0


def timewait_3306():                                                             # 計算 3306 連接埠上處於 TIME_WAIT 的連線數
    n = 0
    for fn in ("/proc/net/tcp", "/proc/net/tcp6"):                               # IPv4 與 IPv6 的連線表
        try:
            for line in open(fn).readlines()[1:]:                                # 第一行是標題
                c = line.split()
                if c[3] == "06" and (c[1].endswith(":0CEA") or c[2].endswith(":0CEA")):  # 狀態 06 = TIME_WAIT；0CEA 是 3306 的 16 進位
                    n += 1
        except OSError:                                                          # 沒有 IPv6 時檔案不存在，跳過
            pass
    return n


def mysql_status():                                                              # 查詢 MySQL 的狀態計數器
    try:
        out = subprocess.run(["mysql", f"-u{DB_USER}", f"-p{DB_PWD}", "-N", "-e",
                              "SHOW GLOBAL STATUS WHERE Variable_name IN (%s)" % ",".join("'%s'" % k for k in MYSQL_KEYS)],
                             capture_output=True, text=True, timeout=5).stdout   # 執行查詢並取得輸出(密碼警告在 stderr，直接忽略)
        d = dict(l.split("\t") for l in out.strip().splitlines() if "\t" in l)   # 「名稱<Tab>數值」轉成字典
        return [d.get(k, "") for k in MYSQL_KEYS]                                # 依照固定順序回傳
    except Exception:                                                            # MySQL 沒回應時填空白，不中斷監控
        return [""] * len(MYSQL_KEYS)


is_tomcat = lambda c: "java" in c and "catalina" in c.lower()                     # Tomcat 的命令列會有 java 與 catalina
is_mysql = lambda c: c.split(" ")[0].endswith("mysqld")                          # MySQL 伺服器的執行檔是 mysqld
is_locust = lambda c: "locust" in c and "monitor.py" not in c                    # 壓測工具(多行程時會有好幾個)

hdr = ["ts", "tomcat_cpu", "mysql_cpu", "locust_cpu", "tomcat_threads", "tomcat_exec_threads",
       "tomcat_rss_mb", "timewait_3306", "load1"] + MYSQL_KEYS                   # CSV 欄位名稱
new = not os.path.exists(OUT)                                                    # 檔案不存在才需要寫標題
f = open(OUT, "a", buffering=1)                                                  # 以附加模式開檔，每行立刻寫入磁碟
if new:
    f.write(",".join(hdr) + "\n")
prev = None                                                                      # 上一次取樣的資料，用來算差值
while True:                                                                      # 一直取樣，直到被 kill
    tp, mp, lp = pids(is_tomcat), pids(is_mysql), pids(is_locust)                # 找出三種行程
    now = time.time()
    cur = (now, cpu_ticks(tp), cpu_ticks(mp), cpu_ticks(lp))                     # 這次取樣的時間與 CPU 累計值
    if prev:                                                                     # 第一次取樣沒有前值，無法算差
        dt = cur[0] - prev[0]                                                    # 兩次取樣相隔幾秒
        cores = [round((cur[i] - prev[i]) / TICK / dt, 2) for i in (1, 2, 3)]   # CPU 時間差 ÷ 經過時間 = 平均用了幾顆 CPU
        th, ex = threads(tp[0]) if tp else (0, 0)
        row = [round(now, 1)] + cores + [th, ex, rss_mb(tp[0]) if tp else 0, timewait_3306(),
                                         os.getloadavg()[0]] + mysql_status()    # 組成一行資料
        f.write(",".join(str(x) for x in row) + "\n")
    prev = cur
    time.sleep(INTERVAL)                                                         # 等到下一次取樣
