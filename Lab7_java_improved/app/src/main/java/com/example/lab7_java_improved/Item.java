package com.example.lab7_java_improved;

// 設計新的類別定義水果的資料結構
public class Item {

    // 圖片
    private final int photo;
    // 名稱
    private final String name;
    // 價格
    private final int price;

    public Item(int photo, String name, int price) {
        this.photo = photo;
        this.name = name;
        this.price = price;
    }

    public int getPhoto() {
        return photo;
    }

    public String getName() {
        return name;
    }

    public int getPrice() {
        return price;
    }
}

