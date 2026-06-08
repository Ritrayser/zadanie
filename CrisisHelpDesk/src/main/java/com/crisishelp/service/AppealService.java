package com.crisishelp.service;

import com.crisishelp.model.Appeal;
import com.crisishelp.model.AppealStatus;
import com.crisishelp.repository.AppealRepository;
import java.util.List;
import java.util.stream.Collectors;

public class AppealService {
    private final AppealRepository repository;
    
    public AppealService(AppealRepository repository) {
        this.repository = repository;
    }
    
    public Appeal createAppeal(String text, String contact, boolean isAnonymous) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Текст обращения не может быть пустым");
        }
        Appeal appeal = new Appeal(text, contact, isAnonymous);
        return repository.save(appeal);
    }
    
    public Appeal editAppeal(Long id, String newText) {
        Appeal appeal = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Обращение не найдено: " + id));
        if (appeal.getStatus() == AppealStatus.CLOSED) {
            throw new IllegalStateException("Нельзя редактировать закрытое обращение");
        }
        appeal.setText(newText);
        appeal.calculatePriorityAndDeadline();
        repository.update(appeal);
        return appeal;
    }
    
    public void closeAppeal(Long id) {
        Appeal appeal = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Обращение не найдено: " + id));
        appeal.close();
        repository.update(appeal);
    }
    
    public List<Appeal> getAllAppeals() {
        return repository.findAll();
    }
    
    public Appeal getAppealById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Обращение не найдено: " + id));
    }
    
    public void checkAndEscalateOverdue() {
        List<Appeal> all = repository.findAll();
        for (Appeal appeal : all) {
            if (appeal.isOverdue() && appeal.getStatus() != AppealStatus.ESCALATED) {
                appeal.escalateIfNeeded();
                repository.update(appeal);
                System.out.println("[ESCALATION] Обращение #" + appeal.getId() + " эскалировано");
            }
        }
    }
    
    public List<Appeal> getAppealsByStatus(AppealStatus status) {
        return repository.findAll().stream()
                .filter(a -> a.getStatus() == status)
                .collect(Collectors.toList());
    }
}