package com.example.todolist

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.todolist.databinding.ActivityEditTodoBinding
import com.example.todolist.entity.Todo
import com.example.todolist.usecase.TodoUsecase
import kotlinx.coroutines.launch

class EditTodoActivity : AppCompatActivity() {

    private lateinit var activityBinding: ActivityEditTodoBinding
    private lateinit var todoItemId : String
    private lateinit var todoUsecase: TodoUsecase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()


        activityBinding = ActivityEditTodoBinding.inflate(layoutInflater)
        setContentView(activityBinding.root)
        setSupportActionBar(activityBinding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        activityBinding.toolbar.setNavigationOnClickListener {

            finish()

        }


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        todoItemId = intent.getStringExtra("todo.item.id").toString()
        todoUsecase = TodoUsecase()
        registerEvents()
    }



    fun loadTodo(){
        lifecycleScope.launch {
            val todo = todoUsecase.getTodo(todoItemId)
            if (todo == null) {
                val intent = Intent(this@EditTodoActivity, TodoActivity::class.java)
                startActivity(intent)
                finish()
            }

            activityBinding.title.setText(todo?.title)
            activityBinding.description.setText(todo?.description)
        }
    }

    override fun onStart() {
        super.onStart()
        loadTodo()
    }

    fun registerEvents(){
        activityBinding.tombolEdit.setOnClickListener{
            lifecycleScope.launch {
                val title = activityBinding.title.text.toString()
                val description = activityBinding.description.text.toString()
                val payload = Todo(
                    id = todoItemId,
                    title = title,
                    description = description,
                )
                try {
                    todoUsecase.updateTodo(payload)
                    val intent = Intent(this@EditTodoActivity, TodoActivity::class.java)
                    startActivity(intent)
                    displayMessage("Berhasil Memperbarui Todo")

                }catch ( exc : Exception){
                    displayMessage("Gagal Memperbarui Todo : ${exc.message}")
                }
            }
        }
    }

    fun displayMessage(message : String){
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}