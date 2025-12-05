package com.example.carsettingapplication.item;

public class SettingItem {
    public static final String XML_TAG_SETTING_ITEMS = "carSettingItems";

    public static final String XML_TAG_SETTING_ITEM = "item";

    private int display;

    private int text;

    private String fragment;

    public SettingItem(int display, int text, String fragment) {
        this.display = display;
        this.text = text;
        this.fragment = fragment;
    }

    public int getText() {
        return text;
    }

    public void setText(int text) {
        this.text = text;
    }

    public String getFragment() {
        return fragment;
    }

    public void setFragment(String fragment) {
        this.fragment = fragment;
    }

    public int getDisplay() {
        return display;
    }

    public void setDisplay(int display) {
        this.display = display;
    }
}
