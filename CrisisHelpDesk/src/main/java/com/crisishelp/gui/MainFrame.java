package com.crisishelp.gui;

import com.crisishelp.model.Appeal;
import com.crisishelp.model.AppealStatus;
import com.crisishelp.service.AppealService;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {
    private final AppealService service;
    private JTable table;
    private AppealTableModel tableModel;
    private JComboBox<String> filterCombo;
    private JLabel statusLabel;
    
    public MainFrame(AppealService service) {
        this.service = service;
        setTitle("CrisisHelp Desk - Система маршрутизации обращений");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 550);
        setLocationRelativeTo(null);
        initUI();
        refreshTable();
        startAutoEscalationChecker();
    }
    
    private void initUI() {
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("Файл");
        JMenuItem exitItem = new JMenuItem("Выход");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);
        
        JMenu settingsMenu = new JMenu("Настройки");
        JMenuItem proxyItem = new JMenuItem("Настройки прокси");
        proxyItem.addActionListener(e -> showProxySettings());
        settingsMenu.add(proxyItem);
        
        JMenu helpMenu = new JMenu("Помощь");
        JMenuItem aboutItem = new JMenuItem("О программе");
        aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "CrisisHelp Desk v1.0\nСистема маршрутизации обращений кризисного центра\n\n" +
                "Ключевые слова: суицид, насилие → критический статус\n" +
                "Просрочка >24ч → эскалация", "О программе", JOptionPane.INFORMATION_MESSAGE));
        helpMenu.add(aboutItem);
        
        menuBar.add(fileMenu);
        menuBar.add(settingsMenu);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);
        
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Фильтр:"));
        filterCombo = new JComboBox<>(new String[]{"Все", "ORDINARY", "CRITICAL", "IN_PROGRESS", "ESCALATED", "CLOSED"});
        filterCombo.addActionListener(e -> refreshTable());
        topPanel.add(filterCombo);
        
        JButton createBtn = new JButton("+ Новое обращение");
        createBtn.addActionListener(e -> showCreateDialog());
        topPanel.add(createBtn);
        
        JButton refreshBtn = new JButton("Обновить");
        refreshBtn.addActionListener(e -> refreshTable());
        topPanel.add(refreshBtn);
        
        add(topPanel, BorderLayout.NORTH);
        
        tableModel = new AppealTableModel(service.getAllAppeals());
        table = new JTable(tableModel);
        table.setRowHeight(25);
        table.getColumnModel().getColumn(1).setPreferredWidth(300);
        
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, 
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                List<Appeal> appeals = service.getAllAppeals();
                if (row < appeals.size() && !isSelected) {
                    Appeal appeal = appeals.get(row);
                    if (appeal.getStatus() == AppealStatus.CRITICAL) {
                        c.setBackground(new Color(255, 200, 200));
                    } else if (appeal.getStatus() == AppealStatus.ESCALATED || appeal.isOverdue()) {
                        c.setBackground(new Color(255, 255, 180));
                    } else {
                        c.setBackground(Color.WHITE);
                    }
                }
                return c;
            }
        });
        
        add(new JScrollPane(table), BorderLayout.CENTER);
        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton openBtn = new JButton("Открыть");
        JButton editBtn = new JButton("Редактировать");
        JButton closeBtn = new JButton("Закрыть");
        
        openBtn.addActionListener(e -> showAppealDetail());
        editBtn.addActionListener(e -> editAppeal());
        closeBtn.addActionListener(e -> closeAppeal());
        
        bottomPanel.add(openBtn);
        bottomPanel.add(editBtn);
        bottomPanel.add(closeBtn);
        
        statusLabel = new JLabel();
        bottomPanel.add(Box.createHorizontalGlue());
        bottomPanel.add(statusLabel);
        
        add(bottomPanel, BorderLayout.SOUTH);
        
        updateStatusLabel();
    }
    
    private void showProxySettings() {
        JOptionPane.showMessageDialog(this, 
            "Настройки прокси:\n" +
            "Для включения прокси используйте системные свойства:\n" +
            "-Dhttp.proxyHost=proxy.host\n" +
            "-Dhttp.proxyPort=8080\n" +
            "-Dhttps.proxyHost=proxy.host\n" +
            "-Dhttps.proxyPort=8080\n\n" +
            "Или измените код в Main.java перед запуском.",
            "Настройки прокси", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void refreshTable() {
        String filter = (String) filterCombo.getSelectedItem();
        List<Appeal> appeals;
        if ("Все".equals(filter)) {
            appeals = service.getAllAppeals();
        } else {
            try {
                AppealStatus status = AppealStatus.valueOf(filter);
                appeals = service.getAppealsByStatus(status);
            } catch (IllegalArgumentException e) {
                appeals = service.getAllAppeals();
            }
        }
        tableModel.setAppeals(appeals);
        updateStatusLabel();
    }
    
    private void updateStatusLabel() {
        long total = service.getAllAppeals().size();
        long critical = service.getAppealsByStatus(AppealStatus.CRITICAL).size();
        long escalated = service.getAppealsByStatus(AppealStatus.ESCALATED).size();
        statusLabel.setText(String.format("Всего: %d | Критических: %d | Эскалировано: %d", total, critical, escalated));
    }
    
    private void showCreateDialog() {
        CreateAppealDialog dialog = new CreateAppealDialog(this, service);
        dialog.setVisible(true);
        refreshTable();
    }
    
    private void showAppealDetail() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Выберите обращение", "Ошибка", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Appeal appeal = service.getAllAppeals().get(row);
        JTextArea textArea = new JTextArea(10, 40);
        textArea.setText("ID: " + appeal.getId() + "\n" +
                "Статус: " + appeal.getStatus() + "\n" +
                "Создано: " + appeal.getFormattedCreatedAt() + "\n" +
                "Дедлайн: " + appeal.getFormattedDeadline() + "\n" +
                "Анонимно: " + (appeal.isAnonymous() ? "Да" : "Нет") + "\n" +
                "Контакт: " + (appeal.getContact() == null ? "-" : appeal.getContact()) + "\n\n" +
                "Текст:\n" + appeal.getText());
        textArea.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(textArea), "Детали обращения", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void editAppeal() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Выберите обращение", "Ошибка", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Appeal appeal = service.getAllAppeals().get(row);
        if (appeal.getStatus() == AppealStatus.CLOSED) {
            JOptionPane.showMessageDialog(this, "Нельзя редактировать закрытое обращение", "Ошибка", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String newText = JOptionPane.showInputDialog(this, "Редактирование текста:", appeal.getText());
        if (newText != null && !newText.trim().isEmpty()) {
            service.editAppeal(appeal.getId(), newText);
            refreshTable();
        }
    }
    
    private void closeAppeal() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Выберите обращение", "Ошибка", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Appeal appeal = service.getAllAppeals().get(row);
        if (appeal.getStatus() == AppealStatus.CLOSED) {
            JOptionPane.showMessageDialog(this, "Обращение уже закрыто", "Информация", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Закрыть обращение #" + appeal.getId() + "?", 
                "Подтверждение", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            service.closeAppeal(appeal.getId());
            refreshTable();
        }
    }
    
    private void startAutoEscalationChecker() {
        Timer timer = new Timer(30000, e -> {
            service.checkAndEscalateOverdue();
            refreshTable();
        });
        timer.start();
    }
    
    class AppealTableModel extends AbstractTableModel {
        private final String[] columnNames = {"ID", "Текст", "Статус", "Контакт", "Создано", "Дедлайн"};
        private List<Appeal> appeals;
        
        public AppealTableModel(List<Appeal> appeals) {
            this.appeals = appeals;
        }
        
        public void setAppeals(List<Appeal> appeals) {
            this.appeals = appeals;
            fireTableDataChanged();
        }
        
        @Override
        public int getRowCount() { return appeals.size(); }
        
        @Override
        public int getColumnCount() { return columnNames.length; }
        
        @Override
        public String getColumnName(int column) { return columnNames[column]; }
        
        @Override
        public Object getValueAt(int row, int col) {
            Appeal a = appeals.get(row);
            switch (col) {
                case 0: return a.getId();
                case 1: return a.getText().length() > 50 ? a.getText().substring(0, 47) + "..." : a.getText();
                case 2: return a.getStatus();
                case 3: return a.isAnonymous() ? "(анонимно)" : (a.getContact() == null ? "-" : a.getContact());
                case 4: return a.getFormattedCreatedAt();
                case 5: return a.getFormattedDeadline();
                default: return "";
            }
        }
    }
}