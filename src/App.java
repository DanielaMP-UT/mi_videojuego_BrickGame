import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.Random;

/**
 * Clase principal del videojuego Brick Game - Striker Aero.
 * 
 * Esta clase extiende de {@link Frame} para crear la ventana principal del juego
 * e implementa {@link KeyListener} para capturar los eventos del teclado.
 * Se encarga de gestionar el bucle de juego, el renderizado (con doble búfer),
 * la lógica de las naves, las balas, los niveles y las colisiones.
 *
 * @author DanielaMP
 * @version 1.0
*/
public class App extends Frame implements KeyListener {
    /** Posición inicial en el eje X de la nave del jugador */ 
    public static final int NAVE_POSICION_INICIAL_X = 285;

    /** Posición inicial en el eje Y de la nave del jugador */
    public static final int NAVE_POSICION_INICIAL_Y = 480;

    /** Tamaño en píxeles de cada bloque del sprite de la nave del jugador */
    private static final int TAMANO_PIXEL_JUGADOR = 10;
    
    /** Tamaño en píxeles de cada bloque del sprite de la nave enemiga */
    private static final int TAMANO_PIXEL_ENEMIGO = 10;

    /** Imagen utilizada como búfer para dibujar la pantalla */
    private Image bufferImagen;

    /** Contexto gráfico asociado al búfer de imagen */
    private Graphics bufferGraphics;

    /** Imagen de fondo del espacio.*/
    private Image fondoEspacio = Toolkit.getDefaultToolkit().getImage(getClass().getResource("/espacio.jpg"));
    
    /** Objeto que representa la nave del jugador */
    private Nave jugador;

    /**Lista que almacena las balas disparadas por el jugador */
    private ArrayList<Bala> balas = new ArrayList<>();

    /** Lista que almacena las naves enemigas activas en pantalla. */
    private ArrayList<Nave> enemigos = new ArrayList<>();

    /** Generador de números aleatorios para las posiciones de los enemigos. */
    private Random random = new Random();

    /** Lista que gestiona las animaciones de explosión activas. */
    private ArrayList<Explosion> explosiones = new ArrayList<>();

    /** Almacena la cantidad de vidas restantes del jugador. */
    private int vidas = 3; 

    /** Almacena los puntos acumulados por destruir naves enemigas. */
    private int puntos = 0;

    /** Indica el nivel actual de dificultad del juego. */
    private int nivel = 1;

    /** Bandera para saber si hubo choque reciente con un enemigo. */
    private boolean enColision = false; 

    /** Almacena el tiempo exacto en el que ocurrió la última colisión (para el parpadeo). */
    private long tiempoColision = 0; 

    /** Bandera que indica si el jugador ha perdido todas sus vidas. */
    private boolean gameOver = false;

    /** Bandera de control que mantiene activos los hilos del juego mientras sea true. */
    private volatile boolean juegoActivo = true;
    
    /**
     * Matriz de colores que define la apariencia de la nave del jugador.
     * Cada posición representa un píxel de la figura.
     * Cada celda contiene un código de color hexadecimal
     * El valor TRANSPARENTE indica que no se debe dibujar ese píxel.
    */
    private String[][] spritePersonaje = {
        {"#FF66A3", "TRANSPARENTE", "#FF66A3"}, 
        {"#000000", "#DDA0DD",      "#000000"}, 
        {"TRANSPARENTE", "#000000", "TRANSPARENTE"}, 
        {"#FF007F", "#555555",      "#FF007F"}, 
        {"#222222", "TRANSPARENTE", "#222222"}, 
        {"#FF5500", "TRANSPARENTE", "#FF5500"}  
    };

    /**
     * Matriz de colores que define la apariencia de las neves enemigas.
     * Cada posición representa un píxel de la figura.
     * Cada celda contiene un código de color hexadecimal
     * El valor TRANSPARENTE indica que no se debe dibujar ese píxel.
    */
    private String[][] spriteEnemigo = {
        {"TRANSPARENTE", "#FF0000", "TRANSPARENTE"}, 
        {"#000000",      "#555555", "#000000"},     
        {"#FF0000",      "#000000", "#FF0000"},     
        {"#000000",      "TRANSPARENTE", "#000000"}  
    };

    /**
     * Construye la ventana principal del videojuego e inicializa
     * los elementos necesarios para su funcionamiento.
     * Configura el tamaño de la ventana, crea las naves, registra
     * los eventos del teclado e inicia el temporizador del juego.
    */
    public App() {
        setTitle("Brick Game - Striker Aero");
        setSize(800, 600); // Define las dimensiones de la ventana (ancho x alto)
        setLayout(null); // Desactiva el gestor de diseño para posicionar elementos manualmente
        setResizable(false); // Evita que el usuario cambie el tamaño de la ventana
        setVisible(true); // Hace visible la ventana en la pantalla

        // Inicializa la nave del jugador en su posición inicial
        jugador = new Nave("La Pinta", NAVE_POSICION_INICIAL_X, NAVE_POSICION_INICIAL_Y);

        // Registra el listener para capturar las teclas presionadas
        addKeyListener(this);

        // Añade un listener para manejar el cierre de la ventana
        addWindowListener(new WindowAdapter() {
            /**
             * Finaliza la aplicación cuando se cierra la ventana.
             *
             * @param e evento generado al cerrar la ventana
            */ 
            @Override
            public void windowClosing(WindowEvent e) {
                juegoActivo = false;  // Detiene los hilos al cerrar
                System.exit(0); // Cierra la aplicación completamente
            }
        });
       // Inicia los hilos que controlan el bucle del juego
        iniciarHilos();
    }

    /**
     * Reinicia la partida actual. 
     * Detiene los hilos de ejecución, cierra la ventana actual y crea 
     * una nueva instancia de la clase App para empezar desde cero.
    */
    private void reiniciarJuego() {
        // Cambia la bandera a false para que los hilos while terminen su ejecución
        juegoActivo = false;
        
        // Libera los recursos gráficos y cerramos la ventana actual
        this.dispose(); 
        
        // Instancia un nuevo objeto App, genera una ventana limpia y reinicia las variables
        new App(); 
    }

    /**
     * Método que crea y arranca los hilos de los personajes.
     * Este es el Coordinador que le dice a cada hilo qué hacer.
    */
    private void iniciarHilos() {
        /** 
         * HILO 1: Controla al jugador y las balas. 
         * Se encarga de revisar colisiones directas, mover los proyectiles, 
         * sumar puntos, gestionar el nivel y activar el Game Over.
        */
        Thread hiloBalas = new Thread(new Runnable() {
            @Override
            public void run() {
                int contadorBalas = 0; // Contador para controlar la velocidad de las balas

                // Bucle principal del juego que se ejecuta mientras la partida esté activa
                while (juegoActivo) {                     
                    try {

                        // Pausa el hilo durante 16 milisegundos para mantener ~60 FPS
                        Thread.sleep(16); 
                        /* Revisa si el jugador choca con un enemigo
                         * Si no está en colisión y el método detecta un choque
                         * Resta una vida
                        */ 
                        if (!enColision && verificarColision()) {
                            vidas--; 

                            enColision = true; // Activa la bandera para evitar daño continuo
                            tiempoColision = System.currentTimeMillis(); // Guarda el tiempo del choque
                            explosiones.add(new Explosion(jugador.getPosicionX() + 15, jugador.getPosicionY() + 30));
                            
                            // Verifica si el jugador se quedó sin vidas
                            if (vidas <= 0) {
                                juegoActivo = false; // Detine el bucle del juego
                                gameOver = true; // Activa la pantalla de fin de juego
                            }
                        }
                        /* Quita el estado de colisión después de 1 segundo (parpadeo)
                         * Si está en colisión y ya pasó más de 1000 ms desde el choque
                         * Desactiva el estado para que pueda volver a recibir daño 
                        */
                        if (enColision && System.currentTimeMillis() - tiempoColision > 1000) {
                            enColision = false; 
                        }
                        contadorBalas++; // Incrementa el contador en cada ciclo
                        
                        // Mueve las balas cada 2 ciclos (~30 FPS)
                        // Usa el operador módulo para que el movimiento sea más fluido 
                        if (contadorBalas % 2 == 0){
                            // Sincroniza el acceso a la lista de balas para evitar conflictos entre hilos
                            synchronized (balas) {
                                // Recorre la lista de balas activas
                                for (int i = 0; i < balas.size(); i++) {
                                    Bala b = balas.get(i);
                                    b.mover(); // Mueve la bala hacia arriba
                                    
                                    // Revisa si la bala choca con algún enemigo
                                    boolean balaImpacto = false; // Bandera para saber si la bala debe eliminarse
                                    // Recorre todos los enemigos para comprobar colisiones
                                    for (int j = 0; j < enemigos.size(); j++) {
                                        Nave e = enemigos.get(j);
                                        
                                        // Crea los rectángulos (hitboxes) para la bala y el enemigo
                                        Rectangle rectBala = new Rectangle(b.posicionX, b.posicionY, Bala.ANCHO_BALA, Bala.ALTO_BALA);
                                        Rectangle rectEnemigo = new Rectangle(e.getPosicionX(), e.getPosicionY(), 30, 40);

                                        // Hay colisión si los rectángulos se intersectan
                                        if (rectBala.intersects(rectEnemigo)) {
                                            enemigos.remove(j); // Elimina al enemigo impactado
                                            // Crea una explosión en el lugar del enemigo
                                            explosiones.add(new Explosion(e.getPosicionX() + 15, e.getPosicionY() + 20));
                                            
                                            // SUMA DE  PUNTOS Y NIVELES 
                                            puntos += 100; // Suma 100 puntos por enemigo destruido
                                            // Sube de nivel si los puntos superan el umbral del nivel actual
                                            if (puntos >= nivel * 500) {
                                                nivel++;
                                            }
                                            // Marca que la bala impactó algo
                                            balaImpacto = true;
                                            break; // Rompe el bucle de enemigos porque la bala ya desapareció
                                        }
                                    }
                                    /* Elimina la bala de la lista si la bala impactó un enemigo o salió de los límites de la pantalla
                                     * Retrocede el índice 
                                    */
                                    if (balaImpacto || b.fueraDeLimites()) {
                                        balas.remove(i); 
                                        i--; 
                                    }
                                }
                            }
                        }
                        repaint(); // Solicita redibujar la pantalla con los nuevos estados
                    } catch (InterruptedException ex) {
                         // Captura la excepción por si el hilo es interrumpido
                        System.out.println("Hilo Balas interrumpido.");
                    }
                }
            }
        });
        /** 
         * HILO 2: Controla a los enemigos. 
         * Se encarga de generar naves enemigas de forma aleatoria (aumentando 
         * su frecuencia según el nivel) y moverlas hacia abajo, restando 
         * vidas si logran invadir la zona inferior.
         */
        Thread hiloEnemigo = new Thread(new Runnable() {
            @Override
            public void run() {
                int contador = 0; // Contador para controlar la aparición de enemigos
                // Bucle principal que se ejecuta mientras la partida esté activa
                while (juegoActivo) {
                    try {
                        // Pausa el hilo durante 16 milisegundos (~60 FPS)
                        Thread.sleep(16); 
                        contador++; // Incrementa el contador en cada ciclo

                        /* Calcula la frecuencia de aparición según el nivel
                         * A mayor nivel, el número es más pequeño y aparecen más rápido 
                        */
                        int frecuenciaAparicion = 100 - (nivel * 5); 
                        // Coloca un límite mínimo para que no aparezcan de forma instantánea
                        if (frecuenciaAparicion < 20) frecuenciaAparicion = 20; // Límite mínimo

                        //  Crea un enemigo si el contador es múltiplo de la frecuencia
                        if (contador % frecuenciaAparicion == 0) {
                            // Genera una posición X aleatoria entre 0 y 550
                            int xAleatoria = random.nextInt(550); 
                            // Añade un nuevo enemigo en la parte superior (Y = 80)
                            enemigos.add(new Nave("Enemigo", xAleatoria, 80)); 
                        }
                        // Asegura que el contador no crezca infinitamente
                        if (contador > 10000) contador = 0; 

                        // Mueve a todos los enemigos de la lista
                        for (int i = 0; i < enemigos.size(); i++) {
                            Nave e = enemigos.get(i);

                            // Calcula la velocidad de caída basandose en el nivel actual
                            int velocidadCaida = 1 + (nivel / 2); 
                            // Limita la velocidad máxima a 6 para que el juego no suba la velocidad
                            if (velocidadCaida > 6) {
                                velocidadCaida = 6; 
                            }
                            // Llama al método de la nave pasando la velocidad calculada
                            e.DesplazarAbajo(velocidadCaida); 
                                                       
                            // Elimina al enemigo invasor si el enemigo sobrepasa el fondo de la pantalla
                            if (e.getPosicionY() >= 600) {
                                enemigos.remove(i); 
                                i--; 
                                // La nave explota al ser destruida
                                explosiones.add(new Explosion(e.getPosicionX() + 15, e.getPosicionY() + 20));
                                
                                // Resta la vida directamente
                                vidas--;
                                System.out.println("¡INVASIÓN! Vidas restantes: " + vidas);
                                
                                // El juego termina si el jugador se queda sin vidas
                                if (vidas <= 0) {
                                    juegoActivo = false; // Detenemos el juego
                                    gameOver = true; // Mostramos la pantalla final
                                }
                            }
                        }  
                        // Solicita redibujar la pantalla con los nuevos estados
                        repaint(); 
                    } catch (InterruptedException ex) {
                        // Captura la excepción por si el hilo es interrumpido
                        System.out.println("Hilo Enemigo interrumpido.");
                    }                
                }
            }
        });
        // Arranca los hilos
        hiloBalas.start();
        hiloEnemigo.start();
    }
    // -------------------------------------------------------
    // EVENTOS DEL TECLADO
    // ------------------------------------------------------
    /**
     * Procesa las teclas presionadas por el usuario.
     * Permite reiniciar el juego si es Game Over, mueve la nave hacia 
     * la izquierda o derecha, y dispara balas mediante la barra espaciadora.
     *
     * @param e evento que contiene la información de la tecla presionada
    */
    @Override
    public void keyPressed(KeyEvent e) {
        // Obtiene el código numérico de la tecla presionada
        int tecla = e.getKeyCode();
        // Detecta si el juego terminó y se presiona ENTER para reiniciar
        if (gameOver && tecla == KeyEvent.VK_ENTER) {
            reiniciarJuego(); // Llama al método que crea una nueva ventana
            return; // Sale del método para no procesar otras teclas
        }
        // Permite mover y disparar si el jugador no ha perdido
        if (!gameOver) {
            // Se mueve a la izquierda si presiona la flecha izquierda o la tecla 'A'
            if (tecla == KeyEvent.VK_LEFT || tecla == KeyEvent.VK_A) {
                jugador.DesplazarIzquierda();
                repaint(); 
            }
            //Se  mueve a la derecha si presiona la flecha derecha o la tecla 'D'
            if (tecla == KeyEvent.VK_RIGHT || tecla == KeyEvent.VK_D) {
                jugador.DesplazarDerecha();
                repaint(); 
            }
            // Crea una nueva bala si presiona la barra espaciadora
            if (tecla == KeyEvent.VK_SPACE) {
                // Calcula la posición X para que la bala salga del centro de la nave 
                int balaX = jugador.getPosicionX() + 13;
                int balaY = jugador.getPosicionY();
                // Sincroniza el acceso a la lista 
                synchronized (balas) {
                    balas.add(new Bala(balaX, balaY));
                }
            }
        }
    }
    
    /**
     * Atiende el evento de escritura de un carácter en el teclado.
     * @param e evento generado al escribir un carácter
    */
    @Override
    public void keyTyped(KeyEvent e) {}
    /**
     * Atiende el evento de liberación de una tecla.
     * @param e evento generado al soltar una tecla
    */
    @Override
    public void keyReleased(KeyEvent e) {}
    
    /**
     * Verifica si la nave del jugador ha colisionado con alguna nave enemiga.
     * Utiliza la intersección de rectángulos (hitboxes) para calcularlo.
     * 
     * @return {@code true} si hay colisión, {@code false} en caso contrario.
    */
    private boolean verificarColision() {
        // Crea la hitbox del jugador. Suma 5 en X e Y y la hace un  más pequeña que el sprite 
        Rectangle hitboxJugador = new Rectangle(jugador.getPosicionX() + 5, jugador.getPosicionY() + 5, 20, 50);
        // Recorre la lista de enemigos para comprobar si alguno toca al jugador
        for (Nave e : enemigos) {
            // Hitbox del enemigo (ancho 30, alto 40)
            Rectangle hitboxEnemigo = new Rectangle(e.getPosicionX(), e.getPosicionY(), 30, 40);
            /* Retorna true para que se realize el choque
             * Si ambos rectángulos se cruzan
             */
            if (hitboxJugador.intersects(hitboxEnemigo)) {
                return true;
            }
        }
        return false; // Retorna false si terminó el bucle y no se provocó ningun choque
    }

    /**
     * Actualiza el contenido gráfico de la ventana utilizando
     * una imagen intermedia para reducir el parpadeo durante el dibujo.
     *
     * @param g contexto gráfico en el que se presenta la imagen final
    */
   @Override
    public void update(Graphics g) {
        // Crea el búfer gráfico si todavía no existe.
        if (bufferImagen == null) {
            bufferImagen = createImage(getWidth(), getHeight()); // Crea una imagen del tamaño de la ventana
            bufferGraphics = bufferImagen.getGraphics();
        }

        // Limpia el contenido anterior del búfer con el color de fondo
        bufferGraphics.setColor(getBackground());
        bufferGraphics.fillRect(0, 0, getWidth(), getHeight());

        // Dibuja el contenido actualizado en el búfer.
        paint(bufferGraphics);

        // Presenta el búfer en la ventana.
        g.drawImage(bufferImagen, 0, 0, this);
    }

    // -------------------------------------------------------
    // RENDERING Y DIBUJO DE LA INTERFAZ
    // ------------------------------------------------------
    /**
     * Dibuja los elementos visuales del videojuego, incluyendo
     * la barra superior, el área de juego, las balas, la nave
     * del jugador, los enemigos y el panel lateral de información.
     *
     * @param g contexto gráfico utilizado para dibujar los elementos
     */
    @Override
    public void paint(Graphics g) {
        super.paint(g); // Llama a la superclase para asegurar que se limpie el fondo

        // 1. BARRA SUPERIOR 
        g.setColor(Color.decode("#b6f776")); 
        g.fillRect(0, 0, 800, 80); // Rectángulo que cubre toda la parte superior

        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.BOLD, 14));
        g.drawString("PUNTOS: " + puntos, 30, 48); // Muestra los puntos en la esquina izquierda
        
        // DIBUJO DE VIDAS 
        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.BOLD, 14));
        g.drawString("VIDAS: ", 650, 48);

        g.setColor(Color.RED); // Dibuja un cuadro rojo por cada vida restante
        // Bucle que se repite según la cantidad de vidas restantes
        for (int i = 0; i < vidas; i++) {
            // Dibuja un cuadrado rojo para las vidas
            g.fillRect(710 + (i * 20), 35, 15, 15); 
        }
        
        // 2. ÁREA DE JUEGO 
        g.setColor(Color.decode("#080808"));
        g.fillRect(0, 80, 600, 520); // Pinta el fondo del área de juego
        g.drawImage(fondoEspacio, 0, 80, 600, 520, this); // Dibuja la imagen de fondo del espacio

        // 3. DIBUJO DE BALAS ACTIVAS
        g.setColor(Color.YELLOW);
        // Recorre la lista de balas y dibuja cada una
        for (Bala b : balas) {
            // Usa las constantes definidas en la clase Bala para el ancho y alto
            g.fillRect(b.posicionX, b.posicionY, Bala.ANCHO_BALA, Bala.ALTO_BALA); 
        }

        // -------------------------------------------------------
        // DIBUJO DE LA NAVE
        // ------------------------------------------------------
        // Asigna el tamaño de cada píxel que conforma el sprite de la nave
        int pixelSize = TAMANO_PIXEL_JUGADOR; 

        // Variable para controlar si la nave debe dibujarse en este frame
        boolean dibujarNave = true;
        /* Hace que la nave parpadee si el jugador está en estado de colisión (recibiendo daño) 
         * La condición divide el tiempo actual en intervalos de 100ms.
         * Se dibuja si el resultado es par (0), No se dibuja si es impar (1) 
         */
        if (enColision) {
            dibujarNave = (System.currentTimeMillis() / 100) % 2 == 0;           
        }
        // Dibuja la nave si la variable es true 
        if (dibujarNave) {
                for (int fila = 0; fila < spritePersonaje.length; fila++) {
                // Recorre las columnas de cada fila    
                for (int col = 0; col < spritePersonaje[fila].length; col++) {
                    String colorHex = spritePersonaje[fila][col];
                    
                    // Omite los píxeles definidos como transparentes
                    if (!colorHex.equals("TRANSPARENTE")) {
                        g.setColor(Color.decode(colorHex));
                        /* Dibuja el píxel calculando su posición en pantalla.
                         * Suma la posición base de la nave más el desplazamiento por fila/columna.
                        */
                        g.fillRect(
                            jugador.getPosicionX() + (col * pixelSize), 
                            jugador.getPosicionY() + (fila * pixelSize), 
                            pixelSize, 
                            pixelSize
                        );
                    }
                }
            }
        }

        // -------------------------------------------------------
        // DIBUJO DE EXPLOSIONES
        // ------------------------------------------------------
        // Recorre la lista de explosiones activas
        for (int i = 0; i < explosiones.size(); i++) {
            Explosion exp = explosiones.get(i);
            // Se dibuja si la explosión aún está en su tiempo de duración
            if (exp.estaActiva()) {
                exp.dibujar(g);
            } else {
                // Elimina la explosión de la lista para liberar memoria
                explosiones.remove(i);
                i--;
            }
        }
        
        // -------------------------------------------------------
        // DIBUJO DE LOS ENEMIGOS
        // ------------------------------------------------------
        // Asigna el tamaño de cada píxel para los sprites enemigos
        int pixelSizeEnemigo = TAMANO_PIXEL_ENEMIGO; 
        // Recorre la lista de naves enemigas activas
        for (Nave e : enemigos) {
            for (int fila = 0; fila < spriteEnemigo.length; fila++){ 
                // Recorre las columnas de cada fila
                for (int col = 0; col < spriteEnemigo[fila].length; col++){
                    String colorHex = spriteEnemigo[fila][col];

                    // Omite los píxeles definidos como transparentes
                    if (!colorHex.equals("TRANSPARENTE")) {
                        g.setColor(Color.decode(colorHex));

                        /* Dibuja el píxel del enemigo calculando su posición.
                         * Usa la posición X/Y de la nave enemiga actual + el desplazamiento por fila y columna
                        */
                        g.fillRect(
                            e.getPosicionX() + (col * pixelSizeEnemigo), 
                            e.getPosicionY() + (fila * pixelSizeEnemigo),
                            pixelSizeEnemigo, pixelSizeEnemigo
                        );
                    }
                }
            }
        }

        // -------------------------------------------------------
        // PANEL LATERAL DE INFORMACIÓN
        // ------------------------------------------------------
        // Dibuja el panel lateral con los datos del jugador y los controles.
        g.setColor(Color.decode("#f0da84")); 
        g.fillRect(600, 80, 200, 520);

        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.BOLD, 14));
        g.drawString("ALIAS: " + jugador.getAlias(), 610, 120); // Muestra el alias de la nave
        g.setFont(new Font("Arial", Font.PLAIN, 11));
        g.drawString("MODELO: " + jugador.getModelo(), 610, 145); // Muestra el modelo de la nave
        
        g.setFont(new Font("Arial", Font.BOLD, 14));
        g.drawString("NIVEL: " + nivel, 610, 180); // Muestra el nivel actual del juego
         
        // Sección de controles
        g.drawString("CONTROLES:", 610, 240);
        g.drawString("Disparar: [Esp]", 610, 270);
        g.drawString("Mover: <- / ->", 610, 300);
        g.drawString("Pausar: [P]", 610, 330);


        // ------------------------------------------
        // PANTALLA DE GAME OVER
        // ------------------------------------------
        if (gameOver) {
            g.setColor(new Color(0, 0, 0, 150)); 
            g.fillRect(0, 80, 600, 520); 

            // Texto principal "GAME OVER"
            g.setColor(Color.RED);
            g.setFont(new Font("Arial", Font.BOLD, 50));

            // Calcula el ancho del texto para centrarlo
            FontMetrics fm = g.getFontMetrics();
            String texto = "GAME OVER";
            int anchoTexto = fm.stringWidth(texto);

            // Calcula la X restando el ancho del texto al ancho del área (600) y lo divide entre 2
            g.drawString(texto, (600 - anchoTexto) / 2, 300);

            // Texto de instrucción
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 20));
            String sub = "Presiona [ENTER] para volver a jugar";
            int anchoSub = g.getFontMetrics().stringWidth(sub);
            g.drawString(sub, (600 - anchoSub) / 2, 350);
        }
    }
    /**
     * Método principal que inicia la ejecución del videojuego
     * creando una instancia de la ventana principal.
     *
     * @param args argumentos recibidos desde la línea de comandos
     */
    public static void main(String[] args) {
        new App(); // Crea el objeto de la ventana y arranca el juego
    }
}

    