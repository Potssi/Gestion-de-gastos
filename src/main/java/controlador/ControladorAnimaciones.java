package controlador;

import javafx.animation.*;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.MenuButton;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.util.Duration;

public class ControladorAnimaciones {
    
    // Instancia única (Singleton)
    private static ControladorAnimaciones instancia;
    
    // Constructor privado
    private ControladorAnimaciones() {}
    
    // Método para obtener la instancia única
    public static ControladorAnimaciones getInstancia() {
        if (instancia == null) {
            instancia = new ControladorAnimaciones();
        }
        return instancia;
    }
    
    // ==================== ANIMACIONES DE ENTRADA ====================
    
    /**
     * Aplica una animación de entrada con fade in
     */
    public void animarEntrada(Node nodo) {
        animarEntrada(nodo, 600);
    }
    
    /**
     * Aplica una animación de entrada con fade in y duración personalizada
     */
    public void animarEntrada(Node nodo, int duracionMs) {
        try {
            FadeTransition fadeIn = new FadeTransition(Duration.millis(duracionMs), nodo);
            fadeIn.setFromValue(0);
            fadeIn.setToValue(1);
            fadeIn.play();
        } catch (Exception e) {
            System.err.println("Error en animación de entrada: " + e.getMessage());
        }
    }
    
    /**
     * Aplica animación de entrada con fade in y slide up
     */
    public void animarEntradaConSlide(Node nodo, int delayMs) {
        try {
            TranslateTransition slide = new TranslateTransition(Duration.millis(500), nodo);
            slide.setFromY(20);
            slide.setToY(0);
            slide.setDelay(Duration.millis(delayMs));
            slide.setInterpolator(Interpolator.EASE_OUT);
            
            FadeTransition fade = new FadeTransition(Duration.millis(400), nodo);
            fade.setFromValue(0);
            fade.setToValue(1);
            fade.setDelay(Duration.millis(delayMs));
            
            ParallelTransition animacion = new ParallelTransition(slide, fade);
            animacion.play();
        } catch (Exception e) {
            System.err.println("Error en animación de entrada con slide: " + e.getMessage());
        }
    }
    
    // ==================== ANIMACIONES DE SALIDA ====================
    
    /**
     * Aplica una animación de salida con fade out
     */
    public void animarSalida(Node nodo, Runnable alTerminar) {
        try {
            FadeTransition fadeOut = new FadeTransition(Duration.millis(300), nodo);
            fadeOut.setFromValue(1);
            fadeOut.setToValue(0);
            fadeOut.setOnFinished(e -> {
                if (alTerminar != null) alTerminar.run();
            });
            fadeOut.play();
        } catch (Exception e) {
            System.err.println("Error en animación de salida: " + e.getMessage());
            if (alTerminar != null) alTerminar.run();
        }
    }
    
    // ==================== EFECTOS HOVER PARA BOTONES ====================
    
    /**
     * Aplica efectos hover a un botón (escala + glow)
     */
    public void aplicarEfectoHoverBoton(Button boton) {
        if (boton == null) return;
        
        try {
            // Guardar efecto original si existe
            javafx.scene.effect.Effect efectoOriginal = boton.getEffect();
            
            boton.setOnMouseEntered(e -> {
                animarEscala(boton, 1.0, 1.05, 150);
                boton.setEffect(new Glow(0.2));
            });
            
            boton.setOnMouseExited(e -> {
                animarEscala(boton, 1.05, 1.0, 150);
                boton.setEffect(efectoOriginal);
            });
            
            // Animación de clic
            configurarAnimacionClic(boton);
            
        } catch (Exception e) {
            System.err.println("Error aplicando efecto hover: " + e.getMessage());
            aplicarEfectoHoverSimple(boton); // Fallback simple
        }
    }
    
    /**
     * Aplica efectos hover a un MenuButton
     */
    public void aplicarEfectoHoverMenuButton(MenuButton menuButton) {
        if (menuButton == null) return;
        
        try {
            // Guardar efecto original si existe
            javafx.scene.effect.Effect efectoOriginal = menuButton.getEffect();
            
            menuButton.setOnMouseEntered(e -> {
                animarEscala(menuButton, 1.0, 1.05, 150);
                menuButton.setEffect(new Glow(0.2));
            });
            
            menuButton.setOnMouseExited(e -> {
                animarEscala(menuButton, 1.05, 1.0, 150);
                menuButton.setEffect(efectoOriginal);
            });
            
        } catch (Exception e) {
            System.err.println("Error aplicando efecto hover a MenuButton: " + e.getMessage());
        }
    }
    
    /**
     * Versión simple de efecto hover (sin glow)
     */
    public void aplicarEfectoHoverSimple(Button boton) {
        if (boton == null) return;
        
        boton.setOnMouseEntered(e -> {
            boton.setScaleX(1.05);
            boton.setScaleY(1.05);
        });
        
        boton.setOnMouseExited(e -> {
            boton.setScaleX(1.0);
            boton.setScaleY(1.0);
        });
        
        configurarAnimacionClicSimple(boton);
    }
    
    public void configurarHoverBotonFlecha(Button boton) {
        if (boton == null) return;
        
        boton.setOnMouseEntered(e -> {
            boton.setStyle("-fx-background-color: #4ECDC4; -fx-text-fill: white; -fx-background-radius: 20; -fx-border-radius: 20; -fx-cursor: hand; -fx-font-size: 18px;");
            animarEscala(boton, 1.0, 1.1, 150);
        });
        
        boton.setOnMouseExited(e -> {
            boton.setStyle("-fx-background-color: #FF6B6B; -fx-text-fill: white; -fx-background-radius: 20; -fx-border-radius: 20; -fx-cursor: hand; -fx-font-size: 16px;");
            animarEscala(boton, 1.1, 1.0, 150);
        });
        
        // Animación de clic
        boton.setOnMousePressed(e -> {
            animarEscala(boton, 1.1, 0.9, 100);
        });
        
        boton.setOnMouseReleased(e -> {
            animarEscala(boton, 0.9, 1.0, 100);
        });
    }
    
    // ==================== ANIMACIONES DE CLIC ====================
    
    /**
     * Configura animación de clic para botón
     */
    private void configurarAnimacionClic(Button boton) {
        boton.setOnMousePressed(e -> {
            animarEscala(boton, 1.05, 0.95, 100);
        });
        
        boton.setOnMouseReleased(e -> {
            animarEscala(boton, 0.95, 1.0, 100);
        });
    }
    
    /**
     * Versión simple de animación de clic
     */
    private void configurarAnimacionClicSimple(Button boton) {
        boton.setOnMousePressed(e -> {
            boton.setScaleX(0.95);
            boton.setScaleY(0.95);
        });
        
        boton.setOnMouseReleased(e -> {
            boton.setScaleX(1.0);
            boton.setScaleY(1.0);
        });
    }
    
    // ==================== ANIMACIONES DE PULSACIÓN ====================
    
    /**
     * Animación de pulsación (como para total o notificaciones)
     */
    public void animarPulsacion(Node nodo) {
        animarPulsacion(nodo, 1.2, 300);
    }
    
    /**
     * Animación de pulsación con parámetros personalizados
     */
    public void animarPulsacion(Node nodo, double escala, int duracionMs) {
        try {
            ScaleTransition pulse = new ScaleTransition(Duration.millis(duracionMs), nodo);
            pulse.setFromX(1);
            pulse.setFromY(1);
            pulse.setToX(escala);
            pulse.setToY(escala);
            pulse.setAutoReverse(true);
            pulse.setCycleCount(2);
            pulse.play();
        } catch (Exception e) {
            System.err.println("Error en animación de pulsación: " + e.getMessage());
        }
    }
    
    /**
     * Animación de pulsación sutil (notificaciones)
     */
    public void animarPulsacionSutil(Node nodo) {
        try {
            ScaleTransition pulse = new ScaleTransition(Duration.millis(300), nodo);
            pulse.setFromX(1);
            pulse.setFromY(1);
            pulse.setToX(1.1);
            pulse.setToY(1.1);
            pulse.setAutoReverse(true);
            pulse.setCycleCount(2);
            pulse.play();
        } catch (Exception e) {
            System.err.println("Error en animación de pulsación sutil: " + e.getMessage());
        }
    }
    
    // ==================== ANIMACIONES DE ERROR ====================
    
    /**
     * Animación de shake para errores
     */
    public void animarShake(Node nodo) {
        try {
            TranslateTransition shake = new TranslateTransition(Duration.millis(50), nodo);
            shake.setFromX(0);
            shake.setByX(10);
            shake.setCycleCount(6);
            shake.setAutoReverse(true);
            shake.setOnFinished(e -> nodo.setTranslateX(0));
            shake.play();
        } catch (Exception e) {
            System.err.println("Error en animación shake: " + e.getMessage());
        }
    }
    
    // ==================== ANIMACIONES DE ROTACIÓN ====================
    
    /**
     * Animación de rotación (para notificaciones u otros elementos)
     */
    public void animarRotacion(Node nodo) {
        animarRotacion(nodo, 360, 400);
    }
    
    /**
     * Animación de rotación con parámetros personalizados
     */
    public void animarRotacion(Node nodo, double angulo, int duracionMs) {
        try {
            RotateTransition rotate = new RotateTransition(Duration.millis(duracionMs), nodo);
            rotate.setByAngle(angulo);
            rotate.play();
        } catch (Exception e) {
            System.err.println("Error en animación de rotación: " + e.getMessage());
        }
    }
    
    // ==================== ANIMACIONES DE CAMBIO DE COLOR ====================
    
    /**
     * Animación de cambio de color de borde (para campos de texto con foco)
     */
    public void animarCambioBordeTexto(javafx.scene.control.TextField campo, String color) {
        if (campo == null) return;
        
        try {
            Timeline timeline = new Timeline(
                new KeyFrame(Duration.ZERO, 
                    new KeyValue(campo.styleProperty(), 
                        "-fx-background-color: #FFFFFF; -fx-border-color: " + color + "00; -fx-border-width: 1.5; -fx-border-radius: 5;")),
                new KeyFrame(Duration.millis(300), 
                    new KeyValue(campo.styleProperty(), 
                        "-fx-background-color: #FFFFFF; -fx-border-color: " + color + "; -fx-border-width: 2; -fx-border-radius: 5;"))
            );
            timeline.play();
        } catch (Exception e) {
            System.err.println("Error en animación de cambio de borde: " + e.getMessage());
        }
    }
    
    // ==================== ANIMACIONES DE ALERTAS ====================
    
    /**
     * Animación para mostrar alertas
     */
    public void animarAlerta(javafx.scene.control.Alert alert) {
        try {
            ScaleTransition scaleAlert = new ScaleTransition(Duration.millis(200), alert.getDialogPane());
            scaleAlert.setFromX(0.8);
            scaleAlert.setFromY(0.8);
            scaleAlert.setToX(1);
            scaleAlert.setToY(1);
            scaleAlert.play();
        } catch (Exception e) {
            System.err.println("Error en animación de alerta: " + e.getMessage());
        }
    }
    
    // ==================== ANIMACIONES DE ESCALA ====================
    
    /**
     * Animación de escala genérica
     */
    private void animarEscala(Node nodo, double desde, double hasta, int duracionMs) {
        try {
            ScaleTransition scale = new ScaleTransition(Duration.millis(duracionMs), nodo);
            scale.setFromX(desde);
            scale.setFromY(desde);
            scale.setToX(hasta);
            scale.setToY(hasta);
            scale.play();
        } catch (Exception e) {
            System.err.println("Error en animación de escala: " + e.getMessage());
        }
    }
    
    // ==================== MÉTODOS AUXILIARES ====================
    
    /**
     * Configura efectos hover para todos los botones en un contenedor
     */
    public void configurarHoverParaTodosLosBotones(Node contenedor) {
        if (contenedor == null) return;
        
        buscarYConfigurarBotones(contenedor);
    }
    
    /**
     * Busca recursivamente botones y aplica efectos hover
     */
    private void buscarYConfigurarBotones(Node nodo) {
        try {
            if (nodo instanceof Button) {
                aplicarEfectoHoverBoton((Button) nodo);
            } else if (nodo instanceof MenuButton) {
                aplicarEfectoHoverMenuButton((MenuButton) nodo);
            }
            
            if (nodo instanceof javafx.scene.Parent) {
                for (Node child : ((javafx.scene.Parent) nodo).getChildrenUnmodifiable()) {
                    buscarYConfigurarBotones(child);
                }
            }
        } catch (Exception e) {
            // Ignorar errores en nodos específicos
        }
    }
    
    /**
     * Configura animaciones de foco para campos de texto
     */
    public void configurarAnimacionesFoco(javafx.scene.control.TextField campo, String colorFoco, String colorNormal) {
        if (campo == null) return;
        
        campo.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                animarCambioBordeTexto(campo, colorFoco);
            } else {
                animarCambioBordeTexto(campo, colorNormal);
            }
        });
    }
}