import matplotlib.pyplot as plt
import pandas as pd


files = {
    100: "frontSize_pop100.csv",
    300: "frontSize_pop300.csv",
    600: "frontSize_pop600.csv",
}

plt.figure(figsize=(8, 5))

for pop_size, path in files.items():
    try:
        df = pd.read_csv(path)
    except FileNotFoundError:
        print(f"⚠️ File not found: {path}")
        continue

    plt.plot(df["generation"], df["frontSize"], marker="o", label=f"Population {pop_size}")

plt.title("Transition of the First Front Set Size")
plt.xlabel("Generation")
plt.ylabel("Front Size")
plt.legend()
plt.grid(True, linestyle="--", alpha=0.6)
plt.tight_layout()
plt.savefig("front_size_transition.png", dpi=300)
plt.show()
