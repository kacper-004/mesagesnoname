package pl.dymek

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

data class Message(val text: String, val mine: Boolean)

class Chat(val id: Int, val name: String, first: String) {
    val messages = mutableStateListOf(Message(first, false))
    var draft by mutableStateOf("")
}

class ChatViewModel : ViewModel() {
    val chats = listOf(
        Chat(1, "Ola", "Widzimy się o 18?"),
        Chat(2, "Kuba", "Wysłałem Ci zdjęcia 📸"),
        Chat(3, "Ekipa", "Kto bierze pizzę? 🍕"),
    )
    var openId by mutableStateOf<Int?>(null)

    fun send(chat: Chat) {
        val text = chat.draft.trim()
        if (text.isEmpty()) return
        chat.messages.add(Message(text, true))
        chat.draft = ""
    }
}
