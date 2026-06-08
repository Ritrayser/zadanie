package com.crisishelp;

import com.crisishelp.gui.MainFrame;
import com.crisishelp.repository.AppealRepository;
import com.crisishelp.service.AppealService;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        AppealRepository repository = new AppealRepository();
        AppealService service = new AppealService(repository);
        
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame(service);
            frame.setVisible(true);
        });
        
        // Создание тестовых данных для демонстрации
        createTestData(service);
    }

    private static void createTestData(AppealService service) {
        service.createAppeal("Запрос на консультацию специалиста", "+79123456789", false);
        service.createAppeal("Важно! Требуется обратная связь", null, true);
        service.createAppeal("Внимание! Прошу помочь с вопросом", "+79001112233", false);
        service.createAppeal("Обычный запрос информации", "email@example.com", false);
    }
}