package com.example.minishopmanager

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class CartActivity : AppCompatActivity() {

    private lateinit var db: DBHelper
    private lateinit var adapter: CartAdapter
    private lateinit var tvTotal: TextView
    private lateinit var tvEmptyCart: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        db = DBHelper(this)
        tvTotal = findViewById(R.id.tvTotal)
        tvEmptyCart = findViewById(R.id.tvEmptyCart)
        val rv = findViewById<RecyclerView>(R.id.rvCart)

        adapter = CartAdapter(
            db.getCart(),
            onPlus = { db.changeQuantity(it.id, +1); refresh() },
            onMinus = { db.changeQuantity(it.id, -1); refresh() },
            onDelete = { db.removeItem(it.id); refresh() }
        )
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        findViewById<Button>(R.id.btnClear).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Vider le panier ?")
                .setMessage("Tous les produits seront supprimés.")
                .setPositiveButton("Oui") { _, _ -> db.clearCart(); refresh() }
                .setNegativeButton("Annuler", null)
                .show()
        }

        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }

        refresh()
    }

    private fun refresh() {
        val items = db.getCart()
        adapter.update(items)
        val total = items.sumOf { it.prix * it.quantite }
        tvTotal.text = "Total : $total DT"
        tvEmptyCart.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
    }
}