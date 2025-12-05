package com.example.carsettingapplication.preference;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;

import androidx.preference.SeekBarPreference;

import com.example.carsettingapplication.R;

public class VolumeSeekBarPreference extends SeekBarPreference {
    private Drawable mMutedIcon;
    private Drawable mUnMutedIcon;
    private boolean mIsMuted = false;

    public VolumeSeekBarPreference(Context context, String title, Drawable muteIcon, Drawable unmuteIcon){
        super(context);
        setLayoutResource(R.layout.volume_seekbar_preference);
        setTitle(title);
        mMutedIcon = muteIcon;
        mUnMutedIcon = unmuteIcon;
    }

    void setUnMutedIcon(Drawable unMutedIcon) {
        mUnMutedIcon = unMutedIcon;
        if (mIsMuted) {
            return;
        }
        setIcon(unMutedIcon);
    }

    public Drawable getMutedIcon() {
        return mMutedIcon;
    }

    public void setMutedIcon(Drawable mutedIcon) {
        mMutedIcon = mutedIcon;
        if (!mIsMuted) {
            return;
        }
        setIcon(mutedIcon);
    }

    public void setMuted(boolean isMuted) {
        mIsMuted = isMuted;
        if (isMuted) {
            setIcon(mMutedIcon);
        } else {
            setIcon(mUnMutedIcon);
        }
    }

    public boolean isMuted() {
        return mIsMuted;
    }
}
