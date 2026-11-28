package com.example.minishopmanager

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

class ProduitAdapter(
    private var items: List<Produit>,
    private val onAdd: (Produit) -> Unit
) : RecyclerView.Adapter<ProduitAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val nom: TextView = v.findViewById(R.id.tvNom)
        val desc: TextView = v.findViewById(R.id.tvDescription)
        val cat: TextView = v.findViewById(R.id.tvCategorie)
        val prix: TextView = v.findViewById(R.id.tvPrix)
        val btn: MaterialButton = v.findViewById(R.id.btnAdd)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_produit, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(h: VH, position: Int) {
        val p = items[position]
        h.nom.text = p.nom
        h.desc.text = p.description
        h.cat.text = p.categorie
        h.prix.text = "${p.prix} DT"
        h.btn.setOnClickListener { onAdd(p) }
    }

    override fun getItemCount() = items.size

    fun update(newItems: List<Produit>) {
        items = newItems
        notifyDataSetChanged()
    }
}