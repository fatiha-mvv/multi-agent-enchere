package gui;

import agents.AcheteurAgent;
import jade.lang.acl.ACLMessage;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class AcheteurGUI extends JFrame {
    private AcheteurAgent agent;
    private String nomAcheteur;
    private JTextField txtBudget;
    private JButton btnDefinirBudget;
    private JTextArea txtMessages;
    private JPanel panelProposition;
    private JLabel lblArticle;
    private JLabel lblPrixDepart;
    private JLabel lblTour;
    private JLabel lblMeilleurPrix;
    private JTextField txtMontantPropose;
    private JButton btnProposer;
    private JButton btnRefuser;
    private ACLMessage cfpEnCours;

    public AcheteurGUI(AcheteurAgent agent, String nom) {
        this.agent = agent;
        this.nomAcheteur = nom;
        
        setTitle("Agent Acheteur - " + nom);
        setSize(550, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        
        // Panel supérieur pour le budget
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topPanel.setBorder(BorderFactory.createTitledBorder("Configuration Budget"));
        
        topPanel.add(new JLabel("Budget Maximum (€):"));
        txtBudget = new JTextField(10);
        topPanel.add(txtBudget);
        
        btnDefinirBudget = new JButton("Définir Budget");
        btnDefinirBudget.setBackground(new Color(33, 150, 243));
        btnDefinirBudget.setForeground(Color.WHITE);
        topPanel.add(btnDefinirBudget);
        
        add(topPanel, BorderLayout.NORTH);
        
        // Panel central avec proposition
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Panel de proposition
        panelProposition = new JPanel(new GridLayout(6, 2, 5, 5));
        panelProposition.setBorder(BorderFactory.createTitledBorder("Appel d'Offres en Cours"));
        panelProposition.setVisible(false);
        
        panelProposition.add(new JLabel("Article:"));
        lblArticle = new JLabel("-");
        lblArticle.setFont(new Font("Arial", Font.BOLD, 12));
        panelProposition.add(lblArticle);
        
        panelProposition.add(new JLabel("Prix de départ:"));
        lblPrixDepart = new JLabel("-");
        panelProposition.add(lblPrixDepart);
        
        panelProposition.add(new JLabel("Tour:"));
        lblTour = new JLabel("-");
        panelProposition.add(lblTour);
        
        panelProposition.add(new JLabel("Meilleur prix actuel:"));
        lblMeilleurPrix = new JLabel("-");
        lblMeilleurPrix.setForeground(new Color(255, 87, 34));
        panelProposition.add(lblMeilleurPrix);
        
        panelProposition.add(new JLabel("Votre proposition (€):"));
        txtMontantPropose = new JTextField();
        panelProposition.add(txtMontantPropose);
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        btnProposer = new JButton("Proposer");
        btnProposer.setBackground(new Color(76, 175, 80));
        btnProposer.setForeground(Color.WHITE);
        btnRefuser = new JButton("Refuser");
        btnRefuser.setBackground(new Color(244, 67, 54));
        btnRefuser.setForeground(Color.WHITE);
        buttonPanel.add(btnProposer);
        buttonPanel.add(btnRefuser);
        panelProposition.add(new JLabel());
        panelProposition.add(buttonPanel);
        
        centerPanel.add(panelProposition, BorderLayout.NORTH);
        
        // Messages
        JPanel messagesPanel = new JPanel(new BorderLayout());
        messagesPanel.setBorder(BorderFactory.createTitledBorder("Messages"));
        
        txtMessages = new JTextArea();
        txtMessages.setEditable(false);
        txtMessages.setFont(new Font("Monospaced", Font.PLAIN, 11));
        JScrollPane scrollPane = new JScrollPane(txtMessages);
        messagesPanel.add(scrollPane, BorderLayout.CENTER);
        
        centerPanel.add(messagesPanel, BorderLayout.CENTER);
        
        add(centerPanel, BorderLayout.CENTER);
        
        // Action listeners
        btnDefinirBudget.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                definirBudget();
            }
        });
        
        btnProposer.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                proposer();
            }
        });
        
        btnRefuser.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refuser();
            }
        });
        
        setLocationRelativeTo(null);
    }

    private void definirBudget() {
        try {
            double budget = Double.parseDouble(txtBudget.getText().trim());
            if (budget <= 0) {
                JOptionPane.showMessageDialog(this, "Le budget doit être supérieur à 0!", "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            agent.setBudgetMax(budget);
            btnDefinirBudget.setEnabled(false);
            txtBudget.setEnabled(false);
            
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Budget invalide!", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void proposer() {
        try {
            double montant = Double.parseDouble(txtMontantPropose.getText().trim());
            if (montant <= 0) {
                JOptionPane.showMessageDialog(this, "Le montant doit être supérieur à 0!", "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            agent.envoyerProposition(cfpEnCours, montant);
            desactiverProposition();
            
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Montant invalide!", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refuser() {
        agent.refuserProposition(cfpEnCours);
        desactiverProposition();
    }

    public void afficherAppelOffre(String article, double prixDepart, int tour, double meilleurPrix) {
        SwingUtilities.invokeLater(() -> {
            lblArticle.setText(article);
            lblPrixDepart.setText(prixDepart + " €");
            lblTour.setText("Tour " + tour);
            lblMeilleurPrix.setText(meilleurPrix + " €");
            txtMontantPropose.setText("");
            
            afficherMessage("\n=== NOUVEL APPEL D'OFFRES ===");
            afficherMessage("Article: " + article);
            afficherMessage("Prix de départ: " + prixDepart + "€");
            afficherMessage("Tour: " + tour);
            if (meilleurPrix > prixDepart) {
                afficherMessage("Meilleur prix actuel: " + meilleurPrix + "€");
            }
            afficherMessage("============================\n");
        });
    }

    public void activerProposition(ACLMessage cfp) {
        this.cfpEnCours = cfp;
        SwingUtilities.invokeLater(() -> {
            panelProposition.setVisible(true);
            btnProposer.setEnabled(true);
            btnRefuser.setEnabled(true);
            txtMontantPropose.setEnabled(true);
            revalidate();
            repaint();
        });
    }

    public void desactiverProposition() {
        SwingUtilities.invokeLater(() -> {
            btnProposer.setEnabled(false);
            btnRefuser.setEnabled(false);
            txtMontantPropose.setEnabled(false);
        });
    }

    public void afficherMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            txtMessages.append(message + "\n");
            txtMessages.setCaretPosition(txtMessages.getDocument().getLength());
        });
    }

    public void afficherResultat(String resultat) {
        SwingUtilities.invokeLater(() -> {
            txtMessages.append("\n║         RÉSULTAT FINAL            ║\n");
            txtMessages.append("  " + resultat + "\n");
            txtMessages.setCaretPosition(txtMessages.getDocument().getLength());
            
            panelProposition.setVisible(false);
            revalidate();
            repaint();
        });
    }
}