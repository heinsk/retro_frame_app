# Retro Frame

Aplicación para dar una segunda vida a tabletas Android antiguas (Android 6.0 o superior):
muestra animaciones retro a pantalla completa, con reloj, como un marco decorativo.
No pide permisos ni usa internet.

## Animaciones

| # | Animación | Descripción |
|---|-----------|-------------|
| 1 | Monitor holográfico | Uso real de RAM, almacenamiento, procesador y batería del equipo. |
| 2 | Lluvia digital | Lluvia de caracteres verdes. |
| 3 | Atardecer | Sol ochentero sobre una rejilla de neón en movimiento. |
| 4 | Estrellas | Viaje a través de estrellas de colores. |
| 5 | Osciloscopio | Curva de Lissajous en una pantalla de fósforo; con música dibuja la onda que suena. |
| 6 | Ecualizador | Analizador al estilo de un reproductor de los 90; con música sigue su ritmo. No usa el micrófono. |
| 7 | Túnel | Cuadros de neón que giran y forman un túnel. |
| 8 | Ciudad moderna | Ciudad nocturna con tren elevado y un auto deportivo original. |
| 9 | Circuito eléctrico | Placa con chips y pulsos de corriente. |
| 10 | Vuelo espacial | Naves rumbo a un planeta con anillo y luna, sobre una rejilla de neón; pulsa con la música. |
| 11 | Cabina | Cabina espacial con asteroides y saltos hiperespaciales. |
| 12 | Casete | Cinta girando con medidores y notas musicales. |
| 13 | Asistente holográfico | Interfaz animada; no escucha ni responde. |
| 14 | Gráficas matemáticas | Superficie 3D, atractor de Lorenz y curvas de rosa. |
| 15 | Arcade espacial | Juego de naves que se juega solo, con diseños originales. |
| 16 | Laberinto neón | Recorrido en primera persona con curvas de osciloscopio en las paredes. |
| 17 | Figuras flotantes | Sólidos de neón en 3D sobre un fondo ochentero; con música crecen y giran con el ritmo. |
| 18 | Retro guardian | Juego de pelea de avance lateral en pixel art, con diseños originales. |
| 19 | Navidad retro | Noche nevada con árbol, aurora y trineo; muestra el año en curso. |
| 20 | Verano synth | Sol con palmera, título cromado y montañas de rejilla; pulsa con la música. |
| 21 | Terminal retro | Computadora de los 80 que escribe, compila y ejecuta un Quick Sort en Turbo Pascal y en C++. |
| 22 | Gráficas retro | Programa de gráficos con barras, línea y pastel en los colores de las tarjetas de video antiguas; late con la música. |
| 23 | Auto neón | Una figura holográfica con traje electrónico se escanea sobre una rejilla neón, se convierte en una esfera de luz y esta traza por ambos lados un auto deportivo, que luego se aleja. |
| 24 | Arcade nocturno | Pasillo de una sala de videojuegos de los 80 con gabinetes que muestran minijuegos (nave, bloques, serpiente y pelota), luces de techo y un letrero "INSERT COIN" que parpadea. |
| 25 | Vinilo retro | Un disco de vinilo gira bajo un brazo con aguja sobre una rejilla de neón, con notas musicales, estrellas y un pequeño ecualizador. |

## Inicio

Una animación de unos 3 segundos muestra el nombre y la versión; un toque la salta.

## Selección de animaciones

Al abrir la app eliges qué animaciones se muestran; la elección se guarda en cuanto marcas o desmarcas una animación. Si no tocas la
pantalla en 10 segundos, comienzan solas.

## Controles

- **Toque o deslizar a la derecha:** siguiente animación.
- **Deslizar a la izquierda:** animación anterior.
- **Mantener presionado:** cambiar el intervalo (15 segundos a 10 minutos), ocultar el reloj,
  elegir las animaciones o fijar la animación actual para que deje de cambiar sola (los gestos
  siguen funcionando; al volver a la selección de animaciones se libera).

## Criterios de diseño

La app está pensada para tabletas antiguas, así que toda animación o sonido nuevo o modificado debe dar prioridad
al uso de memoria y de recursos, y cumplir:

1. **Ser ligera:** funcionar con fluidez en equipos con Android 6 o superior.
2. **Cuidar la memoria:** no crear mapas de bits, degradados ni búferes grandes en cada cuadro;
   se crean una vez y se reutilizan (ver `Painter`).
3. **Dibujar por software:** cada cuadro se pinta en un único mapa de bits reutilizado, porque la
   aceleración gráfica hacía crecer la memoria nativa en la tableta con Android 6 (ver `FrameView`).

Antes de entregar una animación nueva o modificada se revisan su memoria (asignaciones,
degradados y mapas de bits por cuadro) y su tiempo de dibujo frente a las demás. En el sonido
se revisan la memoria que ocupa y el tiempo que tarda en prepararse.

## Música

Melodías originales al estilo de los 80, generadas por la app (sin archivos de audio ni
permisos). Está apagada al instalar. La casilla **Música** de la pantalla de inicio activa la
melodía propia de cada animación, en su mayoría de estilo tecno de los 80. En el menú se puede elegir además música aleatoria, una de
tres melodías fijas o apagarla. Solo se guarda en memoria la melodía que está sonando.

## Idiomas

Los textos siguen el idioma del equipo: español o, para cualquier otro, inglés. Los textos en
inglés están en `res/values/strings.xml` y los de español en `res/values-es/strings.xml`.

## Compilación

**Android Studio:** abre la carpeta del proyecto y ejecuta el módulo `app`.

**Línea de comandos (Ubuntu/Debian), sin Gradle:**

```bash
sudo apt install default-jdk aapt dalvik-exchange zipalign apksigner android-sdk-platform-23
./scripts/build.sh
```

El APK se genera en `build/cli/retro-frame.apk`.

## Instalación en la tableta

1. Activa **Ajustes → Seguridad → Orígenes desconocidos**.
2. Copia el APK a la tableta y ábrelo.
3. Toca **Instalar** y, al terminar, vuelve a desactivar esa opción.

Si tienes instalada una versión firmada con otra llave, desinstálala primero.

## Estructura del código

```
app/src/main/java/com/marco/retro/
├── MainActivity.java   Une la selección, las animaciones, los gestos y los ajustes
├── diagnostics/        Informe del último cierre inesperado
├── player/             Orden y tiempo de las animaciones (Java puro, con pruebas)
├── render/             Primitivas de dibujo sobre Canvas
├── stats/              Lectura de los recursos del equipo
├── audio/              Melodías, síntesis y reproducción
├── scene/              Una clase por animación y su catálogo; MonitorScene es la base de las que van dentro de un monitor
├── settings/           Preferencias guardadas
└── ui/                 Vista, selección, gestos, menú y reloj
```

Para agregar una animación: crea una clase en `scene/`, regístrala en `SceneCatalog`
y añade su nombre en `res/values/strings.xml`.
