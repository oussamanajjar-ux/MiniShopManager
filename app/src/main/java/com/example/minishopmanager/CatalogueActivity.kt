package com.example.minishopmanager

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText
import org.json.JSONObject

class CatalogueActivity : AppCompatActivity() {

    private lateinit var db: DBHelper
    private lateinit var adapter: ProduitAdapter
    private lateinit var etSearch: TextInputEditText
    private lateinit var tvEmpty: TextView
    private lateinit var btnCart: MaterialButton

    private var tousLesProduits: List<Produit> = emptyList()
    private var categorieChoisie = "Tous"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_catalogue)

        db = DBHelper(this)
        etSearch = findViewById(R.id.etSearch)
        tvEmpty = findViewById(R.id.tvEmpty)
        btnCart = findViewById(R.id.btnCart)
        val tvWelcome = findViewById<TextView>(R.id.tvWelcome)
        val btnLogout = findViewById<MaterialButton>(R.id.btnLogout)
        val rv = findViewById<RecyclerView>(R.id.rvProduits)
        val chipGroup = findViewById<ChipGroup>(R.id.chipGroup)

        // Welcome message
        val user = intent.getStringExtra("USER").orEmpty()
        tvWelcome.text = if (user.isBlank()) "Bienvenue 👋" else "Bonjour, $user 👋"

        // Load products from JSON
        tousLesProduits = lireProduitsDepuisJSON()

        // RecyclerView
        adapter = ProduitAdapter(tousLesProduits) { produit ->
            db.addToCart(produit)
            Toast.makeText(this, "${produit.nom} ajouté au panier", Toast.LENGTH_SHORT).show()
            updateCartButton()
        }
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        // Category chips (generated from the JSON)
        val categories = listOf("Tous") + tousLesProduits.map { it.categorie }.distinct()
        categories.forEachIndexed { index, cat ->
            val chip = Chip(this).apply {
                text = cat
                isCheckable = true
                id = View.generateViewId()
                isChecked = index == 0
            }
            chipGroup.addView(chip)
        }
        chipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            if (checkedIds.isNotEmpty()) {
                categorieChoisie = group.findViewById<Chip>(checkedIds[0]).text.toString()
                appliquerFiltres()
            }
        }

        // Live search
        etSearch.addTextChangedListener(object : android.text.TextWatcher {
            override fun afterTextChanged(s: android.text.Editable?) = appliquerFiltres()
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
        })

        btnCart.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        btnLogout.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        updateCartButton()
    }

    private fun updateCartButton() {
        btnCart.text = "Voir le panier (${db.cartCount()})"
    }

    private fun appliquerFiltres() {
        val q = etSearch.text.toString().trim().lowercase()
        val filtres = tousLesProduits.filter {
            (categorieChoisie == "Tous" || it.categorie == categorieChoisie) &&
                    it.nom.lowercase().contains(q)
        }
        adapter.update(filtres)
        tvEmpty.visibility = if (filtres.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun lireProduitsDepuisJSON(): List<Produit> {
        val liste = ArrayList<Produit>()
        val json = assets.open("produits.json").bufferedReader().use { it.readText() }
        val array = JSONObject(json).getJSONArray("produits")
        for (i in 0 until array.length()) {
            val p = array.getJSONObject(i)
            liste.add(
                Produit(
                    p.getString("nom"),
                    p.getInt("prix"),
                    p.getString("categorie"),
                    p.getString("description")
                )
            )
        }
        return liste
    }
}