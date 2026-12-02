# mi_videojuego_BrickGame

**Brick Game - Striker Aero** es un videojuego 2D de disparos desarrollado en Java, inspirado en la estética y mecánica de los clásicos juegos de naves de las consolas *Brick Game*. El jugador controla la nave DAMPSKILL-AERO D-12 para defender el territorio de las oleadas de naves enemigas.

## Requisitos previos
Para ejecutar este proyecto y generar su documentación, necesitas tener instalado:
*   **Java Development Kit (JDK)** (Versión 8 o superior).
*   **Visual Studio Code** (Recomendado) con las extensiones de Java instaladas.
*   Una imagen de fondo llamada `espacio.jpg` en la carpeta `src`.

## Cómo ejecutar el juego
1. Abre la carpeta raíz del proyecto en Visual Studio Code.
2. Abre una terminal (`Terminal -> New Terminal`).
3. Navega hasta la carpeta `src` donde se encuentran los archivos `.java`:

    ```bash
    cd src

## Compila los archivos Java:
```bash
javac App.java Nave.java Bala.java Explosion.java
```

 ## Ejecuta el juego:
```bash
java App
```

 ## Documentación (Javadoc)
El código del proyecto está completamente documentado utilizando el estándar **Javadoc**. Esto permite generar un sitio web con toda la documentación técnica (clases, métodos, parámetros) de manera automática.

### 1. Incorporación de comentarios al código
Se agregaron comentarios especiales (bloques `/** ... */`) en todos los archivos fuente del proyecto:
*   **`App.java`**: Documentación de la ventana principal, hilos y renderizado.
*   **`Nave.java`**: Documentación de los atributos y métodos de desplazamiento.
*   **`Bala.java`**: Documentación del movimiento de los proyectiles.
*   **`Explosion.java`**: Documentación de la lógica de la animación.

Se utilizaron etiquetas especiales como `@author` (autor del código), `@version` (versión del proyecto), `@param` (parámetros de métodos) y `@return` (valores devueltos).

### 2. Preparación del entorno
Se abrió la terminal integrada en **Visual Studio Code** (Terminal -> New Terminal). Asegurándonos de estar en la raíz del proyecto.

### 3. Ejecución del comando Javadoc
1. Nos ubicamos en la carpeta `src` por medio de la terminal, donde están los archivos `.java`:
   ```bash
    cd src

2. Ejecutamos el comando para generar la documentación. Este comando creará una carpeta llamada `docs` en la raíz del proyecto:
    ```bash
   `javadoc -d ../docs -author -version App.java Nave.java Bala.java Explosion.java`
    ```
*(Nota: para generar la nueva versión sin borrar la anterior, solo se cambió `../docs` por `../docs_v2` ).*

**Descripción del comando:**
*   `javadoc`: Herramienta de Java para generar documentación.
*   `-d ../docs`: Indica la carpeta de destino (sube un nivel y crea la carpeta `docs`).
*   `-author` y `-version`: Incluye los datos del autor y la versión en el HTML generado.
*   `App.java ...`: Archivos fuente a procesar.

### 4. Visualización de los resultados
Al terminar, se generaró automáticamente la carpeta `docs` en la raíz del proyecto. Dentro de ella se generaron los archivos:

*   `index.html` - Página principal de la documentación.
*   `App.html`, `Nave.html`, `Bala.html`, `Explosion.html` - Documentación de cada clase.
*   `allclasses-index.html` - Índice de todas las clases.
*   `stylesheet.css` - Hoja de estilos.

Para visualizar, se accedió al archivo `index.html` y se abre con el navegador de tu preferencia.
