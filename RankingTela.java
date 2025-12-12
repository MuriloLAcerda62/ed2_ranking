package ranking;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.NoSuchElementException;

public class RankingTela extends JFrame {

    private ArvoreAVL arvore;
    private Partida partidaManager; 
    private JTable rankingTable;
    private DefaultTableModel tableModel;

    private JTextField txtNomeCadastro;
    private JTextField txtRatingInicial;
    private JTextField txtIdVencedor;
    private JTextField txtIdPerdedor;
    
    // NOVO CAMPO: Referência direta ao label do próximo ID
    private JLabel lblNextId; 
    
    private static int nextId = 1; 

    public RankingTela(ArvoreAVL avl) {
        this.arvore = avl;
        this.partidaManager = new Partida(avl); 
        
        setTitle("Estrutura de Dados 2 - Ranking Dinâmico (AVL)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLayout(new BorderLayout(10, 10)); 

        setupRankingTable();
        
        JPanel acoesPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        acoesPanel.setBorder(BorderFactory.createTitledBorder("Ações do Sistema"));
        
        acoesPanel.add(createCadastroPanel());
        acoesPanel.add(createSimulacaoPanel());

        add(acoesPanel, BorderLayout.NORTH);
        add(new JScrollPane(rankingTable), BorderLayout.CENTER); 

        setLocationRelativeTo(null);
        setVisible(true);
        updateRankingTable();
    }

    private void setupRankingTable() {
        String[] colunas = {"Posição", "ID", "Nome", "Rating", "Vitórias", "Derrotas"};
        tableModel = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        rankingTable = new JTable(tableModel);
    }

    private void updateRankingTable() {
        tableModel.setRowCount(0); 
        List<Jogador> ranking = arvore.getRanking(); 
        
        int posicao = 1;
        for (Jogador j : ranking) {
            tableModel.addRow(new Object[]{
                posicao++,
                j.getId(),
                j.getNome(),
                String.format("%.2f", j.getRating()), 
                j.getVitorias(),
                j.getDerrotas()
            });
        }
    }

    private JPanel createCadastroPanel() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Cadastrar Novo Jogador"));

        txtNomeCadastro = new JTextField();
        // Rating Inicial: Ajustado para valor baixo
        txtRatingInicial = new JTextField("50.0"); 

        panel.add(new JLabel("Nome:"));
        panel.add(txtNomeCadastro);
        panel.add(new JLabel("Rating Inicial:"));
        panel.add(txtRatingInicial);

        JButton btnCadastrar = new JButton("Cadastrar");
        btnCadastrar.addActionListener(e -> cadastrarJogador());
        
        // CORREÇÃO LIMPA: Cria o label e armazena a referência
        lblNextId = new JLabel("Próximo ID: " + nextId); 
        panel.add(lblNextId); 
        
        panel.add(btnCadastrar);
        
        return panel;
    }
    
    private void cadastrarJogador() {
        try {
            String nome = txtNomeCadastro.getText();
            double rating = Double.parseDouble(txtRatingInicial.getText());

            if (nome.trim().isEmpty() || rating <= 0) {
                 JOptionPane.showMessageDialog(this, "Preencha o nome e um rating válido (> 0).", "Erro de Cadastro", JOptionPane.ERROR_MESSAGE);
                 return;
            }

            Jogador novo = new Jogador(nextId++, nome, rating);
            arvore.inserir(novo); 
            
            txtNomeCadastro.setText("");
            txtRatingInicial.setText("50.0");
            
            // CORREÇÃO: Chama o método para atualizar a JTable
            updateRankingTable();
            
            // CORREÇÃO LIMPA: Atualiza o label diretamente pela referência
            lblNextId.setText("Próximo ID: " + nextId); 

            JOptionPane.showMessageDialog(this, "Jogador " + nome + " cadastrado com ID: " + (nextId-1), "Sucesso", JOptionPane.INFORMATION_MESSAGE);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "O Rating deve ser um número válido (ex: 50.0).", "Erro de Formato", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao inserir: " + ex.getMessage(), "Erro AVL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createSimulacaoPanel() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        // Título ajustado para o novo valor
        panel.setBorder(BorderFactory.createTitledBorder("Simular Partida (+10 / -10 Rating)")); 

        txtIdVencedor = new JTextField();
        txtIdPerdedor = new JTextField();

        panel.add(new JLabel("ID Vencedor:"));
        panel.add(txtIdVencedor);
        panel.add(new JLabel("ID Perdedor:"));
        panel.add(txtIdPerdedor);

        JButton btnSimular = new JButton("Simular Partida");
        btnSimular.addActionListener(e -> simularPartida());
        
        //Ajustado para o novo valor
        panel.add(new JLabel("Ajuste: +/- 10.0")); 
        panel.add(btnSimular);
        
        return panel;
    }

    private void simularPartida() {
        try {
            int idVencedor = Integer.parseInt(txtIdVencedor.getText());
            int idPerdedor = Integer.parseInt(txtIdPerdedor.getText());
            
            if (idVencedor == idPerdedor) {
                JOptionPane.showMessageDialog(this, "O ID do vencedor não pode ser igual ao do perdedor.", "Erro de Lógica", JOptionPane.ERROR_MESSAGE);
                return;
            }

            partidaManager.simular(idVencedor, idPerdedor); 
            
            txtIdVencedor.setText("");
            txtIdPerdedor.setText("");
            
            updateRankingTable();

            JOptionPane.showMessageDialog(this, "Partida Simluada! Ranking atualizado.", "Sucesso", JOptionPane.INFORMATION_MESSAGE);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Os IDs devem ser números inteiros.", "Erro de Formato", JOptionPane.ERROR_MESSAGE);
        } catch (NoSuchElementException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Jogador Não Encontrado", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro na Simulação: " + ex.getMessage(), "Erro no Sistema", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        ArvoreAVL arvore = new ArvoreAVL();

        arvore.inserir(new Jogador(nextId++, "Guerreiro", 75.0));
        arvore.inserir(new Jogador(nextId++, "Mago", 50.0));
        arvore.inserir(new Jogador(nextId++, "Arqueiro", 90.0));
        arvore.inserir(new Jogador(nextId++, "Tank", 60.0));
        arvore.inserir(new Jogador(nextId++, "Assassino", 80.0));

        SwingUtilities.invokeLater(() -> new RankingTela(arvore));
    }
}