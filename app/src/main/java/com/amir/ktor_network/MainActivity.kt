package com.amir.ktor_network

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.amir.ktor_network.auth.AuthRepositoryImpl
import com.amir.ktor_network.auth.LoginUseCase
import com.amir.ktor_netwrok.NetworkError
import com.amir.ktor_netwrok.NetworkResult

class MainActivity : AppCompatActivity() {

    private val repository = AuthRepositoryImpl()
    private val loginUseCase = LoginUseCase(repository)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        lifecycleScope.launchWhenStarted {
            val posts = loginUseCase.invoke(email = "emilys", password = "emilyspassa")
            println("ResponseAmir  :  $posts")

            when (posts) {
                is NetworkResult.Success -> {
                    println("Login Success: ${posts.data}")
                }

                is NetworkResult.Failure -> {
                    when (val error = posts.error) {
                        is NetworkError.Exception -> {}
                        is NetworkError.Http -> println("ResponseAmirError: ${error.message}")
                    }
                }
            }
        }
    }
}