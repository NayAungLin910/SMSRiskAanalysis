package com.example.smsriskanalysis.ai

import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Conversation
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import kotlinx.coroutines.ExecutorCoroutineDispatcher
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.withContext
import java.util.concurrent.Executors

class GemmaModelManager {
    private val dispatcher: ExecutorCoroutineDispatcher =
        Executors.newSingleThreadExecutor().asCoroutineDispatcher()

    private var engine: Engine? = null
    private var conversation: Conversation? = null

    @Volatile
    var isInitialized: Boolean = false
        private set

    @Volatile
    private var isClosed: Boolean = false

    // Initialize the model
    suspend fun initialize(modelPath: String) {
        check(!isClosed) {
            "GemmaModelManager has already been closed."
        }

        withContext(dispatcher) {
            check(!isInitialized) {
                "Gemma model is already initialized."
            }

            val newEngine = Engine(
                EngineConfig(
                    modelPath,
                    backend = Backend.CPU()
                )
            )

            try {
                newEngine.initialize()

                val newConveresation = newEngine.createConversation()

                engine = newEngine
                conversation = newConveresation
                isInitialized = true
            } catch (exception: Throwable) {
                runCatching {
                    newEngine.close()
                }
            }

            newEngine.initialize()
            engine = newEngine
            isInitialized = true
        }
    }

    suspend fun close() {
        if (isClosed) return
        withContext(dispatcher) {
            if (isClosed) return@withContext

            try {
                conversation?.close()
                conversation = null

                engine?.close()
                engine = null
            } finally {
                isInitialized = false
                isClosed = true
            }
        }

        dispatcher.close()
    }

    suspend fun generateResponse(prompt: String): String {
        return withContext(dispatcher) {
            check(isInitialized) {
                "Gemma model is not initialized."
            }

            val activeEngine = engine ?: error("Gemma engine is unavailable.")

            activeEngine.createConversation().use { conversation ->
                val response = conversation.sendMessage(prompt)
                response.toString()
            }
        }
    }
}