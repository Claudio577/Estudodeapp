package com.example.estudoapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class SignupActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup) // 🔹 nome do layout certo!

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val email = findViewById<EditText>(R.id.signupEmail)
        val senha = findViewById<EditText>(R.id.signupSenha)
        val btnCadastrar = findViewById<Button>(R.id.btnCadastrar)
        val btnVoltar = findViewById<Button>(R.id.btnVoltar)

        btnCadastrar.setOnClickListener {
            val userEmail = email.text.toString().trim()
            val userSenha = senha.text.toString().trim()

            if (userEmail.isEmpty() || userSenha.isEmpty()) {
                Toast.makeText(this, "Preencha todos os campos!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auth.createUserWithEmailAndPassword(userEmail, userSenha)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val dados = hashMapOf(
                            "email" to userEmail,
                            "renda" to 0.0,
                            "gastos" to 0.0,
                            "dividas" to 0.0,
                            "poupanca" to 0.0,
                            "investimentos" to 0.0,
                            "idade" to 0
                        )

                        db.collection("usuarios")
                            .document(userEmail)
                            .set(dados)
                            .addOnSuccessListener {
                                Toast.makeText(this, "✅ Conta criada com sucesso!", Toast.LENGTH_SHORT).show()
                                startActivity(Intent(this, LoginActivity::class.java))
                                finish()
                            }
                            .addOnFailureListener {
                                Toast.makeText(this, "❌ Erro ao salvar no Firestore!", Toast.LENGTH_SHORT).show()
                            }
                    } else {
                        Toast.makeText(this, "❌ Falha ao criar conta!", Toast.LENGTH_SHORT).show()
                    }
                }
        }

        btnVoltar.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}
