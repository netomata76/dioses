# Panteón de los Dioses (Forge 1.20.1)

## Cómo convertirlo en un .jar
1. Instala el **JDK 17** (por ejemplo, Temurin 17).
2. Descarga el **MDK de Forge 1.20.1** (47.x) desde https://files.minecraftforge.net y descomprímelo.
3. Borra la carpeta `src` del MDK y copia la carpeta `src` de este zip en su lugar.
4. (Opcional) En `gradle.properties` del MDK cambia `mod_id=panteon` y `mod_group_id=com.panteon`.
5. Abre una terminal en la carpeta del MDK y ejecuta `gradlew build` (Windows) o `./gradlew build` (Mac/Linux).
   La primera vez tarda bastante porque descarga Minecraft.
6. El mod queda en `build/libs/`. Cópialo a tu carpeta `mods` con Forge 1.20.1 instalado.

Para probar sin instalar: `gradlew runClient`.

Si la compilación falla, copia el error completo y pégalo en el chat.

## Cómo jugar
Busca el templo, abre los cofres (traen la ofrenda), y haz clic derecho en el altar con la ofrenda en la mano.
Cada jefe suelta su arma, su cabeza (decoración o casco) y botín raro al morir.
La entrada a la sala del jefe está en la parte de atrás de la pirámide; arriba hay santuarios con cofres
y a los lados de la sala hay dos cámaras del tesoro.

| Dios | Dónde | Ofrenda | Ataques | Arma |
|---|---|---|---|---|
| Tláloc | Pantano, manglar, río | Nenúfar | Rayos, diluvio, ahogados | Bastón de la Tormenta (rayo) |
| Huitzilopochtli | Desierto, sabana, badlands | Pluma | Embestida, serpiente de fuego, furia solar | Xiuhcóatl (fuego) |
| Kukulkán | Jungla | Lingote de oro | Viento, mordida venenosa, arañas | Macuahuitl Emplumado (vuelo) |
| Ah Puch | Bosque oscuro, taiga | Hueso | Marchitamiento, robo de vida, esqueletos | Guadaña de Xibalbá (robo de vida) |

El tercer ataque aparece cuando el jefe baja de la mitad de vida.

## Dioses nórdicos
| Dios | Dónde | Ofrenda | Arma | Encantamiento |
|---|---|---|---|---|
| Thor | Pradera, colinas ventosas | Lingote de hierro | Mjölnir | Fuerza del Trueno |
| Odín | Llanuras | Saco de tinta | Gungnir | Sabiduría Rúnica |
| Loki | Bosque de abedules o de flores | Manzana | Lævateinn | Engaño |
| Hel | Llanuras o taiga nevadas | Bola de nieve | Sultr | Aliento de Helheim |

En los templos nórdicos la entrada está al frente y los cofres con la ofrenda, dentro de la sala.

## Armas encantadas
Cada arma cae ya encantada, con su encantamiento exclusivo en nivel I. El jefe suelta además el libro de
nivel III para mejorarla en un yunque: Tormenta Eterna, Sol Ardiente, Aliento del Viento y Devorador de Almas.

## Comandos útiles (con trucos activados)
- `/locate structure panteon:tlaloc` (o `huitzilopochtli`, `kukulkan`, `ah_puch`)
- Los templos solo aparecen en chunks nuevos.
- En modo creativo los jefes no te atacan; prueba las peleas en supervivencia.

## Ajustes
La vida y el daño de cada dios están en `src/main/java/com/panteon/God.java`.
