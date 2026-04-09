package com.zaky.mahasiswaconsumer

import android.app.Application
import android.content.ContentValues
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MahasiswaViewModel(application: Application) : AndroidViewModel(application) {

    private val _mahasiswaList = MutableStateFlow<List<Mahasiswa>>(emptyList())
    val mahasiswaList: StateFlow<List<Mahasiswa>> = _mahasiswaList

    private val _selectedProdi = MutableStateFlow("Semua")
    val selectedProdi: StateFlow<String> = _selectedProdi

    private val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) {
            loadMahasiswa()
        }
    }

    init {
        application.contentResolver.registerContentObserver(
            Mahasiswa.CONTENT_URI,
            true,
            observer
        )
        loadMahasiswa()
    }

    override fun onCleared() {
        super.onCleared()
        getApplication<Application>().contentResolver.unregisterContentObserver(observer)
    }

    fun setFilter(prodi: String) {
        _selectedProdi.value = prodi
        loadMahasiswa()
    }

    fun loadMahasiswa() {
        viewModelScope.launch {
            val list = withContext(Dispatchers.IO) {
                val result = mutableListOf<Mahasiswa>()
                val selection = if (_selectedProdi.value == "Semua") null else "${Mahasiswa.COLUMN_PRODI} = ?"
                val selectionArgs = if (_selectedProdi.value == "Semua") null else arrayOf(_selectedProdi.value)

                getApplication<Application>().contentResolver.query(
                    Mahasiswa.CONTENT_URI,
                    null,
                    selection,
                    selectionArgs,
                    "${Mahasiswa.COLUMN_NAMA} ASC"
                )?.use { cursor ->
                    while (cursor.moveToNext()) {
                        result.add(
                            Mahasiswa(
                                id = cursor.getInt(cursor.getColumnIndexOrThrow(Mahasiswa.COLUMN_ID)),
                                nama = cursor.getString(cursor.getColumnIndexOrThrow(Mahasiswa.COLUMN_NAMA)),
                                nim = cursor.getString(cursor.getColumnIndexOrThrow(Mahasiswa.COLUMN_NIM)),
                                prodi = cursor.getString(cursor.getColumnIndexOrThrow(Mahasiswa.COLUMN_PRODI)),
                                semester = cursor.getInt(cursor.getColumnIndexOrThrow(Mahasiswa.COLUMN_SEMESTER)),
                                ipk = cursor.getDouble(cursor.getColumnIndexOrThrow(Mahasiswa.COLUMN_IPK))
                            )
                        )
                    }
                }
                result
            }
            _mahasiswaList.value = list
        }
    }

    fun insertMahasiswa(mahasiswa: Mahasiswa) {
        viewModelScope.launch(Dispatchers.IO) {
            val values = ContentValues().apply {
                put(Mahasiswa.COLUMN_NAMA, mahasiswa.nama)
                put(Mahasiswa.COLUMN_NIM, mahasiswa.nim)
                put(Mahasiswa.COLUMN_PRODI, mahasiswa.prodi)
                put(Mahasiswa.COLUMN_SEMESTER, mahasiswa.semester)
                put(Mahasiswa.COLUMN_IPK, mahasiswa.ipk)
            }
            getApplication<Application>().contentResolver.insert(Mahasiswa.CONTENT_URI, values)
        }
    }

    fun updateMahasiswa(mahasiswa: Mahasiswa) {
        viewModelScope.launch(Dispatchers.IO) {
            val values = ContentValues().apply {
                put(Mahasiswa.COLUMN_NAMA, mahasiswa.nama)
                put(Mahasiswa.COLUMN_NIM, mahasiswa.nim)
                put(Mahasiswa.COLUMN_PRODI, mahasiswa.prodi)
                put(Mahasiswa.COLUMN_SEMESTER, mahasiswa.semester)
                put(Mahasiswa.COLUMN_IPK, mahasiswa.ipk)
            }
            val uri = Uri.withAppendedPath(Mahasiswa.CONTENT_URI, mahasiswa.id.toString())
            getApplication<Application>().contentResolver.update(uri, values, null, null)
        }
    }

    fun deleteMahasiswa(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val uri = Uri.withAppendedPath(Mahasiswa.CONTENT_URI, id.toString())
            getApplication<Application>().contentResolver.delete(uri, null, null)
        }
    }
}
