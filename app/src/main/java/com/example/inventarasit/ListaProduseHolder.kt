package com.example.inventarasit

import android.content.Context

object ListaProduseHolder {
    var listaProduse: List<Produs> = emptyList()
    var isModified: Boolean = false

    fun obtineProduse(context: Context): List<Produs> {
        if (listaProduse.isEmpty()) {
            val dbHelper = DatabaseHelper(context)
            listaProduse = dbHelper.incarcaToateProdusele()
        }
        return listaProduse
    }

    fun salveazaImport(context: Context, produse: List<Produs>) {
        listaProduse = produse
        isModified = false
        val dbHelper = DatabaseHelper(context)
        dbHelper.salveazaToateProdusele(produse)
    }

    fun adaugaStoc(context: Context, codBare: String, cantitate: Double) {
        val produs = listaProduse.find { it.codBare == codBare }
        if (produs != null) {
            produs.stocScan += cantitate
            isModified = true
            val dbHelper = DatabaseHelper(context)
            dbHelper.actualizeazaStoc(codBare, produs.stocScan)
        }
    }

    fun seteazaStoc(context: Context, codBare: String, stocNou: Double) {
        val produs = listaProduse.find { it.codBare == codBare }
        if (produs != null) {
            produs.stocScan = stocNou
            isModified = true
            val dbHelper = DatabaseHelper(context)
            dbHelper.actualizeazaStoc(codBare, stocNou)
        }
    }
}
