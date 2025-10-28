#!/usr/bin/env bash
set -euo pipefail

# ====== 設定 ======
SRC_DIR="src/main/java"
TARGET_DIR="target/classes"
DEFAULT_MAIN="jp.onolab.report.RexNsga2Med1"
JAVA_OPTS="${JAVA_OPTS:-}"

# ====== 共通関数 ======
have_mvn() { command -v mvn >/dev/null 2>&1; }

ensure_compiled() {
  if have_mvn && [[ -f "pom.xml" ]]; then
    echo "🧩 Compiling with Maven..."
    mvn -q -DskipTests compile
  else
    echo "🧩 Compiling with javac (no Maven detected)..."
    mkdir -p "$TARGET_DIR"
    # sources.txt に一覧を出して @sources.txt でコンパイル（macでもOK）
    find "$SRC_DIR" -name "*.java" > sources.txt
    if [[ ! -s sources.txt ]]; then
      echo "❌ No .java files found under $SRC_DIR"; exit 1
    fi
    javac -d "$TARGET_DIR" @sources.txt
    rm -f sources.txt
  fi
  echo "✅ Compilation complete."
}

fqcn_from_path() {
  # src/main/java/jp/onolab/report/Foo.java -> jp.onolab.report.Foo
  local path="$1"
  local rel="${path#$SRC_DIR/}"
  rel="${rel%.java}"
  echo "${rel//\//.}"
}

list_mains() {
  echo "🔎 Scanning for classes with 'public static void main(String[] args)' ..."
  # BSD grep 互換: --include は使わない。find -exec で限定。
  # ERE (-E) と [:space:] を使って寛容にマッチ
  find "$SRC_DIR" -name "*.java" -exec \
    grep -IlE 'public[[:space:]]+static[[:space:]]+void[[:space:]]+main[[:space:]]*\([[:space:]]*String\[\][[:space:]]*args' {} + \
    | while IFS= read -r f; do
        echo " - $(fqcn_from_path "$f")"
      done
}

run_main() {
  local main_class="$1"
  if [[ ! -d "$TARGET_DIR" ]]; then
    ensure_compiled
  fi
  echo "🚀 Running ${main_class} ..."
  java -cp "$TARGET_DIR" $JAVA_OPTS "$main_class"
}

# ====== サブコマンド ======
usage() {
  cat <<'USAGE'
Usage:
  ./run.sh build                 # コンパイル（Maven 優先、無ければ javac）
  ./run.sh clean                 # 生成物削除
  ./run.sh list-mains            # main を持つクラスを一覧
  ./run.sh run                   # 既定: jp.onolab.report.RexNsga2Med1 を実行
  ./run.sh run <FQCN>            # 任意の FQCN を実行（例: jp.onolab.mop.nsga2.TRexNsga2）

Env:
  JAVA_OPTS="..."                # 例: JAVA_OPTS="-Xmx4g"
USAGE
}

cmd="${1:-}"
case "$cmd" in
  build)
    ensure_compiled
    ;;
  clean)
    echo "🧹 Cleaning..."
    rm -rf "$TARGET_DIR"
    echo "✅ Cleaned."
    ;;
  list-mains)
    list_mains
    ;;
  run)
    ensure_compiled
    main="${2:-$DEFAULT_MAIN}"
    run_main "$main"
    ;;
  ""|-h|--help|help)
    usage
    ;;
  *)
    echo "❌ Unknown command: $cmd"
    usage
    exit 1
    ;;
esac
