#!/bin/bash
# ============================================================
#  Digital Student ID System – Compile Script (Linux / Mac)
# ============================================================

echo "======================================"
echo "  Compiling Digital Student ID System"
echo "======================================"

# Create output directory
mkdir -p out

# Find all Java source files
find src -name "*.java" > sources.txt

# Compile
javac -d out @sources.txt

if [ $? -eq 0 ]; then
    echo ""
    echo "✅  Compilation successful!"
    echo "--------------------------------------"
    echo "  Run the application:"
    echo "  bash run.sh"
    echo "======================================"
else
    echo ""
    echo "❌  Compilation failed. Check errors above."
fi

# Clean up temp file
rm -f sources.txt
