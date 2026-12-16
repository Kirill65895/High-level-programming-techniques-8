package com.example.access.cli

import com.example.access.application.AccessService
import com.example.access.domain.Code
import com.example.access.domain.DatabaseConnectionException
import com.example.access.domain.DatabaseQueryException
import kotlinx.cli.ArgParser
import kotlinx.cli.ArgType
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.CommandLineRunner
import org.springframework.boot.ExitCodeGenerator
import org.springframework.stereotype.Component

@Component
class CliRunner @Autowired constructor(private val accessService: AccessService) : CommandLineRunner, ExitCodeGenerator {
    private val logger = LoggerFactory.getLogger(CliRunner::class.java)
    private var resultCode: Int = Code.OK

    override fun getExitCode(): Int = resultCode

    override fun run(vararg args: String) {
        resultCode = execute(args)
    }

    private fun execute(args: Array<out String>): Int {
        if (args.any { it == "-h" || it == "--help" }) {
            println(HELP_TEXT)
            return Code.HELP
        }

        val parser = ArgParser("app")
        val login by parser.option(ArgType.String, "login", "l", "Логин")
        val password by parser.option(ArgType.String, "password", "p", "Пароль")
        val action by parser.option(ArgType.String, "action", "a", "Действие")
        val resource by parser.option(ArgType.String, "resource", "r", "Путь до ресурса")
        val volume by parser.option(ArgType.String, "volume", "v", "Объем")

        try {
            parser.parse(args)
        } catch (e: Exception) {
            println(HELP_TEXT)
            return Code.HELP
        }

        val loginValue = login ?: return printHelp()
        val passwordValue = password ?: return printHelp()
        val actionValue = action ?: return printHelp()
        val resourceValue = resource ?: return printHelp()
        val volumeValue = volume ?: return printHelp()

        return try {
            accessService.checkAccess(loginValue, passwordValue, actionValue, resourceValue, volumeValue)
        } catch (e: DatabaseConnectionException) {
            logger.error("Database connection failed", e)
            Code.DATABASE_CONNECTION_ERROR
        } catch (e: DatabaseQueryException) {
            logger.error("Database query failed", e)
            Code.DATABASE_QUERY_ERROR
        } catch (e: Exception) {
            logger.error("Unexpected application error", e)
            Code.DATABASE_QUERY_ERROR
        }
    }

    private fun printHelp(): Int {
        println(HELP_TEXT)
        return Code.HELP
    }
}
