package com.example.calckotlin
 
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.*
import java.util.*
import kotlin.math.abs
 
class MainActivity : AppCompatActivity() {
 
    private lateinit var tvExpression: TextView
    private lateinit var tvResult: TextView
    private var expr = StringBuilder()
 
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
 
        tvExpression = findViewById(R.id.tvExpression)
        tvResult = findViewById(R.id.tvResult)          
        val numbers = listOf(
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        )
 
        for (id in numbers) {
            findViewById<Button>(id).setOnClickListener {
                append((it as Button).text.toString())
            }
        }
 
        val ops = mapOf(
            R.id.btnPlus to "+",
            R.id.btnMinus to "-",
            R.id.btnMultiply to "*",
            R.id.btnDivide to "/",
            R.id.btnDot to "."
        )
         for ((id, symbol) in ops) {
            findViewById<Button>(id).setOnClickListener {
                append(symbol)
            }
        }
 
        findViewById<Button>(R.id.btnClear).setOnClickListener {
            expr.clear()
            tvExpression.text = ""
            tvResult.text = "0"
        }
 
        findViewById<Button>(R.id.btnEquals).setOnClickListener {
            val result = evaluate(expr.toString())
            tvResult.text = result ?: "Error"
        }
    }
  private fun append(ch: String) {
        expr.append(ch)
        tvExpression.text = expr.toString()
    }
 
    private fun evaluate(s: String): String? {
        return try {
            val result = ExpressionEvaluator().evaluate(s)
            if (result % 1 == 0.0) result.toInt().toString() else result.toString()
        } catch (e: Exception) {
            null
        }
    }
}
class ExpressionEvaluator {
    fun evaluate(expr: String): Double {
        val tokens = tokenize(expr)
        val rpn = toRPN(tokens)
        return evalRPN(rpn)
    }
 
    private fun tokenize(s: String): List<String> {
        val list = ArrayList<String>()
        var i = 0
        while (i < s.length) {
            val c = s[i]
            if (c.isDigit() || c == '.') {
                val sb = StringBuilder()
                while (i < s.length && (s[i].isDigit() || s[i] == '.')) {
                    sb.append(s[i])
                    i++
                }
                list.add(sb.toString())
                continue
            } else if ("+-*/()".contains(c)) {
                list.add(c.toString())
            }
            i++
        }
        return list
    }
 
    private fun precedence(op: String) =
        when (op) {
            "+", "-" -> 1
            "*", "/" -> 2
            else -> 0
        }
 
    private fun toRPN(tokens: List<String>): List<String> {
        val output = ArrayList<String>()
        val ops = Stack<String>()
 
        for (t in tokens) {
            when {
                t.toDoubleOrNull() != null -> output.add(t)
                t == "(" -> ops.push(t)
                t == ")" -> {
                    while (ops.isNotEmpty() && ops.peek() != "(") {
                        output.add(ops.pop())
                    }
                    ops.pop()
                }
                "+-*/".contains(t) -> {
                    while (ops.isNotEmpty() && precedence(ops.peek()) >= precedence(t)) {
                        output.add(ops.pop())
                    }
