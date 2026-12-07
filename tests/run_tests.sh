#!/bin/bash
# Прогон всех сценариев. Запускать из папки tests.
# Результаты складываются в evidence/, ничего не перезаписывается молча.
#
# Про переводы строк: на Windows java печатает \r\n, а файлы expected/ хранятся
# с \n. Поэтому и вывод, и ожидания сравниваются после удаления \r, иначе все
# сценарии выглядели бы проваленными при одинаковом тексте.

set -u
OUT=../evidence
mkdir -p "$OUT"

if [ ! -d ../src ]; then
    echo "нет папки src"
    exit 1
fi

cd ../src || exit 1
javac -encoding UTF-8 -d ../tests/classes MiniBank.java Account.java || exit 1
cd ../tests || exit 1

pass=0
fail=0
for input in input/T*_input.txt; do
    id=$(basename "$input" _input.txt)
    java -cp classes MiniBank < "$input" 2> "$OUT/${id}_stderr.txt" | tr -d '\r' > "$OUT/${id}_output.txt"
    code=${PIPESTATUS[0]}
    if diff -q <(tr -d '\r' < "expected/${id}_expected.txt") "$OUT/${id}_output.txt" > /dev/null; then
        echo "$id PASS (exit $code)"
        pass=$((pass + 1))
    else
        echo "$id FAIL (exit $code)"
        diff <(tr -d '\r' < "expected/${id}_expected.txt") "$OUT/${id}_output.txt"
        fail=$((fail + 1))
    fi
done

echo "итого: пройдено $pass, не пройдено $fail"
