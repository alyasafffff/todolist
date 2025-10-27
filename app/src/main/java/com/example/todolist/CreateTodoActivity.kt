package com.example.todolist

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.todolist.databinding.ActivityCreateTodoBinding
import com.example.todolist.entity.Todo
import com.example.todolist.usecase.TodoUsecase
import kotlinx.coroutines.launch

class CreateTodoActivity : AppCompatActivity() {
    private lateinit var activityBinding : ActivityCreateTodoBinding
    private lateinit var todoUsecase: TodoUsecase
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        activityBinding = ActivityCreateTodoBinding.inflate(layoutInflater)
        setContentView(activityBinding.root)

        setSupportActionBar(activityBinding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        activityBinding.toolbar.setNavigationOnClickListener {

            finish()

        }

        todoUsecase = TodoUsecase()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        registerEvents()
    }

    fun registerEvents(){
        activityBinding.tombolTambah.setOnClickListener{
            saveTodoFirestore()
        }
    }

    fun saveTodoFirestore(){
        val title = activityBinding.title.text.toString()
        val description = activityBinding.description.text.toString()

        if (title == ""|| description == ""){
            Toast.makeText(this@CreateTodoActivity, "Semua Field Harus di isi", Toast.LENGTH_SHORT).show()
            return
        }

        val todo = Todo(
            id = "",
            title = title,
            description = description,
        )

        lifecycleScope.launch {
            try {
                todoUsecase.createTodo(todo)
                Toast.makeText(this@CreateTodoActivity, "Sukses Menambah Task", Toast.LENGTH_SHORT).show()
                toTodoListPage()
            }catch (exc : Exception){
                Toast.makeText(this@CreateTodoActivity, exc.message, Toast.LENGTH_SHORT).show()            }
        }


    }

    fun toTodoListPage(){
        val intent = Intent(this, TodoActivity::class.java)
        startActivity(intent)
        finish()

    }
}