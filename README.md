<div align="center">

# 🐾 MONSTRUOS GUARDIANES

### RPG de aventura, exploración y captura de criaturas para Android

**Adaptación independiente mantenida por [@SergioOficial](https://github.com/SergioOficial).**

<img src="https://img.shields.io/badge/Android-APK-3DDC84?style=for-the-badge&logo=android&logoColor=white" />
<img src="https://img.shields.io/badge/Engine-libGDX-blueviolet?style=for-the-badge" />
<img src="https://img.shields.io/badge/Traducción-completa%20al%20español-2ea44f?style=for-the-badge" />

[![Descargar APK](https://img.shields.io/badge/⬇️%20DESCARGAR-APK%20ANDROID-2ea44f?style=for-the-badge)](https://raw.githubusercontent.com/SergioOficial/Monstruos_Guardianes/main/downloads/Monstruos-Guardianes.apk)

[![Reportar error por WhatsApp](https://img.shields.io/badge/WhatsApp-Reportar%20error-25D366?style=for-the-badge&logo=whatsapp&logoColor=white)](https://wa.me/5358090650?text=Hola%2C%20encontr%C3%A9%20un%20error%20o%20un%20texto%20sin%20traducir%20en%20Monstruos%20Guardianes.)

**¿Encontraste un error o algún texto que todavía aparece en otro idioma?** Comunícate conmigo por WhatsApp usando el botón de arriba.

</div>

---

## 🌿 Sobre el juego

Monstruos Guardianes es una adaptación del proyecto original **Guardian Monsters**, un RPG de aventura en el que exploras el mundo, conoces criaturas guardianas y participas en combates por turnos.

- Explora diferentes mapas y zonas.
- Encuentra, captura y entrena criaturas.
- Combate por turnos usando habilidades y elementos.
- Administra tu equipo, inventario y progreso.
- Descubre personajes, conversaciones y secretos del mundo.

## 📱 Descargar para Android

<div align="center">

### [⬇️ DESCARGAR MONSTRUOS GUARDIANES (APK)](https://raw.githubusercontent.com/SergioOficial/Monstruos_Guardianes/main/downloads/Monstruos-Guardianes.apk)

**Descarga directa:** `downloads/Monstruos-Guardianes.apk` · archivo APK.

</div>

La APK se compila mediante GitHub Actions. La compilación correcta verifica que el proyecto genera el paquete Android, pero no sustituye las pruebas completas en un teléfono.

## 🧑‍🚀 Personajes y guardado

Puedes crear hasta **cuatro personajes** en casillas independientes. Cada uno tiene su propio nombre, peinado, ropa, tono de piel y partida de historia, con su equipo de Guardianes, inventario y progreso separados. La apariencia elegida se representa con un sprite pixelart dentro del juego.

El progreso se guarda automáticamente cada pocos segundos y cuando la aplicación se pausa o se sale de la pantalla de juego. No hace falta pulsar GUARDAR manualmente. Los guardados antiguos se conservan en la primera casilla cuando el archivo anterior está disponible.

La guía para jugadores está en [`docs/tutorial.html`](docs/tutorial.html).

## 🌎 Traducción al español

Se han completado las traducciones de las claves presentes en los archivos de interfaz general, mapas incluidos, ataques, combates, elementos, inventario y descripciones de criaturas. Los nombres propios de las criaturas y términos propios del universo se conservan cuando corresponde.

Los archivos de idioma están en `android/assets/l18n/`. Si un texto es un nombre propio, una denominación del juego o un término que conviene conservar, se deja en su forma original.

Si detectas cualquier texto sin traducir o un error de traducción, puedes avisar mediante el botón de WhatsApp del encabezado.

## 🗨️ Conversaciones y escenas

Se corrigió el lector de escenas para que interprete la propiedad `scenes` que utiliza la configuración de los mapas. Antes esperaba una propiedad llamada `actions`, por lo que podía dejar vacía la secuencia del tutorial y de las escenas automáticas.

## 🏅 Rangos de rareza de los Guardianes

Cada especie tiene ahora un rango persistente definido en `android/assets/data/guardians.json` y expuesto por `SpeciesDescription.rank`:

| Rango | Rareza |
|---|---|
| C | Común |
| B | Poco común |
| A | Raro |
| S | Épico |
| SS | Legendario |

Los rangos se cargan junto con los datos de cada especie. La clasificación inicial asigna **Erimat (especie 13)** como Guardián legendario, con rango SS; **Eggatch (especie 14)** queda en rango S. El rango no cambia al metamorfosear, porque pertenece a la especie.

Esta base deja preparada la clasificación para un futuro evento de búsqueda del Guardián legendario. El evento, sus apariciones y recompensas todavía no están activados.

## 📡 Combate LAN por turnos

Desde el menú principal, abre **COMBATE LAN** y selecciona una de tus casillas guardadas que ya tenga Guardianes. El duelo usa el nombre del personaje, la cantidad de Guardianes y sus niveles para calcular la vida y la fuerza de ataque. Los dos dispositivos deben estar conectados a la misma red Wi-Fi o al punto de acceso de uno de ellos.

1. En el primer dispositivo, pulsa **CREAR PARTIDA**.
2. Comparte la IP que aparece en pantalla con el segundo jugador.
3. En el segundo dispositivo, escribe esa IP y pulsa **UNIRSE**.
4. Cuando estén conectados, los jugadores alternan turnos y pueden **ATACAR** o **DEFENDER**.

La conexión usa TCP en el puerto **47821**. Ambos dispositivos deben estar en la misma red y esta debe permitir la comunicación entre equipos. Esta versión sigue siendo un duelo básico de prueba con **ATACAR** y **DEFENDER**; todavía no reproduce las habilidades individuales, especies, objetos ni movimientos propios de cada Guardián.

## 🧰 Compilar desde el código fuente

Requisitos: JDK 11 y Android SDK.

**Linux / macOS**
```bash
git clone https://github.com/SergioOficial/Monstruos_Guardianes.git
cd Monstruos_Guardianes
chmod +x gradlew
./gradlew clean :android:assembleDebug
```

**Windows**
```bat
git clone https://github.com/SergioOficial/Monstruos_Guardianes.git
cd Monstruos_Guardianes
gradlew.bat clean :android:assembleDebug
```

El APK de depuración se genera en:

`android/build/outputs/apk/debug/android-debug.apk`

## 🧩 Tecnología

- Kotlin y Java
- libGDX
- Gradle
- Android

## 👥 Créditos y atribuciones

**Adaptación de esta edición**
- **SERGIO DEV** — mantenimiento del repositorio, adaptación y traducción al español.

**Proyecto original**
- [Guardian Monsters — proyecto original](https://github.com/lucidtanooki/guardian_monsters).

Se mantienen los créditos, avisos de autoría y licencias originales. Esta adaptación no es una publicación oficial ni está afiliada a los autores originales. Consulta [LICENSE.txt](LICENSE.txt) y [third-party-notes/](third-party-notes/).

---

<div align="center">

**MONSTRUOS GUARDIANES · SERGIO DEV**

</div>
