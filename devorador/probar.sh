#!/bin/bash
# Arranca un servidor con el mod, coloca las estructuras, invoca a todos y busca errores.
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
A="execute in devorador:abismo run"
run "$A forceload add 176 176 239 239" 20
run "$A place structure devorador:torre 200 80 200" 8
run "$A forceload add 432 176 495 239" 20
run "$A place structure devorador:fortaleza 456 80 200" 8
run "$A forceload add 688 176 751 239" 20
run "$A place structure devorador:navio 712 80 200" 8
run "$A forceload add 944 176 1007 239" 20
run "$A place structure devorador:jardin 968 80 200" 8
run "forceload add 176 176 239 239" 10
run "place structure devorador:sala_invocacion 200 -60 200" 8
for e in devorador acolito guardian acechador; do run "$A summon devorador:$e 208 120 208" 5; done
run "$A locate structure devorador:navio" 15
run "stop" 30
exec 3>&-
wait
