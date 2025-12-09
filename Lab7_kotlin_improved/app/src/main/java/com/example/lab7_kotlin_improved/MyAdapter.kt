package com.example.lab7_kotlin_improved

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.LayoutRes

class MyAdapter(
    context: Context,
    private val data: List<Item>,
    @LayoutRes private val layoutResId: Int
) : ArrayAdapter<Item>(context, layoutResId, data) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val holder: ViewHolder
        val view: View

        if (convertView == null) {
            // 第一次建立 View
            view = LayoutInflater.from(context).inflate(layoutResId, parent, false)
            holder = ViewHolder(
                imgPhoto = view.findViewById(R.id.imgPhoto),
                tvMsg = view.findViewById(R.id.tvMsg)
            )
            view.tag = holder
        } else {
            // 直接重用舊的 View
            view = convertView
            holder = view.tag as ViewHolder
        }

        val item = data[position]

        // 設定圖片
        holder.imgPhoto.setImageResource(item.photo)

        // 垂直版只顯示名稱；水平版顯示名稱＋價格
        holder.tvMsg.text = if (layoutResId == R.layout.adapter_vertical) {
            item.name
        } else {
            "${item.name}: ${item.price}元"
        }

        return view
    }

    // ViewHolder 減少每次 getView 都 findViewById 的成本
    private data class ViewHolder(
        val imgPhoto: ImageView,
        val tvMsg: TextView
    )
}
