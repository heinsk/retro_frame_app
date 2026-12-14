# Marco Retro

Aplicación para dar una segunda vida a tabletas Android antiguas (Android 6.0 o superior):
muestra animaciones retro a pantalla completa, con reloj, como un marco decorativo.
No pide permisos ni usa internet.

## Animaciones

| # | Animación | Descripción |
|---|-----------|-------------|
| 1 | Matrix | Lluvia de caracteres verdes. |
| 2 | Atardecer | Sol ochentero sobre una rejilla de neón en movimiento. |
| 3 | Estrellas | Viaje a través de estrellas de colores. |
| 4 | Osciloscopio | Curva de Lissajous en una pantalla de fósforo. |
| 5 | Ecualizador | Barras de colores; es decorativo y no usa el micrófono. |
| 6 | Túnel | Cuadros de neón que giran y forman un túnel. |
| 7 | Ciudad moderna | Ciudad nocturna con tren elevado y un auto deportivo original. |
| 8 | Circuito eléctrico | Placa con chips y pulsos de corriente. |
| 9 | Vuelo espacial | Cazas en formación y nave nodriza sobre un planeta. |
| 10 | Cabina | Cabina espacial con asteroides y saltos hiperespaciales. |
| 11 | Casete | Cinta girando con medidores y notas musicales. |
| 12 | Asistente holográfico | Interfaz animada; no escucha ni responde. |
| 13 | Gráficas matemáticas | Superficie 3D, atractor de Lorenz y curvas de rosa. |
| 14 | Arcade espacial | Juego de naves que se juega solo, con diseños originales. |
| 15 | Laberinto neón | Recorrido en primera persona con curvas de osciloscopio en las paredes. |
| 16 | Figuras flotantes | Triángulos, círculos, cuadros y zigzags de neón que suben despacio. |
| 17 | Monitor holográfico | Uso real de RAM, almacenamiento, procesador y batería del equipo. |
| 18 | Retro guardian | Juego de pelea de avance lateral en pixel art, con diseños originales. |

## Inicio

Una animación de unos 3 segundos muestra el nombre y la versión; un toque la salta.

## Selección de animaciones

Al abrir la app eliges qué animaciones se muestran; la elección se guarda. Si no tocas la
pantalla en 10 segundos, comienzan solas.

## Controles

- **Toque o deslizar a la derecha:** siguiente animación.
- **Deslizar a la izquierda:** animación anterior.
- **Mantener presionado:** cambiar el intervalo (15 segundos a 10 minutos), ocultar el reloj
  o elegir las animaciones.

## Criterios de diseño

La app está pensada para tabletas antiguas, así que toda animación nueva o modificada debe cumplir:

1. **Ser ligera:** funcionar con fluidez en equipos con Android 6 o superior.
2. **Cuidar la memoria:** no crear mapas de bits, degradados ni búferes grandes en cada cuadro;
   se crean una vez y se reutilizan (ver `Painter`).
3. **Dibujar por software:** cada cuadro se pinta en un único mapa de bits reutilizado, porque la
   aceleración gráfica hacía crecer la memoria nativa en la tableta con Android 6 (ver `FrameView`).

Antes de entregar una animación nueva o modificada se revisan su memoria (asignaciones,
degradados y mapas de bits por cuadro) y su tiempo de dibujo frente a las demás.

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
├── scene/              Una clase por animación y su catálogo
├── settings/           Preferencias guardadas
└── ui/                 Vista, selección, gestos, menú y reloj
```

Para agregar una animación: crea una clase en `scene/`, regístrala en `SceneCatalog`
y añade su nombre en `res/values/strings.xml`.
