package com.example.crudmahasiswasqlite

data class Mahasiswa(
    val id: Int? = null,
    val nama: String,
    val nim: String,
    val prodi: String,
    val email: String
)
