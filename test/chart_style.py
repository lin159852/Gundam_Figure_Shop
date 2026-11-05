"""
圖表共用樣式(chart.py 與 chart_compare.py 共用)。
規格：每個小圖只有一個縱軸(不用雙縱軸)、線寬 2px、圓點外圈留 2px 底色、格線用實線細線、
文字一律用文字色(不用資料線的顏色)、只標註重點數值。
配色：突顯的那條線用藍色，作為背景對照的線用灰色。
"""
import os                                                                        # 檢查字型檔是否存在

import matplotlib
matplotlib.use("Agg")                                                            # 不開視窗，直接輸出圖檔(伺服器上沒有螢幕也能畫)
import matplotlib.pyplot as plt                                                  # 畫圖主程式
from matplotlib import font_manager                                              # 註冊與尋找字型
from matplotlib.ticker import FuncFormatter, LogLocator, NullLocator             # 座標軸刻度格式與位置

SURFACE, GRID, AXIS = "#fcfcfb", "#e1e0d9", "#c3c2b7"                            # 圖面底色、格線、座標軸線
INK, INK2, MUTED = "#0b0b0b", "#52514e", "#898781"                               # 主要文字、次要文字、刻度文字
ACCENT, DEEMPH = "#2a78d6", "#898781"                                            # 突顯色(藍)、對照色(灰)

for _path in ("/usr/share/fonts/truetype/wqy/wqy-zenhei.ttc",):                  # Linux 上常見的中文字型檔
    if os.path.exists(_path):
        font_manager.fontManager.addfont(_path)                                  # 註冊給 matplotlib 使用
_available = {f.name for f in font_manager.fontManager.ttflist}                  # 系統裡所有可用的字型名稱
FONT = next((c for c in ("Microsoft JhengHei", "Noto Sans CJK TC", "Noto Sans TC", "PingFang TC",
                         "WenQuanYi Zen Hei") if c in _available), "sans-serif")  # 依序挑第一個有的中文字型(Windows 會用微軟正黑體)
plt.rcParams.update({"font.family": FONT, "font.size": 12,                       # 全圖字型與字級
                     "axes.edgecolor": AXIS, "axes.labelcolor": INK2,            # 座標軸線與軸標題顏色
                     "xtick.color": MUTED, "ytick.color": MUTED,                 # 刻度文字顏色
                     "axes.facecolor": SURFACE, "figure.facecolor": SURFACE})    # 圖面底色


def style(ax, title):                                                            # 套用小圖的共同外觀
    ax.set_title(title, loc="left", fontsize=14, color=INK, pad=10, fontweight="bold")  # 標題靠左
    ax.grid(axis="y", color=GRID, linewidth=1, linestyle="-")                    # 只畫水平格線，實線細線
    ax.grid(axis="x", visible=False)
    for side in ("top", "right", "left"):                                        # 只保留底部座標軸線
        ax.spines[side].set_visible(False)
    ax.tick_params(length=0, labelsize=11)                                       # 不畫刻度短線
    ax.set_axisbelow(True)                                                       # 格線在資料線下方


def line(ax, x, y, color, z=3, label=None):                                      # 畫一條資料線
    ax.plot(x, y, color=color, linewidth=2, solid_capstyle="round", solid_joinstyle="round",
            marker="o", markersize=9, markerfacecolor=color, markeredgecolor=SURFACE,
            markeredgewidth=2, zorder=z, label=label)                            # 圓點外圈 2px 底色，交疊時仍看得清楚


def fmt_ms(v):                                                                   # 毫秒數字轉成易讀文字
    return f"{v/1000:.1f} 秒" if v >= 1000 else f"{v:,.0f} ms"


def latency_axis(ax, lo, hi):                                                    # 設定回應時間的縱軸；跨越幅度大時改用對數刻度
    log = hi / max(lo, 1) > 50                                                   # 最大值是最小值的 50 倍以上就用對數刻度
    if log:
        ax.set_yscale("log")
        ax.yaxis.set_major_locator(LogLocator(base=10))                          # 刻度：10、100、1000、10000 毫秒
        ax.yaxis.set_minor_locator(NullLocator())
        ax.set_ylim(top=hi * 2.2)                                                # 上方留空間給標註文字
    else:
        ax.set_ylim(bottom=0, top=max(hi * 1.2, 1300))                           # 線性刻度至少顯示到 1.3 秒，讓 1 秒標準線看得到
    ax.yaxis.set_major_formatter(FuncFormatter(lambda v, _: f"{v/1000:g} 秒" if v >= 1000 else f"{v:g} ms"))
    ax.axhline(1000, color=INK2, linewidth=1, zorder=1)                          # 1 秒標準線
    return log


def end_label(ax, x, y, text, dy=0):                                             # 在線的最後一點右側標註數值
    ax.annotate(text, (x, y), xytext=(8, dy), textcoords="offset points", color=INK, fontsize=11, va="center")
