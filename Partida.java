package ranking;

import java.util.NoSuchElementException;

public class Partida {
    
    private ArvoreAVL arvore;
    private static final double PONTOS_AJUSTE = 10.0; 

    public Partida(ArvoreAVL arvore) {
        this.arvore = arvore;
    }

    public void simular(int idVencedor, int idPerdedor) throws NoSuchElementException {
        
        // 1Busca os jogadores ANTIGOS
        Jogador vencedorAntigo = arvore.buscarPorId(idVencedor);
        Jogador perdedorAntigo = arvore.buscarPorId(idPerdedor);
        
        if (vencedorAntigo == null) {
            throw new NoSuchElementException("Vencedor (ID: " + idVencedor + ") não encontrado.");
        }
        if (perdedorAntigo == null) {
            throw new NoSuchElementException("Perdedor (ID: " + idPerdedor + ") não encontrado.");
        }
        
        // 2.Remoção dos nós ANTIGOS da AVL
        arvore.remover(vencedorAntigo.getRating(), vencedorAntigo.getId());
        arvore.remover(perdedorAntigo.getRating(), perdedorAntigo.getId());
        
        // 3.Cria novos objetos Jogador com rating e estatísticas atualizadas
        
        // Vencedor: +10 pontos
        double novoRatingVencedor = vencedorAntigo.getRating() + PONTOS_AJUSTE;
        Jogador novoVencedor = new Jogador(vencedorAntigo.getId(), vencedorAntigo.getNome(), novoRatingVencedor);
        novoVencedor.setVitorias(vencedorAntigo.getVitorias() + 1);
        novoVencedor.setDerrotas(vencedorAntigo.getDerrotas()); 
        
        // Perdedor: -10 pontos
        double novoRatingPerdedor = perdedorAntigo.getRating() - PONTOS_AJUSTE;
        Jogador novoPerdedor = new Jogador(perdedorAntigo.getId(), perdedorAntigo.getNome(), novoRatingPerdedor);
        novoPerdedor.setVitorias(perdedorAntigo.getVitorias());
        novoPerdedor.setDerrotas(perdedorAntigo.getDerrotas() + 1); 

        // 4. Inserção dos nós NOVOS na AVL
        arvore.inserir(novoVencedor);
        arvore.inserir(novoPerdedor);
    }
}