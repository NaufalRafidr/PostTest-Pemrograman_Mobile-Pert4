package com.rafid.post4

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var db: WargaDatabase
    private lateinit var dao: WargaDao

    private lateinit var kolomNama: EditText
    private lateinit var kolomNIK: EditText
    private lateinit var kolomKabupaten: EditText
    private lateinit var kolomKecamatan: EditText
    private lateinit var kolomDesa: EditText
    private lateinit var kolomRT: EditText
    private lateinit var kolomRW: EditText
    private lateinit var radioGroup: RadioGroup
    private lateinit var spinnerStatus: Spinner
    private lateinit var buttonSimpan: Button
    private lateinit var buttonReset: Button
    private lateinit var hasilData: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = WargaDatabase.getDatabase(this)
        dao = db.wargaDao()

        kolomNama = findViewById(R.id.kolomNama)
        kolomNIK = findViewById(R.id.kolomNIK)
        kolomKabupaten = findViewById(R.id.kolomKabupaten)
        kolomKecamatan = findViewById(R.id.kolomKecamatan)
        kolomDesa = findViewById(R.id.kolomDesa)
        kolomRT = findViewById(R.id.kolomRT)
        kolomRW = findViewById(R.id.kolomRW)
        radioGroup = findViewById(R.id.radioGrup)
        spinnerStatus = findViewById(R.id.spinnerStatus)
        buttonSimpan = findViewById(R.id.buttonSimpan)
        buttonReset = findViewById(R.id.buttonReset)
        hasilData = findViewById(R.id.hasilData)

        val statusOptions = listOf("Belum Menikah", "Menikah", "Cerai")
        spinnerStatus.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, statusOptions)

        tampilkanData()

        buttonSimpan.setOnClickListener {
            simpanData()
        }

        buttonReset.setOnClickListener {
            resetFormulir()
            lifecycleScope.launch {
                dao.deleteAll()
                tampilkanData()
                runOnUiThread {
                    Toast.makeText(applicationContext, "Semua data berhasil dihapus!", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun simpanData() {
        val nama = kolomNama.text.toString()
        val nik = kolomNIK.text.toString()
        val kabupaten = kolomKabupaten.text.toString()
        val kecamatan = kolomKecamatan.text.toString()
        val desa = kolomDesa.text.toString()
        val rt = kolomRT.text.toString()
        val rw = kolomRW.text.toString()

        val selectedGenderId = radioGroup.checkedRadioButtonId
        val jenisKelamin = if (selectedGenderId != -1) findViewById<RadioButton>(selectedGenderId).text.toString() else ""

        if (nama.isBlank() || nik.isBlank() || kabupaten.isBlank() || kecamatan.isBlank() || desa.isBlank() || rt.isBlank() || rw.isBlank() || jenisKelamin.isBlank()) {
            Toast.makeText(this, "Semua data harus diisi!", Toast.LENGTH_SHORT).show()
            return
        }

        val warga = Warga(
            nama = nama,
            nik = nik,
            kabupaten = kabupaten,
            kecamatan = kecamatan,
            desa = desa,
            rt = rt,
            rw = rw,
            jenisKelamin = jenisKelamin,
            status = spinnerStatus.selectedItem.toString()
        )

        lifecycleScope.launch {
            dao.insertWarga(warga)
            tampilkanData()
            runOnUiThread {
                Toast.makeText(applicationContext, "Data berhasil disimpan!", Toast.LENGTH_SHORT).show()
                resetFormulir()
            }
        }
    }

    private fun tampilkanData() {
        lifecycleScope.launch {
            val data = dao.getAllWarga()
            runOnUiThread {
                if (data.isEmpty()) {
                    hasilData.text = "Belum ada data warga yang tersimpan."
                } else {
                    hasilData.text = data.mapIndexed { index, warga ->
                        "${index + 1}. ${warga.nama} (${warga.jenisKelamin}) - ${warga.status}\n" +
                                "NIK: ${warga.nik}\n" +
                                "Alamat: RT ${warga.rt}/RW ${warga.rw}, ${warga.desa}, ${warga.kecamatan}, ${warga.kabupaten}\n"
                    }.joinToString("\n")
                }
            }
        }
    }

    private fun resetFormulir() {
        kolomNama.text.clear()
        kolomNIK.text.clear()
        kolomKabupaten.text.clear()
        kolomKecamatan.text.clear()
        kolomDesa.text.clear()
        kolomRT.text.clear()
        kolomRW.text.clear()
        radioGroup.clearCheck()
        spinnerStatus.setSelection(0)
    }
}
