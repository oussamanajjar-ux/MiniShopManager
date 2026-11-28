package com.example.minishopmanager

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DBHelper(context: Context) : SQLiteOpenHelper(context, "shop.db", null, 2) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE panier(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nom TEXT,
                prix INTEGER,
                quantite INTEGER DEFAULT 1
            )
        """)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS panier")
        onCreate(db)
    }

    // Add a product, or increase its quantity if already in the cart
    fun addToCart(p: Produit) {
        val db = writableDatabase
        val c = db.rawQuery("SELECT id FROM panier WHERE nom = ?", arrayOf(p.nom))
        if (c.moveToFirst()) {
            db.execSQL("UPDATE panier SET quantite = quantite + 1 WHERE id = ?", arrayOf(c.getInt(0)))
        } else {
            val values = ContentValues().apply {
                put("nom", p.nom)
                put("prix", p.prix)
                put("quantite", 1)
            }
            db.insert("panier", null, values)
        }
        c.close()
    }

    fun getCart(): List<CartItem> {
        val list = ArrayList<CartItem>()
        val c = readableDatabase.rawQuery("SELECT id, nom, prix, quantite FROM panier", null)
        while (c.moveToNext()) {
            list.add(CartItem(c.getInt(0), c.getString(1), c.getInt(2), c.getInt(3)))
        }
        c.close()
        return list
    }

    // delta = +1 or -1 ; item is deleted when quantity reaches 0
    fun changeQuantity(id: Int, delta: Int) {
        val db = writableDatabase
        db.execSQL("UPDATE panier SET quantite = quantite + ? WHERE id = ?", arrayOf(delta, id))
        db.execSQL("DELETE FROM panier WHERE quantite <= 0")
    }

    fun removeItem(id: Int) {
        writableDatabase.delete("panier", "id = ?", arrayOf(id.toString()))
    }

    fun clearCart() {
        writableDatabase.delete("panier", null, null)
    }

    fun cartCount(): Int {
        val c = readableDatabase.rawQuery("SELECT COALESCE(SUM(quantite), 0) FROM panier", null)
        c.moveToFirst()
        val n = c.getInt(0)
        c.close()
        return n
    }
}