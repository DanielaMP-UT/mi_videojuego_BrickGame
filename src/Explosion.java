import java.awt.Graphics;
import java.awt.Color;

/**
 * Representa una animación de explosión en el videojuego.
 * Se genera cuando una bala destruye a un enemigo, cuando un enemigo
 * choca con el jugador o cuando un enemigo invade el límite inferior.
 * La explosión consiste en un círculo que crece y cambia de color 
 * durante un breve periodo de tiempo.
 * 
 * @author DanielaMP
 * @version 2.0
*/
public class Explosion {
    /** Coordenada X e Y donde se origina la explosión. */
    int x, y;

    /** Marca de tiempo (en milisegundos) de cuando inició la explosión. */
    long tiempoInicio;

    /** Tiempo total que durará la explosión en milisegundos. */
    int duracion = 300; 

    /**
     * Constructor de la clase Explosion.
     * 
     * @param x Coordenada X donde se origina la explosión.
     * @param y Coordenada Y donde se origina la explosión.
    */
    public Explosion(int x, int y) {
        this.x = x;
        this.y = y;
        this.tiempoInicio = System.currentTimeMillis(); // Guarda el instante exacto de la creación
    }

    /**
     * Comprueba si la animación de la explosión sigue en curso.
     * 
     * @return {@code true} si no ha pasado el tiempo de duración, {@code false} si ya terminó.
    */
    public boolean estaActiva() {
        // Calcula el tiempo transcurrido y lo compara con la duración total
        return System.currentTimeMillis() - tiempoInicio < duracion;
    }

    /**
     * Dibuja los círculos concéntricos de la explosión en el contexto gráfico.
     * El tamaño de los círculos se calcula en base al tiempo transcurrido.
     * 
     * @param g Contexto gráfico donde se dibuja la explosión.
    */
    public void dibujar(Graphics g) {
        long transcurrido = System.currentTimeMillis() - tiempoInicio;
        // Calcula el radio de la explosión. A mayor tiempo transcurrido, se hace más grande (hasta 40px)
        int radio = (int) ((transcurrido / (float) duracion) * 40); 
        
        // Colores de la exploción
        g.setColor(Color.ORANGE);
        g.fillOval(x - radio/2, y - radio/2, radio, radio);
        g.setColor(Color.RED);
        g.fillOval(x - radio/4, y - radio/4, radio/2, radio/2);
    }
}