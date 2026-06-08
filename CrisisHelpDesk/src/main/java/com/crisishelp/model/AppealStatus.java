package com.crisishelp.model;

public enum AppealStatus {
    ORDINARY,    // Обычное, срок 24 часа
    CRITICAL,    // Критическое, срок 1 час
    IN_PROGRESS, // В работе
    ESCALATED,   // Эскалировано (просрочка >24ч)
    CLOSED       // Закрыто
}