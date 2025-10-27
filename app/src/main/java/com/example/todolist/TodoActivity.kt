package com.example.todolist

import android.content.Intent
import android.os.Bundle
import android.os.Message
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.todolist.adapter.TodoAdapter
import com.example.todolist.databinding.ActivityTodoBinding
import com.example.todolist.entity.Todo
import com.example.todolist.usecase.TodoUsecase
import kotlinx.coroutines.launch

class TodoActivity : AppCompatActivity() {
    private lateinit var activitiBinding: ActivityTodoBinding
    private lateinit var todoAdapter: TodoAdapter
    private lateinit var todoUsecase: TodoUsecase


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        activitiBinding = ActivityTodoBinding.inflate(layoutInflater)
        todoUsecase = TodoUsecase()
        setContentView(activitiBinding.root)



        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupRecyclerView()
        initializeData()
        registerEvents()
    }

    fun registerEvents(){
        activitiBinding.tombolTambah.setOnClickListener{
            toCreateTodoPage()
        }
    }

    fun setupRecyclerView(){
        todoAdapter = TodoAdapter(mutableListOf(), object : TodoAdapter.TodoItemEvents{
            override fun onDelete(todo: Todo) {
                val builder = AlertDialog.Builder(this@TodoActivity)
                builder.setTitle("Konfirmasi Hapus Data")
                builder.setMessage("Apakah Anda Yakin Akan Menghapus Todo Ini?")

                builder.setPositiveButton("Ya"){dialog, _ ->
                    lifecycleScope.launch {
                        try {
                            todoUsecase.deleteTodo(todo.id )
                            displayMessage("Berhasil Menghapus Todo")
                        }catch (exc : Exception){
                            displayMessage("Gagal Menghapus Todo")
                        }
                        initializeData()
                    }
                }
                builder.setNegativeButton("Tidak"){dialog,_ ->
                    dialog.dismiss()
                }
                val  dialog = builder.create()
                dialog.show()
            }

            override fun onEdit(todo: Todo) {
                val intent = Intent(this@TodoActivity, EditTodoActivity::class.java)
                intent.putExtra("todo.item.id", todo.id)
                startActivity(intent)
            }
        })
        activitiBinding.container.adapter = todoAdapter
        activitiBinding.container.layoutManager = LinearLayoutManager(this)
    }

    fun initializeData(){
        activitiBinding.container.visibility = View.GONE
        activitiBinding.loading.visibility = View.VISIBLE

        lifecycleScope.launch {
            val data = todoUsecase.getTodo()
            activitiBinding.container.visibility = View.VISIBLE
            activitiBinding.loading.visibility = View.GONE

            todoAdapter.updateDataShet(data)
        }
    }

    fun displayMessage(message: String){
        Toast.makeText(this@TodoActivity, message, Toast.LENGTH_SHORT).show()
    }

    fun toCreateTodoPage(){
        val intent = Intent(this, CreateTodoActivity::class.java)
        startActivity(intent)
    }
}