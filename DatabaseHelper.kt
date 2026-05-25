package com.example.crudmahasiswasqlite

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "MahasiswaDB"
        private const val DATABASE_VERSION = 2 // Incremented version to apply table changes
        private const val TABLE_NAME = "mahasiswa"
        private const val COLUMN_ID = "id"
        private const val COLUMN_NAMA = "nama"
        private const val COLUMN_NIM = "nim"
        private const val COLUMN_PRODI = "prodi"
        private const val COLUMN_EMAIL = "email"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createTable = ("CREATE TABLE " + TABLE_NAME + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_NAMA + " TEXT,"
                + COLUMN_NIM + " TEXT,"
                + COLUMN_PRODI + " TEXT,"
                + COLUMN_EMAIL + " TEXT" + ")")
        db?.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    fun insertMahasiswa(mahasiswa: Mahasiswa): Long {
        val db = this.writableDatabase
        val contentValues = ContentValues()
        contentValues.put(COLUMN_NAMA, mahasiswa.nama)
        contentValues.put(COLUMN_NIM, mahasiswa.nim)
        contentValues.put(COLUMN_PRODI, mahasiswa.prodi)
        contentValues.put(COLUMN_EMAIL, mahasiswa.email)
        val success = db.insert(TABLE_NAME, null, contentValues)
        db.close()
        return success
    }

    fun getAllMahasiswa(): List<Mahasiswa> {
        val list = mutableListOf<Mahasiswa>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_NAME", null)
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID))
                val nama = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAMA))
                val nim = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NIM))
                val prodi = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODI))
                val email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL))
                list.add(Mahasiswa(id, nama, nim, prodi, email))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return list
    }

    fun updateMahasiswa(mahasiswa: Mahasiswa): Int {
        val db = this.writableDatabase
        val contentValues = ContentValues()
        contentValues.put(COLUMN_NAMA, mahasiswa.nama)
        contentValues.put(COLUMN_NIM, mahasiswa.nim)
        contentValues.put(COLUMN_PRODI, mahasiswa.prodi)
        contentValues.put(COLUMN_EMAIL, mahasiswa.email)
        val success = db.update(TABLE_NAME, contentValues, "$COLUMN_ID=?", arrayOf(mahasiswa.id.toString()))
        db.close()
        return success
    }

    fun deleteMahasiswa(id: Int): Int {
        val db = this.writableDatabase
        val success = db.delete(TABLE_NAME, "$COLUMN_ID=?", arrayOf(id.toString()))
        db.close()
        return success
    }

    fun isNimExists(nim: String, excludeId: Int? = null): Boolean {
        val db = this.readableDatabase
        val query = if (excludeId != null) {
            "SELECT * FROM $TABLE_NAME WHERE $COLUMN_NIM=? AND $COLUMN_ID!=?"
        } else {
            "SELECT * FROM $TABLE_NAME WHERE $COLUMN_NIM=?"
        }
        val args = if (excludeId != null) {
            arrayOf(nim, excludeId.toString())
        } else {
            arrayOf(nim)
        }
        val cursor = db.rawQuery(query, args)
        val exists = cursor.count > 0
        cursor.close()
        db.close()
        return exists
    }

    fun searchMahasiswa(query: String): List<Mahasiswa> {
        val list = mutableListOf<Mahasiswa>()
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_NAME WHERE $COLUMN_NAMA LIKE ? OR $COLUMN_NIM LIKE ?",
            arrayOf("%$query%", "%$query%")
        )
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID))
                val nama = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAMA))
                val nim = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NIM))
                val prodi = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODI))
                val email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL))
                list.add(Mahasiswa(id, nama, nim, prodi, email))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return list
    }
}
