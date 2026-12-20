"""Create or summarize a manual, single-device Pulse 7.1 timer test sheet."""
import argparse
import csv
import math
from pathlib import Path

FIELDS = ["scenario", "trial", "phone_delay_ms", "watch_delay_ms", "note"]
CASES = [(mode, str(n)) for mode in ("锁屏", "切到后台", "省电") for n in range(1, 21)]


def create(path):
    with path.open("x", newline="", encoding="utf-8-sig") as f:
        out = csv.writer(f)
        out.writerow(FIELDS)
        out.writerows([mode, n, "", "", ""] for mode, n in CASES)


def summarize(path):
    with path.open(newline="", encoding="utf-8-sig") as f:
        reader = csv.DictReader(f)
        if reader.fieldnames != FIELDS:
            raise ValueError("表头与模板不一致")
        rows = list(reader)
    if sorted((r["scenario"], r["trial"]) for r in rows) != sorted(CASES):
        raise ValueError("场景或序号不完整，请检查是否有重复记录")
    for mode in dict(CASES):
        for col, device in zip(FIELDS[2:4], ("手机", "手表")):
            cells = [r[col].strip() for r in rows if r["scenario"] == mode]
            samples = sorted(abs(int(v)) for v in cells if v not in ("", "漏报", "重复"))
            p95 = str(samples[math.ceil(len(samples) * .95) - 1]) + " ms" if samples else "无数据"
            print(f"{mode} · {device} | 有效 {len(samples)} | 待测 {cells.count('')} | "
                  f"漏报 {cells.count('漏报')} | 重复 {cells.count('重复')} | 绝对误差 P95 {p95}")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("action", choices=["create", "summary"])
    parser.add_argument("path", type=Path)
    args = parser.parse_args()
    (create if args.action == "create" else summarize)(args.path)
