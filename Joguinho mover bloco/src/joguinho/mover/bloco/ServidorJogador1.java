package joguinho.mover.bloco;

import java.util.Random; // Importar Random
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;

/**
 * Servidor (Host) - Jogador 1 (Branco).
 * Controla a lógica principal do jogo.
 * (Modificado com autenticação de "fruta secreta")
 * @author matheus-nogueira
 */
public class ServidorJogador1 extends javax.swing.JFrame {
    
private volatile boolean g1Up, g1Down, g1Left, g1Right; 
    private volatile boolean g2Up, g2Down, g2Left, g2Right;

    private int pontosBranco = 0;
    private int pontosVermelho = 0;
    
    private Comunicador comunicador;
    
    // NOVO: Variável para guardar a fruta secreta da sessão
    private String frutaSecretaDoLobby;

    public ServidorJogador1() {
        initComponents();
        configurarJanela();
        configurarTeclado();
        
        // --- LÓGICA DE STARTUP MODIFICADA ---
        
        // 1. Escolhe a fruta secreta
        escolherFrutaSecreta();
        
        // 2. Inicia a rede para aguardar E autenticar o cliente
        configurarRedeEAutenticar();
        
        // 3. NÃO iniciamos o loop do jogo aqui.
        // O loop só começa DEPOIS que o cliente autenticar.
        // REMOVIDO: configurarRede();
        // REMOVIDO: iniciarLoopJogo();
    }
    
/**
     * NOVO: Sorteia uma fruta da lista global e a exibe para o Jogador 1 (Host).
     */
    private void escolherFrutaSecreta() {
        Random gerador = new Random();
        int indice = gerador.nextInt(GlobalJogo.FRUTAS_SECRETAS.length);
        this.frutaSecretaDoLobby = GlobalJogo.FRUTAS_SECRETAS[indice];
        
        // Exibe a fruta para o Host
        JOptionPane.showMessageDialog(this, 
                "A fruta secreta para este lobby é: " + this.frutaSecretaDoLobby, 
                "Código do Lobby", 
                JOptionPane.INFORMATION_MESSAGE);
        
        // (Opcional: você poderia ter um JLabel no seu form para mostrar isso)
        // lbl_status_servidor.setText("Aguardando... Fruta: " + this.frutaSecretaDoLobby);
    }
    
    /**
     * NOVO: Este método agora aguarda a conexão E valida a fruta secreta.
     */
    private void configurarRedeEAutenticar() {
        comunicador = new Comunicador();
        new Thread(() -> {
            // Tenta aguardar um cliente
            if (comunicador.aguardarCliente(GlobalJogo.PORTA)) {
                
                // --- ETAPA DE AUTENTICAÇÃO ---
                String frutaRecebida = comunicador.receber(); // Primeira msg do cliente
                
                if (frutaRecebida != null && frutaRecebida.equalsIgnoreCase(this.frutaSecretaDoLobby)) {
                    // SUCESSO!
                    JOptionPane.showMessageDialog(this, "Cliente autenticado com sucesso!");
                    comunicador.enviar("AUTENTICADO_OK"); // Avisa o cliente
                    
                    // AGORA SIM: Inicia os loops do jogo
                    iniciarListenerCliente();
                    iniciarLoopJogo();
                    
                } else {
                    // FALHA!
                    JOptionPane.showMessageDialog(this, "Cliente falhou na autenticação (Fruta errada).");
                    comunicador.enviar("AUTENTICADO_FALHA");
                    comunicador.fechar();
                    // (Opcional: reiniciar o lobby para aguardar de novo)
                    // escolherFrutaSecreta();
                    // configurarRedeEAutenticar();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Servidor falhou em iniciar.");
                System.exit(1);
            }
        }).start();
    }
    
    // O método configurarRede() original foi substituído por configurarRedeEAutenticar()

    private void configurarJanela() {
        getContentPane().setLayout(null);
        this.setFocusable(true);
        this.requestFocusInWindow();
        GlobalJogo.criarObstaculos(this);
        Movimenta.sorteiaPosicao(btn_frutinha, this); // [Preservado do seu código original]
    }
    
    private void iniciarListenerCliente() {
        // (Este método permanece 100% igual)
        new Thread(() -> {
            while (true) {
                String input = comunicador.receber(); 
                if (input == null) {
                    JOptionPane.showMessageDialog(this, "Cliente desconectado.");
                    comunicador.fechar();
                    // Parar o loop do jogo (não implementado, mas idealmente pararia)
                    System.exit(0); // Fecha o servidor se o cliente cair
                    break;
                }
                
                switch (input) {
                    case "W_PRESS"   -> g2Up = true;
                    case "W_RELEASE" -> g2Up = false;
                    case "S_PRESS"   -> g2Down = true;
                    case "S_RELEASE" -> g2Down = false;
                    case "A_PRESS"   -> g2Left = true;
                    case "A_RELEASE" -> g2Left = false;
                    case "D_PRESS"   -> g2Right = true;
                    case "D_RELEASE" -> g2Right = false;
                }
            }
        }).start();
    }

    private void configurarTeclado() {
        // (Este método permanece 100% igual)
        this.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                setFlag(e.getKeyCode(), true);
            }
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                setFlag(e.getKeyCode(), false);
            }
        });
    }

    private void setFlag(int codigoTecla, boolean pressionada) {
        // (Este método permanece 100% igual)
        switch (codigoTecla) {
            case java.awt.event.KeyEvent.VK_W -> g1Up = pressionada;
            case java.awt.event.KeyEvent.VK_S -> g1Down = pressionada;
            case java.awt.event.KeyEvent.VK_A -> g1Left = pressionada;
            case java.awt.event.KeyEvent.VK_D -> g1Right = pressionada;
        }
    }

    private void iniciarLoopJogo() {
        // (Este método permanece 100% igual)
        new Thread(() -> {
            while (true) {
                // 1. Mover os jogadores
                if (g1Up) Movimenta.cima(btn_ghost1, this);
                if (g1Down) Movimenta.baixo(btn_ghost1, this);
                if (g1Left) Movimenta.esquerda(btn_ghost1, this);
                if (g1Right) Movimenta.direita(btn_ghost1, this);

                if (g2Up) Movimenta.cima(btn_ghost2, this);
                if (g2Down) Movimenta.baixo(btn_ghost2, this);
                if (g2Left) Movimenta.esquerda(btn_ghost2, this);
                if (g2Right) Movimenta.direita(btn_ghost2, this);

                // 2. Verificar colisões com a frutinha
                verificarColisaoFruta(btn_ghost1, 1);
                verificarColisaoFruta(btn_ghost2, 2);

                // 3. Formatar e enviar o estado atual do jogo para o cliente
                String estadoJogo = formatarEstado();
                comunicador.enviar(estadoJogo);

                try {
                    Thread.sleep(GlobalJogo.PAUSA_LOOP);
                } catch (InterruptedException ex) {
                    ex.printStackTrace();
                    break;
                }
            }
        }).start();
    }
    
    private void verificarColisaoFruta(JButton ghost, int jogador) {
        // (Este método permanece 100% igual)
        if (ghost.getBounds().intersects(btn_frutinha.getBounds())) {
            if (jogador == 1) {
                pontosBranco++;
                lbl_pontosBranco.setText("Branco: " + pontosBranco);
            } else {
                pontosVermelho++;
                lbl_pontosVermelho.setText("Vermelho: " + pontosVermelho);
            }
            Movimenta.sorteiaPosicao(btn_frutinha, this);
            GlobalJogo.randomizarObstaculos(this);
            this.repaint();
        }
    }
    
    private String formatarEstado() {
        // (Este método permanece 100% igual)
        String estadoPrincipal = String.join(",",
                String.valueOf(btn_ghost1.getX()),
                String.valueOf(btn_ghost1.getY()),
                String.valueOf(btn_ghost2.getX()),
                String.valueOf(btn_ghost2.getY()),
                String.valueOf(btn_frutinha.getX()),
                String.valueOf(btn_frutinha.getY()),
                String.valueOf(pontosBranco),
                String.valueOf(pontosVermelho)
        );

        StringBuilder estadoObstaculos = new StringBuilder();
        for (JButton obs : GlobalJogo.getObstaculos()) {
            if (estadoObstaculos.length() > 0) {
                estadoObstaculos.append("|"); // Separador de obstáculos
            }
            estadoObstaculos.append(obs.getX()).append(",")
                            .append(obs.getY()).append(",")
                            .append(obs.getWidth()).append(",")
                            .append(obs.getHeight());
        }
        return estadoPrincipal + "#" + estadoObstaculos.toString();
    }

/**
     * NOVO: Método central que reseta o estado do jogo.
     */
    private void reiniciarJogo() {
        // 1. Reseta os placares
        pontosBranco = 0;
        pontosVermelho = 0;
        
        // 2. Atualiza os JLabels do placar
        // Usamos SwingUtilities para garantir que a UI seja atualizada na thread correta
        javax.swing.SwingUtilities.invokeLater(() -> {
            lbl_pontosBranco.setText("Branco: 0");
            lbl_pontosVermelho.setText("Vermelho: 0");

            // 3. Reseta a posição dos jogadores (escolha posições iniciais)
            // Use as posições definidas no seu .form ou valores padrão
            btn_ghost1.setLocation(61, 81); // Posição inicial (exemplo)
            btn_ghost2.setLocation(450, 81); // Posição inicial (exemplo)

            // 4. Sorteia uma nova posição para a fruta
            Movimenta.sorteiaPosicao(btn_frutinha, this); // [Use o nome do seu método: sorteiaPosicao]

            // 5. Randomiza os obstáculos
            GlobalJogo.randomizarObstaculos(this);
            
            // 6. Reseta os flags de movimento (para parar os fantasmas)
            g1Up = g1Down = g1Left = g1Right = false;
            g2Up = g2Down = g2Left = g2Right = false;
            
            // 7. Repinta a tela para garantir que os obstáculos mudaram
            this.repaint();
            
            // --- LINHA DA CORREÇÃO ---
            // Devolve o foco para a janela principal para que o
            // KeyListener (movimento do Servidor) volte a funcionar.
            requestFocusInWindow(); 
            // --- FIM DA CORREÇÃO ---
        });
        
        System.out.println("--- JOGO REINICIADO PELO SERVIDOR ---");
        // O loop 'iniciarLoopJogo' vai automaticamente enviar esse novo estado.
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        btn_ghost1 = new javax.swing.JButton();
        btn_ghost2 = new javax.swing.JButton();
        btn_frutinha = new javax.swing.JButton();
        lbl_pontosBranco = new javax.swing.JLabel();
        lbl_pontosVermelho = new javax.swing.JLabel();
        btn_reiniciar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        btn_ghost1.setForeground(new java.awt.Color(153, 0, 255));
        btn_ghost1.setText("👻");
        btn_ghost1.setFocusable(false);

        btn_ghost2.setBackground(new java.awt.Color(255, 0, 51));
        btn_ghost2.setForeground(new java.awt.Color(255, 255, 255));
        btn_ghost2.setText("👻");
        btn_ghost2.setFocusable(false);

        btn_frutinha.setBackground(new java.awt.Color(153, 0, 255));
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

        btn_reiniciar.setBackground(new java.awt.Color(0, 153, 153));
        btn_reiniciar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btn_reiniciar.setForeground(new java.awt.Color(255, 255, 255));
        btn_reiniciar.setText("Reiniciar");
        btn_reiniciar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_reiniciarActionPerformed(evt);
            }
        });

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
                .addGap(14, 14, 14)
                .addComponent(btn_reiniciar)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(25, 25, 25)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lbl_pontosBranco, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lbl_pontosVermelho, javax.swing.GroupLayout.DEFAULT_SIZE, 44, Short.MAX_VALUE))
                        .addGap(12, 12, 12))
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(btn_reiniciar)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_ghost2, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_ghost1, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 295, Short.MAX_VALUE)
                .addComponent(btn_frutinha, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(32, 32, 32))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

 
    private void btn_frutinhaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btn_frutinhaKeyPressed

    }//GEN-LAST:event_btn_frutinhaKeyPressed

    private void btn_reiniciarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_reiniciarActionPerformed
       // Mostra uma confirmação
        int confirm = JOptionPane.showConfirmDialog(this, 
                "Tem certeza que deseja reiniciar a partida para todos?", 
                "Reiniciar Jogo", 
                JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            reiniciarJogo();
        }
    }//GEN-LAST:event_btn_reiniciarActionPerformed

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
    } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
        ex.printStackTrace(); // Simples e funciona
    }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new ServidorJogador1().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_frutinha;
    private javax.swing.JButton btn_ghost1;
    private javax.swing.JButton btn_ghost2;
    private javax.swing.JButton btn_reiniciar;
    private javax.swing.JLabel lbl_pontosBranco;
    private javax.swing.JLabel lbl_pontosVermelho;
    // End of variables declaration//GEN-END:variables
}
