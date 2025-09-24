package com.example.kalkulatorcompose

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun Kalkulator() {
    var input by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "KALKULATOR",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .border(2.dp, Color(0xFF6200EE), RoundedCornerShape(12.dp))
                .background(Color(0xFFFFFFFF), RoundedCornerShape(12.dp))
                .padding(8.dp),
            contentAlignment = Alignment.CenterEnd
        )
        {
            Text(
                text = input,
                fontSize = 24.sp,
                color = Color.Black
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        val angka = listOf(
            listOf("0", "1", "2", "3"),
            listOf("4", "5", "6", "7"),
            listOf("8", "9", "C")
        )

        for (row in angka) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                for (btn in row) {
                    TombolKalkulator(
                        text = btn,
                        backgroundColor = if (btn == "C") Color(0xFF303F9F) else Color(0xFF3F51B5),
                        textColor = if (btn == "C") Color.Red else Color.White
                    ) {
                        if (btn == "C") {
                            input = ""
                        } else {
                            input += btn
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            val ops = listOf("+", "-", "*", "/")
            for (op in ops) {
                TombolKalkulator(
                    text = op,
                    backgroundColor = Color.Black
                ) {
                    input += op
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        TombolKalkulator(
            text = "=",
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            backgroundColor = Color(0xFF3F51B5)
        ) {
            try {
                input = eval(input).toString()
            } catch (e: Exception) {
                input = "Error"
            }
        }
    }
}

@Composable
fun TombolKalkulator(
    text: String,
    modifier: Modifier = Modifier
        .size(70.dp)
        .padding(4.dp),
    backgroundColor: Color,
    textColor: Color = Color.White,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .background(backgroundColor, RoundedCornerShape(50))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            textAlign = TextAlign.Center
        )
    }
}

fun eval(expr: String): Double {
    val replaced = expr.replace("x", "*")
    return object : Any() {
        fun parse(): Double {
            return parseExpression()
        }

        var pos = -1
        var ch = 0

        fun nextChar() {
            ch = if (++pos < replaced.length) replaced[pos].code else -1
        }

        fun eat(charToEat: Int): Boolean {
            while (ch == ' '.code) nextChar()
            if (ch == charToEat) {
                nextChar()
                return true
            }
            return false
        }

        fun parseExpression(): Double {
            nextChar()
            var x = parseTerm()
            while (true) {
                when {
                    eat('+'.code) -> x += parseTerm()
                    eat('-'.code) -> x -= parseTerm()
                    else -> return x
                }
            }
        }

        fun parseTerm(): Double {
            var x = parseFactor()
            while (true) {
                when {
                    eat('*'.code) -> x *= parseFactor()
                    eat('/'.code) -> x /= parseFactor()
                    else -> return x
                }
            }
        }

        fun parseFactor(): Double {
            if (eat('+'.code)) return parseFactor()
            if (eat('-'.code)) return -parseFactor()

            var x: Double
            val startPos = pos
            if (eat('('.code)) {
                x = parseExpression()
                eat(')'.code)
            } else if (ch in '0'.code..'9'.code || ch == '.'.code) {
                while (ch in '0'.code..'9'.code || ch == '.'.code) nextChar()
                x = replaced.substring(startPos, pos).toDouble()
            } else {
                throw RuntimeException("Unexpected: " + ch.toChar())
            }
            return x
        }
    }.parse()
}
