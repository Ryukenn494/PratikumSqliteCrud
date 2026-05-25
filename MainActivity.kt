package com.example.crudmahasiswasqlite

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var rvMahasiswa: RecyclerView
    private lateinit var adapter: MahasiswaAdapter
    
    private lateinit var edtId: EditText
    private lateinit var edtNama: EditText
    private lateinit var edtNim: EditText
    private lateinit var edtProdi: EditText
    private lateinit var edtEmail: EditText
    private lateinit var edtSearch: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHelper = DatabaseHelper(this)

        edtId = findViewById(R.id.edtId)
        edtNama = findViewById(R.id.edtNama)
        edtNim = findViewById(R.id.edtNim)
        edtProdi = findViewById(R.id.edtProdi)
        edtEmail = findViewById(R.id.edtEmail)
        edtSearch = findViewById(R.id.edtSearch)
        
        val btnSimpan = findViewById<Button>(R.id.btnSimpan)
        val btnUpdate = findViewById<Button>(R.id.btnUpdate)
        val btnHapus = findViewById<Button>(R.id.btnHapus)
        val btnReset = findViewById<Button>(R.id.btnReset)

        rvMahasiswa = findViewById(R.id.rvMahasiswa)
        rvMahasiswa.layoutManager = LinearLayoutManager(this)
        
        adapter = MahasiswaAdapter(emptyList()) { mhs ->
            edtId.setText(mhs.id.toString())
            edtNama.setText(mhs.nama)
            edtNim.setText(mhs.nim)
            edtProdi.setText(mhs.prodi)
            edtEmail.setText(mhs.email)
        }
        rvMahasiswa.adapter = adapter

        btnSimpan.setOnClickListener {
            val nama = edtNama.text.toString().trim()
            val nim = edtNim.text.toString().trim()
            val prodi = edtProdi.text.toString().trim()
            val email = edtEmail.text.toString().trim()

            if (nama.isEmpty() || nim.isEmpty() || prodi.isEmpty() || email.isEmpty()) {
                Toast.makeText(this, "Semua field harus diisi", Toast.LENGTH_SHORT).show()
            } else if (dbHelper.isNimExists(nim)) {
                Toast.makeText(this, "NIM sudah terdaftar!", Toast.LENGTH_SHORT).show()
            } else {
                val hasil = dbHelper.insertMahasiswa(
                    Mahasiswa(nama = nama, nim = nim, prodi = prodi, email = email)
                )
                if (hasil > 0) {
                    Toast.makeText(this, "Data berhasil disimpan", Toast.LENGTH_SHORT).show()
                    tampilkanData()
                    resetForm()
                }
            }
        }

        btnUpdate.setOnClickListener {
            val idText = edtId.text.toString().trim()
            val nama = edtNama.text.toString().trim()
            val nim = edtNim.text.toString().trim()
            val prodi = edtProdi.text.toString().trim()
            val email = edtEmail.text.toString().trim()

            if (idText.isEmpty() || nama.isEmpty() || nim.isEmpty() || prodi.isEmpty() || email.isEmpty()) {
                Toast.makeText(this, "ID dan semua field harus diisi", Toast.LENGTH_SHORT).show()
            } else if (dbHelper.isNimExists(nim, idText.toInt())) {
                Toast.makeText(this, "NIM sudah digunakan oleh mahasiswa lain!", Toast.LENGTH_SHORT).show()
            } else {
                val hasil = dbHelper.updateMahasiswa(
                    Mahasiswa(id = idText.toInt(), nama = nama, nim = nim, prodi = prodi, email = email)
                )
                if (hasil > 0) {
                    Toast.makeText(this, "Data diperbarui", Toast.LENGTH_SHORT).show()
                    tampilkanData()
                }
            }
        }

        btnHapus.setOnClickListener {
            val idText = edtId.text.toString().trim()
            if (idText.isNotEmpty()) {
                showDeleteConfirmation(idText.toInt())
            } else {
                Toast.makeText(this, "Pilih data yang ingin dihapus (ID harus terisi)", Toast.LENGTH_SHORT).show()
            }
        }

        btnReset.setOnClickListener {
            resetForm()
        }

        edtSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString()
                val filteredList = dbHelper.searchMahasiswa(query)
                adapter.updateData(filteredList)
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        tampilkanData()
    }

    private fun showDeleteConfirmation(id: Int) {
        AlertDialog.Builder(this)
            .setTitle("Konfirmasi Hapus")
            .setMessage("Apakah Anda yakin ingin menghapus data ini?")
            .setPositiveButton("Ya") { _, _ ->
                val hasil = dbHelper.deleteMahasiswa(id)
                if (hasil > 0) {
                    Toast.makeText(this, "Data berhasil dihapus", Toast.LENGTH_SHORT).show()
                    tampilkanData()
                    resetForm()
                }
            }
            .setNegativeButton("Tidak", null)
            .show()
    }

    private fun tampilkanData() {
        val semuaData = dbHelper.getAllMahasiswa()
        adapter.updateData(semuaData)
    }

    private fun resetForm() {
        edtId.text.clear()
        edtNama.text.clear()
        edtNim.text.clear()
        edtProdi.text.clear()
        edtEmail.text.clear()
    }
}
