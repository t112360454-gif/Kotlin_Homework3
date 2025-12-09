package com.example.lab8_java_improved;

// 設計新的類別定義聯絡人的資料結構
public class Contact {

    // 姓名
    private final String name;
    // 電話
    private final String phone;

    public Contact(String name, String phone) {
        this.name  = name;
        this.phone = phone;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }
}

