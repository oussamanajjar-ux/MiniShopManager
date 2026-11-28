package com.example.minishopmanager

data class Produit(
    val nom: String,
    val prix: Int,
    val categorie: String,
    val description: String
)

data class CartItem(
    val id: Int,
    val nom: String,
    val prix: Int,
    val quantite: Int
)