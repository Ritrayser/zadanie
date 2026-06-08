package com.crisishelp.gui;

import javax.swing.*;
import java.awt.*;

public class ProxySettingsDialog extends JDialog {
    
    public ProxySettingsDialog(JFrame parent) {
        super(parent, "Настройки прокси (анонимность)", true);
        setSize(450, 350);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        
        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        JLabel infoLabel = new JLabel("<html><b>Настройка прокси-сервера</b><br>Для включения прокси используйте параметры JVM:</html>");
        mainPanel.add(infoLabel, gbc);
        
        gbc.gridy = 1;
        JTextArea codeArea = new JTextArea(5, 40);
        codeArea.setText("-Dhttp.proxyHost=proxy.host\n-Dhttp.proxyPort=8080\n-Dhttps.proxyHost=proxy.host\n-Dhttps.proxyPort=8080\n\nИли SOCKS:\n-DsocksProxyHost=proxy.host\n-DsocksProxyPort=1080");
        codeArea.setEditable(false);
        codeArea.setBackground(new Color(240, 240, 240));
        codeArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        mainPanel.add(new JScrollPane(codeArea), gbc);
        
        gbc.gridy = 2;
        JLabel noteLabel = new JLabel("<html><small>Примечание: Настройки применяются до запуска приложения.</small></html>");
        noteLabel.setForeground(Color.GRAY);
        mainPanel.add(noteLabel, gbc);
        
        JPanel buttonPanel = new JPanel();
        JButton closeButton = new JButton("Закрыть");
        closeButton.addActionListener(e -> dispose());
        buttonPanel.add(closeButton);
        
        add(mainPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
}