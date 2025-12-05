package com.example.carsettingapplication.item;

import android.content.Context;
import android.util.SparseArray;

import com.example.carsettingapplication.R;

public class VolumeItem {

    public static final String XML_TAG_VOLUME_ITEMS = "carVolumeItems";
    public static final String XML_TAG_VOLUME_ITEM = "item";
    private int usage;

    private int rank;
    private int titleId;
    private int iconResId;
    private int muteIconResId;

    public VolumeItem(int usage, int rank, int titleId, int iconResId, int muteIconResId) {
        this.usage = usage;
        this.rank = rank;
        this.titleId = titleId;
        this.iconResId = iconResId;
        this.muteIconResId = muteIconResId;
    }


    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }

    public int getUsage() {
        return usage;
    }

    public void setUsage(int usage) {
        this.usage = usage;
    }

    public int getTitle() {
        return titleId;
    }

    public void setTitle(int titleId) {
        this.titleId = titleId;
    }

    public int getIcon() {
        return iconResId;
    }

    public void setIcon(int iconResId) {
        this.iconResId = iconResId;
    }

    public int getMuteIcon() {
        return muteIconResId;
    }

    public void setMuteIcon(int muteIconResId) {
        this.muteIconResId = muteIconResId;
    }


}
