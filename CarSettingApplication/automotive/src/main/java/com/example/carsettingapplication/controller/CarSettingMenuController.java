package com.example.carsettingapplication.controller;

import android.content.Context;
import android.content.res.TypedArray;
import android.content.res.XmlResourceParser;
import android.os.Handler;
import android.os.Looper;
import android.os.Trace;
import android.util.AttributeSet;
import android.util.Log;
import android.util.Xml;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.carsettingapplication.CarSettingApplication;
import com.example.carsettingapplication.R;
import com.example.carsettingapplication.item.SettingItem;
import com.example.carsettingapplication.utils.Watcher;

import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CarSettingMenuController {

    private static final String LOG_TAG = "com.exmaple.carsettingapplicaiton.controller.CarSettingController";

    private final List<SettingItem> mSettingItems;

    private final List<Button> mSettingButtons = new ArrayList<>();

    private final Map<Button,SettingItem> map = new HashMap<>();


    private final Handler mUiHandler;

    private SettingItem mActiveItem = null;

    private Context mContext;

    private FragmentManager mFragmentManager;

    private List<Watcher> mWatchers;

    private View.OnClickListener mOnClickListener = v -> {
        Button button = (Button) v;
        SettingItem item = map.get(button);
        if(item.equals(mActiveItem)) return;
        SettingItem preItem = mActiveItem;
        mActiveItem = item;
        mWatchers.stream().filter((watcher -> {
            watcher.notified();
            if(watcher.getTTL() == 0) return false;
            return true;
        }));
        setVisibleFragment(item, preItem);
    };


    private void setVisibleFragment(SettingItem item, SettingItem preItem){
        Trace.beginSection("trace test");
        String className = item.getFragment();
        Fragment fragment = null;
        if((fragment = mFragmentManager.findFragmentByTag(item.getFragment())) == null) {
            try {
                Class<?> clazz = Class.forName(className);
                fragment = (Fragment) clazz.getDeclaredConstructor().newInstance();

            } catch (IllegalAccessException | ClassNotFoundException
                     | InstantiationException | InvocationTargetException
                     | NoSuchMethodException e) {
                Log.e(LOG_TAG, "error parsing fragment class");
                return;
            }
        }
        Fragment fragmentToRender = fragment;

        mUiHandler.post(()->{
            FragmentTransaction trans = mFragmentManager.beginTransaction();
            if(preItem != null) trans.hide(mFragmentManager.findFragmentByTag(preItem.getFragment()));
            if(!fragmentToRender.isAdded()) trans.add(R.id.setting_fragment_container, fragmentToRender, item.getFragment());
            else trans.show(fragmentToRender);
            trans.commit();
        }
        );
        Trace.endSection();
    }

    public CarSettingMenuController(Context context) {
        mContext = context;
        mFragmentManager = ((AppCompatActivity) context).getSupportFragmentManager();
        mSettingItems = loadSettingItems(context, R.xml.car_setting_items);
        mUiHandler = new Handler(Looper.getMainLooper());
        mWatchers = ((CarSettingApplication) context.getApplicationContext()).getMenuClickWatchers();
        generateSettingButtons();
    }

    private void generateSettingButtons() {
        for(SettingItem item: mSettingItems){
            Button button = new Button(mContext);
            map.put(button,item);
            button.setCompoundDrawablesWithIntrinsicBounds(item.getDisplay(),0,0,0);
            button.setCompoundDrawablePadding(8);
            button.setText(item.getText());
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, // 宽度设置为 match_parent
                    LinearLayout.LayoutParams.WRAP_CONTENT  // 高度设置为 wrap_content
            );
            button.setLayoutParams(params);
            button.setOnClickListener(mOnClickListener);
            mSettingButtons.add(button);
        }
    }

    private List<SettingItem> loadSettingItems(Context context, int carSettingItems) {
        List<SettingItem> items = new ArrayList<>();
        try (XmlResourceParser parser = context.getResources().getXml(carSettingItems)) {
            AttributeSet attrs = Xml.asAttributeSet(parser);
            int type;
            while ((type = parser.next()) != XmlResourceParser.END_DOCUMENT
                    && type != XmlResourceParser.START_TAG) ;
            if (!SettingItem.XML_TAG_SETTING_ITEMS.equals(parser.getName())) {
                throw new RuntimeException("Meta-data does not start with carSettingItems tag");
            }
            int outerDepth = parser.getDepth();
            int rank = 0;
            while ((type = parser.next()) != XmlResourceParser.END_DOCUMENT
                    && (type != XmlResourceParser.END_TAG || parser.getDepth() > outerDepth)) {
                if (type == XmlResourceParser.END_TAG) {
                    continue;
                }
                if (SettingItem.XML_TAG_SETTING_ITEM.equals(parser.getName())) {
                    TypedArray item = context.getResources().obtainAttributes(
                            attrs, R.styleable.carSettingItems_item);
                    items.add(new SettingItem(
                            item.getResourceId(R.styleable.carSettingItems_item_drawableLeft, 0)
                            , item.getResourceId(R.styleable.carSettingItems_item_text, 0),
                            item.getString(R.styleable.carSettingItems_item_fragment)));
                    item.recycle();
                }
            }
        } catch (XmlPullParserException | IOException e) {
            throw new RuntimeException(e);
        }
        return items;
    }

    public void updateState(LinearLayout layout) {
        layout.removeAllViews();
        for (Button button : mSettingButtons)
            layout.addView(button);
    }
}
