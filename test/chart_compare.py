"""
改善前後對照圖：同一張圖裡畫兩條線，灰色 = 改善前，藍色 = 改善後。
輸出兩張圖：
  compare_realistic.png  真實情境(每頁停留 3~8 秒)：回應時間 p95、錯誤率、伺服器 CPU 用量
  compare_burst.png      零停頓爆量：每秒處理請求數、錯誤率
用法: python chart_compare.py <改善前結果資料夾> <改善後結果資料夾> <輸出資料夾> [--subtitle 環境說明]
"""
import argparse                                                                  # 解析命令列參數
import json                                                                      # 讀取 summary.json
import os                                                                        # 組合路徑

from matplotlib.lines import Line2D                                              # 自訂圖例樣式
from matplotlib.ticker import FuncFormatter                                      # 自訂刻度文字

from chart_style import ACCENT, DEEMPH, INK, INK2, end_label, fmt_ms, latency_axis, line, plt, style  # 共用樣式

ap = argparse.ArgumentParser()
ap.add_argument("before")                                                        # 改善前的結果資料夾
ap.add_argument("after")                                                         # 改善後的結果資料夾
ap.add_argument("out_dir")                                                       # 圖檔輸出資料夾
ap.add_argument("--subtitle", default="")                                        # 副標題(測試環境說明)
a = ap.parse_args()
B_NAME, A_NAME = "改善前（每次新開連線）", "改善後（連線池）"                       # 兩條線的名稱


def load(res, prefix):                                                           # 讀出某個結果資料夾中指定類型(real/burst)的等級，依人數排序
    d = [s for s in json.load(open(os.path.join(res, "summary.json"), encoding="utf-8")) if s["label"].startswith(prefix)]
    return sorted(d, key=lambda s: s["users"])


def legend(ax):                                                                  # 圖例放在小圖標題同一行的右側
    ax.legend(handles=[Line2D([], [], color=DEEMPH, lw=2, marker="o", ms=7, label=B_NAME),
                       Line2D([], [], color=ACCENT, lw=2, marker="o", ms=7, label=A_NAME)],
              loc="lower right", bbox_to_anchor=(1.0, 1.0), ncol=2, frameon=False, fontsize=11,
              labelcolor=INK2, handlelength=2.2, columnspacing=1.6, borderaxespad=0.3)


def pair(ax, xb, yb, xa, ya, fmt):                                               # 畫改善前(灰)與改善後(藍)兩條線，並標註終點數值
    line(ax, xb, yb, DEEMPH, z=2)
    line(ax, xa, ya, ACCENT, z=3)
    fig.canvas.draw()                                                            # 先算好座標，才能判斷兩個標註會不會重疊
    pb = ax.transData.transform((xb[-1], yb[-1]))                                # 改善前終點的螢幕座標
    pa = ax.transData.transform((xa[-1], ya[-1]))                                # 改善後終點的螢幕座標
    end_label(ax, xa[-1], ya[-1], fmt(ya[-1]))                                   # 一定標註改善後
    if abs(pb[0] - pa[0]) > 60 or abs(pb[1] - pa[1]) > 18:                       # 兩個終點離得夠遠才標註改善前，避免文字疊在一起
        end_label(ax, xb[-1], yb[-1], fmt(yb[-1]))


def xaxis(ax, xs, label):                                                        # 橫軸刻度用所有測過的人數，文字會重疊的刻度就不顯示
    ticks = sorted(set(xs))
    ax.set_xticks(ticks)
    ax.xaxis.set_major_formatter(FuncFormatter(lambda v, _: f"{v:,.0f}"))
    ax.tick_params(axis="x", labelsize=10)
    ax.set_xlabel(label, color=INK2, fontsize=12, labelpad=8)
    fig.canvas.draw()                                                            # 先畫一次才能量出每個刻度文字的位置
    renderer = fig.canvas.get_renderer()
    labels = dict(zip(ticks, ax.get_xticklabels()))                              # 刻度值 → 刻度文字物件
    kept = []                                                                    # 已決定要顯示的刻度文字範圍(像素)
    for t in sorted(ticks, key=lambda v: (v % 1000 != 0, v % 500 != 0, v)):      # 優先保留整千、整五百的刻度
        box = labels[t].get_window_extent(renderer)
        if any(box.x0 < k1 + 6 and box.x1 > k0 - 6 for k0, k1 in kept):          # 跟已保留的文字距離不到 6 像素就隱藏
            labels[t].set_visible(False)
        else:
            kept.append((box.x0, box.x1))


def titles(title):                                                               # 整張圖的標題與副標題
    fig.suptitle(title, x=0.07, ha="left", y=0.985, fontsize=16, color=INK, fontweight="bold")
    fig.text(0.07, 0.948 if len(fig.axes) == 3 else 0.935, a.subtitle, fontsize=11, color=INK2)


os.makedirs(a.out_dir, exist_ok=True)                                            # 確保輸出資料夾存在

# ===== 圖一：真實情境 =====
rb, ra = load(a.before, "real"), load(a.after, "real")                           # 改善前、改善後的真實情境等級
xb, xa = [s["users"] for s in rb], [s["users"] for s in ra]                      # 兩邊測過的人數(改善後可能測得更多級)
fig, axes = plt.subplots(3, 1, figsize=(10, 11.5), sharex=True,
                         gridspec_kw={"height_ratios": [1.25, 1, 1], "hspace": 0.38})

ax = axes[0]                                                                     # ① p95 回應時間
style(ax, "回應時間 p95（橫線＝1 秒順暢標準）")                                  # 標準線的說明放在標題，避免文字被資料線穿過
p95b, p95a = [max(s["p95"], 1) for s in rb], [max(s["p95"], 1) for s in ra]
latency_axis(ax, min(p95b + p95a), max(p95b + p95a))                             # 兩邊一起決定刻度範圍(含 1 秒標準線)
pair(ax, xb, p95b, xa, p95a, fmt_ms)
legend(ax)

ax = axes[1]                                                                     # ② 錯誤率
style(ax, "錯誤率（%）")
eb, ea = [s["fail_pct"] for s in rb], [s["fail_pct"] for s in ra]
ax.set_ylim(bottom=0, top=max(5, max(eb + ea) * 1.25))                           # 至少顯示到 5%
ax.yaxis.set_major_formatter(FuncFormatter(lambda v, _: f"{v:g}%"))
pair(ax, xb, eb, xa, ea, lambda v: f"{v:.1f}%")

ax = axes[2]                                                                     # ③ 伺服器 CPU 用量(同樣人數用掉幾顆 CPU，越低越省)
style(ax, "伺服器 CPU 用量（Tomcat + MySQL，單位：顆）")
cb, ca = [s["server_cpu_avg"] or 0 for s in rb], [s["server_cpu_avg"] or 0 for s in ra]
ax.set_ylim(bottom=0, top=max(cb + ca) * 1.25)
pair(ax, xb, cb, xa, ca, lambda v: f"{v:.1f} 顆")
xaxis(ax, xb + xa, "同時在線人數（每人每頁停留 3–8 秒）")
titles("連線池改善前後對照：真實情境")
fig.subplots_adjust(left=0.1, right=0.88, top=0.9, bottom=0.07)
fig.savefig(os.path.join(a.out_dir, "compare_realistic.png"), dpi=140)

# ===== 圖二：零停頓爆量 =====
bb, ba = load(a.before, "burst"), load(a.after, "burst")                         # 改善前、改善後的爆量等級
xb, xa = [s["users"] for s in bb], [s["users"] for s in ba]
fig, axes = plt.subplots(2, 1, figsize=(10, 8.2), sharex=True, gridspec_kw={"hspace": 0.42})

ax = axes[0]                                                                     # ① 每秒處理請求數
style(ax, "每秒處理的請求數")
rb_, ra_ = [s["rps"] for s in bb], [s["rps"] for s in ba]
ax.set_ylim(bottom=0, top=max(rb_ + ra_) * 1.25)
pair(ax, xb, rb_, xa, ra_, lambda v: f"{v:,.0f}")
legend(ax)

ax = axes[1]                                                                     # ② 錯誤率
style(ax, "錯誤率（%）")
eb, ea = [s["fail_pct"] for s in bb], [s["fail_pct"] for s in ba]
ax.set_ylim(bottom=0, top=max(5, max(eb + ea) * 1.25))
ax.yaxis.set_major_formatter(FuncFormatter(lambda v, _: f"{v:g}%"))
pair(ax, xb, eb, xa, ea, lambda v: f"{v:.1f}%")
xaxis(ax, xb + xa, "同時連續點擊的人數（零停頓，例如限量開賣時）")
titles("連線池改善前後對照：零停頓爆量")
fig.subplots_adjust(left=0.1, right=0.88, top=0.86, bottom=0.1)
fig.savefig(os.path.join(a.out_dir, "compare_burst.png"), dpi=140)
print("已輸出", os.path.join(a.out_dir, "compare_realistic.png"), "與 compare_burst.png")
