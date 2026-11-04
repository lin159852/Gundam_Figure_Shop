"""
單次測試的容量圖：三個上下排列的小圖共用橫軸「同時在線人數」——回應時間、錯誤率、每秒處理請求數。
用法: python chart.py <結果資料夾> <輸出PNG> [--safe 建議上限人數] [--burst-max 爆量測得的上限] [--subtitle 環境說明]
資料來源: 結果資料夾裡由 analyze.py 產生的 summary.json(只取 real 開頭的真實情境等級)
"""
import argparse                                                                  # 解析命令列參數
import json                                                                      # 讀取 summary.json
import os                                                                        # 組合路徑

from matplotlib.lines import Line2D                                              # 自訂圖例樣式
from matplotlib.ticker import FuncFormatter                                      # 自訂刻度文字

from chart_style import ACCENT, DEEMPH, INK, INK2, end_label, fmt_ms, latency_axis, line, plt, style  # 共用樣式

ap = argparse.ArgumentParser()
ap.add_argument("results")                                                       # 結果資料夾
ap.add_argument("out")                                                           # 輸出的圖檔路徑
ap.add_argument("--safe", type=int, default=0)                                   # 建議上限人數(畫一條直線標示)
ap.add_argument("--burst-max", type=float, default=0)                            # 爆量測試測得的每秒請求上限(畫一條橫線標示)
ap.add_argument("--subtitle", default="")                                        # 副標題(測試環境說明)
a = ap.parse_args()

data = [s for s in json.load(open(os.path.join(a.results, "summary.json"), encoding="utf-8"))
        if s["label"].startswith("real")]                                        # 只取真實情境的等級
data.sort(key=lambda s: s["users"])                                              # 依人數由少到多排序
users = [s["users"] for s in data]                                               # 橫軸：同時在線人數
p95, p50 = [max(s["p95"], 1) for s in data], [max(s["p50"], 1) for s in data]   # 回應時間(對數刻度不能有 0，最小取 1)
err, rps = [s["fail_pct"] for s in data], [s["rps"] for s in data]               # 錯誤率、每秒請求數

fig, axes = plt.subplots(3, 1, figsize=(10, 11.5), sharex=True,
                         gridspec_kw={"height_ratios": [1.25, 1, 1], "hspace": 0.38})  # 三個小圖上下排列、共用橫軸


def safe_marker(ax):                                                             # 在建議上限人數畫一條直線
    if a.safe:
        ax.axvline(a.safe, color=INK2, linewidth=1, zorder=1)


ax = axes[0]                                                                     # ① 回應時間
style(ax, "回應時間")
line(ax, users, p50, DEEMPH, z=2)                                                # 中位數用灰色當背景參考
line(ax, users, p95, ACCENT, z=3)                                                # p95 用藍色突顯
log = latency_axis(ax, min(p50), max(p95))                                       # 自動決定線性或對數刻度
ax.text(users[0], 1000 * (1.12 if log else 1.02), "1 秒（順暢標準）", color=INK2, fontsize=11, va="bottom")
end_label(ax, users[-1], p95[-1], fmt_ms(p95[-1]))                               # 標註最後一點的 p95
ax.legend(handles=[Line2D([], [], color=ACCENT, lw=2, marker="o", ms=7, label="p95（95% 的請求比這快）"),
                   Line2D([], [], color=DEEMPH, lw=2, marker="o", ms=7, label="p50（中位數）")],
          loc="lower right", bbox_to_anchor=(1.0, 1.0), ncol=2, frameon=False, fontsize=11,
          labelcolor=INK2, handlelength=2.2, columnspacing=1.6, borderaxespad=0.3)  # 圖例放在小圖標題同一行的右側
safe_marker(ax)

ax = axes[1]                                                                     # ② 錯誤率
style(ax, "錯誤率（%）")
line(ax, users, err, ACCENT)
ax.set_ylim(bottom=0, top=max(5, max(err) * 1.25))                               # 至少顯示到 5%，全是 0 時刻度才不會怪
ax.yaxis.set_major_formatter(FuncFormatter(lambda v, _: f"{v:g}%"))
end_label(ax, users[-1], err[-1], f"{err[-1]:.1f}%")
safe_marker(ax)

ax = axes[2]                                                                     # ③ 每秒處理的請求數
style(ax, "伺服器每秒實際處理的請求數")
line(ax, users, rps, ACCENT)
ax.set_ylim(bottom=0, top=max(max(rps), a.burst_max) * 1.18)                     # 上方留空間給標註
if a.burst_max:                                                                  # 畫出爆量測試測得的上限
    ax.axhline(a.burst_max, color=INK2, linewidth=1, zorder=1)
    ax.text(users[0], a.burst_max * 1.03, f"CPU 滿載時的上限 ≈ {a.burst_max:,.0f}（零停頓爆量實測）",
            color=INK2, fontsize=11, va="bottom")
end_label(ax, users[-1], rps[-1], f"{rps[-1]:,.0f}")
safe_marker(ax)
ax.set_xticks(users)                                                             # 橫軸刻度就是測過的人數
ax.xaxis.set_major_formatter(FuncFormatter(lambda v, _: f"{v:,.0f}"))
ax.set_xlabel("同時在線人數（每人每頁停留 3–8 秒）", color=INK2, fontsize=12, labelpad=8)
if a.safe:                                                                       # 在最上面的小圖標出建議上限文字
    axes[0].text(a.safe, axes[0].get_ylim()[1], f" 建議上限 ≈ {a.safe:,} 人", color=INK, fontsize=11, va="top", ha="left")

fig.suptitle("鋼彈模型店 壓力測試：同時在線人數 vs 回應時間 / 錯誤率 / 處理量", x=0.07, ha="left",
             y=0.985, fontsize=16, color=INK, fontweight="bold")
fig.text(0.07, 0.948, a.subtitle, fontsize=11, color=INK2)                       # 副標題：測試環境
fig.subplots_adjust(left=0.1, right=0.9, top=0.9, bottom=0.07)
fig.savefig(a.out, dpi=140)                                                      # 輸出圖檔
print("已輸出", a.out)
