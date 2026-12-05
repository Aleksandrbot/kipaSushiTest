package com.kipasushi.util;

public enum OrderStatus {
    НОВЫЙ(1),
    ПРИНЯТ(2),
    ГОТОВИТСЯ(3),
    В_ДОСТАВКЕ(4),
    ВЫПОЛНЕН(5),
    ОТМЕНЕН(6);

    private final int order;

    OrderStatus(int order) {
        this.order = order;
    }

    public int getOrder() {
        return order;
    }
}