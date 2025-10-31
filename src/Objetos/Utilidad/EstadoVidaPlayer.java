package Objetos.Utilidad;

import Objetos.Player;
import java.awt.Graphics;

/**
 * Patrón STATE para manejar estados de vida del jugador
 * Estados: VIVO → MURIENDO → MUERTO → RESPAWNEANDO
 * 
 * @author LENOVO
 */
public abstract class EstadoVidaPlayer {
    
    protected Player player;
    
    public EstadoVidaPlayer(Player player) {
        this.player = player;
    }
    
    /**
     * Métodos abstractos que cada estado implementa diferente
     */
    public abstract void entrar();
    public abstract void tick();
    public abstract void render(Graphics g);
    public abstract void salir();
    
    /**
     * Determina si el jugador puede moverse
     */
    public abstract boolean puedeMoverse();
    
    /**
     * Determina si el jugador puede recibir daño
     */
    public abstract boolean puedeRecibirDanio();
    
    /**
     * Determina si el jugador tiene colisión
     */
    public abstract boolean tieneColision();
    
    // ==================== ESTADO: VIVO ====================
    
    public static class Vivo extends EstadoVidaPlayer {
        
        public Vivo(Player player) {
            super(player);
        }
        
        @Override
        public void entrar() {
            System.out.println("[ESTADO] Player: VIVO");
        }
        
        @Override
        public void tick() {
            // Comportamiento normal del jugador
        }
        
        @Override
        public void render(Graphics g) {
            // Renderizado normal (controlado por Player)
        }
        
        @Override
        public void salir() {
            // Nada especial
        }
        
        @Override
        public boolean puedeMoverse() {
            return true;
        }
        
        @Override
        public boolean puedeRecibirDanio() {
            return true;
        }
        
        @Override
        public boolean tieneColision() {
            return true;
        }
    }
    
    // ==================== ESTADO: MURIENDO ====================
    
    public static class Muriendo extends EstadoVidaPlayer {
        
        private int ticksAnimacion;
        private static final int DURACION_ANIMACION = 90; // 1.5 segundos
        
        // Control de animación de muerte
        private int frameActual;
        private static final int TICKS_POR_FRAME = 15; // Cambiar frame cada 0.25 seg
        
        public Muriendo(Player player) {
            super(player);
            this.ticksAnimacion = 0;
            this.frameActual = 0;
        }
        
        @Override
        public void entrar() {
            System.out.println("[ESTADO] Player: MURIENDO - Iniciando animación");
            
            // Detener movimiento horizontal
            player.setVelX(0);
            player.setSalto(false);
            
            // Impulso inicial hacia arriba (estilo Donkey Kong)
            player.setVely(-6);
            
            // Reproducir sonido de muerte (TODO)
            // SoundManager.play("player_death");
        }
        
        @Override
        public void tick() {
            ticksAnimacion++;
            
            // ==================== FÍSICA DE MUERTE ====================
            // Fase 1 (0-20 ticks): Salto inicial hacia arriba
            if (ticksAnimacion < 20) {
                player.setVely(-6);
            } 
            // Fase 2 (20-90 ticks): Caída con gravedad
            else {
                player.aplicarGravedad();
                
                // Limitar velocidad de caída
                if (player.getVely() > 10) {
                    player.setVely(10);
                }
            }
            
            // Aplicar movimiento vertical
            player.setY(player.getY() + player.getVely());
            
            // ==================== CONTROL DE ANIMACIÓN ====================
            // Actualizar frame de animación cada X ticks
            frameActual = ticksAnimacion / TICKS_POR_FRAME;
            
            // Limitar al último frame si excede
            if (frameActual >= 4) { // 4 frames totales (0-3)
                frameActual = 3;
            }
            
            // ==================== FINALIZAR ANIMACIÓN ====================
            if (ticksAnimacion >= DURACION_ANIMACION) {
                player.cambiarEstadoVida(new Muerto(player));
            }
        }
        
        @Override
        public void render(Graphics g) {
            // La animación se renderiza en Player.render()
            // Este método solo controla la lógica
        }
        
        @Override
        public void salir() {
            System.out.println("[ESTADO] Animación de muerte completada");
        }
        
        @Override
        public boolean puedeMoverse() {
            return false;
        }
        
        @Override
        public boolean puedeRecibirDanio() {
            return false; // Invulnerable mientras muere
        }
        
        @Override
        public boolean tieneColision() {
            return false; // Sin colisión durante muerte
        }
        
        /**
         * Obtiene el frame actual de la animación (0-3)
         */
        public int getFrameActual() {
            return frameActual;
        }
    }
    
    // ==================== ESTADO: MUERTO ====================
    
    public static class Muerto extends EstadoVidaPlayer {
        
        private int ticksEspera;
        private static final int DURACION_ESPERA = 60; // 1 segundo
        
        public Muerto(Player player) {
            super(player);
            this.ticksEspera = 0;
        }
        
        @Override
        public void entrar() {
            System.out.println("[ESTADO] Player: MUERTO");
            
            // Verificar vidas restantes
            EstadoJuego estado = EstadoJuego.getInstance();
            
            if (estado.getVidas() > 0) {
                // Tiene vidas restantes: preparar respawn
                System.out.println("[VIDA] Vidas restantes: " + estado.getVidas());
            } else {
                // Game Over
                System.out.println("[GAME OVER] Sin vidas restantes");
                // TODO: Trigger Game Over screen
            }
        }
        
        @Override
        public void tick() {
            ticksEspera++;
            
            // Después de esperar, respawnear si hay vidas
            if (ticksEspera >= DURACION_ESPERA) {
                EstadoJuego estado = EstadoJuego.getInstance();
                
                if (estado.getVidas() > 0) {
                    player.cambiarEstadoVida(new Respawneando(player));
                } else {
                    // Mantener en estado muerto (Game Over)
                }
            }
        }
        
        @Override
        public void render(Graphics g) {
            // No renderizar nada (jugador "desaparecido")
        }
        
        @Override
        public void salir() {
            // Nada especial
        }
        
        @Override
        public boolean puedeMoverse() {
            return false;
        }
        
        @Override
        public boolean puedeRecibirDanio() {
            return false;
        }
        
        @Override
        public boolean tieneColision() {
            return false;
        }
    }
    
    // ==================== ESTADO: RESPAWNEANDO ====================
    
    public static class Respawneando extends EstadoVidaPlayer {
        
        private int ticksInvulnerabilidad;
        private static final int DURACION_INVULNERABILIDAD = 120; // 2 segundos
        private boolean parpadeando;
        
        public Respawneando(Player player) {
            super(player);
            this.ticksInvulnerabilidad = 0;
            this.parpadeando = false;
        }
        
        @Override
        public void entrar() {
            System.out.println("[ESTADO] Player: RESPAWNEANDO (invulnerable)");
            
            // Reposicionar en punto de spawn
            player.respawnear();
            
            // Reproducir sonido de respawn (TODO)
            // SoundManager.play("player_respawn");
        }
        
        @Override
        public void tick() {
            ticksInvulnerabilidad++;
            
            // Efecto de parpadeo (alternancia cada 5 ticks)
            if (ticksInvulnerabilidad % 10 < 5) {
                parpadeando = true;
            } else {
                parpadeando = false;
            }
            
            // Terminar invulnerabilidad
            if (ticksInvulnerabilidad >= DURACION_INVULNERABILIDAD) {
                player.cambiarEstadoVida(new Vivo(player));
            }
        }
        
        @Override
        public void render(Graphics g) {
            // Renderizado normal pero con parpadeo
            // El parpadeo se controla desde Player.render()
        }
        
        @Override
        public void salir() {
            System.out.println("[ESTADO] Invulnerabilidad terminada");
        }
        
        @Override
        public boolean puedeMoverse() {
            return true; // Puede moverse mientras es invulnerable
        }
        
        @Override
        public boolean puedeRecibirDanio() {
            return false; // Invulnerable durante respawn
        }
        
        @Override
        public boolean tieneColision() {
            return true; // Tiene colisión con bloques
        }
        
        public boolean isParpadeando() {
            return parpadeando;
        }
    }
}