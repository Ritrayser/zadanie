package com.crisishelp.gui;

import com.crisishelp.service.AppealService;
import javax.swing.*;
import java.awt.*;

public class CreateAppealDialog extends JDialog {
    private JTextArea textArea;
    private JTextField contactField;
    private JCheckBox anonymousCheckBox;
    private boolean confirmed = false;
    
    public CreateAppealDialog(JFrame parent, AppealService service) {
        super(parent, "Создание обращения", true);
        setSize(450, 350);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Текст обращения:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        textArea = new JTextArea(5, 30);
        formPanel.add(new JScrollPane(textArea), gbc);
        
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        formPanel.add(new JLabel("Контакт (тел/email):"), gbc);
        gbc.gridx = 1;
        contactField = new JTextField(20);
        formPanel.add(contactField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        anonymousCheckBox = new JCheckBox("Анонимно (контакт не сохраняется)");
        gbc.gridwidth = 2;
        formPanel.add(anonymousCheckBox, gbc);
        
        anonymousCheckBox.addActionListener(e -> {
            contactField.setEnabled(!anonymousCheckBox.isSelected());
            if (anonymousCheckBox.isSelected()) contactField.setText("");
        });
        
        JPanel buttonPanel = new JPanel();
        JButton okButton = new JButton("Отправить");
        JButton cancelButton = new JButton("Отмена");
        
        okButton.addActionListener(e -> {
            String text = textArea.getText().trim();
            if (text.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Введите текст обращения", "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String contact = anonymousCheckBox.isSelected() ? null : contactField.getText().trim();
            if (!anonymousCheckBox.isSelected() && (contact == null || contact.isEmpty())) {
                int res = JOptionPane.showConfirmDialog(this, 
                    "Контакт не указан. Продолжить как анонимное?", 
                    "Анонимный режим", JOptionPane.YES_NO_OPTION);
                if (res == JOptionPane.YES_OPTION) {
                    anonymousCheckBox.setSelected(true);
                    contact = null;
                } else {
                    return;
                }
            }
            service.createAppeal(text, contact, anonymousCheckBox.isSelected());
            confirmed = true;
            dispose();
        });
        
        cancelButton.addActionListener(e -> dispose());
        
        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    public boolean isConfirmed() { return confirmed; }
}