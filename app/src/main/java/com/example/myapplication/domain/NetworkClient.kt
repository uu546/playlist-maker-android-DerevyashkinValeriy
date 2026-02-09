package com.example.myapplication.domain

interface NetworkClient {
    suspend fun doRequest(dto: Any): Response
}