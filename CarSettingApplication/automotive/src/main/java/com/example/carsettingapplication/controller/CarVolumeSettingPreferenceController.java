package com.example.carsettingapplication.controller;


import android.car.media.CarAudioManager;
import android.car.media.CarVolumeGroupInfo;
import android.content.Context;
import android.content.res.TypedArray;
import android.content.res.XmlResourceParser;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Trace;
import android.util.AttributeSet;
import android.util.SparseArray;
import android.car.media.CarVolumeGroupEvent;
import android.util.Xml;

import androidx.core.content.ContextCompat;
import androidx.preference.Preference;
import androidx.preference.PreferenceGroup;

import com.example.carsettingapplication.R;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;

import com.example.carsettingapplication.CarSettingApplication;
import com.example.carsettingapplication.item.VolumeItem;
import com.example.carsettingapplication.preference.VolumeSeekBarPreference;

import org.xmlpull.v1.XmlPullParserException;

public class CarVolumeSettingPreferenceController {

    private final SparseArray<VolumeItem> mVolumeItems;

    private final List<VolumeSeekBarPreference> mPreferences = new ArrayList<>();

    private final Handler mUiHandler;

    private final Executor mExecutor;

    private static final String VOLUME_GROUP = "VOLUME_GROUP";

    private static final String VOLUME_USAGE = "VOLUME_USAGE";

    private final Context mApplicationContext;

    //监听PreferenceGroup的变化并改变VolumeSeekBarPreference的值
    final CarAudioManager.CarVolumeCallback mCarVolumeCallback = new CarAudioManager.CarVolumeCallback() {
        @Override
        public void onGroupVolumeChanged(int zoneId, int groupId, int flags) {
            updateVolume(zoneId, groupId, CarVolumeGroupEvent.EVENT_TYPE_VOLUME_GAIN_INDEX_CHANGED);
        }

        @Override
        public void onGroupMuteChanged(int zoneId, int groupId, int flags) {
            updateVolume(zoneId, groupId, CarVolumeGroupEvent.EVENT_TYPE_MUTE_CHANGED);
        }

    };

    private void updateVolume(int zoneId, int groupId, int eventType) {
        if(myAudioZoneId() != zoneId)
            return;
        if(carAudioManager() != null){
            CarVolumeGroupInfo groupInfo = carAudioManager().getVolumeGroupInfo(zoneId, groupId);
            if(groupInfo == null) return;
            if(groupInfo.getVolumeGainIndex() == 0){
                if(!groupInfo.isMuted()) {
                    carAudioManager().setVolumeGroupMute(zoneId, groupId, true, 0);
                    eventType |= CarVolumeGroupEvent.EVENT_TYPE_MUTE_CHANGED;
                    groupInfo = carAudioManager().getVolumeGroupInfo(zoneId, groupId);
                }
            }else{
                if(groupInfo.isMuted()) {
                    carAudioManager().setVolumeGroupMute(zoneId, groupId, false, 0);
                    eventType |= CarVolumeGroupEvent.EVENT_TYPE_MUTE_CHANGED;
                    groupInfo = carAudioManager().getVolumeGroupInfo(zoneId, groupId);
                }
            }
            updateVolumePreference(groupInfo, eventType);
        }
    }

    private void updateVolumePreference(CarVolumeGroupInfo groupInfo, int eventType) {
        for(VolumeSeekBarPreference preference: mPreferences){
            if(preference.getExtras().getInt(VOLUME_GROUP) == groupInfo.getId()){
                mUiHandler.post(()->{
                    if((eventType & CarVolumeGroupEvent.EVENT_TYPE_VOLUME_GAIN_INDEX_CHANGED) != 0){
                        preference.setValue(groupInfo.getVolumeGainIndex());
                    }
                    if((eventType & CarVolumeGroupEvent.EVENT_TYPE_VOLUME_MAX_INDEX_CHANGED) != 0){
                        preference.setMax(groupInfo.getMaxVolumeGainIndex());
                    }
                    if((eventType & CarVolumeGroupEvent.EVENT_TYPE_VOLUME_MIN_INDEX_CHANGED) != 0){
                        preference.setMin(groupInfo.getMinVolumeGainIndex());
                    }
                    if((eventType & CarVolumeGroupEvent.EVENT_TYPE_MUTE_CHANGED) != 0){
                        preference.setMuted(groupInfo.isMuted());
                    }
                }
                );
            }
        }
    }

    public CarVolumeSettingPreferenceController(Context context) {
        mVolumeItems = loadAudioUsageItems(context, R.xml.car_volume_items);
        mApplicationContext = context.getApplicationContext();
        mUiHandler = new Handler(Looper.getMainLooper());
        mExecutor = context.getMainExecutor();
        generateVolumeSeekBarPreferences();
        carAudioManager().registerCarVolumeCallback(mCarVolumeCallback);
    }

    private SparseArray<VolumeItem> loadAudioUsageItems(Context context, int carVolumeItems) {
        SparseArray<VolumeItem> items = new SparseArray<>();
        try (XmlResourceParser parser = context.getResources().getXml(carVolumeItems)) {
            AttributeSet attrs = Xml.asAttributeSet(parser);
            int type;
            // Traverse to the first start tag.
            while ((type = parser.next()) != XmlResourceParser.END_DOCUMENT
                    && type != XmlResourceParser.START_TAG) {
                continue;
            }

            if (!VolumeItem.XML_TAG_VOLUME_ITEMS.equals(parser.getName())) {
                throw new RuntimeException("Meta-data does not start with carVolumeItems tag");
            }
            int outerDepth = parser.getDepth();
            int rank = 0;
            while ((type = parser.next()) != XmlResourceParser.END_DOCUMENT
                    && (type != XmlResourceParser.END_TAG || parser.getDepth() > outerDepth)) {
                if (type == XmlResourceParser.END_TAG) {
                    continue;
                }
                if (VolumeItem.XML_TAG_VOLUME_ITEM.equals(parser.getName())) {
                    TypedArray item = context.getResources().obtainAttributes(
                            attrs, R.styleable.carVolumeItems_item);
                    int usage = item.getInt(R.styleable.carVolumeItems_item_usage, -1);
                    if (usage >= 0) {
                        items.put(usage, new VolumeItem(
                                usage, rank,
                                item.getResourceId(R.styleable.carVolumeItems_item_titleText, 0),
                                item.getResourceId(R.styleable.carVolumeItems_item_icon, 0),
                                item.getResourceId(R.styleable.carVolumeItems_item_muteIcon, 0)));
                        rank++;
                    }
                    item.recycle();
                }
            }
        } catch (XmlPullParserException |IOException e) {
            throw new RuntimeException(e);
        }
        return items;
    }

    private void generateVolumeSeekBarPreferences() {
        int zoneId = myAudioZoneId();
        int volumeGroupCount = carAudioManager().getVolumeGroupCount(zoneId);

        for(int i = 0; i < volumeGroupCount; i++){
            VolumeItem volumeItem = getVolumeItemFromUsage(carAudioManager().getUsagesForVolumeGroupId(zoneId, i));
            VolumeSeekBarPreference volumeSeekBarPreference = createVolumeSeekBarPreference(i, volumeItem);
            if(volumeSeekBarPreference != null)
                mPreferences.add(volumeSeekBarPreference);
        }
    }

    private VolumeSeekBarPreference createVolumeSeekBarPreference(int groupId, VolumeItem item) {
        if(item == null) return null;
        Context context = getContext();
        String title = context.getString(item.getTitle());
        Drawable muteIcon = ContextCompat.getDrawable(context, item.getMuteIcon());
        Drawable unmuteIcon = ContextCompat.getDrawable(context, item.getIcon());
        VolumeSeekBarPreference preference = new VolumeSeekBarPreference(context, title, muteIcon, unmuteIcon);


        int zoneId = myAudioZoneId();
        CarAudioManager carAudioManager = carAudioManager();

        //设置当前preference
        if(carAudioManager != null){
            preference.setValue(carAudioManager.getGroupVolume(zoneId, groupId));
            preference.setMin(carAudioManager.getGroupMinVolume(zoneId, groupId));
            preference.setMax(carAudioManager.getGroupMaxVolume(zoneId, groupId));
            preference.setMuted(carAudioManager.isVolumeGroupMuted(zoneId, groupId));
        }
        preference.setUpdatesContinuously(true);
        preference.setShowSeekBarValue(false);

        Bundle bundle = preference.getExtras();
        bundle.putInt(VOLUME_GROUP, groupId);
        bundle.putInt(VOLUME_USAGE, item.getUsage());


        //根据VolumeSeekBarPreference的值设置PreferenceGroup的值
        preference.setOnPreferenceChangeListener((newPreference, newValue)->{
            VolumeSeekBarPreference pref = (VolumeSeekBarPreference) newPreference;
            int group = preference.getExtras().getInt(VOLUME_GROUP);
            int usage = preference.getExtras().getInt(VOLUME_USAGE);

            int newVolume = (Integer) newValue;
            setGroupVolume(group, newVolume);

            if(newVolume == 0 && ! pref.isMuted()){
                mUiHandler.post(()->{
                    pref.setMuted(true);
                });
            }
            if(newVolume > 0 && pref.isMuted()){
                mUiHandler.post(()->{
                    pref.setMuted(false);
                });
            }
            return true;
        });
        return preference;
    };

    private void setGroupVolume(int group, int newValue) {
        CarAudioManager carAudioManager = carAudioManager();
        if(carAudioManager != null){
            carAudioManager.setGroupVolume(myAudioZoneId(), group, newValue, 0);
            carAudioManager.setVolumeGroupMute(myAudioZoneId(), group, newValue == 0, 0);
        }
    }

    private VolumeItem getVolumeItemFromUsage(int[] usages){
        int rank = Integer.MAX_VALUE;
        VolumeItem res = null;
        for(int usage: usages){
            VolumeItem volumeItem = mVolumeItems.get(usage);
            if(volumeItem !=null && volumeItem.getRank() < rank){
                rank = volumeItem.getRank();
                res = volumeItem;
            }
        }
        return res;
    }

    public void updateState(PreferenceGroup preferenceGroup) {
        preferenceGroup.removeAll();
        for(Preference preference: mPreferences)
            preferenceGroup.addPreference(preference);
    }

    private CarAudioManager carAudioManager(){
        return ((CarSettingApplication) getContext()).getCarAudioManager();
    }

    private int myAudioZoneId(){
        return ((CarSettingApplication) getContext()).getMyAudioZoneId();
    }

    public Context getContext(){
        return mApplicationContext;
    }
}