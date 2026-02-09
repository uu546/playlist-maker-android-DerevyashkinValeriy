package com.example.myapplication.data.dto

import com.example.myapplication.domain.Response

open class BaseResponse : Response {
    override var resultCode: Int = 0
}