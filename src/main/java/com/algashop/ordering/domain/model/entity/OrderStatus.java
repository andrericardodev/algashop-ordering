package com.algashop.ordering.domain.model.entity;

public enum OrderStatus {
    DRAFT,
    PLACED,
    PAID,
    READY,
    CANCELED;

    public boolean canChangeTo(OrderStatus newStatus) {
        return switch (this) {
            case DRAFT -> newStatus == PLACED || newStatus == CANCELED;
            case PLACED -> newStatus == PAID || newStatus == CANCELED;
            case PAID -> newStatus == READY || newStatus == CANCELED;
            case READY -> newStatus == CANCELED;
            case CANCELED -> false;
        };
    }
}
