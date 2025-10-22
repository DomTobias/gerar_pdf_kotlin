package com.example.teste_pdf

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfDocument.PageInfo
import android.graphics.Paint
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.io.FileOutputStream
import java.io.File
import android.content.ContentValues
import android.provider.MediaStore
import android.os.Build.VERSION_CODES
import android.os.Build.VERSION
import android.net.Uri
import java.lang.Exception

class MainActivity : AppCompatActivity() {

    private lateinit var etInput1: EditText
    private lateinit var etInput2: EditText
    private lateinit var etInput3: EditText
    private lateinit var btnGenerate: Button

    private val STORAGE_PERMISSION_CODE = 101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etInput1 = findViewById(R.id.editTextTextEmailAddress4)
        etInput2 = findViewById(R.id.editTextTextEmailAddress5)
        etInput3 = findViewById(R.id.editTextTextEmailAddress6)
        btnGenerate = findViewById(R.id.button)

        btnGenerate.setOnClickListener {
            if (checkPermission()) {
                generatePdf()
            } else {
                requestPermission()
            }
        }
    }

    private fun checkPermission(): Boolean {
        return if (VERSION.SDK_INT >= VERSION_CODES.Q) {
            true
        } else {
            ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun requestPermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE),
            STORAGE_PERMISSION_CODE
        )
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == STORAGE_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Permissão Concedida. Gerando PDF...", Toast.LENGTH_SHORT).show()
                generatePdf()
            } else {
                Toast.makeText(this, "Permissão Negada. PDF não será gerado.", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun generatePdf() {
        val document = PdfDocument()

        val text1 = "Input 1: ${etInput1.text.toString()}"
        val text2 = "Input 2: ${etInput2.text.toString()}"
        val text3 = "Input 3: ${etInput3.text.toString()}"

        val pageHeight = 842
        val pageWidth = 595
        val pageInfo = PageInfo.Builder(pageWidth, pageHeight, 1).create()

        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        val paint = Paint()
        val startX = 50f
        var startY = 50f

        paint.textSize = 24f
        canvas.drawText("Relatório de Entradas (PDF)", startX, startY, paint)
        startY += 50f

        paint.textSize = 14f
        canvas.drawText(text1, startX, startY, paint)
        startY += 30f

        canvas.drawText(text2, startX, startY, paint)
        startY += 30f

        canvas.drawText(text3, startX, startY, paint)

        document.finishPage(page)

        val fileName = "dados_do_app_${System.currentTimeMillis()}.pdf"
        var fos: FileOutputStream? = null
        var uri: Uri? = null

        try {
            val resolver = applicationContext.contentResolver

            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                if (VERSION.SDK_INT >= VERSION_CODES.Q) {
                    put(MediaStore.MediaColumns.RELATIVE_PATH, "Download/")
                }
            }

            uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)

            if (uri != null) {
                fos = resolver.openOutputStream(uri) as FileOutputStream
                document.writeTo(fos)

                Toast.makeText(this, "✅ PDF Salvo com Sucesso na pasta Downloads!", Toast.LENGTH_LONG).show()
            } else {
                throw Exception("Falha ao obter URI do MediaStore. Não foi possível salvar o arquivo.")
            }
        } catch (e: Exception) {
            e.printStackTrace()
            if (uri != null && VERSION.SDK_INT >= VERSION_CODES.R) {
                applicationContext.contentResolver.delete(uri, null, null)
            }
            Toast.makeText(this, "❌ Erro ao salvar como Download: ${e.message}", Toast.LENGTH_LONG).show()
        } finally {
            fos?.close()
            document.close()
        }
    }
}