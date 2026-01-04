package gui;

import agents.CommissairePriseurAgent;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class CommissairePriseurGUI extends JFrame {
    private CommissairePriseurAgent agent;
    private JTextArea txtMessages;
    private JTable tablePropositions;
    private DefaultTableModel tableModel;
    private JCheckBox chkMultiTours;
    private JSpinner spinnerNbTours;

    public CommissairePriseurGUI(CommissairePriseurAgent agent) {
        this.agent = agent;
        
        setTitle("Agent Commissaire-Priseur - " + agent.getLocalName());
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        
        // Panel supérieur pour la configuration
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBorder(BorderFactory.createTitledBorder("Configuration"));
        
        chkMultiTours = new JCheckBox("Enchère Multi-Tours");
        topPanel.add(chkMultiTours);
        
        topPanel.add(new JLabel("Nombre de tours:"));
        spinnerNbTours = new JSpinner(new SpinnerNumberModel(3, 2, 10, 1));
        spinnerNbTours.setEnabled(false);
        topPanel.add(spinnerNbTours);
        
        JButton btnAppliquer = new JButton("Appliquer");
        btnAppliquer.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                boolean multiTours = chkMultiTours.isSelected();
                int nbTours = (Integer) spinnerNbTours.getValue();
                agent.setEnchereMultiTours(multiTours, nbTours);
            }
        });
        topPanel.add(btnAppliquer);
        
        chkMultiTours.addActionListener(e -> {
            spinnerNbTours.setEnabled(chkMultiTours.isSelected());
        });
        
        add(topPanel, BorderLayout.NORTH);
        
        // Panel central avec split pane
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setResizeWeight(0.5);
        
        // Partie supérieure: tableau des propositions
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("Propositions Reçues"));
        
        String[] columnNames = {"Acheteur", "Montant (€)", "Heure"};
        tableModel = new DefaultTableModel(columnNames, 0);
        tablePropositions = new JTable(tableModel);
        tablePropositions.setFont(new Font("Arial", Font.PLAIN, 12));
        tablePropositions.setRowHeight(25);
        
        JScrollPane tableScrollPane = new JScrollPane(tablePropositions);
        tablePanel.add(tableScrollPane, BorderLayout.CENTER);
        
        // Partie inférieure: messages
        JPanel messagesPanel = new JPanel(new BorderLayout());
        messagesPanel.setBorder(BorderFactory.createTitledBorder("Journal d'événements"));
        
        txtMessages = new JTextArea();
        txtMessages.setEditable(false);
        txtMessages.setFont(new Font("Monospaced", Font.PLAIN, 11));
        JScrollPane messagesScrollPane = new JScrollPane(txtMessages);
        messagesPanel.add(messagesScrollPane, BorderLayout.CENTER);
        
        splitPane.setTopComponent(tablePanel);
        splitPane.setBottomComponent(messagesPanel);
        
        add(splitPane, BorderLayout.CENTER);
        
        setLocationRelativeTo(null);
    }

    public void afficherMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            String timestamp = new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date());
            txtMessages.append("[" + timestamp + "] " + message + "\n");
            txtMessages.setCaretPosition(txtMessages.getDocument().getLength());
        });
    }

    public void afficherProposition(String acheteur, double montant) {
        SwingUtilities.invokeLater(() -> {
            String timestamp = new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date());
            Object[] row = {acheteur, String.format("%.2f", montant), timestamp};
            tableModel.addRow(row);
            
            afficherMessage("Proposition reçue de " + acheteur + ": " + montant + "€");
        });
    }

    public void afficherResultat(String resultat) {
        SwingUtilities.invokeLater(() -> {
            txtMessages.append("\n╔════════════════════════════════════╗\n");
            txtMessages.append("║     RÉSULTAT DE L'ENCHÈRE         ║\n");
            txtMessages.append("╠════════════════════════════════════╣\n");
            txtMessages.append("║ " + resultat + "\n");
            txtMessages.append("╚════════════════════════════════════╝\n\n");
            txtMessages.setCaretPosition(txtMessages.getDocument().getLength());
            
            // Mettre en évidence le gagnant dans le tableau
            String gagnant = resultat.split(":")[1].split("-")[0].trim();
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                if (tableModel.getValueAt(i, 0).equals(gagnant)) {
                    tablePropositions.setRowSelectionInterval(i, i);
                    break;
                }
            }
        });
    }

    public void reinitialiserTable() {
        SwingUtilities.invokeLater(() -> {
            tableModel.setRowCount(0);
        });
    }
}