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

private val Ink = Color(0xFFFFF2DF)
private val Muted = Color(0xFFC1AFCB)
private val Blue = Color(0xFFFF4C8B)
private val BoardLight = Color(0xFFFFD978)
private val BoardDark = Color(0xFF4A2168)
private val Surface = Color(0xFF21132E)

enum class MoveStyle {
    DIAGONAL, FORWARD, SIDEWAYS, FORWARD_SIDE, ORTHOGONAL, CROSS,
    KNIGHT, HOPPER, SLIDER, FORWARD_TWO, BACK_DIAGONAL, TELEPORT, KING_ONLY
}

enum class BoardLayout {
    CLASSIC, FULL_ROWS, SIDE_LINES, CORNERS, CENTER, CROSS, STAGGERED, RING
}

data class Mode(
    val id: Int,
    val name: String,
    val category: String,
    val description: String,
    val style: MoveStyle = MoveStyle.DIAGONAL,
    val layout: BoardLayout = BoardLayout.CLASSIC,
    val flyingKings: Boolean = false,
    val mustCapture: Boolean = true,
    val allKings: Boolean = false
)

private val modes = listOf(
    Mode(1,"Классика","База","Обычные диагональные шашки с летающими дамками.", layout=BoardLayout.CLASSIC, flyingKings=true),
    Mode(2,"Марш-бросок","Движение","Обычные фигуры ходят только прямо вперёд.", MoveStyle.FORWARD),
    Mode(3,"Боковой беспредел","Движение","Фигуры двигаются только влево и вправо.", MoveStyle.SIDEWAYS, BoardLayout.SIDE_LINES),
    Mode(4,"Фланговый марш","Движение","Только вперёд и по горизонтали. Диагонали запрещены.", MoveStyle.FORWARD_SIDE),
    Mode(5,"Городские улицы","Движение","Ход только по прямым: вперёд и по бокам.", MoveStyle.ORTHOGONAL, BoardLayout.FULL_ROWS),
    Mode(6,"Восемь направлений","Движение","Можно шагать по всем восьми направлениям.", MoveStyle.CROSS, BoardLayout.CENTER),
    Mode(7,"Конница","Движение","Фигуры ходят буквой «Г», как шахматный конь.", MoveStyle.KNIGHT, BoardLayout.FULL_ROWS),
    Mode(8,"Прыгун","Движение","Перепрыгивай через соседнюю фигуру и занимай клетку за ней.", MoveStyle.HOPPER, BoardLayout.STAGGERED),
    Mode(9,"Снайпер","Движение","Дальние диагональные ходы на любое число свободных клеток.", MoveStyle.SLIDER, BoardLayout.CENTER, true),
    Mode(10,"Двойной шаг","Движение","Можно пройти прямо вперёд на одну или две клетки.", MoveStyle.FORWARD_TWO),
    Mode(11,"Задний ход","Движение","Обычные фигуры ходят по диагонали во все стороны.", MoveStyle.BACK_DIAGONAL),
    Mode(12,"Только короли","Арена","Все начинают дамками; обычных шашек нет.", MoveStyle.KING_ONLY, BoardLayout.FULL_ROWS, true, true, true),
    Mode(13,"Телепорт","Хаос","За ход можно переместиться на любую свободную клетку.", MoveStyle.TELEPORT, BoardLayout.RING, false, false),
    Mode(14,"Без тормозов","Хаос","Все восемь направлений и свободный выбор взятия.", MoveStyle.CROSS, BoardLayout.STAGGERED, false, false),
    Mode(15,"Левый фланг","Арена","Только горизонтальные ходы; старт с боковых линий.", MoveStyle.SIDEWAYS, BoardLayout.SIDE_LINES, false, false),
    Mode(16,"Правый фланг","Арена","Вперёд и вправо/влево, широкая стартовая зона.", MoveStyle.FORWARD_SIDE, BoardLayout.FULL_ROWS),
    Mode(17,"Узкий мост","Тактика","Только прямой ход вперёд по центральным дорожкам.", MoveStyle.FORWARD, BoardLayout.CROSS),
    Mode(18,"Лабиринт","Тактика","Диагональные шашки стартуют в шахматной расстановке.", MoveStyle.DIAGONAL, BoardLayout.STAGGERED),
    Mode(19,"Длинные ноги","Движение","Каждая фигура может скользить по диагонали.", MoveStyle.SLIDER, BoardLayout.CLASSIC, true),
    Mode(20,"Летающий марш","Движение","Длинные прямые ходы только вперёд.", MoveStyle.FORWARD_TWO, BoardLayout.SIDE_LINES, true),
    Mode(21,"Шахматный конь","Движение","Прыжки буквой «Г»; можно снимать фигуру на клетке приземления.", MoveStyle.KNIGHT, BoardLayout.CORNERS, false, false),
    Mode(22,"Таран","Движение","Прыжок через врага по прямой — единственный способ атаки.", MoveStyle.HOPPER, BoardLayout.FULL_ROWS),
    Mode(23,"Диагональный шторм","Арена","Дальнобойные диагонали и обязательное взятие.", MoveStyle.SLIDER, BoardLayout.RING, true),
    Mode(24,"Крестовый поход","Арена","Прямые и диагональные шаги во все стороны.", MoveStyle.CROSS, BoardLayout.CORNERS),
    Mode(25,"Коридор","Тактика","Ходы только по вертикали и горизонтали.", MoveStyle.ORTHOGONAL, BoardLayout.CROSS),
    Mode(26,"Разворот","Хаос","Движение вперёд, назад и в стороны — без диагоналей.", MoveStyle.CROSS, BoardLayout.FULL_ROWS),
    Mode(27,"Квадратная армия","Арена","Полные ряды фигур вместо привычных тёмных клеток.", MoveStyle.DIAGONAL, BoardLayout.FULL_ROWS),
    Mode(28,"Четыре крепости","Арена","Стартовые позиции собраны в четырёх углах поля.", MoveStyle.DIAGONAL, BoardLayout.CORNERS),
    Mode(29,"Центральный плацдарм","Арена","Бой начинается с центральных полос поля.", MoveStyle.FORWARD_SIDE, BoardLayout.CENTER),
    Mode(30,"Кольцо смерти","Арена","Стартовые позиции образуют кольцевые фланги.", MoveStyle.CROSS, BoardLayout.RING),
    Mode(31,"Только вперёд — жёстко","Испытание","Ни шага назад и ни шага вбок. Только вперёд.", MoveStyle.FORWARD, BoardLayout.STAGGERED),
    Mode(32,"Боковой король","Испытание","Только боковые перемещения, даже после коронации.", MoveStyle.SIDEWAYS, BoardLayout.CORNERS, true),
    Mode(33,"Конный хаос","Хаос","Конные прыжки и старт из четырёх углов.", MoveStyle.KNIGHT, BoardLayout.CORNERS, false, false),
    Mode(34,"Прыжок веры","Хаос","Прыгуны, широкая расстановка и свободное взятие.", MoveStyle.HOPPER, BoardLayout.RING, false, false),
    Mode(35,"Шахматная сетка","Тактика","Фигуры стоят не рядами, а в смещённой сетке.", MoveStyle.DIAGONAL, BoardLayout.STAGGERED),
    Mode(36,"Узкий фронт","Тактика","Обе армии выходят на поле через центральные колонки.", MoveStyle.FORWARD_SIDE, BoardLayout.CROSS),
    Mode(37,"Стрела","Движение","Двойной прямой шаг и классическое обязательное взятие.", MoveStyle.FORWARD_TWO),
    Mode(38,"Сверхдамки","Хаос","Все фигуры — дамки с дальним диагональным ходом.", MoveStyle.SLIDER, BoardLayout.CLASSIC, true, true, true),
    Mode(39,"Линия фронта","Движение","Ходить разрешено только по прямым линиям.", MoveStyle.ORTHOGONAL, BoardLayout.SIDE_LINES),
    Mode(40,"Восемь дорог","Хаос","Свободное движение по любому соседнему направлению.", MoveStyle.CROSS, BoardLayout.RING, false, false),
    Mode(41,"Слалом","Тактика","Только диагонали, но расстановка змейкой.", MoveStyle.DIAGONAL, BoardLayout.STAGGERED),
    Mode(42,"Молниеносный конь","Скорость","Конные прыжки с широкими стартовыми рядами.", MoveStyle.KNIGHT, BoardLayout.FULL_ROWS, false, false),
    Mode(43,"Охотник","Тактика","Диагональное движение во все стороны.", MoveStyle.BACK_DIAGONAL),
    Mode(44,"Охота без правил","Хаос","Телепортация и возможность отказаться от взятия.", MoveStyle.TELEPORT, BoardLayout.CORNERS, false, false),
    Mode(45,"Силовой клин","Арена","Пешки идут прямо вперёд через центральный коридор.", MoveStyle.FORWARD, BoardLayout.CROSS),
    Mode(46,"Боковая мясорубка","Хаос","Все сражения идут по горизонтали.", MoveStyle.SIDEWAYS, BoardLayout.FULL_ROWS, false, false),
    Mode(47,"Королевский крест","Арена","Дамки и пешки используют все восемь направлений.", MoveStyle.CROSS, BoardLayout.CENTER, true),
    Mode(48,"Прыжки через строй","Тактика","Прыжки через противника по вертикали и горизонтали.", MoveStyle.HOPPER, BoardLayout.SIDE_LINES),
    Mode(49,"Смешанная армия","Хаос","Дальние диагонали на поле с четырьмя стартовыми зонами.", MoveStyle.SLIDER, BoardLayout.CORNERS, true, false),
    Mode(50,"Абсолютный дурдом","Хаос","Телепорт, свободное взятие и стартовое кольцо.", MoveStyle.TELEPORT, BoardLayout.RING, false, false)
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
    val bg = if (dark) Color(0xFF090611) else Surface
    val fg = Ink
    MaterialTheme(colorScheme = if (dark) darkColorScheme(primary = Color(0xFFA8C7FA), background = bg, surface = Color(0xFF202127)) else lightColorScheme(primary = Blue, background = bg, surface = Color.White)) {
        Surface(Modifier.fillMaxSize(), color = bg) {
            if (selectedMode == null) {
                Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
                    Spacer(Modifier.height(24.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("KOCH1", color = fg, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                            Text("ШАШЕЧНЫЙ БЕСПРЕДЕЛ", color = fg, fontSize = 27.sp, fontWeight = FontWeight.Black, letterSpacing = 0.3.sp)
                        }
                        Switch(checked = dark, onCheckedChange = { dark = it })
                    }
                    Text("50 АРЕН • 13 СТИЛЕЙ ХОДА • НИ ОДНОЙ СКУЧНОЙ ПАРТИИ", color = Color(0xFFFFB64A), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.5.sp)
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
                                colors = CardDefaults.cardColors(containerColor = if (dark) Color(0xFF21152D) else Color(0xFF382044))
                            ) {
                                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(50.dp).background(if (mode.id % 2 == 0) Color(0xFFFFB64A) else Color(0xFFBFA2FF), RoundedCornerShape(15.dp)), contentAlignment = Alignment.Center) {
                                        Text("%02d".format(mode.id), fontSize = 17.sp, fontWeight = FontWeight.Black, color = if (mode.id % 2 == 0) Color(0xFF5C1B3B) else Color(0xFF35114D))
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
    val lightSquare = if (dark) Color(0xFFFFC85C) else BoardLight
    val darkSquare = if (dark) Color(0xFF2B1747) else BoardDark
    val whitePiece = Color(0xFFFFD66B)
    val blackPiece = Color(0xFF171224)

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
                                            val crowned = moving.king || (turn == 1 && r == 0) || (turn == 2 && r == 7) || mode.allKings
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
                                Box(
                                    Modifier.fillMaxSize(0.88f).padding(2.dp)
                                        .shadow(if (isSelected) 12.dp else 5.dp, CircleShape)
                                        .background(if (piece.side == 1) whitePiece else blackPiece, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        Modifier.fillMaxSize(0.78f)
                                            .background(if (piece.side == 1) Color(0xFFFFF0A8) else Color(0xFF7651A1), CircleShape)
                                    )
                                    Text(
                                        if (piece.king) "♛" else "✦",
                                        color = if (piece.side == 1) Color(0xFF8A4D00) else Color(0xFFFFD66B),
                                        fontSize = if (piece.king) 20.sp else 9.sp,
                                        fontWeight = FontWeight.Black
                                    )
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
    val board = MutableList<Piece?>(64) { null }
    for (r in 0..7) for (c in 0..7) {
        val cell = when (mode.layout) {
            BoardLayout.CLASSIC -> if ((r + c) % 2 == 1) {
                when { r <= 2 -> 2; r >= 5 -> 1; else -> 0 }
            } else 0
            BoardLayout.FULL_ROWS -> when { r <= 1 -> 2; r >= 6 -> 1; else -> 0 }
            BoardLayout.SIDE_LINES -> if (c in listOf(0,1,6,7)) when { r <= 2 -> 2; r >= 5 -> 1; else -> 0 } else 0
            BoardLayout.CORNERS -> if ((c <= 2 || c >= 5) && (r <= 2 || r >= 5) && (r + c) % 2 == 1) {
                if (r <= 2) 2 else 1
            } else 0
            BoardLayout.CENTER -> if (c in 2..5 && (r + c) % 2 == 1) {
                when { r <= 2 -> 2; r >= 5 -> 1; else -> 0 }
            } else 0
            BoardLayout.CROSS -> if (c in 2..5) {
                when { r <= 2 -> 2; r >= 5 -> 1; else -> 0 }
            } else 0
            BoardLayout.STAGGERED -> if (r <= 2 || r >= 5) {
                if ((r % 2 == 0 && (r + c) % 2 == 1) || (r % 2 == 1 && c % 2 == 0)) {
                    if (r <= 2) 2 else 1
                } else 0
            } else 0
            BoardLayout.RING -> if ((r <= 1 || r >= 6) && (c <= 1 || c >= 6)) {
                if ((r + c) % 2 == 1) { if (r <= 1) 2 else 1 } else 0
            } else 0
        }
        if (cell != 0) board[r * 8 + c] = Piece(cell, mode.allKings)
    }
    return board
}

private fun forward(row: Int, side: Int): Int = if (side == 1) -1 else 1

private fun directions(piece: Piece, mode: Mode, row: Int): List<Pair<Int,Int>> {
    val f = forward(row, piece.side)
    return when (mode.style) {
        MoveStyle.DIAGONAL -> if (piece.king) listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1)
            else listOf(f to -1, f to 1)
        MoveStyle.FORWARD -> if (piece.king) listOf(-1 to 0, 1 to 0) else listOf(f to 0)
        MoveStyle.SIDEWAYS -> listOf(0 to -1, 0 to 1)
        MoveStyle.FORWARD_SIDE -> if (piece.king) listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
            else listOf(f to 0, 0 to -1, 0 to 1)
        MoveStyle.ORTHOGONAL -> if (piece.king) listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
            else listOf(f to 0, 0 to -1, 0 to 1)
        MoveStyle.CROSS -> listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1, -1 to -1, -1 to 1, 1 to -1, 1 to 1)
        MoveStyle.KNIGHT -> emptyList()
        MoveStyle.HOPPER -> listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
        MoveStyle.SLIDER -> listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1)
        MoveStyle.FORWARD_TWO -> if (piece.king) listOf(-1 to 0, 1 to 0) else listOf(f to 0)
        MoveStyle.BACK_DIAGONAL -> listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1)
        MoveStyle.TELEPORT -> emptyList()
        MoveStyle.KING_ONLY -> if (!piece.king) emptyList() else listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1)
    }
}

private fun specialMoves(board: List<Piece?>, row: Int, col: Int, mode: Mode): List<Move> {
    val piece = board[row * 8 + col] ?: return emptyList()
    if (mode.style == MoveStyle.TELEPORT) {
        return board.indices.mapNotNull { idx ->
            if (idx == row * 8 + col) null else {
                val target = board[idx]
                val rr = idx / 8
                val cc = idx % 8
                when {
                    target == null -> Move(rr, cc)
                    target.side != piece.side -> Move(rr, cc, listOf(rr to cc))
                    else -> null
                }
            }
        }
    }
    val offsets = listOf(-2 to -1, -2 to 1, -1 to -2, -1 to 2, 1 to -2, 1 to 2, 2 to -1, 2 to 1)
    return offsets.mapNotNull { (dr,dc) ->
        val rr = row + dr
        val cc = col + dc
        if (rr !in 0..7 || cc !in 0..7) null else {
            val target = board[rr * 8 + cc]
            when {
                target == null -> Move(rr, cc)
                target.side != piece.side -> Move(rr, cc, listOf(rr to cc))
                else -> null
            }
        }
    }
}

private fun pieceMoves(board: List<Piece?>, row: Int, col: Int, mode: Mode): List<Move> {
    val piece = board[row * 8 + col] ?: return emptyList()
    if (mode.style == MoveStyle.KING_ONLY && !piece.king) return emptyList()

    if (mode.style == MoveStyle.TELEPORT || mode.style == MoveStyle.KNIGHT) {
        val raw = specialMoves(board, row, col, mode)
        val anyCapture = board.indices.asSequence()
            .filter { board[it]?.side == piece.side }
            .flatMap { idx -> specialMoves(board, idx / 8, idx % 8, mode).asSequence() }
            .any { it.captured.isNotEmpty() }
        return if (mode.mustCapture && anyCapture) raw.filter { it.captured.isNotEmpty() } else raw
    }

    val dirs = directions(piece, mode, row)
    val quiet = mutableListOf<Move>()
    val captures = mutableListOf<Move>()

    if (mode.style == MoveStyle.HOPPER) {
        for ((dr,dc) in dirs) {
            val r1 = row + dr; val c1 = col + dc
            val r2 = row + dr * 2; val c2 = col + dc * 2
            if (r1 !in 0..7 || c1 !in 0..7) continue
            val near = board[r1 * 8 + c1]
            if (near == null) quiet.add(Move(r1,c1))
            else if (near.side != piece.side && r2 in 0..7 && c2 in 0..7 && board[r2 * 8 + c2] == null) {
                captures.add(Move(r2,c2,listOf(r1 to c1)))
            }
        }
    } else {
        val range = when {
            mode.style == MoveStyle.SLIDER -> 7
            mode.style == MoveStyle.FORWARD_TWO -> 2
            piece.king && mode.flyingKings -> 7
            else -> 1
        }
        for ((dr,dc) in dirs) {
            for (distance in 1..range) {
                val rr = row + dr * distance
                val cc = col + dc * distance
                if (rr !in 0..7 || cc !in 0..7) break
                val target = board[rr * 8 + cc]
                if (target == null) {
                    if (distance == 1 || range > 1) quiet.add(Move(rr,cc))
                } else {
                    if (target.side != piece.side && (distance == 1 || range > 1)) {
                        val lr = rr + dr
                        val lc = cc + dc
                        if (lr in 0..7 && lc in 0..7 && board[lr * 8 + lc] == null) {
                            captures.add(Move(lr,lc,listOf(rr to cc)))
                        }
                    }
                    break
                }
            }
        }
    }

    val anyCapture = board.indices.asSequence()
        .filter { board[it]?.side == piece.side }
        .flatMap { idx -> pieceMovesWithoutGlobalCapture(board, idx / 8, idx % 8, mode).asSequence() }
        .any { it.captured.isNotEmpty() }

    return if (mode.mustCapture && anyCapture) captures else quiet + captures
}

private fun pieceMovesWithoutGlobalCapture(board: List<Piece?>, row: Int, col: Int, mode: Mode): List<Move> {
    val piece = board[row * 8 + col] ?: return emptyList()
    if (mode.style == MoveStyle.KING_ONLY && !piece.king) return emptyList()
    if (mode.style == MoveStyle.TELEPORT || mode.style == MoveStyle.KNIGHT) {
        return specialMoves(board, row, col, mode).filter { it.captured.isNotEmpty() }
    }
    val dirs = directions(piece, mode, row)
    val result = mutableListOf<Move>()
    if (mode.style == MoveStyle.HOPPER) {
        for ((dr,dc) in dirs) {
            val r1=row+dr; val c1=col+dc; val r2=row+dr*2; val c2=col+dc*2
            if (r1 in 0..7 && c1 in 0..7 && board[r1*8+c1]?.side == 3-piece.side &&
                r2 in 0..7 && c2 in 0..7 && board[r2*8+c2] == null) result.add(Move(r2,c2,listOf(r1 to c1)))
        }
    } else {
        val range = if (mode.style == MoveStyle.SLIDER || (piece.king && mode.flyingKings)) 7 else if (mode.style == MoveStyle.FORWARD_TWO) 2 else 1
        for ((dr,dc) in dirs) for (distance in 1..range) {
            val rr=row+dr*distance; val cc=col+dc*distance
            if (rr !in 0..7 || cc !in 0..7) break
            val target=board[rr*8+cc]
            if (target == null) continue
            if (target.side != piece.side && (distance == 1 || range > 1)) {
                val lr=rr+dr; val lc=cc+dc
                if (lr in 0..7 && lc in 0..7 && board[lr*8+lc] == null) result.add(Move(lr,lc,listOf(rr to cc)))
            }
            break
        }
    }
    return result
}

private fun legalMoves(board: List<Piece?>, row: Int, col: Int, mode: Mode): List<Move> =
    pieceMoves(board, row, col, mode)
