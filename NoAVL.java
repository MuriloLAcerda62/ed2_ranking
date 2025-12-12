package ranking;

public class NoAVL {
    
    public Jogador jogador; 
    public NoAVL esquerda;
    public NoAVL direita;
    public int altura; // Altura deste nó (crucial para o fator de balanceamento)
    
    public NoAVL(Jogador jogador) {
        this.jogador = jogador;
        this.esquerda = null;
        this.direita = null;
        this.altura = 1; // Nó folha começa com altura 1
    }
}