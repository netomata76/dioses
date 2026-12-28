#!/bin/bash
# Arranca un servidor con el mod y busca errores.
cd "$(dirname "$0")"
mkdir -p run
echo "eula=true" > run/eula.txt
printf 'online-mode=false\nlevel-type=minecraft\\:flat\n' > run/server.properties
echo 'tasks.withType(JavaExec).configureEach { standardInput = System.in }' >> build.gradle
rm -f pipe log.txt; mkfifo pipe
timeout 900 ./gradlew runServer --no-daemon < pipe > log.txt 2>&1 &
exec 3> pipe
for i in $(seq 1 150); do
  grep -q 'Done (' log.txt && break
  kill -0 $! 2>/dev/null || break
  sleep 4
done
run() { echo "$1" >&3; sleep ${2:-3}; }
run "reload" 20
run "stop" 30
exec 3>&-
wait
