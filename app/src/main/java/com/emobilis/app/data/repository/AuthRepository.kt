package com.emobilis.app.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.emobilis.app.data.model.Student
import kotlinx.coroutines.tasks.await

/**
 * AuthRepository — single source of truth for Firebase Auth + Firestore user data.
 *
 * All suspend functions return Result<T> so the ViewModel can handle errors cleanly.
 * The constructor accepts injected instances so tests can supply fakes.
 */
class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db:   FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    // ── Register a new student ────────────────────────────────────────────────
    suspend fun registerStudent(
        email:    String,
        password: String,
        student:  Student
    ): Result<String> = runCatching {
        val cred  = auth.createUserWithEmailAndPassword(email, password).await()
        val uid   = cred.user!!.uid
        val regNo = "EMO-${System.currentTimeMillis().toString().takeLast(6)}"
        db.collection("students")
            .document(uid)
            .set(student.copy(uid = uid, registrationNumber = regNo))
            .await()
        uid
    }

    // ── Sign in (student OR staff) — returns the user's role string ───────────
    suspend fun signIn(email: String, password: String): Result<String> = runCatching {
        val cred = auth.signInWithEmailAndPassword(email, password).await()
        val uid  = cred.user!!.uid

        // Check students collection first
        val studentSnap = db.collection("students").document(uid).get().await()
        if (studentSnap.exists()) return@runCatching "student"

        // Then check staff collection
        val staffSnap = db.collection("staff").document(uid).get().await()
        if (staffSnap.exists()) {
            return@runCatching staffSnap.getString("role") ?: "lecturer"
        }

        throw Exception("Account not found. Please contact administration.")
    }

    // ── Fetch student profile by UID ─────────────────────────────────────────
    suspend fun getStudentProfile(uid: String): Student? = runCatching {
        db.collection("students").document(uid).get().await().toObject(Student::class.java)
    }.getOrNull()

    // ── Convenience helpers ──────────────────────────────────────────────────
    fun getCurrentUid(): String? = auth.currentUser?.uid
    fun isLoggedIn(): Boolean    = auth.currentUser != null
    fun signOut()                = auth.signOut()
}
