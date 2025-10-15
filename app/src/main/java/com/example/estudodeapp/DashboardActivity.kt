package com.example.estudoapp

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class DashboardActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        val txtBemVindo = findViewById<TextView>(R.id.txtBemVindo)
        val edtRenda = findViewById<EditText>(R.id.edtRenda)
        val edtGastos = findViewById<EditText>(R.id.edtGastos)
        val edtDividas = findViewById<EditText>(R.id.edtDividas)
        val edtPoupanca = findViewById<EditText>(R.id.edtPoupanca)
        val edtInvestimentos = findViewById<EditText>(R.id.edtInvestimentos)
        val edtIdade = findViewById<EditText>(R.id.edtIdade)
        val btnSalvar = findViewById<Button>(R.id.btnSalvar)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        val user = auth.currentUser
        if (user != null) {
            txtBemVindo.text = "Bem-vindo(a), ${user.email}"

            // 🔹 LER os dados do Firestore usando o e-mail do usuário
            db.collection("usuarios")
                .document(user.email!!)
                .get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        edtRenda.setText(document.getDouble("renda")?.toString() ?: "")
                        edtGastos.setText(document.getDouble("gastos")?.toString() ?: "")
                        edtDividas.setText(document.getDouble("dividas")?.toString() ?: "")
                        edtPoupanca.setText(document.getDouble("poupanca")?.toString() ?: "")
                        edtInvestimentos.setText(document.getDouble("investimentos")?.toString() ?: "")
                        edtIdade.setText(document.getLong("idade")?.toString() ?: "")
                    } else {
                        Toast.makeText(this, "Nenhum dado encontrado no banco.", Toast.LENGTH_SHORT).show()
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Erro ao buscar dados.", Toast.LENGTH_SHORT).show()
                }

            // 🔹 Atualizar dados no Firestore
            btnSalvar.setOnClickListener {
                val dados = hashMapOf(
                    "renda" to (edtRenda.text.toString().toDoubleOrNull() ?: 0.0),
                    "gastos" to (edtGastos.text.toString().toDoubleOrNull() ?: 0.0),
                    "dividas" to (edtDividas.text.toString().toDoubleOrNull() ?: 0.0),
                    "poupanca" to (edtPoupanca.text.toString().toDoubleOrNull() ?: 0.0),
                    "investimentos" to (edtInvestimentos.text.toString().toDoubleOrNull() ?: 0.0),
                    "idade" to (edtIdade.text.toString().toLongOrNull() ?: 0L)
                )

                db.collection("usuarios")
                    .document(user.email!!)
                    .set(dados) // ✅ usa o mesmo documento do site
                    .addOnSuccessListener {
                        Toast.makeText(this, "✅ Dados atualizados com sucesso!", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "❌ Erro ao atualizar dados!", Toast.LENGTH_SHORT).show()
                    }
            }
        } else {
            txtBemVindo.text = "Usuário não autenticado."
        }
    }
}
