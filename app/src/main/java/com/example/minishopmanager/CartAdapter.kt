package com.example.minishopmanager

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CartAdapter(
    private var items: List<CartItem>,
    private val onPlus: (CartItem) -> Unit,
    private val onMinus: (CartItem) -> Unit,
    private val onDelete: (CartItem) -> Unit
) : RecyclerView.Adapter<CartAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val nom: TextView = v.findViewById(R.id.tvCartNom)
        val prix: TextView = v.findViewById(R.id.tvCartPrix)
        val qty: TextView = v.findViewById(R.id.tvQty)
        val plus: Button = v.findViewById(R.id.btnPlus)
        val minus: Button = v.findViewById(R.id.btnMinus)
        val delete: ImageButton = v.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_cart, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(h: VH, position: Int) {
        val item = items[position]
        h.nom.text = item.nom
        h.prix.text = "${item.prix} DT x ${item.quantite} = ${item.prix * item.quantite} DT"
        h.qty.text = item.quantite.toString()
        h.plus.setOnClickListener { onPlus(item) }
        h.minus.setOnClickListener { onMinus(item) }
        h.delete.setOnClickListener { onDelete(item) }
    }

    override fun getItemCount() = items.size

    fun update(newItems: List<CartItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}