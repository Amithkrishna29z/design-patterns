#!/usr/bin/env bash
set -e

# Compile all sources into out/ and run the simulator.
cd "$(dirname "$0")"

echo "Compiling..."
javac -d out $(find src -name "*.java")

echo "Running..."
java -cp out com.example.strategy.MiniDuckSimulator
