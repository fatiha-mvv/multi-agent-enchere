package gui;

import agents.VendeurAgent;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class VendeurGUI extends JFrame {
    private VendeurAgent agent;
    private JTextField txtArticle;
    private JTextField txtPrix;
    private JTextArea txtMessages;
    private JButton btnLancer;

    public VendeurGUI(VendeurAgent agent) {
        this.agent = agent;
        
        setTitle("Agent Vendeur - " + agent.getLocalName());
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        
        // Panel supérieur pour les inputs
        JPanel topPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        topPanel.add(new JLabel("Article à vendre:"));
        txtArticle = new JTextField();
        topPanel.add(txtArticle);
        
        topPanel.add(new JLabel("Prix de départ (€):"));
        txtPrix = new JTextField();
        topPanel.add(txtPrix);
        
        btnLancer = new JButton("Lancer l'enchère");
        btnLancer.setBackground(new Color(76, 175, 80));
        btnLancer.setForeground(Color.WHITE);
        btnLancer.setFont(new Font("Arial", Font.BOLD, 14));
        topPanel.add(new JLabel());
        topPanel.add(btnLancer);
        
        add(topPanel, BorderLayout.NORTH);
        
        // Panel central pour les messages
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createTitledBorder("Messages et Résultats"));
        
        txtMessages = new JTextArea();
        txtMessages.setEditable(false);
        txtMessages.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(txtMessages);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        
        add(centerPanel, BorderLayout.CENTER);
        
        // Action listener pour le bouton
        btnLancer.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                lancerEnchere();
            }
        });
        
        setLocationRelativeTo(null);
    }

    private void lancerEnchere() {
        String article = txtArticle.getText().trim();
        String prixStr = txtPrix.getText().trim();
        
        if (article.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez entrer un article!", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            double prix = Double.parseDouble(prixStr);
            if (prix <= 0) {
                JOptionPane.showMessageDialog(this, "Le prix doit être supérieur à 0!", "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            agent.lancerEnchere(article, prix);
            btnLancer.setEnabled(false);
            
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Prix invalide!", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void afficherMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            txtMessages.append("[INFO] " + message + "\n");
            txtMessages.setCaretPosition(txtMessages.getDocument().getLength());
        });
    }

    public void afficherResultat(String resultat) {
        SwingUtilities.invokeLater(() -> {
            txtMessages.append("\n=== RÉSULTAT FINAL ===\n");
            txtMessages.append(resultat + "\n");
            txtMessages.append("======================\n\n");
            txtMessages.setCaretPosition(txtMessages.getDocument().getLength());
            btnLancer.setEnabled(true);
        });
    }
}