package com.zaky.mahasiswaconsumer

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.zaky.mahasiswaconsumer.databinding.ActivityMainBinding
import com.zaky.mahasiswaconsumer.databinding.DialogMahasiswaBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val viewModel: MahasiswaViewModel by viewModels()
    private lateinit var adapter: MahasiswaAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupSpinner()
        setupFab()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        adapter = MahasiswaAdapter(
            list = emptyList(),
            onClick = { showMahasiswaDialog(it) },
            onDelete = { showDeleteConfirmation(it) }
        )
        binding.rvMahasiswa.layoutManager = LinearLayoutManager(this)
        binding.rvMahasiswa.adapter = adapter
    }

    private fun setupSpinner() {
        val prodis = listOf("Semua", "Informatika", "Sistem Informasi", "Teknik Komputer")
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, prodis)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerProdi.adapter = spinnerAdapter

        binding.spinnerProdi.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                viewModel.setFilter(prodis[position])
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setupFab() {
        binding.fabAdd.setOnClickListener {
            showMahasiswaDialog(null)
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.mahasiswaList.collect { list ->
                    adapter.updateData(list)
                }
            }
        }
    }

    private fun showMahasiswaDialog(mahasiswa: Mahasiswa?) {
        val dialogBinding = DialogMahasiswaBinding.inflate(LayoutInflater.from(this))
        val isEdit = mahasiswa != null

        if (isEdit) {
            dialogBinding.etNama.setText(mahasiswa?.nama)
            dialogBinding.etNim.setText(mahasiswa?.nim)
            dialogBinding.etProdi.setText(mahasiswa?.prodi)
            dialogBinding.etSemester.setText(mahasiswa?.semester.toString())
            dialogBinding.etIpk.setText(mahasiswa?.ipk.toString())
        }

        AlertDialog.Builder(this)
            .setTitle(if (isEdit) "Detail/Edit Mahasiswa" else "Tambah Mahasiswa")
            .setView(dialogBinding.root)
            .setPositiveButton(if (isEdit) "Update" else "Simpan") { _, _ ->
                val m = Mahasiswa(
                    id = mahasiswa?.id ?: 0,
                    nama = dialogBinding.etNama.text.toString(),
                    nim = dialogBinding.etNim.text.toString(),
                    prodi = dialogBinding.etProdi.text.toString(),
                    semester = dialogBinding.etSemester.text.toString().toIntOrNull() ?: 0,
                    ipk = dialogBinding.etIpk.text.toString().toDoubleOrNull() ?: 0.0
                )
                if (isEdit) viewModel.updateMahasiswa(m) else viewModel.insertMahasiswa(m)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showDeleteConfirmation(mahasiswa: Mahasiswa) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Mahasiswa")
            .setMessage("Apakah Anda yakin ingin menghapus ${mahasiswa.nama}?")
            .setPositiveButton("Hapus") { _, _ ->
                viewModel.deleteMahasiswa(mahasiswa.id)
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
