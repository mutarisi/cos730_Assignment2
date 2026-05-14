#!/bin/bash
# COS730 Task 1 — Build & Run Script
# Usage: ./run.sh

set -e

echo "=== Compiling ==="
mkdir -p out
javac -d out src/main/java/cos730/*.java
echo "Compiled successfully."

echo ""
echo "=== Running ==="
java -cp out cos730.Main
