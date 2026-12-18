#!/usr/bin/env bash
set -euo pipefail

INPUT_DIR="data/demo"
OUTPUT_DIR="results/demo"

while [ "$#" -gt 0 ]; do
    case "$1" in
        --input)
            if [ "$#" -lt 2 ]; then
                echo "Error: falta el valor para --input" >&2
                exit 1
            fi
            INPUT_DIR="$2"
            shift 2
            ;;
        --output)
            if [ "$#" -lt 2 ]; then
                echo "Error: falta el valor para --output" >&2
                exit 1
            fi
            OUTPUT_DIR="$2"
            shift 2
            ;;
        *)
            echo "Uso: bash run.sh --input <dir> --output <dir>" >&2
            exit 1
            ;;
    esac
done

mkdir -p out/main "$OUTPUT_DIR"
javac --release 17 -d out/main $(find src -name "*.java")
java -Xmx512m -cp "out/main" g04.Main --input "$INPUT_DIR" --output "$OUTPUT_DIR"