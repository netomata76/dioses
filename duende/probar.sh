#!/bin/bash
# Arranca un servidor con el mod, coloca la cabana, invoca a todos y busca errores.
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
run "forceload add 184 184 231 231" 20
run "place structure duende:cabana 200 -60 200" 10
run "data get entity @e[type=duende:duende,limit=1] CustomName" 5
run "summon duende:duende 190 -60 190" 4
run "summon duende:guerrero_negro 215 -60 215" 8
run "data get entity @e[type=duende:guerrero_negro,limit=1] Health" 5
run "damage @e[type=duende:guerrero_negro,limit=1] 10000 minecraft:generic_kill" 8
run "data get entity @e[type=item,limit=1] Item.id" 5
run "stop" 30
exec 3>&-
wait
