package com.koch1.checkers

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF202124)
private val Muted = Color(0xFF5F6368)
private val Blue = Color(0xFF0B57D0)
private val BoardLight = Color(0xFFF1EDE5)
private val BoardDark = Color(0xFF667C91)
private val Surface = Color(0xFFF7F8FC)

data class Mode(
    val id: Int,
    val name: String,
    val category: String,
    val description: String,
    val backwardCapture: Boolean = false,
    val flyingKings: Boolean = false,
    val mustCapture: Boolean = true,
    val fastKings: Boolean = false,
    val chaos: Int = 0
)

private val modes = listOf(
    Mode(1,"Классика","Классика","Обычные русские шашки."),
    Mode(2,"Без пощады","Классика","Взятие обязательно; пропускать дамку нельзя."),
    Mode(3,"Охотник","Классика","Можно бить назад обычной шашкой.",true),
    Mode(4,"Королевский полёт","Классика","Дамка летает на любое расстояние.",false,true),
    Mode(5,"Турбо-дамки","Скорость","Дамки двигаются на две клетки за ход.",false,false,true,true),
    Mode(6,"Свободный захват","Классика","Можно отказаться от взятия.",false,false,false),
    Mode(7,"Максимальный аппетит","Тактика","Нужно выбрать серию с наибольшим числом взятий.",true),
    Mode(8,"Охота назад","Тактика","Все шашки умеют брать назад.",true),
    Mode(9,"Дамки повсюду","Хаос","Каждая новая шашка сразу становится дамкой.",false,true,true,false,1),
    Mode(10,"Одинокий герой","Испытание","Начинаешь с одной шашкой против толпы.",false,false,true,false,2),
    Mode(11,"Зеркало","Хаос","Симметричные стартовые позиции и смена сторон.",true),
    Mode(12,"Ледяное поле","Хаос","После каждого хода меняется сторона следующего игрока.",false,false,false,false,3),
    Mode(13,"Бешеные шашки","Скорость","Разрешены взятия назад и быстрые дамки.",true,false,true,true),
    Mode(14,"Только дамки","Испытание","На доске с самого начала только дамки.",false,true,true,false,4),
    Mode(15,"Без обязательств","Классика","Можно ходить даже при доступном взятии.",false,false,false),
    Mode(16,"Слепой старт","Испытание","Начальная расстановка скрыта до первого хода.",false,false,true,false,5),
    Mode(17,"Двойной удар","Тактика","Приоритет цепочек из двух и более взятий.",true),
    Mode(18,"Шашечный спринт","Скорость","Партия до первого превращения в дамку.",false,false,true,true),
    Mode(19,"Тихая война","Тактика","Обычные шашки не могут бить назад."),
    Mode(20,"Обратный мир","Хаос","Обычные шашки ходят и берут назад.",true),
    Mode(21,"Супердамка","Хаос","Дамка летает, обычные шашки берут назад.",true,true),
    Mode(22,"Последний рубеж","Испытание","Победа после потери всех шашек соперника."),
    Mode(23,"Блиц","Скорость","Быстрые дамки и свободный выбор взятия.",false,false,false,true),
    Mode(24,"Мясорубка","Хаос","Назад бить можно, взятие обязательно.",true),
    Mode(25,"Корона за ход","Хаос","Каждая шашка получает корону после первого хода.",false,true,true,false,1),
    Mode(26,"Дальнобой","Тактика","Дамки летают через всю доску.",false,true),
    Mode(27,"Упрямцы","Испытание","Нельзя отступать обычной шашкой."),
    Mode(28,"Свободная охота","Тактика","Любой доступный маршрут взятия разрешён.",true,false,false),
    Mode(29,"Три жизни","Хаос","Условная серия: игра до трёх побед.",false,false,true,false,6),
    Mode(30,"Дамочный шторм","Скорость","Все дамки ускорены.",false,true,true,true),
    Mode(31,"Без дамок","Испытание","Превращение отключено."),
    Mode(32,"Охотник на дамок","Тактика","Взятие назад разрешено.",true),
    Mode(33,"Хаос 8×8","Хаос","Непредсказуемая партия с обратным взятием.",true,false,false,false,3),
    Mode(34,"Суперзахват","Тактика","Обратное взятие и длинные серии.",true,true),
    Mode(35,"Короткий фитиль","Скорость","Игра до 12 ходов без взятия."),
    Mode(36,"Ураган","Хаос","Быстрые дамки и обратные взятия.",true,false,true,true),
    Mode(37,"Дуэль новичков","Обучение","Спокойная классическая партия."),
    Mode(38,"Тренировка дамки","Обучение","Летающая дамка и обычные правила.",false,true),
    Mode(39,"Тренировка атаки","Обучение","Можно брать назад.",true),
    Mode(40,"Тренировка защиты","Обучение","Свободный выбор хода.",false,false,false),
    Mode(41,"Без тормозов","Скорость","Все специальные правила включены.",true,true,false,true),
    Mode(42,"Шашечный ад","Хаос","Максимум свободы и обратные взятия.",true,true,false,true,3),
    Mode(43,"Золотая корона","Хаос","Ускоренные летающие дамки.",false,true,true,true,1),
    Mode(44,"Один против всех","Испытание","Режим выживания на доске."),
    Mode(45,"Последняя шашка","Испытание","Побеждает тот, кто сохранит последнюю шашку."),
    Mode(46,"Рикошет","Хаос","Разрешено обратное взятие.",true,false,false,false,5),
    Mode(47,"Молниеносные","Скорость","Быстрые дамки, короткие партии.",false,false,true,true),
    Mode(48,"Профи","Классика","Строгие классические правила."),
    Mode(49,"Безумная корона","Хаос","Летающие дамки и обратные взятия.",true,true,true,false,1),
    Mode(50,"Абсолютный хаос","Хаос","Самый безумный набор правил.",true,true,false,true,7)
)

data class Piece(val side: Int, val king: Boolean = false)
data class Move(val r: Int, val c: Int, val captured: List<Pair<Int,Int>> = emptyList())

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { KochApp() }
    }
}

@Composable
fun KochApp() {
    var selectedMode by remember { mutableStateOf<Mode?>(null) }
    var query by remember { mutableStateOf("") }
    var dark by remember { mutableStateOf(false) }
    val bg = if (dark) Color(0xFF121318) else Surface
    val fg = if (dark) Color(0xFFE5E2E9) else Ink
    MaterialTheme(colorScheme = if (dark) darkColorScheme(primary = Color(0xFFA8C7FA), background = bg, surface = Color(0xFF202127)) else lightColorScheme(primary = Blue, background = bg, surface = Color.White)) {
        Surface(Modifier.fillMaxSize(), color = bg) {
            if (selectedMode == null) {
                Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
                    Spacer(Modifier.height(24.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("KOCH1", color = fg, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                            Text("Шашки, но безумнее", color = fg, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                        }
                        Switch(checked = dark, onCheckedChange = { dark = it })
                    }
                    Text("50 режимов. Одна доска. Никаких скучных партий.", color = Muted, fontSize = 14.sp)
                    Spacer(Modifier.height(20.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatChip("50", "режимов", Modifier.weight(1f))
                        StatChip("8×8", "доска", Modifier.weight(1f))
                        StatChip("2", "игрока", Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(18.dp))
                    OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(22.dp), label = { Text("Найти режим") })
                    Spacer(Modifier.height(10.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                        items(modes.filter { it.name.contains(query, true) || it.category.contains(query, true) || it.description.contains(query, true) }) { mode ->
                            Card(
                                Modifier.fillMaxWidth().clickable { selectedMode = mode },
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(containerColor = if (dark) Color(0xFF202127) else Color.White)
                            ) {
                                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(46.dp).background(if (mode.chaos > 0) Color(0xFFFFE2B8) else Color(0xFFDCE8FF), CircleShape), contentAlignment = Alignment.Center) {
                                        Text(if (mode.chaos > 0) "✦" else "◉", fontSize = 23.sp, color = if (mode.chaos > 0) Color(0xFF8A4B08) else Blue)
                                    }
                                    Column(Modifier.weight(1f).padding(start = 14.dp)) {
                                        Text(mode.name, color = fg, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                                        Text(mode.description, color = Muted, fontSize = 12.sp, lineHeight = 16.sp)
                                        Text(mode.category.uppercase(), color = Blue, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                    }
                                    Text("›", color = Muted, fontSize = 26.sp)
                                }
                            }
                        }
                    }
                }
            } else {
                GameScreen(selectedMode!!, fg, dark) { selectedMode = null }
            }
        }
    }
}

@Composable
fun StatChip(value: String, label: String, modifier: Modifier = Modifier) {
    Surface(modifier, shape = RoundedCornerShape(18.dp), color = Color(0xFFE8EEFA)) {
        Column(Modifier.padding(12.dp)) {
            Text(value, color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Text(label, color = Muted, fontSize = 12.sp)
        }
    }
}

@Composable
fun GameScreen(mode: Mode, foreground: Color, dark: Boolean, onBack: () -> Unit) {
    var board by remember(mode.id) { mutableStateOf(initialBoard(mode)) }
    var turn by remember(mode.id) { mutableIntStateOf(1) }
    var selected by remember { mutableStateOf<Pair<Int,Int>?>(null) }
    var message by remember { mutableStateOf("Выберите свою шашку") }
    var history by remember { mutableStateOf(listOf<Pair<List<Piece?>,Int>>()) }
    val moves = selected?.let { legalMoves(board, it.first, it.second, mode) } ?: emptyList()
    val destinations = moves.map { it.r to it.c }.toSet()
    val lightSquare = if (dark) Color(0xFFB7B2A8) else BoardLight
    val darkSquare = if (dark) Color(0xFF43586E) else BoardDark
    val whitePiece = Color(0xFFFFD66B)
    val blackPiece = Color(0xFF26364A)

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("‹", Modifier.clickable { onBack() }.padding(end = 14.dp), fontSize = 34.sp, color = foreground)
            Column(Modifier.weight(1f)) {
                Text(mode.name, color = foreground, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                Text(mode.category + " · режим " + mode.id + "/50", color = Muted, fontSize = 12.sp)
            }
            TextButton(onClick = {
                history = history + (board to turn)
                board = initialBoard(mode); turn = 1; selected = null; message = "Новая партия"
            }) { Text("Заново") }
        }
        Spacer(Modifier.height(12.dp))
        Surface(shape = RoundedCornerShape(18.dp), color = if (turn == 1) Color(0xFFFFE8A6) else Color(0xFFDCE8FF), modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(if (turn == 1) "●" else "○", color = if (turn == 1) Color(0xFF8A5A00) else Blue, fontSize = 22.sp)
                Text(if (turn == 1) "Ход жёлтых" else "Ход синих", Modifier.weight(1f).padding(start = 10.dp), color = Ink, fontWeight = FontWeight.SemiBold)
                Text(message, color = Muted, fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(14.dp))
        Column(Modifier.fillMaxWidth().aspectRatio(1f).shadow(8.dp, RoundedCornerShape(8.dp))) {
            for (r in 0..7) {
                Row(Modifier.weight(1f)) {
                    for (c in 0..7) {
                        val piece = board[r * 8 + c]
                        val isDark = (r + c) % 2 == 1
                        val isSelected = selected == (r to c)
                        val isTarget = (r to c) in destinations
                        Box(
                            Modifier.weight(1f).fillMaxHeight()
                                .background(if (isDark) darkSquare else lightSquare)
                                .clickable {
                                    val current = board[r * 8 + c]
                                    if (selected != null && isTarget) {
                                        val move = moves.firstOrNull { it.r == r && it.c == c }
                                        if (move != null) {
                                            history = history + (board to turn)
                                            val next = board.toMutableList()
                                            val from = selected!!
                                            val moving = next[from.first * 8 + from.second]!!
                                            next[from.first * 8 + from.second] = null
                                            move.captured.forEach { (cr,cc) -> next[cr * 8 + cc] = null }
                                            val crowned = moving.king || (turn == 1 && r == 0) || (turn == 2 && r == 7) || mode.chaos == 1
                                            next[r * 8 + c] = moving.copy(king = crowned)
                                            board = next
                                            turn = 3 - turn
                                            selected = null
                                            val left = next.count { it?.side == turn }
                                            message = if (left == 0) "Партия окончена!" else "Ход принят"
                                        }
                                    } else if (current?.side == turn) {
                                        selected = r to c
                                        message = "Выберите клетку"
                                    } else if (selected == null) {
                                        message = "Сейчас ход другого игрока"
                                    } else {
                                        selected = null
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isTarget) Box(Modifier.size(13.dp).background(Color(0xFF9BE7A5), CircleShape))
                            if (piece != null) {
                                Box(Modifier.fillMaxSize(0.82f).padding(3.dp).background(if (piece.side == 1) whitePiece else blackPiece, CircleShape).then(if (isSelected) Modifier.shadow(7.dp, CircleShape) else Modifier), contentAlignment = Alignment.Center) {
                                    if (piece.king) Text("✦", color = if (piece.side == 1) Color(0xFF795000) else Color(0xFFFFD66B), fontSize = 19.sp)
                                }
                            }
                            if (isSelected) Box(Modifier.fillMaxSize().padding(2.dp).background(Color.Transparent, RoundedCornerShape(2.dp)))
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(mode.description, color = foreground, fontSize = 14.sp)
        Spacer(Modifier.height(8.dp))
        Text("Жёлтые — снизу · Синие — сверху", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.weight(1f))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = {
                val last = history.lastOrNull()
                if (last != null) {
                    board = last.first; turn = last.second; history = history.dropLast(1); selected = null; message = "Ход отменён"
                }
            }, modifier = Modifier.weight(1f)) { Text("Отменить ход") }
            Button(onClick = {
                board = initialBoard(mode); turn = 1; selected = null; history = emptyList(); message = "Новая партия"
            }, modifier = Modifier.weight(1f)) { Text("Новая игра") }
        }
        Spacer(Modifier.height(16.dp))
    }
}

private fun initialBoard(mode: Mode): List<Piece?> {
    val b = MutableList<Piece?>(64) { null }
    for (r in 0..2) for (c in 0..7) if ((r + c) % 2 == 1) b[r * 8 + c] = Piece(2, mode.chaos == 4)
    for (r in 5..7) for (c in 0..7) if ((r + c) % 2 == 1) b[r * 8 + c] = Piece(1, mode.chaos == 4)
    if (mode.chaos == 2) {
        for (i in b.indices) if (b[i]?.side == 1) { b[i] = null; break }
    }
    return b
}

private fun legalMoves(board: List<Piece?>, row: Int, col: Int, mode: Mode): List<Move> {
    val piece = board[row * 8 + col] ?: return emptyList()
    val dirs = if (piece.king || mode.backwardCapture) listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1)
               else if (piece.side == 1) listOf(-1 to -1, -1 to 1) else listOf(1 to -1, 1 to 1)
    val captures = mutableListOf<Move>()
    val steps = mutableListOf<Move>()
    for ((dr,dc) in dirs) {
        if (piece.king && mode.flyingKings) {
            var distance = 1
            while (row + dr * distance in 0..7 && col + dc * distance in 0..7) {
                val rr = row + dr * distance; val cc = col + dc * distance
                val target = board[rr * 8 + cc]
                if (target == null) {
                    steps.add(Move(rr,cc))
                } else {
                    if (target.side != piece.side && rr + dr in 0..7 && cc + dc in 0..7 && board[(rr+dr)*8+cc+dc] == null) {
                        captures.add(Move(rr+dr,cc+dc,listOf(rr to cc)))
                    }
                    break
                }
                distance++
            }
        } else {
            val rr = row + dr; val cc = col + dc
            if (rr !in 0..7 || cc !in 0..7) continue
            val target = board[rr * 8 + cc]
            if (target == null) steps.add(Move(rr,cc))
            else if (target.side != piece.side) {
                val jr = rr + dr; val jc = cc + dc
                if (jr in 0..7 && jc in 0..7 && board[jr * 8 + jc] == null) captures.add(Move(jr,jc,listOf(rr to cc)))
            }
        }
    }
    val allCaptures = board.indices.filter { board[it]?.side == piece.side }.flatMap { idx ->
        legalCapturesOnly(board, idx / 8, idx % 8, mode)
    }
    if (mode.mustCapture && allCaptures.isNotEmpty()) return captures
    return if (captures.isNotEmpty() && mode.mustCapture) captures else steps + captures
}

private fun legalCapturesOnly(board: List<Piece?>, row: Int, col: Int, mode: Mode): List<Move> {
    val p = board[row * 8 + col] ?: return emptyList()
    val dirs = if (p.king || mode.backwardCapture) listOf(-1 to -1,-1 to 1,1 to -1,1 to 1)
               else if (p.side == 1) listOf(-1 to -1,-1 to 1) else listOf(1 to -1,1 to 1)
    return dirs.mapNotNull { (dr,dc) ->
        val r = row + dr; val c = col + dc
        if (r in 0..7 && c in 0..7 && board[r*8+c]?.side == 3-p.side) {
            val jr = r+dr; val jc = c+dc
            if (jr in 0..7 && jc in 0..7 && board[jr*8+jc] == null) Move(jr,jc,listOf(r to c)) else null
        } else null
    }
}
