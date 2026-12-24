# Halo-Ce-Anniversary-Android

Launcher y capa de ejecución para Android enfocado **exclusivamente en *Halo: Combat Evolved Anniversary*** (sin incluir el resto de los juegos de *The Master Chief Collection*).

> **Aviso legal:** Este repositorio **no contiene archivos del juego ni código propietario**. Para usarlo necesitas poseer una copia legal de *Halo: MCC* o *Halo: CE Anniversary* (Steam o Microsoft).

## Características planeadas
- **Optimización para gama baja y media en adelante:** Presets de resolución escalada (`540p`, `720p`, `1080p`) y límite de FPS (30/60).
- **Solo Halo CE Anniversary:** Carga únicamente la carpeta `halo1/`, ignorando el resto de la colección.
- **Gráficos intercambiables:** Botón rápido para alternar entre gráficos **Clásico** y **Anniversary** (`TAB`).
- **Controles táctiles editables:** Joystick virtual de movimiento, cámara por arrastre deslizando la pantalla y botones arrastrables (disparar, saltar, recargar, cambiar arma, agarrar arma, granada, golpe, luz y agacharse).
- **Pantalla completa real:** Modo inmersivo sin barras negras ni marcos de otros *engines*.
- **Verificación y cuentas:** Inicio de sesión con **Steam** (para verificar la propiedad del juego) y **Microsoft / Xbox Live**.
- **Internet y CO-OP:** Acceso a red para campañas cooperativas.
- **Soporte para Tools / Mods:** Carga de mapas `.map` y mods creados con las herramientas de edición.

## Descarga de APKs (compilación automática)
Cada vez que se suben cambios al repositorio, **GitHub Actions** compila automáticamente el proyecto y genera el APK empaquetado en un archivo `.zip`.

1. Ve a la pestaña **Actions** en la parte superior del repositorio **Halo-Ce-Anniversary-Android**.
2. Abre la ejecución más reciente (marcada en verde).
3. Baja hasta la sección **Artifacts** y descarga el archivo `.zip` (por ejemplo, `Halo-Ce-Anniversary-Android-debug.zip`).
4. Descomprime el `.zip` en tu teléfono e instala el archivo `.apk`.

*(También puedes revisar la pestaña **Releases** cuando se publiquen versiones estables).*

## Licencia
Distribuido bajo la licencia **MIT**.
