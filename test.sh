#!/usr/bin/env bash
# Mac / Linux:  ./test.sh   |   ./test.sh IntList   |   ./test.sh IntList --solutions
cd "$(dirname "$0")" && exec java Run.java "$@"
