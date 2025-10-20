package joguinho.mover.bloco;

import java.io.Serializable;
import java.util.List;

/**
 * Um único objeto que contém todo o estado do jogo (objetos e placares)
 * para ser enviado do Servidor para o Cliente.
 */
public class EstadoJogo implements Serializable {
    
    // Agora usa uma lista de GlobalJogo
    public final List<GlobalJogo> componentes; 
    public final String pontosBranco;
    public final String pontosVermelho;

    public EstadoJogo(List<GlobalJogo> componentes, String pb, String pv) {
        this.componentes = componentes;
        this.pontosBranco = pb;
        this.pontosVermelho = pv;
    }
}