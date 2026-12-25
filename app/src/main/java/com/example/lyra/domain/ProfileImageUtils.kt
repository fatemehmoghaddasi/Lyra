package com.example.lyra.domain

fun String.toProfileImageUrl(): String {
    if (isBlank() || !contains("/upload/")) {
        return this
    }

    return replace(
        "/upload/",
        "/upload/f_auto,q_auto,w_512,h_512,c_fill/"
    )
}