package com.example.tutorsched

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val etFullName = findViewById<EditText>(R.id.etFullName)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val rgRole = findViewById<RadioGroup>(R.id.rgRole)
        val btnSignIn = findViewById<Button>(R.id.btnSignIn)
        val btnRegister = findViewById<Button>(R.id.btnRegister)

        btnSignIn.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val typedName = etFullName.text.toString().trim()
            val selectedRole = getSelectedRole(rgRole)

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter your email and password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            setButtonsEnabled(false, btnSignIn, btnRegister)
            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { task ->
                    if (!task.isSuccessful) {
                        setButtonsEnabled(true, btnSignIn, btnRegister)
                        Toast.makeText(
                            this,
                            "Sign-in failed: ${task.exception?.localizedMessage ?: "Check email or password"}",
                            Toast.LENGTH_LONG
                        ).show()
                        return@addOnCompleteListener
                    }

                    val user = auth.currentUser
                    if (user != null) {
                        val userRef = db.collection("users").document(user.uid)
                        userRef.get().addOnSuccessListener { doc ->
                            val savedName = doc.getString("fullName").orEmpty()
                            val displayName = when {
                                typedName.isNotEmpty() -> typedName
                                savedName.isNotEmpty() -> savedName
                                else -> email.substringBefore("@")
                            }

                            val profileUpdate = hashMapOf<String, Any>(
                                "uid" to user.uid,
                                "email" to email,
                                "role" to selectedRole,
                                "fullName" to displayName
                            )
                            userRef.set(profileUpdate, SetOptions.merge())

                            setButtonsEnabled(true, btnSignIn, btnRegister)
                            Toast.makeText(this, "Welcome, $displayName!", Toast.LENGTH_SHORT).show()
                            openDashboard(selectedRole, displayName)
                        }.addOnFailureListener {
                            setButtonsEnabled(true, btnSignIn, btnRegister)
                            val fallbackName = typedName.ifEmpty { email.substringBefore("@") }
                            openDashboard(selectedRole, fallbackName)
                        }
                    } else {
                        setButtonsEnabled(true, btnSignIn, btnRegister)
                    }
                }
        }

        btnRegister.setOnClickListener {
            val fullName = etFullName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val selectedRole = getSelectedRole(rgRole)

            if (fullName.isEmpty()) {
                Toast.makeText(this, "Please enter your full name", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (email.isEmpty()) {
                Toast.makeText(this, "Please enter your email address", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val passwordError = validatePasswordStrength(password)
            if (passwordError != null) {
                Toast.makeText(this, passwordError, Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            setButtonsEnabled(false, btnSignIn, btnRegister)
            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { task ->
                    if (!task.isSuccessful) {
                        setButtonsEnabled(true, btnSignIn, btnRegister)
                        Toast.makeText(
                            this,
                            "Could not create account: ${task.exception?.localizedMessage ?: "Try again"}",
                            Toast.LENGTH_LONG
                        ).show()
                        return@addOnCompleteListener
                    }

                    val uid = auth.currentUser?.uid.orEmpty()
                    val profileData = hashMapOf(
                        "uid" to uid,
                        "fullName" to fullName,
                        "email" to email,
                        "role" to selectedRole
                    )
                    if (uid.isNotEmpty()) {
                        db.collection("users").document(uid).set(profileData)
                    }

                    setButtonsEnabled(true, btnSignIn, btnRegister)
                    Toast.makeText(this, "Account created for $fullName!", Toast.LENGTH_SHORT).show()
                    openDashboard(selectedRole, fullName)
                }
        }
    }

    private fun validatePasswordStrength(password: String): String? {
        if (password.length < 8) {
            return "Password must be at least 8 characters long"
        }
        val hasLetter = password.any { it.isLetter() }
        val hasDigit = password.any { it.isDigit() }
        if (!hasLetter || !hasDigit) {
            return "Password must include both letters and numbers"
        }
        return null
    }

    private fun setButtonsEnabled(enabled: Boolean, vararg buttons: Button) {
        buttons.forEach { it.isEnabled = enabled }
    }

    private fun getSelectedRole(rgRole: RadioGroup): String {
        return when (rgRole.checkedRadioButtonId) {
            R.id.rbTutor -> "TUTOR"
            R.id.rbCoordinator -> "COORDINATOR"
            else -> "LEARNER"
        }
    }

    private fun openDashboard(role: String, userName: String) {
        val targetActivity = when (role) {
            "TUTOR" -> TutorScheduleActivity::class.java
            "COORDINATOR" -> CoordinatorDashboardActivity::class.java
            else -> MainActivity::class.java
        }
        val intent = Intent(this, targetActivity).apply {
            putExtra("EXTRA_USER_NAME", userName)
            putExtra("EXTRA_USER_ROLE", role)
        }
        startActivity(intent)
        finish()
    }
}