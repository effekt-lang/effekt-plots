#!/bin/env bash
set -eo pipefail

ulimit -n 65536

>&2 echo "::group::$0"

cd ../effekt/

BACKENDS="llvm"

# Massif can only write profiles to files
tmpfile=$(mktemp /tmp/massif_effekt.XXXXX)

# command -> arg -> json
profile() {
	valgrind --tool=massif --time-unit=i --massif-out-file="$tmpfile" $1 >/dev/null
	grep -E "^(time|mem_heap_B)=" "$tmpfile" | cut -d= -f2 | paste - - |
		jq -Rn --argjson arg "$2" '[inputs | split("\t") | map(tonumber)] | {time: map(.[0]), heap: map(.[1]), arg: $arg}'
}

{
	for backend in $BACKENDS; do
		echo "{\"$backend\":"
		{
			while read config; do
				arr=($config)
				filename=${arr[0]}
				file="examples/benchmarks/$filename.effekt"
				outfile="out/$(basename "$file" .effekt)"

				echo "{\"$filename\":"
				rm -f "$outfile"
				effekt --backend "$backend" -b "$file" >&2
				profile "./$outfile ${arr[1]}" "${arr[1]}"
				echo "}"
			done <"examples/benchmarks/config_$backend.txt"
		} | jq -s 'add'
		echo "}"
	done
} | jq -s 'add'

rm "$tmpfile"

>&2 echo "::endgroup::"
