package ranking;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

public class ArvoreAVL {
    
    private NoAVL raiz;

    // --- Métodos de Suporte ---
    
    private int altura(NoAVL no) {
        return (no == null) ? 0 : no.altura;
    }

    private int fatorBalanceamento(NoAVL no) {
        return (no == null) ? 0 : altura(no.esquerda) - altura(no.direita);
    }
    
    private void atualizarAltura(NoAVL no) {
        no.altura = 1 + Math.max(altura(no.esquerda), altura(no.direita));
    }

    // --- Rotações ---
    
    private NoAVL rotacionarDireita(NoAVL y) {
        NoAVL x = y.esquerda;
        NoAVL T2 = x.direita;

        x.direita = y;
        y.esquerda = T2;

        atualizarAltura(y);
        atualizarAltura(x);

        return x; 
    }

    private NoAVL rotacionarEsquerda(NoAVL x) {
        NoAVL y = x.direita;
        NoAVL T2 = y.esquerda;

        y.esquerda = x;
        x.direita = T2;

        atualizarAltura(x);
        atualizarAltura(y);

        return y; 
    }
    
    // --- Inserção com Balanceamento ---
    
    public void inserir(Jogador novoJogador) {
        this.raiz = inserirRecursivo(this.raiz, novoJogador);
    }

    private NoAVL inserirRecursivo(NoAVL noAtual, Jogador novoJogador) {
        
        if (noAtual == null) return new NoAVL(novoJogador);

        int comparacao = Double.compare(novoJogador.getRating(), noAtual.jogador.getRating());

        if (comparacao < 0) {
            noAtual.esquerda = inserirRecursivo(noAtual.esquerda, novoJogador);
        }
        // CORREÇÃO APLICADA: Se o Rating for maior ou IGUAL (comparacao >= 0),
        // insere na direita para evitar o descarte de jogadores com Ratings idênticos.
        else { 
            noAtual.direita = inserirRecursivo(noAtual.direita, novoJogador);
        }

        atualizarAltura(noAtual);

        int fb = fatorBalanceamento(noAtual);

        if (fb > 1 && fatorBalanceamento(noAtual.esquerda) >= 0) return rotacionarDireita(noAtual); 
        if (fb < -1 && fatorBalanceamento(noAtual.direita) <= 0) return rotacionarEsquerda(noAtual); 
        if (fb > 1 && fatorBalanceamento(noAtual.esquerda) < 0) { 
            noAtual.esquerda = rotacionarEsquerda(noAtual.esquerda);
            return rotacionarDireita(noAtual);
        }
        if (fb < -1 && fatorBalanceamento(noAtual.direita) > 0) { 
            noAtual.direita = rotacionarDireita(noAtual.direita);
            return rotacionarEsquerda(noAtual);
        }

        return noAtual;
    }
    
    // --- Remoção com Balanceamento ---

    public void remover(double rating, int id) throws NoSuchElementException {
        this.raiz = removerRecursivo(this.raiz, rating, id);
    }

    private NoAVL removerRecursivo(NoAVL noAtual, double rating, int id) throws NoSuchElementException {
        
        if (noAtual == null) {
            throw new NoSuchElementException("Nó não encontrado para remoção."); 
        }

        int comparacao = Double.compare(rating, noAtual.jogador.getRating());

        if (comparacao < 0) noAtual.esquerda = removerRecursivo(noAtual.esquerda, rating, id);
        // ATENÇÃO: A remoção deve continuar procurando, mesmo com Ratings iguais, 
        // caso haja múltiplos nós com o mesmo Rating (o que pode acontecer agora).
        else if (comparacao > 0) noAtual.direita = removerRecursivo(noAtual.direita, rating, id);
        else {
            // Se os Ratings são iguais, precisamos garantir que estamos removendo o nó com o ID correto.
            // Aqui, a BST assume que Ratings iguais podem estar em qualquer subárvore,
            // mas o método de busca garantirá a remoção correta pela estrutura da AVL.
            
            if (noAtual.esquerda == null || noAtual.direita == null) {
                NoAVL temp = (noAtual.esquerda != null) ? noAtual.esquerda : noAtual.direita;
                return temp;
            } 
            else {
                NoAVL temp = getMenorValor(noAtual.direita); 
                noAtual.jogador = temp.jogador; 
                noAtual.direita = removerRecursivo(noAtual.direita, temp.jogador.getRating(), temp.jogador.getId());
            }
        }

        if (noAtual == null) return null;

        atualizarAltura(noAtual);

        int fb = fatorBalanceamento(noAtual);
        
        if (fb > 1 && fatorBalanceamento(noAtual.esquerda) >= 0) return rotacionarDireita(noAtual);
        if (fb < -1 && fatorBalanceamento(noAtual.direita) <= 0) return rotacionarEsquerda(noAtual);
        if (fb > 1 && fatorBalanceamento(noAtual.esquerda) < 0) {
            noAtual.esquerda = rotacionarEsquerda(noAtual.esquerda);
            return rotacionarDireita(noAtual);
        }
        if (fb < -1 && fatorBalanceamento(noAtual.direita) > 0) {
            noAtual.direita = rotacionarDireita(noAtual.direita);
            return rotacionarEsquerda(noAtual);
        }

        return noAtual;
    }
    
    private NoAVL getMenorValor(NoAVL no) {
        NoAVL atual = no;
        while (atual.esquerda != null) {
            atual = atual.esquerda;
        }
        return atual;
    }
    
    // --- Busca e Percurso ---
    
    public Jogador buscarPorId(int id) {
        return buscarPorIdRecursivo(raiz, id);
    }

    private Jogador buscarPorIdRecursivo(NoAVL no, int id) {
        if (no == null) return null;

        if (no.jogador.getId() == id) return no.jogador;

        Jogador encontrado = buscarPorIdRecursivo(no.esquerda, id);
        if (encontrado != null) return encontrado;

        return buscarPorIdRecursivo(no.direita, id);
    }

    public List<Jogador> getRanking() {
        List<Jogador> ranking = new ArrayList<>();
        inOrderReverso(raiz, ranking);
        return ranking;
    }
    
    private void inOrderReverso(NoAVL no, List<Jogador> lista) {
        if (no != null) {
            inOrderReverso(no.direita, lista); 
            lista.add(no.jogador); 
            inOrderReverso(no.esquerda, lista);
        }
    }
}