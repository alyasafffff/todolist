package com.example.todolist

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.todolist.adapter.TodoAdapter
import com.example.todolist.databinding.ActivityTodoBinding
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
    }

    fun setupRecyclerView(){
        todoAdapter = TodoAdapter(mutableListOf())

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
}