"""
統計每一級的「穩定期」結果並與伺服器監控資料對照。
穩定期 = 全部人數上線後再過 SETTLE 秒，到結束前 TAIL 秒為止(排除爬升與收尾的干擾)。
測試專用的「[測試用] 讀驗證碼」請求不列入統計。
用法: python analyze.py <結果資料夾> [只統計這些等級...]
輸出: 印出總表，並在結果資料夾寫入 summary.json
"""
import csv                                                                       # 讀取原始紀錄與監控 CSV
import glob                                                                      # 找出同一級的多個原始紀錄檔(多行程時)
import json                                                                      # 寫出 summary.json
import os                                                                        # 組合路徑
import re                                                                        # 解析 levels.txt
import sys                                                                       # 取得命令列參數
from collections import Counter, defaultdict                                     # 計數器、預設值字典

SETTLE, TAIL = 10.0, 3.0                                                         # 爬升完成後再等 10 秒才開始算；最後 3 秒不算
EXCLUDE = {"[測試用] 讀驗證碼"}                                                  # 不列入統計的請求名稱
PAGES = {"首頁", "商品列表(全部)", "商品列表(分類/新品/價格)", "關鍵字搜尋", "商品詳細頁", "登入頁",
         "登入送出", "加入購物車(含轉到購物車頁)", "登出"}                          # 屬於「頁面」的請求(用來算每秒頁面數)


def pct(sorted_vals, p):                                                         # 取百分位數(輸入必須已排序)
    if not sorted_vals:
        return float("nan")
    k = max(0, min(len(sorted_vals) - 1, int(round(p / 100.0 * len(sorted_vals) + 0.5)) - 1))  # 最近排名法
    return sorted_vals[k]


def fnum(x):                                                                     # 字串轉數字，轉不了就回傳 None
    try:
        return float(x)
    except (TypeError, ValueError):
        return None


def load_raw(res, label):                                                        # 讀入某一級的所有原始紀錄，回傳 (爬升完成時間, 紀錄列表)
    spawned, rows = [], []
    for path in sorted(glob.glob(os.path.join(res, f"raw_{label}.csv*"))):       # 單行程是 raw_x.csv(.pid)；多行程會有好幾個檔
        with open(path, encoding="utf-8") as f:
            first = f.readline().strip().split(",")                              # 第一行：#spawned_at,時間
            if len(first) > 1 and first[1]:
                spawned.append(float(first[1]))
            rows.extend(csv.DictReader(f))                                       # 其餘是每筆請求
    return (max(spawned) if spawned else None), rows                             # 多行程時取最晚完成爬升的時間


def summarise(res, label, users, think, ramp, mon):                              # 統計一級
    spawned, rows = load_raw(res, label)
    if not rows:
        return None
    ts_all = [float(r["ts"]) for r in rows]                                      # 所有請求的完成時間
    t0 = (spawned or (min(ts_all) + ramp)) + SETTLE                              # 穩定期開始：爬升完成後 10 秒(沒有紀錄就用開始時間+爬升秒數)
    t1 = max(ts_all) - TAIL                                                      # 穩定期結束：最後一筆前 3 秒
    win = [r for r in rows if t0 <= float(r["ts"]) <= t1 and r["name"] not in EXCLUDE]  # 只留穩定期內、非測試專用的請求
    dur = max(t1 - t0, 1e-9)                                                     # 穩定期長度(秒)
    ms = sorted(float(r["ms"]) for r in win)                                     # 回應時間排序後算百分位數
    fails = [r for r in win if r["fail"] == "1"]                                 # 失敗的請求
    per, per_fail = defaultdict(list), Counter()                                 # 依請求名稱分組
    for r in win:
        per[r["name"]].append(float(r["ms"]))
        if r["fail"] == "1":
            per_fail[r["name"]] += 1
    m = [x for x in mon if t0 <= float(x["ts"]) <= t1]                           # 同一段時間的監控資料

    def col(name, agg):                                                          # 對監控資料的某一欄做彙總(平均或最大)
        v = [fnum(x.get(name)) for x in m if fnum(x.get(name)) is not None]
        return round(agg(v), 2) if v else None

    def rate(name):                                                              # 累計型計數器在穩定期內的每秒增加量
        v = [(float(x["ts"]), fnum(x.get(name))) for x in m if fnum(x.get(name)) is not None]
        return round((v[-1][1] - v[0][1]) / (v[-1][0] - v[0][0]), 1) if len(v) > 1 and v[-1][0] > v[0][0] else None

    avg = lambda v: sum(v) / len(v)                                              # 平均值
    t_cpu, m_cpu = col("tomcat_cpu", avg), col("mysql_cpu", avg)
    return {
        "label": label, "users": users, "think": think, "window_s": round(dur, 1),  # 等級、人數、停留時間、穩定期長度
        "requests": len(win), "rps": round(len(win) / dur, 1),                   # 請求總數、每秒請求數
        "page_views_per_s": round(sum(1 for r in win if r["name"] in PAGES) / dur, 1),  # 每秒頁面數
        "fail": len(fails), "fail_pct": round(100.0 * len(fails) / max(len(win), 1), 2),  # 失敗數、錯誤率(%)
        "p50": round(pct(ms, 50)), "p90": round(pct(ms, 90)), "p95": round(pct(ms, 95)),  # 回應時間百分位數(毫秒)
        "p99": round(pct(ms, 99)), "max": round(ms[-1]) if ms else None,
        "tomcat_cpu_avg": t_cpu, "mysql_cpu_avg": m_cpu,                         # Tomcat、MySQL 平均用掉幾顆 CPU
        "server_cpu_avg": round(t_cpu + m_cpu, 2) if t_cpu is not None and m_cpu is not None else None,  # 伺服器合計
        "locust_cpu_max": col("locust_cpu", max), "exec_threads_max": col("tomcat_exec_threads", max),  # 壓測工具 CPU 峰值、Tomcat 工作執行緒峰值
        "db_conn_max": col("Threads_connected", max), "db_running_max": col("Threads_running", max),  # MySQL 連線數峰值
        "db_new_conn_per_s": rate("Connections"), "tls_handshake_per_s": rate("Ssl_accepts"),  # 每秒新建連線數、每秒 TLS 握手數
        "timewait_max": col("timewait_3306", max), "tomcat_rss_mb_max": col("tomcat_rss_mb", max),
        "top_errors": Counter(r["err"] for r in fails).most_common(4),           # 最常見的四種錯誤
        "per_name": {n: {"n": len(v), "p50": round(pct(sorted(v), 50)), "p95": round(pct(sorted(v), 95)),
                         "fail": per_fail[n]} for n, v in sorted(per.items(), key=lambda kv: -len(kv[1]))},  # 依請求種類分開的統計
    }


def main():
    res = sys.argv[1]                                                            # 結果資料夾
    only = set(sys.argv[2:])                                                     # 指定只統計哪些等級(可省略)
    mon_path = os.path.join(res, "monitor.csv")
    mon = list(csv.DictReader(open(mon_path))) if os.path.exists(mon_path) else []  # 監控資料
    levels = []
    for line in open(os.path.join(res, "levels.txt")):                           # 每一級的參數
        m = re.match(r"(\S+) users=(\d+) ramp=(\d+)s .* think=(\S+)", line)
        if m and (not only or m.group(1) in only):
            levels.append((m.group(1), int(m.group(2)), m.group(4), int(m.group(3))))
    out = [s for s in (summarise(res, lab, u, th, rp, mon) for lab, u, th, rp in levels) if s]

    print("| 等級 | 人數 | 停留 | 每秒請求 | 每秒頁面 | p50 ms | p95 ms | p99 ms | 錯誤率 | 伺服器CPU | 每秒新建DB連線 | DB連線峰值 | 壓測工具CPU峰值 |")
    print("|---|---|---|---|---|---|---|---|---|---|---|---|---|")
    for s in out:
        print(f"| {s['label']} | {s['users']} | {s['think']} | {s['rps']} | {s['page_views_per_s']} | {s['p50']} | {s['p95']} | "
              f"{s['p99']} | {s['fail_pct']}% | {s['server_cpu_avg']} | {s['db_new_conn_per_s']} | {s['db_conn_max']} | {s['locust_cpu_max']} |")
    for s in out:
        if s["fail"]:
            print(f"[{s['label']}] 主要錯誤: {s['top_errors']}")
    with open(os.path.join(res, "summary.json"), "w", encoding="utf-8") as f:
        json.dump(out, f, ensure_ascii=False, indent=1)                          # 完整數據寫成 JSON，給 chart.py 與報告使用


if __name__ == "__main__":
    main()
