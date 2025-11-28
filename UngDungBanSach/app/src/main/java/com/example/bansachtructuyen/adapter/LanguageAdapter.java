package com.example.bansachtructuyen.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.bansachtructuyen.R;

public class LanguageAdapter extends BaseAdapter {
    private final Context context;
    private final String[] languages;
    private final int[] flags;

    public LanguageAdapter(Context context, String[] languages, int[] flags) {
        this.context = context;
        this.languages = languages;
        this.flags = flags;
    }

    @Override
    public int getCount() {
        return languages.length;
    }

    @Override
    public Object getItem(int position) {
        return languages[position];
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        return createView(position, convertView, parent);
    }

    @Override
    public View getDropDownView(int position, View convertView, ViewGroup parent) {
        return createView(position, convertView, parent);
    }

    private View createView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_language, parent, false);
        }
        ImageView ivFlag = convertView.findViewById(R.id.ivFlag);
        TextView tvLanguage = convertView.findViewById(R.id.tvLanguage);

        ivFlag.setImageResource(flags[position]);
        tvLanguage.setText(languages[position]);

        return convertView;
    }
}

