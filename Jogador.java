package ranking;

public class Jogador {

    // Dados do Jogador
    private int id;
    private String nome;
    private double rating; // CHAVE: atributo principal para ordenação na AVL
    
    // Estatísticas (para exibição na interface)
    private int vitorias;
    private int derrotas;
    
    // Construtor
    public Jogador(int id, String nome, double rating) {
        this.id = id;
        this.nome = nome;
        this.rating = rating;
        this.vitorias = 0;
        this.derrotas = 0;
    }

    // Getters
    public int getId() { return id; }
    public String getNome() { return nome; }
    public double getRating() { return rating; }
    public int getVitorias() { return vitorias; }
    public int getDerrotas() { return derrotas; }
    
    // Setters e Métodos de Atualização (Usados pelo PartidaService)
    public void setRating(double rating) {
        this.rating = rating;
    }
    public void adicionarVitoria() {
        this.vitorias++;
    }
    public void adicionarDerrota() {
        this.derrotas++;
    }
    public void setVitorias(int vitorias) {
        this.vitorias = vitorias;
    }
    public void setDerrotas(int derrotas) {
        this.derrotas = derrotas;
    }
}