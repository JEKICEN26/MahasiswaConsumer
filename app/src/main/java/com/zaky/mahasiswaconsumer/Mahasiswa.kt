package com.zaky.mahasiswaconsumer

import android.net.Uri

data class Mahasiswa(
    val id: Int = 0,
    val nama: String,
    val nim: String,
    val prodi: String,
    val semester: Int,
    val ipk: Double
) {
    companion object {
        val CONTENT_URI: Uri = Uri.parse("content://com.example.mahasiswaprovider/mahasiswa")
        
        const val COLUMN_ID = "_id"
        const val COLUMN_NAMA = "nama"
        const val COLUMN_NIM = "nim"
        const val COLUMN_PRODI = "prodi"
        const val COLUMN_SEMESTER = "semester"
        const val COLUMN_IPK = "ipk"
    }
}
