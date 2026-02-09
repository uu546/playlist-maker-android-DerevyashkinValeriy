package com.example.myapplication.domain

interface NetworkClient {
    fun doRequest(dto: Any): Response
}