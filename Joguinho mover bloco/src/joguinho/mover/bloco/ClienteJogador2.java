package joguinho.mover.bloco;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Cliente (Guest) - Jogador 2 (Vermelho).
 * (Modificado com autenticação de "fruta secreta")
 * @author matheus-nogueira
 */
public class ClienteJogador2 extends javax.swing.JFrame {

private Comunicador comunicador;
    
    public ClienteJogador2() {
        initComponents();
        configurarJanela();
        configurarRedeEAutenticar(); // Método renomeado
        configurarTeclado();
    }
    
    private void configurarJanela() {
        getContentPane().setLayout(null);
        this.setFocusable(true);
        this.requestFocusInWindow();
        GlobalJogo.criarObstaculos(this);
    }
    
    /** * NOVO: Pede o IP e a Fruta, conecta E autentica.
     */
    private void configurarRedeEAutenticar() {
        // 1. Pede o IP
        String ip = JOptionPane.showInputDialog(this, "Digite o IP do Servidor:", "localhost");
        if (ip == null || ip.isEmpty()) {
            System.exit(0); // Cancela se o usuário não digitar IP
        }
        
        // 2. NOVO: Pede a Fruta Secreta
        String frutaDigitada = JOptionPane.showInputDialog(this, 
                "Digite a fruta secreta do lobby:", 
                "Autenticação", 
                JOptionPane.QUESTION_MESSAGE);
        
        if (frutaDigitada == null || frutaDigitada.isEmpty()) {
            JOptionPane.showMessageDialog(this, "A fruta secreta é obrigatória.");
            System.exit(0);
        }
        
        // 3. Tenta conectar
        comunicador = new Comunicador();
        if (comunicador.conectarCliente(ip, GlobalJogo.PORTA)) {
            
            // --- ETAPA DE AUTENTICAÇÃO ---
            
            // 4. Envia a fruta como primeira mensagem
            comunicador.enviar(frutaDigitada);
            
            // 5. Aguarda a resposta do servidor
            String respostaAuth = comunicador.receber();
            
            if (respostaAuth != null && respostaAuth.equals("AUTENTICADO_OK")) {
                // SUCESSO!
                JOptionPane.showMessageDialog(this, "Autenticado com sucesso!");
                
                // AGORA SIM: Inicia o listener do jogo
                iniciarListenerServidor();
                
            } else {
                // FALHA!
                JOptionPane.showMessageDialog(this, "Autenticação falhou! Fruta errada ou servidor rejeitou.");
                comunicador.fechar();
                System.exit(1);
            }
            
        } else {
            // Falha na conexão (antes mesmo da autenticação)
            JOptionPane.showMessageDialog(this, "Falha ao conectar ao servidor.");
            System.exit(1);
        }
    }
    
    /**
     * Thread que fica escutando as mensagens (estado do jogo) do Servidor.
     * (Este método permanece 100% igual)
     */
    private void iniciarListenerServidor() {
        new Thread(() -> {
            while (true) {
                String estadoJogo = comunicador.receber(); 
                if (estadoJogo == null) {
                    JOptionPane.showMessageDialog(this, "Servidor desconectado.");
                    comunicador.fechar();
                    System.exit(0); 
                    break;
                }
                
                // Atualiza a interface gráfica com os dados recebidos
                processarEstado(estadoJogo);
            }
        }).start();
    }
    
    /**
     * Atualiza a posição de todos os elementos na tela.
     * (Este método permanece 100% igual)
     */
    private void processarEstado(String estado) {
        try {
            String[] partesEstado = estado.split("#");
            String estadoPrincipal = partesEstado[0];
            String estadoObstaculos = (partesEstado.length > 1) ? partesEstado[1] : ""; 

            String[] parts = estadoPrincipal.split(",");
            int g1x = Integer.parseInt(parts[0]);
            int g1y = Integer.parseInt(parts[1]);
            int g2x = Integer.parseInt(parts[2]);
            int g2y = Integer.parseInt(parts[3]);
            int fx = Integer.parseInt(parts[4]);
            int fy = Integer.parseInt(parts[5]);
            String pontosB = parts[6];
            String pontosV = parts[7];
            
            String[] listaObsStrings = estadoObstaculos.isEmpty() ? new String[0] : estadoObstaculos.split("\\|");

            SwingUtilities.invokeLater(() -> {
                btn_ghost1.setLocation(g1x, g1y);
                btn_ghost2.setLocation(g2x, g2y);
                btn_frutinha.setLocation(fx, fy);
                lbl_pontosBranco.setText("Branco: " + pontosB);
                lbl_pontosVermelho.setText("Vermelho: " + pontosV);

                GlobalJogo.clearObstaculos(this);
                
                for (String obsString : listaObsStrings) {
                    String[] obsParts = obsString.split(",");
                    int x = Integer.parseInt(obsParts[0]);
                    int y = Integer.parseInt(obsParts[1]);
                    int w = Integer.parseInt(obsParts[2]);
                    int h = Integer.parseInt(obsParts[3]);
                    
                    JButton newObs = new JButton();
                    newObs.setBackground(java.awt.Color.DARK_GRAY);
                    newObs.setBounds(x, y, w, h);
                    newObs.setFocusable(false);
                    GlobalJogo.addObstaculo(newObs, this);
                }
                this.repaint();
            });
            
        } catch (Exception e) {
            System.err.println("Erro ao processar estado do jogo: " + estado);
            e.printStackTrace();
        }
    }

    /**
     * Configura o listener de teclas para o Jogador 2 (WASD).
     * (Este método permanece 100% igual)
     */
    private void configurarTeclado() {
        this.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                switch (e.getKeyCode()) {
                    case java.awt.event.KeyEvent.VK_W -> comunicador.enviar("W_PRESS");
                    case java.awt.event.KeyEvent.VK_S -> comunicador.enviar("S_PRESS");
                    case java.awt.event.KeyEvent.VK_A -> comunicador.enviar("A_PRESS");
                    case java.awt.event.KeyEvent.VK_D -> comunicador.enviar("D_PRESS");
                }
            }
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                switch (e.getKeyCode()) {
                    case java.awt.event.KeyEvent.VK_W -> comunicador.enviar("W_RELEASE");
                    case java.awt.event.KeyEvent.VK_S -> comunicador.enviar("S_RELEASE");
                    case java.awt.event.KeyEvent.VK_A -> comunicador.enviar("A_RELEASE");
                    case java.awt.event.KeyEvent.VK_D -> comunicador.enviar("D_RELEASE");
                }
            }
        });
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        btn_ghost1 = new javax.swing.JButton();
        btn_ghost2 = new javax.swing.JButton();
        btn_frutinha = new javax.swing.JButton();
        lbl_pontosBranco = new javax.swing.JLabel();
        lbl_pontosVermelho = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        btn_ghost1.setForeground(new java.awt.Color(153, 0, 255));
        btn_ghost1.setText("👻");
        btn_ghost1.setFocusable(false);

        btn_ghost2.setBackground(new java.awt.Color(255, 0, 51));
        btn_ghost2.setForeground(new java.awt.Color(255, 255, 255));
        btn_ghost2.setText("👻");
        btn_ghost2.setFocusable(false);

        btn_frutinha.setBackground(new java.awt.Color(51, 153, 0));
        btn_frutinha.setForeground(new java.awt.Color(255, 255, 255));
        btn_frutinha.setText("🍇");
        btn_frutinha.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                btn_frutinhaKeyPressed(evt);
            }
        });

        lbl_pontosBranco.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lbl_pontosBranco.setForeground(new java.awt.Color(153, 153, 153));
        lbl_pontosBranco.setText("  Time Branco");

        lbl_pontosVermelho.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lbl_pontosVermelho.setForeground(new java.awt.Color(255, 51, 51));
        lbl_pontosVermelho.setText(" Time vermelho");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(61, 61, 61)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(118, 118, 118)
                        .addComponent(btn_frutinha, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 207, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addGroup(layout.createSequentialGroup()
                            .addGap(8, 8, 8)
                            .addComponent(lbl_pontosBranco, javax.swing.GroupLayout.PREFERRED_SIZE, 132, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbl_pontosVermelho, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(btn_ghost1, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btn_ghost2, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(95, 95, 95))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbl_pontosBranco, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbl_pontosVermelho, javax.swing.GroupLayout.DEFAULT_SIZE, 44, Short.MAX_VALUE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_ghost2, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_ghost1, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 282, Short.MAX_VALUE)
                .addComponent(btn_frutinha, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(32, 32, 32))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btn_frutinhaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btn_frutinhaKeyPressed

    }//GEN-LAST:event_btn_frutinhaKeyPressed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(ClienteJogador2.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(ClienteJogador2.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(ClienteJogador2.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(ClienteJogador2.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new ClienteJogador2().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_frutinha;
    private javax.swing.JButton btn_ghost1;
    private javax.swing.JButton btn_ghost2;
    private javax.swing.JLabel lbl_pontosBranco;
    private javax.swing.JLabel lbl_pontosVermelho;
    // End of variables declaration//GEN-END:variables
}
