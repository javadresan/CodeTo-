package com.example.python

enum class TokenType {
    INT, FLOAT, STRING, FSTRING, IDENTIFIER,
    // Keywords
    TRUE, FALSE, NONE, AND, OR, NOT, IN, IS,
    IF, ELIF, ELSE, WHILE, FOR, BREAK, CONTINUE, PASS,
    DEF, RETURN, LAMBDA, CLASS, TRY, EXCEPT, FINALLY, RAISE,
    IMPORT, FROM, AS, ASSERT,
    // Operators & punctuation
    PLUS, MINUS, STAR, SLASH, DOUBLE_SLASH, PERCENT, DOUBLE_STAR,
    ASSIGN, PLUS_ASSIGN, MINUS_ASSIGN, STAR_ASSIGN, SLASH_ASSIGN, DOUBLE_SLASH_ASSIGN, PERCENT_ASSIGN,
    EQ, NEQ, LT, LTE, GT, GTE,
    LPAREN, RPAREN, LBRACKET, RBRACKET, LBRACE, RBRACE,
    COMMA, COLON, DOT, ARROW, AT,
    NEWLINE, INDENT, DEDENT, EOF,
}

data class Token(
    val type: TokenType,
    val lexeme: String,
    val line: Int,
)

class PythonLexer(private val source: String) {
    private val tokens = mutableListOf<Token>()
    private val indentStack = ArrayDeque<Int>().apply { addLast(0) }
    private var i = 0
    private var line = 1
    private var bracketDepth = 0

    private val keywords = mapOf(
        "True" to TokenType.TRUE,
        "False" to TokenType.FALSE,
        "None" to TokenType.NONE,
        "and" to TokenType.AND,
        "or" to TokenType.OR,
        "not" to TokenType.NOT,
        "in" to TokenType.IN,
        "is" to TokenType.IS,
        "if" to TokenType.IF,
        "elif" to TokenType.ELIF,
        "else" to TokenType.ELSE,
        "while" to TokenType.WHILE,
        "for" to TokenType.FOR,
        "break" to TokenType.BREAK,
        "continue" to TokenType.CONTINUE,
        "pass" to TokenType.PASS,
        "def" to TokenType.DEF,
        "return" to TokenType.RETURN,
        "lambda" to TokenType.LAMBDA,
        "class" to TokenType.CLASS,
        "try" to TokenType.TRY,
        "except" to TokenType.EXCEPT,
        "finally" to TokenType.FINALLY,
        "raise" to TokenType.RAISE,
        "import" to TokenType.IMPORT,
        "from" to TokenType.FROM,
        "as" to TokenType.AS,
        "assert" to TokenType.ASSERT,
    )

    fun tokenize(): List<Token> {
        val n = source.length
        var atLineStart = true

        while (i < n) {
            if (atLineStart && bracketDepth == 0) {
                var spaces = 0
                val startIdx = i
                while (i < n && (source[i] == ' ' || source[i] == '\t')) {
                    spaces += if (source[i] == '\t') 4 else 1
                    i++
                }
                if (i >= n) break
                val ch = source[i]
                if (ch == '\n' || ch == '\r' || ch == '#') {
                    // Blank or comment-only line
                    if (ch == '#') {
                        while (i < n && source[i] != '\n') i++
                    }
                    if (i < n && source[i] == '\r') i++
                    if (i < n && source[i] == '\n') {
                        i++
                        line++
                    }
                    continue
                }
                val currentIndent = indentStack.last()
                if (spaces > currentIndent) {
                    indentStack.addLast(spaces)
                    tokens.add(Token(TokenType.INDENT, "", line))
                } else if (spaces < currentIndent) {
                    while (indentStack.size > 1 && indentStack.last() > spaces) {
                        indentStack.removeLast()
                        tokens.add(Token(TokenType.DEDENT, "", line))
                    }
                    if (indentStack.last() != spaces) {
                        throw PythonRuntimeException(
                            "IndentationError",
                            "unindent does not match any outer indentation level",
                            "تورفتگی (فاصله ابتدای خط) در خط $line با سطح قبلی هماهنگ نیست. در پایتون از ۴ فاصله برای هر سطح استفاده کن.",
                            line,
                        )
                    }
                }
                atLineStart = false
                if (i == startIdx && spaces > 0) {
                    // handled
                }
            }

            if (i >= n) break
            val ch = source[i]

            when {
                ch == ' ' || ch == '\t' -> i++
                ch == '\r' -> i++
                ch == '\n' -> {
                    i++
                    if (bracketDepth == 0) {
                        if (tokens.isNotEmpty() && tokens.last().type != TokenType.NEWLINE && tokens.last().type != TokenType.INDENT) {
                            tokens.add(Token(TokenType.NEWLINE, "\\n", line))
                        }
                        atLineStart = true
                    }
                    line++
                }
                ch == '#' -> {
                    while (i < n && source[i] != '\n') i++
                }
                ch == '\\' && i + 1 < n && source[i + 1] == '\n' -> {
                    i += 2
                    line++
                }
                (ch == 'f' || ch == 'F' || ch == 'r' || ch == 'R') &&
                    i + 1 < n && (source[i + 1] == '"' || source[i + 1] == '\'') -> {
                    val isF = ch == 'f' || ch == 'F'
                    i++
                    val strVal = readString()
                    tokens.add(Token(if (isF) TokenType.FSTRING else TokenType.STRING, strVal, line))
                }
                ch == '"' || ch == '\'' -> {
                    val strVal = readString()
                    tokens.add(Token(TokenType.STRING, strVal, line))
                }
                ch.isDigit() -> readNumber()
                ch.isLetter() || ch == '_' -> readIdentifier()
                else -> readOperatorOrPunctuation()
            }
        }

        if (tokens.isNotEmpty() && tokens.last().type != TokenType.NEWLINE &&
            tokens.last().type != TokenType.DEDENT && tokens.last().type != TokenType.INDENT
        ) {
            tokens.add(Token(TokenType.NEWLINE, "\\n", line))
        }
        while (indentStack.size > 1) {
            indentStack.removeLast()
            tokens.add(Token(TokenType.DEDENT, "", line))
        }
        tokens.add(Token(TokenType.EOF, "", line))
        return tokens
    }

    private fun readString(): String {
        val quote = source[i]
        val startLine = line
        val isTriple = i + 2 < source.length && source[i + 1] == quote && source[i + 2] == quote
        val sb = StringBuilder()
        if (isTriple) {
            i += 3
            while (i < source.length) {
                if (i + 2 < source.length && source[i] == quote && source[i + 1] == quote && source[i + 2] == quote) {
                    i += 3
                    return sb.toString()
                }
                if (source[i] == '\\' && i + 1 < source.length) {
                    sb.append(unescape(source[i + 1]))
                    i += 2
                } else {
                    if (source[i] == '\n') line++
                    sb.append(source[i])
                    i++
                }
            }
        } else {
            i++
            while (i < source.length) {
                val c = source[i]
                if (c == quote) {
                    i++
                    return sb.toString()
                }
                if (c == '\n') {
                    throw PythonRuntimeException(
                        "SyntaxError",
                        "unterminated string literal",
                        "رشته در خط $startLine بسته نشده است؛ علامت نقل‌قول ($quote) را در انتها قرار بده.",
                        startLine,
                    )
                }
                if (c == '\\' && i + 1 < source.length) {
                    sb.append(unescape(source[i + 1]))
                    i += 2
                } else {
                    sb.append(c)
                    i++
                }
            }
        }
        throw PythonRuntimeException(
            "SyntaxError",
            "unterminated string literal",
            "رشته در خط $startLine بسته نشده است؛ علامت نقل‌قول پایانی را اضافه کن.",
            startLine,
        )
    }

    private fun unescape(next: Char): Char {
        return when (next) {
            'n' -> '\n'
            't' -> '\t'
            'r' -> '\r'
            '\\' -> '\\'
            '\'' -> '\''
            '"' -> '"'
            else -> next
        }
    }

    private fun readNumber() {
        val start = i
        var isFloat = false
        while (i < source.length && (source[i].isDigit() || source[i] == '_')) {
            i++
        }
        if (i < source.length && source[i] == '.' && i + 1 < source.length && source[i + 1].isDigit()) {
            isFloat = true
            i++
            while (i < source.length && (source[i].isDigit() || source[i] == '_')) {
                i++
            }
        }
        val raw = source.substring(start, i).replace("_", "")
        tokens.add(Token(if (isFloat) TokenType.FLOAT else TokenType.INT, raw, line))
    }

    private fun readIdentifier() {
        val start = i
        while (i < source.length && (source[i].isLetterOrDigit() || source[i] == '_')) {
            i++
        }
        val word = source.substring(start, i)
        val type = keywords[word] ?: TokenType.IDENTIFIER
        tokens.add(Token(type, word, line))
    }

    private fun readOperatorOrPunctuation() {
        val ch = source[i]
        val next = if (i + 1 < source.length) source[i + 1] else '\u0000'
        val next2 = if (i + 2 < source.length) source[i + 2] else '\u0000'

        fun add(type: TokenType, len: Int) {
            tokens.add(Token(type, source.substring(i, i + len), line))
            i += len
        }

        when {
            ch == '/' && next == '/' && next2 == '=' -> add(TokenType.DOUBLE_SLASH_ASSIGN, 3)
            ch == '/' && next == '/' -> add(TokenType.DOUBLE_SLASH, 2)
            ch == '*' && next == '*' -> add(TokenType.DOUBLE_STAR, 2)
            ch == '+' && next == '=' -> add(TokenType.PLUS_ASSIGN, 2)
            ch == '-' && next == '=' -> add(TokenType.MINUS_ASSIGN, 2)
            ch == '*' && next == '=' -> add(TokenType.STAR_ASSIGN, 2)
            ch == '/' && next == '=' -> add(TokenType.SLASH_ASSIGN, 2)
            ch == '%' && next == '=' -> add(TokenType.PERCENT_ASSIGN, 2)
            ch == '=' && next == '=' -> add(TokenType.EQ, 2)
            ch == '!' && next == '=' -> add(TokenType.NEQ, 2)
            ch == '<' && next == '=' -> add(TokenType.LTE, 2)
            ch == '>' && next == '=' -> add(TokenType.GTE, 2)
            ch == '-' && next == '>' -> add(TokenType.ARROW, 2)
            ch == '+' -> add(TokenType.PLUS, 1)
            ch == '-' -> add(TokenType.MINUS, 1)
            ch == '*' -> add(TokenType.STAR, 1)
            ch == '/' -> add(TokenType.SLASH, 1)
            ch == '%' -> add(TokenType.PERCENT, 1)
            ch == '=' -> add(TokenType.ASSIGN, 1)
            ch == '<' -> add(TokenType.LT, 1)
            ch == '>' -> add(TokenType.GT, 1)
            ch == '(' -> {
                bracketDepth++
                add(TokenType.LPAREN, 1)
            }
            ch == ')' -> {
                if (bracketDepth > 0) bracketDepth--
                add(TokenType.RPAREN, 1)
            }
            ch == '[' -> {
                bracketDepth++
                add(TokenType.LBRACKET, 1)
            }
            ch == ']' -> {
                if (bracketDepth > 0) bracketDepth--
                add(TokenType.RBRACKET, 1)
            }
            ch == '{' -> {
                bracketDepth++
                add(TokenType.LBRACE, 1)
            }
            ch == '}' -> {
                if (bracketDepth > 0) bracketDepth--
                add(TokenType.RBRACE, 1)
            }
            ch == ',' -> add(TokenType.COMMA, 1)
            ch == ':' -> add(TokenType.COLON, 1)
            ch == '.' -> add(TokenType.DOT, 1)
            ch == '@' -> add(TokenType.AT, 1)
            else -> throw PythonRuntimeException(
                "SyntaxError",
                "invalid character '$ch'",
                "کاراکتر نامعتبر '$ch' در خط $line دیده شد.",
                line,
            )
        }
    }
}
