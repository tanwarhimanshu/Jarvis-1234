package com.example.data

import android.content.Context
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

private const val TAG = "JarvisDataRepository"

data class JarvisMemoryItem(
    val id: String = "",
    val category: String = "General",
    val content: String = "",
    val timestampMs: Long = System.currentTimeMillis()
)

data class JarvisNoteItem(
    val id: String = "",
    val title: String = "",
    val body: String = "",
    val timestampMs: Long = System.currentTimeMillis()
)

data class JarvisTaskItem(
    val id: String = "",
    val title: String = "",
    val isCompleted: Boolean = false,
    val dueDate: String = "",
    val timestampMs: Long = System.currentTimeMillis()
)

class JarvisDataRepository(private val context: Context) {
    private val auth = Firebase.auth
    private val db = Firebase.firestore

    private val userId: String
        get() = auth.currentUser?.uid ?: "local_guest"

    private fun getUsersCollection(subcollection: String): CollectionReference {
        return db.collection("users").document(userId).collection(subcollection)
    }

    // 1. Memory Stream
    val memoryFlow: Flow<List<JarvisMemoryItem>> = callbackFlow {
        val listener = getUsersCollection("memory")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Listen failed for memory", error)
                    return@addSnapshotListener
                }
                val items = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        JarvisMemoryItem(
                            id = doc.id,
                            category = doc.getString("category") ?: "General",
                            content = doc.getString("content") ?: "",
                            timestampMs = doc.getLong("timestampMs") ?: System.currentTimeMillis()
                        )
                    } catch (e: Exception) {
                        null
                    }
                } ?: emptyList()
                trySend(items.sortedByDescending { it.timestampMs })
            }
        awaitClose { listener.remove() }
    }

    suspend fun saveMemory(category: String, content: String) {
        try {
            val data = mapOf(
                "category" to category,
                "content" to content,
                "timestampMs" to System.currentTimeMillis()
            )
            getUsersCollection("memory").add(data).await()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save memory", e)
        }
    }

    suspend fun deleteMemory(id: String) {
        try {
            getUsersCollection("memory").document(id).delete().await()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete memory", e)
        }
    }

    // 2. Notes Stream
    val notesFlow: Flow<List<JarvisNoteItem>> = callbackFlow {
        val listener = getUsersCollection("notes")
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val items = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        JarvisNoteItem(
                            id = doc.id,
                            title = doc.getString("title") ?: "",
                            body = doc.getString("body") ?: "",
                            timestampMs = doc.getLong("timestampMs") ?: System.currentTimeMillis()
                        )
                    } catch (e: Exception) {
                        null
                    }
                } ?: emptyList()
                trySend(items.sortedByDescending { it.timestampMs })
            }
        awaitClose { listener.remove() }
    }

    suspend fun saveNote(title: String, body: String) {
        try {
            val data = mapOf(
                "title" to title,
                "body" to body,
                "timestampMs" to System.currentTimeMillis()
            )
            getUsersCollection("notes").add(data).await()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save note", e)
        }
    }

    suspend fun deleteNote(id: String) {
        try {
            getUsersCollection("notes").document(id).delete().await()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete note", e)
        }
    }

    // 3. Tasks / Reminders Stream
    val tasksFlow: Flow<List<JarvisTaskItem>> = callbackFlow {
        val listener = getUsersCollection("tasks")
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val items = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        JarvisTaskItem(
                            id = doc.id,
                            title = doc.getString("title") ?: "",
                            isCompleted = doc.getBoolean("isCompleted") ?: false,
                            dueDate = doc.getString("dueDate") ?: "",
                            timestampMs = doc.getLong("timestampMs") ?: System.currentTimeMillis()
                        )
                    } catch (e: Exception) {
                        null
                    }
                } ?: emptyList()
                trySend(items.sortedByDescending { it.timestampMs })
            }
        awaitClose { listener.remove() }
    }

    suspend fun saveTask(title: String, dueDate: String, isCompleted: Boolean = false) {
        try {
            val data = mapOf(
                "title" to title,
                "isCompleted" to isCompleted,
                "dueDate" to dueDate,
                "timestampMs" to System.currentTimeMillis()
            )
            getUsersCollection("tasks").add(data).await()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save task", e)
        }
    }

    suspend fun updateTaskCompletion(id: String, isCompleted: Boolean) {
        try {
            getUsersCollection("tasks").document(id).update("isCompleted", isCompleted).await()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to update task completion", e)
        }
    }

    suspend fun deleteTask(id: String) {
        try {
            getUsersCollection("tasks").document(id).delete().await()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete task", e)
        }
    }
}
