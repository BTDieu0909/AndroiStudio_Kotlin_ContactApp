package com.osth.project_kotlin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.osth.project_kotlin.ui.theme.Project_KotlinTheme
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.*          // Box, Column, Spacer, fillMaxSize, padding
import androidx.compose.material3.*               // Scaffold, Text, Button, Card
import androidx.compose.runtime.*                 // @Composable, remember, mutableStateOf
import androidx.compose.ui.Alignment


class TestKotlin : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Project_KotlinTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    //nội dung màn hình
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Greeting2(
                                name = "Android",
                                modifier = Modifier.padding(innerPadding)
                            )
                            CounterCard()
                        }
                    }
                }
            }
        }
    }
}


    @Composable
    fun Greeting2(name: String, modifier: Modifier = Modifier) {
        Text(text = "Hello $name!", modifier = modifier)
    }

    @Composable
    fun CounterCard() {
        var count by remember { mutableIntStateOf(0) }
        Card {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "Bạn đã bấm: $count lần")
                Spacer(Modifier.height(12.dp))
                Button(onClick = { count++ }) {
                    Text("Tăng +1")
                }
            }
        }
    }

    @Preview(showBackground = true)
    @Composable
    fun TestKotlinPreview() {
        Project_KotlinTheme {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Greeting2("Android")
                Spacer(Modifier.height(16.dp))
                CounterCard()
            }
        }
    }   