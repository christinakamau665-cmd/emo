package com.emobilis.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emobilis.app.data.model.Student
import com.emobilis.app.data.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// ── Sealed auth-state visible to the UI ────────────────────────────────────────
sealed class AuthState {
    object Idle    : AuthState()
    object Loading : AuthState()
    data class Success(val role: String) : AuthState()  // role = "student"|"lecturer"|"lab_technician"
    data class Error(val message: String) : AuthState()
}

class AuthViewModel : ViewModel() {

    // AuthRepository wires up FirebaseAuth + Firestore itself (no Hilt needed)
    private val repo = AuthRepository()

    private val _authState     = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _currentStudent = MutableStateFlow<Student?>(null)
    val currentStudent: StateFlow<Student?> = _currentStudent.asStateFlow()

    // ── Auto-restore session on app start ─────────────────────────────────────
    init {
        if (repo.isLoggedIn()) {
            loadCurrentStudent()
        }
    }

    // ── Register new student ──────────────────────────────────────────────────
    fun register(student: Student, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = repo.registerStudent(
                email    = student.email,
                password = password,
                student  = student
            )
            _authState.value = if (result.isSuccess)
                AuthState.Success("student")
            else
                AuthState.Error(result.exceptionOrNull()?.message ?: "Registration failed")
        }
    }

    // ── Login (student or staff) ──────────────────────────────────────────────
    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = repo.signIn(email, password)
            if (result.isSuccess) {
                val role = result.getOrDefault("student")
                _authState.value = AuthState.Success(role)
                // If student, load their profile
                if (role == "student") loadCurrentStudent()
            } else {
                _authState.value = AuthState.Error(
                    result.exceptionOrNull()?.message ?: "Login failed. Check your credentials."
                )
            }
        }
    }

    // ── Load logged-in student's Firestore profile ────────────────────────────
    fun loadCurrentStudent() {
        viewModelScope.launch {
            val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@launch
            _currentStudent.value = repo.getStudentProfile(uid)
        }
    }

    // ── Sign out ──────────────────────────────────────────────────────────────
    fun signOut() {
        repo.signOut()
        _authState.value      = AuthState.Idle
        _currentStudent.value = null
    }

    // ── Reset state (e.g. after navigating away from error) ───────────────────
    fun resetState() {
        _authState.value = AuthState.Idle
    }
}
