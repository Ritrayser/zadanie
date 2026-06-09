package com.crisishelp.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Модель данных обращения клиента кризисного центра.
 * Содержит всю информацию об обращении и методы расчёта приоритета.
 *
 * @author CrisisHelp Team
 * @version 2.0
 */
public class Appeal {
    private static long counter = 0;
    private Long id;
    private String text;
    private String contact;
    private boolean isAnonymous;
    private AppealStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime closedAt;
    private LocalDateTime responseDeadline;

    /**
     * Конструктор нового обращения.
     *
     * @param text текст обращения
     * @param contact контактные данные (может быть null)
     * @param isAnonymous флаг анонимности
     */
    public Appeal(String text, String contact, boolean isAnonymous) {
        this.id = ++counter;
        this.text = text;
        this.isAnonymous = isAnonymous;
        this.contact = isAnonymous ? null : contact;
        this.createdAt = LocalDateTime.now();
        this.status = AppealStatus.ORDINARY;
        calculatePriorityAndDeadline();
    }

    /**
     * Определяет приоритет по ключевым словам.
     * Ключевые слова: "важно", "внимание" (регистронезависимо).
     */
    public void calculatePriorityAndDeadline() {
        String lowerText = text.toLowerCase();
        if (lowerText.contains("важно") || lowerText.contains("внимание")) {
            this.status = AppealStatus.CRITICAL;
            this.responseDeadline = createdAt.plusHours(1);
        } else {
            this.status = AppealStatus.ORDINARY;
            this.responseDeadline = createdAt.plusHours(24);
        }
    }

    /**
     * Проверяет, не просрочено ли обращение.
     *
     * @return true если просрочено
     */
    public boolean isOverdue() {
        if (status == AppealStatus.CLOSED || status == AppealStatus.ESCALATED) {
            return false;
        }
        return LocalDateTime.now().isAfter(responseDeadline);
    }

    /**
     * Эскалирует обращение при просрочке.
     */
    public void escalateIfNeeded() {
        if (isOverdue() && status != AppealStatus.ESCALATED) {
            this.status = AppealStatus.ESCALATED;
        }
    }

    /**
     * Закрывает обращение.
     */
    public void close() {
        this.status = AppealStatus.CLOSED;
        this.closedAt = LocalDateTime.now();
    }

    // Getters
    public Long getId() { return id; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public String getContact() { return contact; }
    public boolean isAnonymous() { return isAnonymous; }
    public AppealStatus getStatus() { return status; }
    public void setStatus(AppealStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getClosedAt() { return closedAt; }
    public LocalDateTime getResponseDeadline() { return responseDeadline; }
    public void setResponseDeadline(LocalDateTime deadline) { this.responseDeadline = deadline; }

    public String getFormattedCreatedAt() {
        return createdAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    public String getFormattedDeadline() {
        return responseDeadline.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    @Override
    public String toString() {
        return String.format("Appeal{id=%d, text='%s', status=%s, deadline=%s}",
                id, text.length() > 30 ? text.substring(0, 27) + "..." : text,
                status, getFormattedDeadline());
    }
}