package com.example.estudoapp

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class LoginActivity : AppCompatActivity() {


    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit) // 👉 importante!

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        val edtRenda = findViewById<EditText>(R.id.edtRenda)
        val edtGastos = findViewById<EditText>(R.id.edtGastos)
        val edtDividas = findViewById<EditText>(R.id.edtDividas)
        val edtPoupanca = findViewById<EditText>(R.id.edtPoupanca)
        val edtIdade = findViewById<EditText>(R.id.edtIdade)
        val edtInvestimentos = findViewById<EditText>(R.id.edtInvestimentos)
        val btnSalvar = findViewById<Button>(R.id.btnSalvar)
        val btnVoltar = findViewById<Button>(R.id.btnVoltar)

        val user = auth.currentUser
        if (user != null) {
            // Carrega os dados atuais
            db.collection("usuarios")
                .document("usuarios")
                .get()
                .addOnSuccessListener { document ->
                    if (document != null && document.exists()) {
                        edtRenda.setText(document.getDouble("renda")?.toString() ?: "")
                        edtGastos.setText(document.getDouble("gastos")?.toString() ?: "")
                        edtDividas.setText(document.getDouble("dividas")?.toString() ?: "")
                        edtPoupanca.setText(document.getDouble("poupanca")?.toString() ?: "")
                        edtIdade.setText(document.getLong("idade")?.toString() ?: "")
                        edtInvestimentos.setText(document.getDouble("investimentos")?.toString() ?: "")
                    }
                }
        }

        // 🔹 Botão salvar: envia pro Firestore
        btnSalvar.setOnClickListener {
            val renda = edtRenda.text.toString().toDoubleOrNull() ?: 0.0
            val gastos = edtGastos.text.toString().toDoubleOrNull() ?: 0.0
            val dividas = edtDividas.text.toString().toDoubleOrNull() ?: 0.0
            val poupanca = edtPoupanca.text.toString().toDoubleOrNull() ?: 0.0
            val idade = edtIdade.text.toString().toLongOrNull() ?: 0L
            val investimentos = edtInvestimentos.text.toString().toDoubleOrNull() ?: 0.0

            val dados = hashMapOf(
                "renda" to renda,
                "gastos" to gastos,
                "dividas" to dividas,
                "poupanca" to poupanca,
                "idade" to idade,
                "investimentos" to investimentos
            )

            db.collection("usuarios")
                .document("usuarios")
                .update(dados as Map<String, Any>)
                .addOnSuccessListener {
                    Toast.makeText(this, "✅ Dados atualizados com sucesso!", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "❌ Erro ao atualizar dados!", Toast.LENGTH_SHORT).show()
                }
        }

        // 🔹 Botão voltar: fecha a tela
        btnVoltar.setOnClickListener {
            finish()
        }
    }
}
