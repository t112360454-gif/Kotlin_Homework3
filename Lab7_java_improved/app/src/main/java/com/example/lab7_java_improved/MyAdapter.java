package com.example.lab7_java_improved;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.LayoutRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

public class MyAdapter extends ArrayAdapter<Item> {

    private final List<Item> data;
    private final int layoutResId;

    public MyAdapter(@NonNull Context context,
                     @NonNull List<Item> data,
                     @LayoutRes int layoutResId) {
        super(context, layoutResId, data);
        this.data = data;
        this.layoutResId = layoutResId;
    }

    @NonNull
    @Override
    public View getView(int position,
                        @Nullable View convertView,
                        @NonNull ViewGroup parent) {

        ViewHolder holder;
        View view;

        if (convertView == null) {
            view = LayoutInflater.from(getContext())
                    .inflate(layoutResId, parent, false);
            holder = new ViewHolder(
                    (ImageView) view.findViewById(R.id.imgPhoto),
                    (TextView) view.findViewById(R.id.tvMsg)
            );
            view.setTag(holder);
        } else {
            view = convertView;
            holder = (ViewHolder) view.getTag();
        }

        Item item = data.get(position);

        // 設定圖片
        holder.imgPhoto.setImageResource(item.getPhoto());

        // 垂直版只顯示名稱；水平版顯示名稱＋價格
        if (layoutResId == R.layout.adapter_vertical) {
            holder.tvMsg.setText(item.getName());
        } else {
            String text = item.getName() + ": " + item.getPrice() + "元";
            holder.tvMsg.setText(text);
        }

        return view;
    }

    // ViewHolder 減少每次 findViewById 的成本
    private static class ViewHolder {
        final ImageView imgPhoto;
        final TextView tvMsg;

        ViewHolder(ImageView imgPhoto, TextView tvMsg) {
            this.imgPhoto = imgPhoto;
            this.tvMsg = tvMsg;
        }
    }
}
