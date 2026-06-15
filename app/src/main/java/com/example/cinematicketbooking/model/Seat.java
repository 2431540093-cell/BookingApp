package com.example.cinematicketbooking.model;

/**
 * Model Seat - đại diện cho một ghế trong rạp
 */
public class Seat {
    private String label;       // Nhãn ghế (vd: "A1", "F5")
    private boolean isSelected; // User đang chọn
    private boolean isReserved; // Đã có người đặt
    private boolean isVip;      // Ghế VIP (hàng F, G, H)

    public Seat(String label, boolean isReserved, boolean isVip) {
        this.label = label;
        this.isSelected = false;
        this.isReserved = isReserved;
        this.isVip = isVip;
    }

    public String getLabel() { return label; }
    public boolean isSelected() { return isSelected; }
    public boolean isReserved() { return isReserved; }
    public boolean isVip() { return isVip; }

    public void setSelected(boolean selected) {
        this.isSelected = selected;
    }
}