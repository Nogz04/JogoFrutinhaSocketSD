package joguinho.mover.bloco;

import java.awt.Rectangle;
import java.util.Random;
import javax.swing.JButton;
import javax.swing.JFrame;

/**
 * classe responsável por movimentar componentes botões,
 * verificando colisões com obstáculos e limites.
 * @author matheus-nogueira
 */
public class Movimenta {
    
    private static final Random gerador = new Random();
    
    /**
     * Tenta mover o botão para cima, verificando colisões.
     */
    public static void cima(JButton botao, JFrame frame) {
        // Calcula a próxima posição
        int x = botao.getX();
        int y = botao.getY() - GlobalJogo.PASSO;
        Rectangle novaPos = new Rectangle(x, y, botao.getWidth(), botao.getHeight());

        // Só move se a nova posição não colidir
        if (!GlobalJogo.verificarColisao(novaPos, frame)) {
            botao.setLocation(x, y);
        }
    }

    /**
     * Tenta mover o botão para baixo, verificando colisões.
     */
    public static void baixo(JButton botao, JFrame frame) {
        int x = botao.getX();
        int y = botao.getY() + GlobalJogo.PASSO;
        Rectangle novaPos = new Rectangle(x, y, botao.getWidth(), botao.getHeight());

        if (!GlobalJogo.verificarColisao(novaPos, frame)) {
            botao.setLocation(x, y);
        }
    }

    /**
     * Tenta mover o botão para a esquerda, verificando colisões.
     */
    public static void esquerda(JButton botao, JFrame frame) {
        int x = botao.getX() - GlobalJogo.PASSO;
        int y = botao.getY();
        Rectangle novaPos = new Rectangle(x, y, botao.getWidth(), botao.getHeight());

        if (!GlobalJogo.verificarColisao(novaPos, frame)) {
            botao.setLocation(x, y);
        }
    }

    /**
     * Tenta mover o botão para a direita, verificando colisões.
     */
    public static void direita(JButton botao, JFrame frame) {
        int x = botao.getX() + GlobalJogo.PASSO;
        int y = botao.getY();
        Rectangle novaPos = new Rectangle(x, y, botao.getWidth(), botao.getHeight());

        if (!GlobalJogo.verificarColisao(novaPos, frame)) {
            botao.setLocation(x, y);
        }
    }

    /**
     * Move a frutinha para uma posição aleatória, garantindo que
     * ela não apareça dentro de um obstáculo.
     * @param botao O botão (frutinha) para mover.
     * @param frame A janela do jogo.
     */
    public static void sorteiaPosicao(JButton botao, JFrame frame) {
        Rectangle limites = frame.getContentPane().getBounds();
        Rectangle posFruta = new Rectangle(botao.getWidth(), botao.getHeight());

        do {
            posFruta.x = gerador.nextInt(limites.width - botao.getWidth());
            // Sorteia a posição Y apenas na área jogável (abaixo do placar)
            posFruta.y = gerador.nextInt(limites.height - botao.getHeight() - 80) + 80; 
            
        } while (GlobalJogo.verificarColisao(posFruta, frame)); 

        botao.setLocation(posFruta.x, posFruta.y);
        System.out.println("Frutinha movida para: x=" + posFruta.x + ", y=" + posFruta.y);
    }
}