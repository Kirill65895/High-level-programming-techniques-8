package com.example.access

import org.springframework.boot.SpringApplication
import org.springframework.boot.autoconfigure.SpringBootApplication
import kotlin.system.exitProcess

@SpringBootApplication
class AccessControlApplication

fun main(args: Array<String>) {
    val application = SpringApplication(AccessControlApplication::class.java)
    val context = application.run(*args)
    exitProcess(SpringApplication.exit(context))
}
