package com.example.inventarasit

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "inventar.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_PRODUSE = "produse"
        const val COLUMN_COD_MARFA = "cod_marfa"
        const val COLUMN_NUME = "nume"
        const val COLUMN_LOCATIE = "locatie"
        const val COLUMN_COD_BARE = "cod_bare"
        const val COLUMN_UM = "um"
        const val COLUMN_STOC_SCAN = "stoc_scan"
        const val COLUMN_STOC_INIT = "stoc_init"
        const val COLUMN_DATA_PRODUS = "data_produs"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTableQuery = """
            CREATE TABLE $TABLE_PRODUSE (
                $COLUMN_COD_BARE TEXT PRIMARY KEY,
                $COLUMN_COD_MARFA TEXT,
                $COLUMN_NUME TEXT,
                $COLUMN_LOCATIE TEXT,
                $COLUMN_UM TEXT,
                $COLUMN_STOC_SCAN REAL,
                $COLUMN_STOC_INIT REAL,
                $COLUMN_DATA_PRODUS TEXT
            )
        """.trimIndent()
        db.execSQL(createTableQuery)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PRODUSE")
        onCreate(db)
    }

    fun salveazaToateProdusele(produse: List<Produs>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete(TABLE_PRODUSE, null, null)

            val statement = db.compileStatement(
                """
                INSERT OR REPLACE INTO $TABLE_PRODUSE 
                ($COLUMN_COD_BARE, $COLUMN_COD_MARFA, $COLUMN_NUME, $COLUMN_LOCATIE, $COLUMN_UM, $COLUMN_STOC_SCAN, $COLUMN_STOC_INIT, $COLUMN_DATA_PRODUS) 
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """.trimIndent()
            )

            for (p in produse) {
                statement.clearBindings()
                statement.bindString(1, p.codBare)
                statement.bindString(2, p.codMarfa)
                statement.bindString(3, p.nume)
                statement.bindString(4, p.locatie)
                statement.bindString(5, p.um)
                statement.bindDouble(6, p.stocScan)
                statement.bindDouble(7, p.stocInit)
                if (p.dataProdus != null) {
                    statement.bindString(8, p.dataProdus)
                } else {
                    statement.bindNull(8)
                }
                statement.executeInsert()
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun incarcaToateProdusele(): List<Produs> {
        val produse = mutableListOf<Produs>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_PRODUSE", null)

        cursor.use { c ->
            val idxCodBare = c.getColumnIndex(COLUMN_COD_BARE)
            val idxCodMarfa = c.getColumnIndex(COLUMN_COD_MARFA)
            val idxNume = c.getColumnIndex(COLUMN_NUME)
            val idxLocatie = c.getColumnIndex(COLUMN_LOCATIE)
            val idxUm = c.getColumnIndex(COLUMN_UM)
            val idxStocScan = c.getColumnIndex(COLUMN_STOC_SCAN)
            val idxStocInit = c.getColumnIndex(COLUMN_STOC_INIT)
            val idxDataProdus = c.getColumnIndex(COLUMN_DATA_PRODUS)

            while (c.moveToNext()) {
                val dataProdusVal = if (idxDataProdus != -1 && !c.isNull(idxDataProdus)) c.getString(idxDataProdus) else null
                produse.add(
                    Produs(
                        codBare = if (idxCodBare != -1) c.getString(idxCodBare) else "",
                        codMarfa = if (idxCodMarfa != -1) c.getString(idxCodMarfa) else "",
                        nume = if (idxNume != -1) c.getString(idxNume) else "",
                        locatie = if (idxLocatie != -1) c.getString(idxLocatie) else "",
                        um = if (idxUm != -1) c.getString(idxUm) else "",
                        stocScan = if (idxStocScan != -1) c.getDouble(idxStocScan) else 0.0,
                        stocInit = if (idxStocInit != -1) c.getDouble(idxStocInit) else 0.0,
                        dataProdus = dataProdusVal
                    )
                )
            }
        }
        return produse
    }

    fun actualizeazaStoc(codBare: String, noulStocScan: Double) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_STOC_SCAN, noulStocScan)
        }
        db.update(TABLE_PRODUSE, values, "$COLUMN_COD_BARE = ?", arrayOf(codBare))
    }

    fun adaugaStoc(codBare: String, cantitateAdaugata: Double) {
        val db = writableDatabase
        db.execSQL(
            "UPDATE $TABLE_PRODUSE SET $COLUMN_STOC_SCAN = $COLUMN_STOC_SCAN + ? WHERE $COLUMN_COD_BARE = ?",
            arrayOf<Any>(cantitateAdaugata, codBare)
        )
    }

    fun existaProduse(): Boolean {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE_PRODUSE", null)
        var count = 0
        cursor.use {
            if (it.moveToFirst()) {
                count = it.getInt(0)
            }
        }
        return count > 0
    }

    fun stergeToateProdusele() {
        val db = writableDatabase
        db.delete(TABLE_PRODUSE, null, null)
    }
}
