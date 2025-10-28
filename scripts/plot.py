#!/usr/bin/env python3
import argparse
import pandas as pd
import matplotlib.pyplot as plt
from pathlib import Path

CANDIDATES = [
    ("f1", "f2"),
    ("f_1(x)", "f_2(x)"),
    ("f1(x)", "f2(x)"),
]

def find_fcols(df: pd.DataFrame):
    cols = set(df.columns)
    for a, b in CANDIDATES:
        if a in cols and b in cols:
            return a, b
    # ゆるく推定：先頭から数値2列を拾う
    numeric_cols = [c for c in df.columns if pd.api.types.is_numeric_dtype(df[c])]
    if len(numeric_cols) >= 2:
        return numeric_cols[0], numeric_cols[1]
    raise ValueError("Could not find columns for f1 and f2.")

def load_last_front(path: Path, pop_size: int):
    df = pd.read_csv(path)
    f1col, f2col = find_fcols(df)
    # 最後の pop_size 行だけが最終世代の個体と仮定
    last = df.tail(pop_size).reset_index(drop=True)
    return last[[f1col, f2col]].rename(columns={f1col: "f1", f2col: "f2"})

def main():
    ap = argparse.ArgumentParser(
        description="Plot approximate solution sets (f1 vs f2) for population sizes 100, 300, 600."
    )
    ap.add_argument("--pop100", default="evals_pop100.csv", help="CSV for population 100")
    ap.add_argument("--pop300", default="evals_pop300.csv", help="CSV for population 300")
    ap.add_argument("--pop600", default="evals_pop600.csv", help="CSV for population 600")
    ap.add_argument("--out", default="approx_solutions_objective_space.png", help="output image file")
    args = ap.parse_args()

    inputs = [
        (100, Path(args.pop100)),
        (300, Path(args.pop300)),
        (600, Path(args.pop600)),
    ]

    plt.figure(figsize=(7, 6))

    for pop, p in inputs:
        if not p.exists():
            print(f"⚠️ Skip (file not found): {p}")
            continue
        try:
            df = load_last_front(p, pop)
        except Exception as e:
            print(f"⚠️ Skip (parse error in {p}): {e}")
            continue
        plt.scatter(df["f1"], df["f2"], s=14, alpha=0.8, label=f"Population {pop}")

    plt.title("Approximate Solution Sets in Objective Space (f1 vs f2)")
    plt.xlabel(r"$f_1(x)$")
    plt.ylabel(r"$f_2(x)$")
    plt.legend()
    plt.grid(True, linestyle="--", alpha=0.5)
    plt.tight_layout()
    plt.savefig(args.out, dpi=300)
    plt.show()

if __name__ == "__main__":
    main()
