package com.example.danumburos.CustomClass;

public class Order {
    private String order_id;
    private int item_1;
    private int item_2;
    private int item_3;
    private long total_items;
    private String total_price;
    private String name;
    private String address;
    private String contact_number;
    private String date;
    private String mop;
    private String status;
    public Order() {
    }

    public Order(String order_id, int item_1, int item_2, int item_3, long total_items, String total_price,
                 String name, String address, String contact_number, String date, String mop, String status) {
        this.order_id = order_id;
        this.item_1 = item_1;
        this.item_2 = item_2;
        this.item_3 = item_3;
        this.total_items = total_items;
        this.total_price = total_price;
        this.name = name;
        this.address = address;
        this.contact_number = contact_number;
        this.date = date;
        this.mop = mop;
        this.status = status;
    }

    public String getOrder_id() { return order_id; }
    public void setOrder_id(String order_id) { this.order_id = order_id; }

    public int getItem_1() { return item_1; }
    public void setItem_1(int item_1) { this.item_1 = item_1; }

    public int getItem_2() { return item_2; }
    public void setItem_2(int item_2) { this.item_2 = item_2; }

    public int getItem_3() { return item_3; }
    public void setItem_3(int item_3) { this.item_3 = item_3; }

    public long getTotal_items() { return total_items; }
    public void setTotal_items(long total_items) { this.total_items = total_items; }

    public String getTotal_price() { return total_price; }
    public void setTotal_price(String total_price) { this.total_price = total_price; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getContact_number() { return contact_number; }
    public void setContact_number(String contact_number) { this.contact_number = contact_number; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getMop() { return mop; }
    public void setMop(String mop) { this.mop = mop; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
