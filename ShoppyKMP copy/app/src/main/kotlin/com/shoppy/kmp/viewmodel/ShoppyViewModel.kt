package com.shoppy.kmp.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shoppy.kmp.BuildConfig
import com.shoppy.kmp.data.api.ProductSearchService
import com.shoppy.kmp.data.model.Product
import com.shoppy.kmp.ui.components.OrbState
import io.elevenlabs.ConversationClient
import io.elevenlabs.ConversationConfig
import io.elevenlabs.ConversationSession
import io.elevenlabs.ClientTool
import io.elevenlabs.ClientToolResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import android.util.Log

private const val TAG = "ShoppyViewModel"

data class ShoppyUiState(
    val orbState: OrbState = OrbState.IDLE,
    val agentResponse: String = "",
    val userTranscript: String = "",
    val vadScore: Float = 0f,
    val isMuted: Boolean = false,
    val isConversationActive: Boolean = false,
    val products: List<Product> = emptyList(),
    val error: String? = null
)

class ShoppyViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ShoppyUiState())
    val uiState: StateFlow<ShoppyUiState> = _uiState.asStateFlow()

    private val productSearchService = ProductSearchService()
    private var session: ConversationSession? = null

    private val json = Json { ignoreUnknownKeys = true }

    fun startConversation(context: Context) {
        if (session != null) return

        _uiState.update { it.copy(orbState = OrbState.CONNECTING, error = null) }

        viewModelScope.launch {
            try {
                val config = ConversationConfig(
                    agentId = BuildConfig.ELEVENLABS_AGENT_ID,
                    onConnect = { conversationId ->
                        _uiState.update {
                            it.copy(
                                orbState = OrbState.LISTENING,
                                isConversationActive = true
                            )
                        }
                    },
                    onDisconnect = { reason ->
                        _uiState.update {
                            it.copy(
                                orbState = OrbState.IDLE,
                                isConversationActive = false,
                                agentResponse = "",
                                userTranscript = ""
                            )
                        }
                        session = null
                    },
                    onModeChange = { mode ->
                        // Use string representation to handle mode changes
                        val modeStr = mode.name
                        _uiState.update {
                            it.copy(
                                orbState = when (modeStr) {
                                    "SPEAKING" -> OrbState.SPEAKING
                                    "LISTENING" -> OrbState.LISTENING
                                    else -> it.orbState
                                }
                            )
                        }
                    },
                    onStatusChange = { status ->
                        // Use string representation to handle status changes
                        val statusStr = status.name
                        when (statusStr) {
                            "CONNECTED" -> {
                                _uiState.update {
                                    it.copy(
                                        orbState = OrbState.LISTENING,
                                        isConversationActive = true
                                    )
                                }
                            }
                            "CONNECTING" -> {
                                _uiState.update { it.copy(orbState = OrbState.CONNECTING) }
                            }
                            "DISCONNECTED", "DISCONNECTING", "ERROR" -> {
                                _uiState.update {
                                    it.copy(
                                        orbState = OrbState.IDLE,
                                        isConversationActive = false
                                    )
                                }
                            }
                        }
                    },
                    onUserTranscript = { transcript ->
                        _uiState.update { it.copy(userTranscript = transcript) }
                    },
                    onAgentResponse = { response ->
                        _uiState.update {
                            it.copy(
                                agentResponse = response,
                                userTranscript = ""
                            )
                        }
                    },
                    onVadScore = { score ->
                        _uiState.update { it.copy(vadScore = score) }
                    },
                    onAudioLevelChanged = { level ->
                        _uiState.update { it.copy(vadScore = level) }
                    },
                    clientTools = mapOf(
                        "searchProducts" to object : ClientTool {
                            override suspend fun execute(parameters: Map<String, Any>): ClientToolResult? {
                                Log.d(TAG, "🔧 searchProducts tool CALLED with parameters: $parameters")

                                val query = parameters["query"] as? String
                                    ?: run {
                                        Log.e(TAG, "❌ searchProducts: No query provided in parameters")
                                        return ClientToolResult.failure("No query provided")
                                    }

                                Log.d(TAG, "🔍 searchProducts: Query received = \"$query\"")

                                return try {
                                    val products = productSearchService.search(query)
                                    Log.d(TAG, "📦 searchProducts: ProductSearchService returned ${products.size} products")

                                    _uiState.update { it.copy(products = products) }

                                    if (products.isNotEmpty()) {
                                        val resultData = products.take(5).map { p ->
                                            mapOf(
                                                "title" to p.title,
                                                "price" to p.price,
                                                "rating" to (p.rating ?: 0f),
                                                "source" to p.source
                                            )
                                        }
                                        val jsonResult = json.encodeToString(resultData)
                                        Log.d(TAG, "✅ searchProducts: Returning ${resultData.size} products to ElevenLabs")
                                        Log.d(TAG, "📤 searchProducts: Result JSON = $jsonResult")
                                        ClientToolResult.success(jsonResult)
                                    } else {
                                        val noResultMsg = "No products found for: $query"
                                        Log.d(TAG, "⚠️ searchProducts: $noResultMsg")
                                        ClientToolResult.success(noResultMsg)
                                    }
                                } catch (e: Exception) {
                                    Log.e(TAG, "❌ searchProducts: Search failed", e)
                                    ClientToolResult.failure("Search failed: ${e.message}")
                                }
                            }
                        }
                    )
                )

                session = ConversationClient.startSession(config, context)

                // Observe mute state from session
                viewModelScope.launch {
                    session?.isMuted?.collect { muted ->
                        _uiState.update { it.copy(isMuted = muted) }
                    }
                }

                // Observe audio level from session
                viewModelScope.launch {
                    session?.audioLevel?.collect { level ->
                        _uiState.update { it.copy(vadScore = level) }
                    }
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        error = "Failed to start conversation: ${e.message}",
                        orbState = OrbState.IDLE
                    )
                }
            }
        }
    }

    fun endConversation() {
        viewModelScope.launch {
            try {
                session?.endSession()
            } catch (_: Exception) { }
            session = null
            _uiState.update {
                it.copy(
                    orbState = OrbState.IDLE,
                    isConversationActive = false,
                    agentResponse = "",
                    userTranscript = "",
                    vadScore = 0f
                )
            }
        }
    }

    fun toggleMute() {
        viewModelScope.launch {
            try {
                session?.toggleMute()
            } catch (_: Exception) { }
        }
    }

    fun clearProducts() {
        _uiState.update { it.copy(products = emptyList()) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    override fun onCleared() {
        super.onCleared()
        viewModelScope.launch {
            try {
                session?.endSession()
            } catch (_: Exception) { }
        }
        productSearchService.close()
    }
}
