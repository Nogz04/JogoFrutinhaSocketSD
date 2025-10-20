package joguinho.mover.bloco;

import java.awt.Color;
import java.awt.Rectangle;
import java.io.Serializable; // Importação necessária
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.JButton;
import javax.swing.JFrame;

/**
 * Classe híbrida:
 * 1. Atua como um "Componente" serializável (DTO) para rede.
 * 2. Contém configurações globais e métodos de utilidade estáticos.
 * * @author matheus-nogueira (baseado em alexandrezamberlan)
 */
public class GlobalJogo implements Serializable { // Implementa Serializable

    /**
     * Lista de 8 "senhas" (frutas) que podem ser usadas para o lobby.
     */
    public static final String[] FRUTAS_SECRETAS = {
        "Maca", "Banana", "Uva", "Laranja", "Pera", "Morango", "Kiwi", "Abacaxi"
    };
    
    // --------------------------------------------------------------------
    // --- Parte "Componente" (Campos de Instância) ---
    // --------------------------------------------------------------------
    
    // Tipos de componentes (usando os tipos do seu jogo)
    public static final int JOGADOR1 = 1;
    public static final int JOGADOR2 = 2;
    public static final int FRUTA = 3;
    public static final int OBSTACULO = 4;
    
    public int x;
    public int y;
    public int largura;
    public int altura;
    public int tipo; // Essencial para a lógica do jogo

    /**
     * Construtor para criar uma *instância* de um componente do jogo.
     */
    public GlobalJogo(int x, int y, int largura, int altura, int tipo) {
        this.x = x;
        this.y = y;
        this.largura = largura;
        this.altura = altura;
        this.tipo = tipo;
    }

    // --------------------------------------------------------------------
    // --- Parte "Utilidades" (Campos e Métodos Estáticos) ---
    // --------------------------------------------------------------------

    // Configurações de Rede e Jogo
    public static final int PORTA = 12345;
    public static final int PASSO = 5;
    public static final int PAUSA_LOOP = 20;

    // Lista para guardar os obstáculos sólidos (JButtons)
    // 'transient' impede que este campo estático seja serializado
    private static final transient List<JButton> obstaculos = new ArrayList<>();
    private static final transient Random gerador = new Random();

    /**
     * Limpa os obstáculos antigos da tela e da lista.
     * Isso é usado tanto pelo servidor quanto pelo cliente.
     */
    public static void clearObstaculos(JFrame frame) {
        for (JButton obs : obstaculos) {
            frame.remove(obs); // Remove o componente visual da janela
        }
        obstaculos.clear(); // Limpa a lista de lógica
    }

    /**
     * Adiciona um novo obstáculo à lista e à tela.
     * Usado pelo Cliente para recriar os obstáculos vindos do servidor.
     */
    public static void addObstaculo(JButton obs, JFrame frame) {
        obstaculos.add(obs);
        frame.add(obs);
    }
    
    /**
     * Retorna a lista atual de obstáculos.
     * Usado pelo Servidor para enviar o estado e pela lógica de colisão.
     */
    public static List<JButton> getObstaculos() {
        return obstaculos;
    }

    /**
     * Cria os obstáculos (paredes) e os adiciona na tela.
     * Este método agora chama o 'randomizarObstaculos'.
     */
    public static void criarObstaculos(JFrame frame) {
        randomizarObstaculos(frame);
    }

    /**
     * Limpa os obstáculos antigos e cria novos em posições aleatórias.
     * Chamado pelo Servidor toda vez que um ponto é marcado.
     */
    public static void randomizarObstaculos(JFrame frame) {
        clearObstaculos(frame); // Limpa os anteriores
        
        Rectangle limites = frame.getContentPane().getBounds();
        // Gera entre 2 e 4 obstáculos
        int numObstaculos = gerador.nextInt(3) + 2; 

        for (int i = 0; i < numObstaculos; i++) {
            JButton parede = new JButton();
            parede.setBackground(Color.DARK_GRAY);
            parede.setFocusable(false);
            
            // 50% de chance de ser uma parede horizontal, 50% vertical
            int w, h;
            if (gerador.nextBoolean()) {
                w = gerador.nextInt(150) + 50; // Horizontal (largura 50-200)
                h = 20;
            } else {
                w = 20;
                h = gerador.nextInt(150) + 50; // Vertical (altura 50-200)
            }
            
            // Sorteia posição, garantindo que não fique colado nas bordas
            // E nem em cima do placar
            int x = gerador.nextInt(limites.width - w - 40) + 20; // 20px de padding
            int y = gerador.nextInt(limites.height - h - 100) + 80; // Começa abaixo do placar (y=80)
            
            parede.setBounds(x, y, w, h);
            addObstaculo(parede, frame); // Adiciona na lista e no frame
        }
    }

    /**
     * Verifica se uma nova posição (Rectangle) colide com algum obstáculo ou
     * com os limites da janela.
     */
    public static boolean verificarColisao(Rectangle novaPos, JFrame frame) {
        // 1. Verificar colisão com os obstáculos
        // Usamos 'getObstaculos()' para garantir que estamos checando a lista atual
        for (JButton obs : getObstaculos()) {
            if (novaPos.intersects(obs.getBounds())) {
                return true; // Colidiu com uma parede
            }
        }

        // 2. Verificar colisão com os limites da janela
        Rectangle limitesJanela = frame.getContentPane().getBounds();
        
        // Verifica se a posição Y está abaixo do placar (ex: y > 50)
        if (novaPos.y < 50) { 
             return true; // Colidiu com a área do placar
        }
        if (novaPos.x < 0) {
            return true; // Colidiu com borda esquerda
        }
        
        if (novaPos.x + novaPos.width > limitesJanela.width || 
            novaPos.y + novaPos.height > limitesJanela.height) {
            return true; // Colidiu com borda direita ou inferior
        }

        return false; // Sem colisões
    }
}