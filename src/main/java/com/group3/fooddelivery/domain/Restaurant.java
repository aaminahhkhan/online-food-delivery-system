package com.group3.fooddelivery.domain;

import java.util.ArrayList;
import java.util.List;

public class Restaurant {
    private final String name;
    private final List<MenuItem> menu = new ArrayList<>();

    public Restaurant(String name) { this.name = name; }
    public String getName() { return name; }
    public void addItem(MenuItem item) { menu.add(item); }
    public List<MenuItem> getMenu() { return List.copyOf(menu); }
}
