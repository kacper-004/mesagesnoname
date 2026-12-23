package pl.dymek

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun App(vm: ChatViewModel) {
    val chat = vm.chats.firstOrNull { it.id == vm.openId }
    if (chat == null) {
        ChatList(vm)
    } else {
        BackHandler { vm.openId = null }
        Conversation(vm, chat)
    }
}

@Composable
private fun ChatList(vm: ChatViewModel) {
    Scaffold(topBar = { TopAppBar(title = "Czaty") }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = padding,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(vm.chats, key = { it.id }) { chat ->
                Card(Modifier.padding(horizontal = 12.dp).fillMaxWidth()) {
                    Row(
                        Modifier.fillMaxWidth().clickable { vm.openId = chat.id }.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier.size(52.dp).clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) { Text(chat.name.take(1), fontSize = 22.sp, color = MaterialTheme.colorScheme.onPrimaryContainer) }
                        Column(Modifier.padding(start = 14.dp)) {
                            Text(chat.name, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                            Text(
                                chat.messages.last().text,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Conversation(vm: ChatViewModel, chat: Chat) {
    val list = rememberLazyListState()
    LaunchedEffect(chat.messages.size) { list.animateScrollToItem(chat.messages.lastIndex) }

    Scaffold(
        topBar = {
            SmallTopAppBar(
                title = chat.name,
                navigationIcon = {
                    TextButton(onClick = { vm.openId = null }) {
                        Text("←", Modifier.semantics { contentDescription = "Wstecz" }, fontSize = 24.sp)
                    }
                },
            )
        },
        bottomBar = {
            Row(
                Modifier.fillMaxWidth().navigationBarsPadding().imePadding().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextField(
                    value = chat.draft,
                    onValueChange = { chat.draft = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { androidx.compose.material3.Text("Wiadomość") },
                    shape = RoundedCornerShape(28.dp),
                    maxLines = 4,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { vm.send(chat) }),
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                        unfocusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                    ),
                )
                Spacer(Modifier.width(8.dp))
                FilledIconButton(
                    onClick = { vm.send(chat) },
                    shapes = IconButtonDefaults.shapes(),
                    modifier = Modifier.size(56.dp),
                    enabled = chat.draft.isNotBlank(),
                ) { androidx.compose.material3.Text("➤", Modifier.semantics { contentDescription = "Wyślij" }) }
            }
        },
    ) { padding ->
        LazyColumn(
            state = list,
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(chat.messages) { Bubble(it) }
        }
    }
}

@Composable
private fun Bubble(message: Message) {
    val scheme = MaterialTheme.colorScheme
    Box(
        Modifier.fillMaxWidth(),
        contentAlignment = if (message.mine) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Text(
            message.text,
            color = if (message.mine) scheme.onPrimary else scheme.onSurface,
            modifier = Modifier
                .widthIn(max = 300.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 24.dp, topEnd = 24.dp,
                        bottomStart = if (message.mine) 24.dp else 6.dp,
                        bottomEnd = if (message.mine) 6.dp else 24.dp,
                    ),
                )
                .background(if (message.mine) scheme.primary else scheme.surfaceContainerHighest)
                .padding(horizontal = 16.dp, vertical = 10.dp),
        )
    }
}
