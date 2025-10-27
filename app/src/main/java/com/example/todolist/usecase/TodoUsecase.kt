package com.example.todolist.usecase

import com.example.todolist.entity.Todo
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await

class TodoUsecase {
    private  val db: FirebaseFirestore = Firebase.firestore

    suspend fun getTodo(): List<Todo>{
        val data = db.collection("todo")
            .get()
            .await()
        if (data.isEmpty){
            throw Exception("Data di server kosong")
        }
        return  data.documents.map{
            Todo(
                id = it.id,
                title = it.get("title").toString(),
                description = it.get("description").toString()
            )
        }
    }

    suspend fun getTodo(id: String): Todo?{
        val data = db.collection("todo")
            .document(id)
            .get()
            .await()

        if (data.exists()){
            return Todo(
                id = data.id,
                title =  data.getString("title").toString(),
                description = data.getString("description").toString()
            )
        }

        return null
    }

    suspend fun updateTodo(todo: Todo) {
        val payload = hashMapOf(
            "title" to  todo.title,
            "description" to todo.description
        )

        try {
            db.collection("todo")
                .document(todo.id)
                .set(payload)
                .await()

        }catch (exc : Exception){
            throw Exception(exc.message)
        }
    }

    suspend fun createTodo(todo:Todo): Todo {
        try {
            val payload = hashMapOf(
                "title" to todo.title,
                "description" to todo.description
            )
            val data = db.collection("todo")
                .add(payload)
                .await()
            return todo.copy(id = data.id)
        } catch (exc: Exception){
            throw Exception("Gagal Menambah data ke firestore")
        }
    }

    suspend fun deleteTodo(id: String){
        try {
            //untuk delete
            db.collection("todo")
                .document(id)
                .delete()
                .await()
        }catch (exc : Exception){
            //ketika gagal
            throw  Exception(exc.message)
        }
    }
}