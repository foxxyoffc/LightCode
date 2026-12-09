package com.foxxy.lightcode.domain.logic

/**
 * A deliberately small, sandboxed interpreter for the LightCode playground.
 *
 * It supports variables, arithmetic, strings, booleans, lists, conditions,
 * loops, functions, break/continue, and a handful of pure built-ins. There is
 * no file, network, reflection, or platform access. Execution is bounded by a
 * step limit so a mistake cannot freeze the app.
 */
object MiniScript {

    data class Result(
        val output: List<String>,
        val error: String? = null,
        val errorLine: Int? = null,
        val steps: Int = 0,
    ) {
        val success: Boolean get() = error == null
    }

    fun run(source: String, maxSteps: Int = 250_000): Result {
        val output = mutableListOf<String>()
        return try {
            val tokens = Lexer(source).scan()
            val program = Parser(tokens).parse()
            val runtime = Runtime(output, maxSteps)
            runtime.executeProgram(program)
            Result(output = output.toList(), steps = runtime.steps)
        } catch (error: ScriptError) {
            Result(output = output.toList(), error = error.message, errorLine = error.line, steps = 0)
        } catch (error: ReturnSignal) {
            Result(output = output.toList(), error = "return hanya boleh dipakai di dalam function.", steps = 0)
        } catch (error: Throwable) {
            Result(output = output.toList(), error = "Kesalahan runtime: ${error.message ?: "tidak diketahui"}", steps = 0)
        }
    }

    // ------------------------------------------------------------------
    // Errors and control flow
    // ------------------------------------------------------------------

    private class ScriptError(message: String, val line: Int? = null) : RuntimeException(message)
    private class ReturnSignal(val value: Any?) : RuntimeException(null, null, false, false)
    private class BreakSignal : RuntimeException(null, null, false, false)
    private class ContinueSignal : RuntimeException(null, null, false, false)

    // ------------------------------------------------------------------
    // Lexer
    // ------------------------------------------------------------------

    private enum class Type {
        NUMBER, STRING, IDENT,
        LET, PRINT, IF, ELSE, WHILE, FOR, IN, FUNCTION, RETURN,
        TRUE, FALSE, NULL, BREAK, CONTINUE,
        PLUS, MINUS, STAR, SLASH, PERCENT,
        BANG, BANG_EQUAL, EQUAL, EQUAL_EQUAL,
        LESS, LESS_EQUAL, GREATER, GREATER_EQUAL,
        AND_AND, OR_OR,
        LPAREN, RPAREN, LBRACE, RBRACE, LBRACKET, RBRACKET,
        COMMA, SEMICOLON, EOF,
    }

    private data class Token(
        val type: Type,
        val lexeme: String,
        val literal: Any?,
        val line: Int,
    )

    private class Lexer(private val source: String) {
        private val tokens = mutableListOf<Token>()
        private var start = 0
        private var current = 0
        private var line = 1

        fun scan(): List<Token> {
            while (!isAtEnd()) {
                start = current
                scanToken()
            }
            tokens += Token(Type.EOF, "", null, line)
            return tokens
        }

        private fun scanToken() {
            when (val c = advance()) {
                ' ', '\r', '\t' -> Unit
                '\n' -> line++
                '#' -> while (peek() != '\n' && !isAtEnd()) advance()
                '/' -> if (peek() == '/') {
                    while (peek() != '\n' && !isAtEnd()) advance()
                } else {
                    add(Type.SLASH)
                }
                '(' -> add(Type.LPAREN)
                ')' -> add(Type.RPAREN)
                '{' -> add(Type.LBRACE)
                '}' -> add(Type.RBRACE)
                '[' -> add(Type.LBRACKET)
                ']' -> add(Type.RBRACKET)
                ',' -> add(Type.COMMA)
                ';' -> add(Type.SEMICOLON)
                '+' -> add(Type.PLUS)
                '-' -> add(Type.MINUS)
                '*' -> add(Type.STAR)
                '%' -> add(Type.PERCENT)
                '!' -> add(if (match('=')) Type.BANG_EQUAL else Type.BANG)
                '=' -> add(if (match('=')) Type.EQUAL_EQUAL else Type.EQUAL)
                '<' -> add(if (match('=')) Type.LESS_EQUAL else Type.LESS)
                '>' -> add(if (match('=')) Type.GREATER_EQUAL else Type.GREATER)
                '&' -> if (match('&')) add(Type.AND_AND) else error("Gunakan '&&' untuk AND.")
                '|' -> if (match('|')) add(Type.OR_OR) else error("Gunakan '||' untuk OR.")
                '"', '\'' -> string(c)
                else -> when {
                    c.isDigit() -> number()
                    c.isLetter() || c == '_' -> identifier()
                    else -> error("Karakter tidak dikenal: '$c'.")
                }
            }
        }

        private fun identifier() {
            while (peek().isLetterOrDigit() || peek() == '_') advance()
            val text = source.substring(start, current)
            val type = when (text) {
                "let" -> Type.LET
                "print" -> Type.PRINT
                "if" -> Type.IF
                "else" -> Type.ELSE
                "while" -> Type.WHILE
                "for" -> Type.FOR
                "in" -> Type.IN
                "function", "fun" -> Type.FUNCTION
                "return" -> Type.RETURN
                "true" -> Type.TRUE
                "false" -> Type.FALSE
                "null", "nil" -> Type.NULL
                "break" -> Type.BREAK
                "continue" -> Type.CONTINUE
                "and" -> Type.AND_AND
                "or" -> Type.OR_OR
                "not" -> Type.BANG
                else -> Type.IDENT
            }
            tokens += Token(type, text, null, line)
        }

        private fun number() {
            while (peek().isDigit() || peek() == '_') advance()
            if (peek() == '.' && peekNext().isDigit()) {
                advance()
                while (peek().isDigit() || peek() == '_') advance()
            }
            val text = source.substring(start, current).replace("_", "")
            val value = text.toDoubleOrNull() ?: error("Angka tidak valid: $text.")
            tokens += Token(Type.NUMBER, text, value, line)
        }

        private fun string(quote: Char) {
            val builder = StringBuilder()
            while (!isAtEnd() && peek() != quote) {
                val c = advance()
                if (c == '\n') {
                    line++
                    builder.append('\n')
                } else if (c == '\\') {
                    if (isAtEnd()) error("String belum ditutup.")
                    when (val escaped = advance()) {
                        'n' -> builder.append('\n')
                        't' -> builder.append('\t')
                        'r' -> builder.append('\r')
                        '\\' -> builder.append('\\')
                        '"' -> builder.append('"')
                        '\'' -> builder.append('\'')
                        else -> builder.append(escaped)
                    }
                } else {
                    builder.append(c)
                }
            }
            if (isAtEnd()) error("String belum ditutup.")
            advance()
            tokens += Token(Type.STRING, source.substring(start, current), builder.toString(), line)
        }

        private fun add(type: Type) {
            tokens += Token(type, source.substring(start, current), null, line)
        }

        private fun match(expected: Char): Boolean {
            if (isAtEnd() || source[current] != expected) return false
            current++
            return true
        }

        private fun peek(): Char = if (isAtEnd()) '\u0000' else source[current]
        private fun peekNext(): Char = if (current + 1 >= source.length) '\u0000' else source[current + 1]
        private fun advance(): Char = source[current++]
        private fun isAtEnd(): Boolean = current >= source.length
        private fun error(message: String): Nothing = throw ScriptError(message, line)
    }

    // ------------------------------------------------------------------
    // AST
    // ------------------------------------------------------------------

    private sealed class Stmt {
        data class Let(val name: String, val value: Expr, val line: Int) : Stmt()
        data class Assign(val name: String, val value: Expr, val line: Int) : Stmt()
        data class Print(val value: Expr, val line: Int) : Stmt()
        data class If(val condition: Expr, val thenBranch: Stmt, val elseBranch: Stmt?, val line: Int) : Stmt()
        data class While(val condition: Expr, val body: Stmt, val line: Int) : Stmt()
        data class For(val name: String, val iterable: Expr, val body: Stmt, val line: Int) : Stmt()
        data class FunctionDecl(val name: String, val params: List<String>, val body: Stmt.Block, val line: Int) : Stmt()
        data class Return(val value: Expr?, val line: Int) : Stmt()
        data class Break(val line: Int) : Stmt()
        data class Continue(val line: Int) : Stmt()
        data class Expression(val value: Expr, val line: Int) : Stmt()
        data class Block(val statements: List<Stmt>, val line: Int) : Stmt()
    }

    private sealed class Expr {
        data class Literal(val value: Any?, val line: Int) : Expr()
        data class Variable(val name: String, val line: Int) : Expr()
        data class Unary(val operator: Type, val right: Expr, val line: Int) : Expr()
        data class Binary(val left: Expr, val operator: Type, val right: Expr, val line: Int) : Expr()
        data class Call(val callee: Expr, val arguments: List<Expr>, val line: Int) : Expr()
        data class Index(val target: Expr, val index: Expr, val line: Int) : Expr()
        data class ListLiteral(val items: List<Expr>, val line: Int) : Expr()
    }

    // ------------------------------------------------------------------
    // Parser
    // ------------------------------------------------------------------

    private class Parser(private val tokens: List<Token>) {
        private var current = 0

        fun parse(): List<Stmt> {
            val statements = mutableListOf<Stmt>()
            while (!isAtEnd()) {
                skipSemicolons()
                if (!isAtEnd()) statements += declaration()
            }
            return statements
        }

        private fun declaration(): Stmt {
            if (match(Type.FUNCTION)) return functionDeclaration()
            return statement()
        }

        private fun functionDeclaration(): Stmt {
            val line = previous().line
            val name = consume(Type.IDENT, "Nama function dibutuhkan.")
            consume(Type.LPAREN, "Tanda '(' dibutuhkan setelah nama function.")
            val params = mutableListOf<String>()
            if (!check(Type.RPAREN)) {
                do {
                    params += consume(Type.IDENT, "Nama parameter dibutuhkan.").lexeme
                } while (match(Type.COMMA))
            }
            consume(Type.RPAREN, "Tanda ')' dibutuhkan setelah parameter.")
            consume(Type.LBRACE, "Tanda '{' dibutuhkan untuk membuka function.")
            val body = block()
            return Stmt.FunctionDecl(name.lexeme, params, body, line)
        }

        private fun statement(): Stmt {
            if (match(Type.LET)) return letStatement()
            if (match(Type.PRINT)) return printStatement()
            if (match(Type.IF)) return ifStatement()
            if (match(Type.WHILE)) return whileStatement()
            if (match(Type.FOR)) return forStatement()
            if (match(Type.RETURN)) return returnStatement()
            if (match(Type.BREAK)) return Stmt.Break(previous().line)
            if (match(Type.CONTINUE)) return Stmt.Continue(previous().line)
            if (match(Type.LBRACE)) return block()
            return expressionStatement()
        }

        private fun letStatement(): Stmt {
            val line = previous().line
            val name = consume(Type.IDENT, "Nama variabel dibutuhkan setelah 'let'.")
            val value = if (match(Type.EQUAL)) expression() else Expr.Literal(null, line)
            return Stmt.Let(name.lexeme, value, line)
        }

        private fun printStatement(): Stmt {
            val line = previous().line
            val parenthesized = match(Type.LPAREN)
            val value = expression()
            if (parenthesized) consume(Type.RPAREN, "Tanda ')' dibutuhkan setelah nilai print.")
            return Stmt.Print(value, line)
        }

        private fun ifStatement(): Stmt {
            val line = previous().line
            val condition = expression()
            val thenBranch = statement()
            val elseBranch = if (match(Type.ELSE)) {
                if (match(Type.IF)) ifStatement() else statement()
            } else null
            return Stmt.If(condition, thenBranch, elseBranch, line)
        }

        private fun whileStatement(): Stmt {
            val line = previous().line
            val condition = expression()
            val body = statement()
            return Stmt.While(condition, body, line)
        }

        private fun forStatement(): Stmt {
            val line = previous().line
            val name = consume(Type.IDENT, "Nama variabel dibutuhkan setelah 'for'.")
            consume(Type.IN, "Kata 'in' dibutuhkan setelah variabel for.")
            val iterable = expression()
            val body = statement()
            return Stmt.For(name.lexeme, iterable, body, line)
        }

        private fun returnStatement(): Stmt {
            val line = previous().line
            val value = when {
                check(Type.RBRACE) || check(Type.EOF) || check(Type.SEMICOLON) -> null
                else -> expression()
            }
            return Stmt.Return(value, line)
        }

        private fun block(): Stmt.Block {
            val line = previous().line
            val statements = mutableListOf<Stmt>()
            while (!check(Type.RBRACE) && !isAtEnd()) {
                skipSemicolons()
                if (!check(Type.RBRACE) && !isAtEnd()) statements += declaration()
            }
            consume(Type.RBRACE, "Tanda '}' dibutuhkan untuk menutup blok.")
            return Stmt.Block(statements, line)
        }

        private fun expressionStatement(): Stmt {
            val line = peek().line
            val expr = expression()
            if (match(Type.EQUAL)) {
                if (expr !is Expr.Variable) {
                    throw ScriptError("Sisi kiri assignment harus berupa variabel.", line)
                }
                val value = expression()
                return Stmt.Assign(expr.name, value, line)
            }
            return Stmt.Expression(expr, line)
        }

        private fun expression(): Expr = or()

        private fun or(): Expr {
            var expr = and()
            while (match(Type.OR_OR)) {
                val operator = previous()
                val right = and()
                expr = Expr.Binary(expr, operator.type, right, operator.line)
            }
            return expr
        }

        private fun and(): Expr {
            var expr = equality()
            while (match(Type.AND_AND)) {
                val operator = previous()
                val right = equality()
                expr = Expr.Binary(expr, operator.type, right, operator.line)
            }
            return expr
        }

        private fun equality(): Expr {
            var expr = comparison()
            while (match(Type.EQUAL_EQUAL, Type.BANG_EQUAL)) {
                val operator = previous()
                val right = comparison()
                expr = Expr.Binary(expr, operator.type, right, operator.line)
            }
            return expr
        }

        private fun comparison(): Expr {
            var expr = term()
            while (match(Type.LESS, Type.LESS_EQUAL, Type.GREATER, Type.GREATER_EQUAL)) {
                val operator = previous()
                val right = term()
                expr = Expr.Binary(expr, operator.type, right, operator.line)
            }
            return expr
        }

        private fun term(): Expr {
            var expr = factor()
            while (match(Type.PLUS, Type.MINUS)) {
                val operator = previous()
                val right = factor()
                expr = Expr.Binary(expr, operator.type, right, operator.line)
            }
            return expr
        }

        private fun factor(): Expr {
            var expr = unary()
            while (match(Type.STAR, Type.SLASH, Type.PERCENT)) {
                val operator = previous()
                val right = unary()
                expr = Expr.Binary(expr, operator.type, right, operator.line)
            }
            return expr
        }

        private fun unary(): Expr {
            if (match(Type.BANG, Type.MINUS)) {
                val operator = previous()
                val right = unary()
                return Expr.Unary(operator.type, right, operator.line)
            }
            return call()
        }

        private fun call(): Expr {
            var expr = primary()
            while (true) {
                if (match(Type.LPAREN)) {
                    val arguments = mutableListOf<Expr>()
                    if (!check(Type.RPAREN)) {
                        do {
                            arguments += expression()
                        } while (match(Type.COMMA))
                    }
                    val paren = consume(Type.RPAREN, "Tanda ')' dibutuhkan setelah argumen.")
                    expr = Expr.Call(expr, arguments, paren.line)
                } else if (match(Type.LBRACKET)) {
                    val line = previous().line
                    val index = expression()
                    consume(Type.RBRACKET, "Tanda ']' dibutuhkan setelah indeks.")
                    expr = Expr.Index(expr, index, line)
                } else {
                    break
                }
            }
            return expr
        }

        private fun primary(): Expr {
            if (match(Type.FALSE)) return Expr.Literal(false, previous().line)
            if (match(Type.TRUE)) return Expr.Literal(true, previous().line)
            if (match(Type.NULL)) return Expr.Literal(null, previous().line)
            if (match(Type.NUMBER)) return Expr.Literal(previous().literal, previous().line)
            if (match(Type.STRING)) return Expr.Literal(previous().literal, previous().line)
            if (match(Type.IDENT)) return Expr.Variable(previous().lexeme, previous().line)
            if (match(Type.LPAREN)) {
                val expr = expression()
                consume(Type.RPAREN, "Tanda ')' dibutuhkan setelah ekspresi.")
                return expr
            }
            if (match(Type.LBRACKET)) {
                val line = previous().line
                val items = mutableListOf<Expr>()
                if (!check(Type.RBRACKET)) {
                    do {
                        items += expression()
                    } while (match(Type.COMMA))
                }
                consume(Type.RBRACKET, "Tanda ']' dibutuhkan untuk menutup list.")
                return Expr.ListLiteral(items, line)
            }
            throw ScriptError("Ekspresi dibutuhkan.", peek().line)
        }

        private fun skipSemicolons() {
            while (match(Type.SEMICOLON)) Unit
        }

        private fun match(vararg types: Type): Boolean {
            for (type in types) {
                if (check(type)) {
                    advance()
                    return true
                }
            }
            return false
        }

        private fun consume(type: Type, message: String): Token {
            if (check(type)) return advance()
            throw ScriptError(message, peek().line)
        }

        private fun check(type: Type): Boolean = if (isAtEnd()) type == Type.EOF else peek().type == type
        private fun advance(): Token {
            if (!isAtEnd()) current++
            return previous()
        }

        private fun isAtEnd(): Boolean = peek().type == Type.EOF
        private fun peek(): Token = tokens[current]
        private fun previous(): Token = tokens[current - 1]
    }

    // ------------------------------------------------------------------
    // Runtime
    // ------------------------------------------------------------------

    private class Environment(private val parent: Environment? = null) {
        private val values = mutableMapOf<String, Any?>()

        fun define(name: String, value: Any?) {
            values[name] = value
        }

        fun get(name: String): Any? {
            if (values.containsKey(name)) return values[name]
            parent?.let { return it.get(name) }
            throw ScriptError("Variabel '$name' belum didefinisikan.")
        }

        fun assign(name: String, value: Any?) {
            if (values.containsKey(name)) {
                values[name] = value
                return
            }
            if (parent != null) {
                parent.assign(name, value)
                return
            }
            throw ScriptError("Variabel '$name' belum didefinisikan.")
        }

        fun has(name: String): Boolean = values.containsKey(name) || parent?.has(name) == true
    }

    private class ScriptFunction(
        private val name: String,
        private val params: List<String>,
        private val body: Stmt.Block,
        private val closure: Environment,
    ) : Callable {
        override fun call(runtime: Runtime, arguments: List<Any?>): Any? {
            if (arguments.size != params.size) {
                throw ScriptError("Function '$name' membutuhkan ${params.size} argumen, diterima ${arguments.size}.")
            }
            val env = Environment(closure)
            params.forEachIndexed { index, param -> env.define(param, arguments[index]) }
            return try {
                runtime.executeBlock(body.statements, env)
                null
            } catch (returnSignal: ReturnSignal) {
                returnSignal.value
            }
        }
    }

    private interface Callable {
        fun call(runtime: Runtime, arguments: List<Any?>): Any?
    }

    private class Builtin(
        private val name: String,
        private val minArgs: Int,
        private val maxArgs: Int,
        private val body: (Runtime, List<Any?>) -> Any?,
    ) : Callable {
        override fun call(runtime: Runtime, arguments: List<Any?>): Any? {
            if (arguments.size !in minArgs..maxArgs) {
                val expected = if (minArgs == maxArgs) "$minArgs" else "$minArgs..$maxArgs"
                throw ScriptError("Builtin '$name' membutuhkan $expected argumen, diterima ${arguments.size}.")
            }
            return body(runtime, arguments)
        }
    }

    private class Runtime(
        private val output: MutableList<String>,
        private val maxSteps: Int,
    ) {
        var steps = 0
            private set

        private val globals = Environment()
        private var functionDepth = 0

        init {
            defineBuiltins()
        }

        fun executeProgram(program: List<Stmt>) {
            executeBlock(program, globals)
        }

        fun executeBlock(statements: List<Stmt>, env: Environment) {
            for (statement in statements) execute(statement, env)
        }

        private fun execute(statement: Stmt, env: Environment) {
            tick(statement.line())
            when (statement) {
                is Stmt.Let -> env.define(statement.name, evaluate(statement.value, env))
                is Stmt.Assign -> env.assign(statement.name, evaluate(statement.value, env))
                is Stmt.Print -> emit(stringify(evaluate(statement.value, env)))
                is Stmt.Expression -> evaluate(statement.value, env)
                is Stmt.Block -> executeBlock(statement.statements, Environment(env))
                is Stmt.If -> {
                    if (truthy(evaluate(statement.condition, env))) {
                        execute(statement.thenBranch, env)
                    } else if (statement.elseBranch != null) {
                        execute(statement.elseBranch, env)
                    }
                }
                is Stmt.While -> {
                    while (truthy(evaluate(statement.condition, env))) {
                        tick(statement.line)
                        try {
                            execute(statement.body, env)
                        } catch (_: BreakSignal) {
                            break
                        } catch (_: ContinueSignal) {
                            continue
                        }
                    }
                }
                is Stmt.For -> {
                    val iterable = evaluate(statement.iterable, env)
                    val items = when (iterable) {
                        is List<*> -> iterable
                        is String -> iterable.map { it.toString() }
                        else -> throw ScriptError("'for' membutuhkan list atau string.", statement.line)
                    }
                    for (item in items) {
                        tick(statement.line)
                        val loopEnv = Environment(env)
                        loopEnv.define(statement.name, item)
                        try {
                            execute(statement.body, loopEnv)
                        } catch (_: BreakSignal) {
                            break
                        } catch (_: ContinueSignal) {
                            continue
                        }
                    }
                }
                is Stmt.FunctionDecl -> env.define(
                    statement.name,
                    ScriptFunction(statement.name, statement.params, statement.body, env),
                )
                is Stmt.Return -> throw ReturnSignal(statement.value?.let { evaluate(it, env) })
                is Stmt.Break -> throw BreakSignal()
                is Stmt.Continue -> throw ContinueSignal()
            }
        }

        private fun evaluate(expression: Expr, env: Environment): Any? {
            tick(expression.line())
            return when (expression) {
                is Expr.Literal -> expression.value
                is Expr.Variable -> env.get(expression.name)
                is Expr.ListLiteral -> expression.items.map { evaluate(it, env) }.toMutableList()
                is Expr.Unary -> {
                    val value = evaluate(expression.right, env)
                    when (expression.operator) {
                        Type.BANG -> !truthy(value)
                        Type.MINUS -> -asNumber(value, expression.line)
                        else -> throw ScriptError("Operator unary tidak dikenal.", expression.line)
                    }
                }
                is Expr.Binary -> binary(expression, env)
                is Expr.Call -> {
                    val callee = evaluate(expression.callee, env)
                    if (callee !is Callable) {
                        throw ScriptError("Nilai yang dipanggil bukan function.", expression.line)
                    }
                    val args = expression.arguments.map { evaluate(it, env) }
                    if (functionDepth > 100) throw ScriptError("Rekursi terlalu dalam.", expression.line)
                    functionDepth++
                    try {
                        callee.call(this, args)
                    } finally {
                        functionDepth--
                    }
                }
                is Expr.Index -> {
                    val target = evaluate(expression.target, env)
                    val indexValue = evaluate(expression.index, env)
                    val index = asNumber(indexValue, expression.line).toInt()
                    when (target) {
                        is List<*> -> {
                            val real = if (index < 0) target.size + index else index
                            if (real !in target.indices) {
                                throw ScriptError("Indeks $index di luar batas list (ukuran ${target.size}).", expression.line)
                            }
                            target[real]
                        }
                        is String -> {
                            val real = if (index < 0) target.length + index else index
                            if (real !in target.indices) {
                                throw ScriptError("Indeks $index di luar batas string.", expression.line)
                            }
                            target[real].toString()
                        }
                        else -> throw ScriptError("Nilai tidak bisa diindeks.", expression.line)
                    }
                }
            }
        }

        private fun binary(expression: Expr.Binary, env: Environment): Any? {
            val left = evaluate(expression.left, env)
            val right = evaluate(expression.right, env)
            return when (expression.operator) {
                Type.PLUS -> when {
                    left is String || right is String -> stringify(left) + stringify(right)
                    left is List<*> && right is List<*> -> (left + right).toMutableList()
                    else -> asNumber(left, expression.line) + asNumber(right, expression.line)
                }
                Type.MINUS -> asNumber(left, expression.line) - asNumber(right, expression.line)
                Type.STAR -> asNumber(left, expression.line) * asNumber(right, expression.line)
                Type.SLASH -> {
                    val divisor = asNumber(right, expression.line)
                    if (divisor == 0.0) throw ScriptError("Pembagian dengan nol.", expression.line)
                    asNumber(left, expression.line) / divisor
                }
                Type.PERCENT -> {
                    val divisor = asNumber(right, expression.line)
                    if (divisor == 0.0) throw ScriptError("Modulo dengan nol.", expression.line)
                    asNumber(left, expression.line) % divisor
                }
                Type.EQUAL_EQUAL -> deepEquals(left, right)
                Type.BANG_EQUAL -> !deepEquals(left, right)
                Type.LESS -> compare(left, right, expression.line) < 0
                Type.LESS_EQUAL -> compare(left, right, expression.line) <= 0
                Type.GREATER -> compare(left, right, expression.line) > 0
                Type.GREATER_EQUAL -> compare(left, right, expression.line) >= 0
                Type.AND_AND -> truthy(left) && truthy(right)
                Type.OR_OR -> truthy(left) || truthy(right)
                else -> throw ScriptError("Operator tidak dikenal.", expression.line)
            }
        }

        private fun compare(left: Any?, right: Any?, line: Int): Int {
            if (left is Double && right is Double) return left.compareTo(right)
            if (left is String && right is String) return left.compareTo(right)
            throw ScriptError("Nilai tidak bisa dibandingkan.", line)
        }

        private fun asNumber(value: Any?, line: Int): Double {
            if (value is Double) return value
            if (value is String) return value.toDoubleOrNull()
                ?: throw ScriptError("'$value' bukan angka.", line)
            throw ScriptError("Nilai bukan angka.", line)
        }

        private fun emit(line: String) {
            if (output.size >= 300) {
                if (output.size == 300) output += "… output dipotong (maksimum 300 baris)."
                return
            }
            output += line
        }

        private fun tick(line: Int) {
            steps++
            if (steps > maxSteps) {
                throw ScriptError("Batas eksekusi tercapai ($maxSteps langkah). Periksa loop kamu.", line)
            }
        }

        private fun defineBuiltins() {
            globals.define("len", Builtin("len", 1, 1) { _, args ->
                when (val value = args[0]) {
                    is String -> value.length.toDouble()
                    is List<*> -> value.size.toDouble()
                    else -> throw ScriptError("len() membutuhkan string atau list.")
                }
            })
            globals.define("str", Builtin("str", 1, 1) { _, args -> stringify(args[0]) })
            globals.define("num", Builtin("num", 1, 1) { _, args ->
                when (val value = args[0]) {
                    is Double -> value
                    is String -> value.trim().toDoubleOrNull()
                        ?: throw ScriptError("'$value' bukan angka.")
                    else -> throw ScriptError("num() membutuhkan angka atau teks.")
                }
            })
            globals.define("range", Builtin("range", 1, 2) { _, args ->
                val start: Int
                val end: Int
                if (args.size == 1) {
                    start = 0
                    end = asNumber(args[0], 0).toInt()
                } else {
                    start = asNumber(args[0], 0).toInt()
                    end = asNumber(args[1], 0).toInt()
                }
                if (end - start > 10_000) throw ScriptError("range() terlalu besar (maksimum 10.000 item).")
                (start until end).map { it.toDouble() }.toMutableList()
            })
            globals.define("abs", Builtin("abs", 1, 1) { _, args ->
                kotlin.math.abs(asNumber(args[0], 0))
            })
            globals.define("max", Builtin("max", 1, Int.MAX_VALUE) { _, args ->
                val numbers = flattenNumbers(args)
                numbers.maxOrNull() ?: throw ScriptError("max() membutuhkan angka.")
            })
            globals.define("min", Builtin("min", 1, Int.MAX_VALUE) { _, args ->
                val numbers = flattenNumbers(args)
                numbers.minOrNull() ?: throw ScriptError("min() membutuhkan angka.")
            })
            globals.define("sum", Builtin("sum", 1, 1) { _, args ->
                val list = args[0] as? List<*> ?: throw ScriptError("sum() membutuhkan list.")
                list.sumOf { asNumber(it, 0) }
            })
            globals.define("upper", Builtin("upper", 1, 1) { _, args ->
                stringify(args[0]).uppercase()
            })
            globals.define("lower", Builtin("lower", 1, 1) { _, args ->
                stringify(args[0]).lowercase()
            })
            globals.define("contains", Builtin("contains", 2, 2) { _, args ->
                when (val target = args[0]) {
                    is String -> target.contains(stringify(args[1]))
                    is List<*> -> target.any { deepEquals(it, args[1]) }
                    else -> throw ScriptError("contains() membutuhkan string atau list.")
                }
            })
            globals.define("push", Builtin("push", 2, 2) { _, args ->
                @Suppress("UNCHECKED_CAST")
                val list = args[0] as? MutableList<Any?>
                    ?: throw ScriptError("push() membutuhkan list yang bisa diubah.")
                list.add(args[1])
                list
            })
            globals.define("pop", Builtin("pop", 1, 1) { _, args ->
                @Suppress("UNCHECKED_CAST")
                val list = args[0] as? MutableList<Any?>
                    ?: throw ScriptError("pop() membutuhkan list.")
                if (list.isEmpty()) throw ScriptError("pop() pada list kosong.")
                list.removeAt(list.lastIndex)
            })
            globals.define("sort", Builtin("sort", 1, 1) { _, args ->
                val list = args[0] as? List<*> ?: throw ScriptError("sort() membutuhkan list.")
                if (list.all { it is Double }) {
                    list.filterIsInstance<Double>().sorted().toMutableList()
                } else {
                    list.map { stringify(it) }.sorted().toMutableList()
                }
            })
            globals.define("join", Builtin("join", 1, 2) { _, args ->
                val list = args[0] as? List<*> ?: throw ScriptError("join() membutuhkan list.")
                val separator = if (args.size > 1) stringify(args[1]) else ""
                list.joinToString(separator) { stringify(it) }
            })
            globals.define("type", Builtin("type", 1, 1) { _, args ->
                when (args[0]) {
                    null -> "null"
                    is Double -> "number"
                    is String -> "string"
                    is Boolean -> "boolean"
                    is List<*> -> "list"
                    is Callable -> "function"
                    else -> "unknown"
                }
            })
        }

        private fun flattenNumbers(args: List<Any?>): List<Double> {
            if (args.size == 1 && args[0] is List<*>) {
                return (args[0] as List<*>).map { asNumber(it, 0) }
            }
            return args.map { asNumber(it, 0) }
        }
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private fun truthy(value: Any?): Boolean = when (value) {
        null -> false
        is Boolean -> value
        is Double -> value != 0.0
        is String -> value.isNotEmpty()
        else -> true
    }

    private fun deepEquals(left: Any?, right: Any?): Boolean {
        if (left is List<*> && right is List<*>) {
            if (left.size != right.size) return false
            return left.indices.all { deepEquals(left[it], right[it]) }
        }
        return left == right
    }

    private fun stringify(value: Any?): String = when (value) {
        null -> "null"
        is Double -> if (value.isFinite() && value % 1.0 == 0.0) {
            value.toLong().toString()
        } else {
            value.toString()
        }
        is Boolean -> if (value) "true" else "false"
        is List<*> -> value.joinToString(prefix = "[", postfix = "]") { stringify(it) }
        is Callable -> "<function>"
        else -> value.toString()
    }

    private fun Stmt.line(): Int = when (this) {
        is Stmt.Let -> line
        is Stmt.Assign -> line
        is Stmt.Print -> line
        is Stmt.If -> line
        is Stmt.While -> line
        is Stmt.For -> line
        is Stmt.FunctionDecl -> line
        is Stmt.Return -> line
        is Stmt.Break -> line
        is Stmt.Continue -> line
        is Stmt.Expression -> line
        is Stmt.Block -> line
    }

    private fun Expr.line(): Int = when (this) {
        is Expr.Literal -> line
        is Expr.Variable -> line
        is Expr.Unary -> line
        is Expr.Binary -> line
        is Expr.Call -> line
        is Expr.Index -> line
        is Expr.ListLiteral -> line
    }
}
