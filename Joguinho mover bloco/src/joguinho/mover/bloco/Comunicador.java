package joguinho.mover.bloco;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import javax.swing.JOptionPane;

/**
 * Classe responsável pela comunicação via Sockets.
 * @author matheus-nogueira
 */
public class Comunicador {

    private Socket socket;
    private ServerSocket serverSocket;
    private PrintWriter out;
    private BufferedReader in;

    /**
     * Tenta se conectar a um servidor (para ser usado pelo Cliente).
     */
    public boolean conectarCliente(String ip, int porta) {
        try {
            this.socket = new Socket(ip, porta);
            // 'true' no PrintWriter habilita o 'auto-flush'
            this.out = new PrintWriter(socket.getOutputStream(), true);
            this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            System.out.println("Cliente conectado ao servidor!");
            return true;
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Não foi possível conectar ao servidor:\n" + e.getMessage());
            return false;
        }
    }

    /**
     * Abre uma porta e aguarda um cliente (para ser usado pelo Servidor).
     * Este método é 'blocking', ele trava a thread até um cliente conectar.
     */
    public boolean aguardarCliente(int porta) {
        try {
            this.serverSocket = new ServerSocket(porta);
            System.out.println("Servidor aguardando cliente na porta " + porta + "...");
            this.socket = serverSocket.accept(); // Trava aqui até o cliente conectar
            this.out = new PrintWriter(socket.getOutputStream(), true);
            this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            System.out.println("Cliente conectado!");
            return true;
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Erro ao iniciar o servidor:\n" + e.getMessage());
            return false;
        }
    }

    /**
     * Envia uma mensagem de texto (String) para o outro lado da conexão.
     */
    public void enviar(String msg) {
        if (out != null) {
            out.println(msg);
        }
    }

    /**
     * Tenta ler uma mensagem de texto (String) vinda do outro lado.
     * Este método é 'blocking', ele trava a thread até receber uma mensagem.
     * @return A mensagem recebida, ou null se a conexão cair.
     */
    public String receber() {
        try {
            if (in != null) {
                return in.readLine(); // Trava aqui até receber uma linha (terminada em \n)
            }
        } catch (IOException e) {
            System.err.println("Erro ao receber dados (conexão pode ter caído): " + e.getMessage());
        }
        return null; // Retorna null se houver erro ou a conexão fechar
    }

    /**
     * Fecha todos os streams e sockets.
     */
    public void fechar() {
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
            if (serverSocket != null) serverSocket.close();
        } catch (IOException e) {
            System.err.println("Erro ao fechar conexão: " + e.getMessage());
        }
    }
}