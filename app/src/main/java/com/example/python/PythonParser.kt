package com.example.python

sealed interface Stmt {
    val line: Int
}

data class ProgramNode(val statements: List<Stmt>)

data class ExprStmt(val expr: Expr, override val line: Int) : Stmt
data class AssignStmt(val targets: List<AssignTarget>, val value: Expr, override val line: Int) : Stmt
data class AugAssignStmt(val target: AssignTarget, val op: String, val value: Expr, override val line: Int) : Stmt
data class IfStmt(
    val branches: List<Pair<Expr, List<Stmt>>>,
    val elseBody: List<Stmt>?,
    override val line: Int,
) : Stmt
data class WhileStmt(val condition: Expr, val body: List<Stmt>, override val line: Int) : Stmt
data class ForStmt(val targets: List<String>, val iterable: Expr, val body: List<Stmt>, override val line: Int) : Stmt
data class FuncParam(val name: String, val defaultExpr: Expr? = null)
data class DefStmt(val name: String, val params: List<FuncParam>, val body: List<Stmt>, override val line: Int) : Stmt
data class ClassStmt(val name: String, val baseName: String?, val body: List<Stmt>, override val line: Int) : Stmt
data class ReturnStmt(val value: Expr?, override val line: Int) : Stmt
data class BreakStmt(override val line: Int) : Stmt
data class ContinueStmt(override val line: Int) : Stmt
data class PassStmt(override val line: Int) : Stmt
data class ImportStmt(val moduleName: String, val alias: String?, override val line: Int) : Stmt
data class FromImportStmt(val moduleName: String, val names: List<Pair<String, String?>>, override val line: Int) : Stmt
data class TryStmt(
    val tryBody: List<Stmt>,
    val exceptType: String?,
    val exceptVar: String?,
    val exceptBody: List<Stmt>?,
    val finallyBody: List<Stmt>?,
    override val line: Int,
) : Stmt
data class RaiseStmt(val expr: Expr?, override val line: Int) : Stmt
data class AssertStmt(val condition: Expr, val message: Expr?, override val line: Int) : Stmt

sealed interface AssignTarget {
    data class Var(val name: String) : AssignTarget
    data class Index(val target: Expr, val index: Expr) : AssignTarget
    data class Attr(val target: Expr, val attr: String) : AssignTarget
}

sealed interface Expr {
    val line: Int
}

data class LiteralExpr(val value: Any?, override val line: Int) : Expr
data class FStringExpr(val template: String, override val line: Int) : Expr
data class VarExpr(val name: String, override val line: Int) : Expr
data class UnaryExpr(val op: String, val operand: Expr, override val line: Int) : Expr
data class BinaryExpr(val left: Expr, val op: String, val right: Expr, override val line: Int) : Expr
data class CompareExpr(val left: Expr, val ops: List<Pair<String, Expr>>, override val line: Int) : Expr
data class TernaryExpr(val condition: Expr, val ifTrue: Expr, val ifFalse: Expr, override val line: Int) : Expr
data class CallArg(val name: String?, val value: Expr)
data class CallExpr(val callee: Expr, val args: List<CallArg>, override val line: Int) : Expr
data class AttrExpr(val target: Expr, val attr: String, override val line: Int) : Expr
data class IndexExpr(val target: Expr, val index: Expr, override val line: Int) : Expr
data class SliceExpr(val target: Expr, val start: Expr?, val stop: Expr?, val step: Expr?, override val line: Int) : Expr
data class ListExpr(val elements: List<Expr>, override val line: Int) : Expr
data class TupleExpr(val elements: List<Expr>, override val line: Int) : Expr
data class SetExpr(val elements: List<Expr>, override val line: Int) : Expr
data class DictExpr(val entries: List<Pair<Expr, Expr>>, override val line: Int) : Expr
data class ListCompExpr(
    val expr: Expr,
    val varName: String,
    val iterable: Expr,
    val filter: Expr?,
    override val line: Int,
) : Expr
data class LambdaExpr(val params: List<FuncParam>, val body: Expr, override val line: Int) : Expr

class PythonParser(private val tokens: List<Token>) {
    private var pos = 0

    private fun peek(offset: Int = 0): Token {
        val idx = (pos + offset).coerceAtMost(tokens.size - 1)
        return tokens[idx]
    }

    private fun advance(): Token {
        val tok = peek()
        if (tok.type != TokenType.EOF) pos++
        return tok
    }

    private fun match(vararg types: TokenType): Boolean {
        if (peek().type in types) {
            advance()
            return true
        }
        return false
    }

    private fun expect(type: TokenType, persianHint: String): Token {
        val tok = peek()
        if (tok.type != type) {
            throw PythonRuntimeException(
                "SyntaxError",
                "expected $type, got '${tok.lexeme}'",
                persianHint,
                tok.line,
            )
        }
        return advance()
    }

    private fun skipNewlines() {
        while (peek().type == TokenType.NEWLINE) advance()
    }

    fun parseProgram(): ProgramNode {
        val stmts = mutableListOf<Stmt>()
        skipNewlines()
        while (peek().type != TokenType.EOF) {
            stmts.add(parseStatement())
            skipNewlines()
        }
        return ProgramNode(stmts)
    }

    private fun parseBlock(keywordName: String): List<Stmt> {
        expect(TokenType.COLON, "بعد از دستور $keywordName در خط ${peek().line} باید دونقطه (:) بگذاری.")
        if (peek().type != TokenType.NEWLINE) {
            // Single-line block like `if x > 0: print(x)`
            val single = parseSimpleStatement()
            if (peek().type == TokenType.NEWLINE) advance()
            return listOf(single)
        }
        advance() // consume NEWLINE
        skipNewlines()
        expect(
            TokenType.INDENT,
            "خط‌های داخل بلوک $keywordName باید با ۴ فاصله تورفتگی (Indentation) نوشته شوند."
        )
        val body = mutableListOf<Stmt>()
        skipNewlines()
        while (peek().type != TokenType.DEDENT && peek().type != TokenType.EOF) {
            body.add(parseStatement())
            skipNewlines()
        }
        if (peek().type == TokenType.DEDENT) advance()
        return body
    }

    private fun parseStatement(): Stmt {
        // Ignore decorator lines like @something gently or wrap later
        while (peek().type == TokenType.AT) {
            advance()
            parseExpression()
            if (peek().type == TokenType.NEWLINE) advance()
            skipNewlines()
        }
        return when (peek().type) {
            TokenType.IF -> parseIf()
            TokenType.WHILE -> parseWhile()
            TokenType.FOR -> parseFor()
            TokenType.DEF -> parseDef()
            TokenType.CLASS -> parseClass()
            TokenType.TRY -> parseTry()
            else -> {
                val stmt = parseSimpleStatement()
                if (peek().type == TokenType.NEWLINE) advance()
                stmt
            }
        }
    }

    private fun parseSimpleStatement(): Stmt {
        val line = peek().line
        return when (peek().type) {
            TokenType.RETURN -> {
                advance()
                val value = if (peek().type == TokenType.NEWLINE || peek().type == TokenType.EOF || peek().type == TokenType.DEDENT) {
                    null
                } else {
                    parseTupleOrExpr()
                }
                ReturnStmt(value, line)
            }
            TokenType.BREAK -> {
                advance()
                BreakStmt(line)
            }
            TokenType.CONTINUE -> {
                advance()
                ContinueStmt(line)
            }
            TokenType.PASS -> {
                advance()
                PassStmt(line)
            }
            TokenType.IMPORT -> parseImport()
            TokenType.FROM -> parseFromImport()
            TokenType.RAISE -> {
                advance()
                val expr = if (peek().type == TokenType.NEWLINE || peek().type == TokenType.EOF) null else parseExpression()
                RaiseStmt(expr, line)
            }
            TokenType.ASSERT -> {
                advance()
                val cond = parseExpression()
                val msg = if (match(TokenType.COMMA)) parseExpression() else null
                AssertStmt(cond, msg, line)
            }
            else -> parseAssignmentOrExpr()
        }
    }

    private fun parseImport(): Stmt {
        val line = peek().line
        advance() // import
        val mod = expect(TokenType.IDENTIFIER, "نام کتابخانه را بعد از import بنویس.").lexeme
        val alias = if (match(TokenType.AS)) {
            expect(TokenType.IDENTIFIER, "نام مستعار را بعد از as بنویس.").lexeme
        } else null
        return ImportStmt(mod, alias, line)
    }

    private fun parseFromImport(): Stmt {
        val line = peek().line
        advance() // from
        val mod = expect(TokenType.IDENTIFIER, "نام ماژول را بعد از from بنویس.").lexeme
        expect(TokenType.IMPORT, "کلمه کلیدی import را بعد از نام ماژول اضافه کن.")
        val names = mutableListOf<Pair<String, String?>>()
        do {
            val name = if (match(TokenType.STAR)) "*" else expect(TokenType.IDENTIFIER, "نام تابع یا کلاس مورد نظر را بنویس.").lexeme
            val alias = if (match(TokenType.AS)) expect(TokenType.IDENTIFIER, "نام مستعار نامعتبر است.").lexeme else null
            names.add(name to alias)
        } while (match(TokenType.COMMA))
        return FromImportStmt(mod, names, line)
    }

    private fun parseAssignmentOrExpr(): Stmt {
        val line = peek().line
        val first = parseTupleOrExpr()

        // Augmented assignment
        val augOps = mapOf(
            TokenType.PLUS_ASSIGN to "+",
            TokenType.MINUS_ASSIGN to "-",
            TokenType.STAR_ASSIGN to "*",
            TokenType.SLASH_ASSIGN to "/",
            TokenType.DOUBLE_SLASH_ASSIGN to "//",
            TokenType.PERCENT_ASSIGN to "%",
        )
        val augOp = augOps[peek().type]
        if (augOp != null) {
            advance()
            val target = exprToAssignTarget(first)
                ?: throw PythonRuntimeException("SyntaxError", "cannot assign to expression", "در سمت چپ عملگر انتساب باید متغیر، اندیس یا ویژگی معتبر باشد.", line)
            val rhs = parseTupleOrExpr()
            return AugAssignStmt(target, augOp, rhs, line)
        }

        // Standard assignment
        if (match(TokenType.ASSIGN)) {
            val targets = when (first) {
                is TupleExpr -> first.elements.map {
                    exprToAssignTarget(it) ?: throw PythonRuntimeException("SyntaxError", "invalid assignment target", "هدف انتساب نامعتبر در خط $line.", line)
                }
                else -> listOf(
                    exprToAssignTarget(first) ?: throw PythonRuntimeException("SyntaxError", "cannot assign to literal", "در سمت چپ علامت = باید نام متغیر قرار بگیرد.", line)
                )
            }
            val rhs = parseTupleOrExpr()
            return AssignStmt(targets, rhs, line)
        }

        return ExprStmt(first, line)
    }

    private fun exprToAssignTarget(expr: Expr): AssignTarget? {
        return when (expr) {
            is VarExpr -> AssignTarget.Var(expr.name)
            is IndexExpr -> AssignTarget.Index(expr.target, expr.index)
            is AttrExpr -> AssignTarget.Attr(expr.target, expr.attr)
            else -> null
        }
    }

    private fun parseIf(): Stmt {
        val line = peek().line
        advance() // if
        val branches = mutableListOf<Pair<Expr, List<Stmt>>>()
        val firstCond = parseExpression()
        val firstBody = parseBlock("if")
        branches.add(firstCond to firstBody)

        skipNewlines()
        while (peek().type == TokenType.ELIF) {
            advance()
            val cond = parseExpression()
            val body = parseBlock("elif")
            branches.add(cond to body)
            skipNewlines()
        }
        val elseBody = if (peek().type == TokenType.ELSE) {
            advance()
            parseBlock("else")
        } else null
        return IfStmt(branches, elseBody, line)
    }

    private fun parseWhile(): Stmt {
        val line = peek().line
        advance() // while
        val cond = parseExpression()
        val body = parseBlock("while")
        return WhileStmt(cond, body, line)
    }

    private fun parseFor(): Stmt {
        val line = peek().line
        advance() // for
        val targets = mutableListOf<String>()
        targets.add(expect(TokenType.IDENTIFIER, "بعد از for باید نام متغیر حلقه را بنویسی.").lexeme)
        while (match(TokenType.COMMA)) {
            targets.add(expect(TokenType.IDENTIFIER, "نام متغیر حلقه نامعتبر است.").lexeme)
        }
        expect(TokenType.IN, "در حلقه for باید از کلمه کلیدی in استفاده کنی (مثلاً for i in range(5):).")
        val iterable = parseTupleOrExpr()
        val body = parseBlock("for")
        return ForStmt(targets, iterable, body, line)
    }

    private fun parseDef(): Stmt {
        val line = peek().line
        advance() // def
        val name = expect(TokenType.IDENTIFIER, "بعد از def باید نام تابع را بنویسی.").lexeme
        expect(TokenType.LPAREN, "بعد از نام تابع باید پرانتز باز ( بگذاری.")
        val params = parseParamList()
        expect(TokenType.RPAREN, "پرانتز پارامترهای تابع بسته نشده است.")
        if (match(TokenType.ARROW)) {
            // Optional return type annotation: skip type expression
            parseExpression()
        }
        val body = parseBlock("def $name")
        return DefStmt(name, params, body, line)
    }

    private fun parseParamList(): List<FuncParam> {
        val params = mutableListOf<FuncParam>()
        if (peek().type == TokenType.RPAREN) return params
        do {
            if (peek().type == TokenType.RPAREN) break
            val pName = expect(TokenType.IDENTIFIER, "نام پارامتر تابع معتبر نیست.").lexeme
            // Optional type annotation `: int`
            if (match(TokenType.COLON)) {
                parseExpression()
            }
            val defaultVal = if (match(TokenType.ASSIGN)) parseExpression() else null
            params.add(FuncParam(pName, defaultVal))
        } while (match(TokenType.COMMA))
        return params
    }

    private fun parseClass(): Stmt {
        val line = peek().line
        advance() // class
        val name = expect(TokenType.IDENTIFIER, "بعد از class باید نام کلاس را بنویسی.").lexeme
        var baseName: String? = null
        if (match(TokenType.LPAREN)) {
            if (peek().type != TokenType.RPAREN) {
                baseName = expect(TokenType.IDENTIFIER, "نام کلاس والد معتبر نیست.").lexeme
            }
            expect(TokenType.RPAREN, "پرانتز تعریف کلاس بسته نشده است.")
        }
        val body = parseBlock("class $name")
        return ClassStmt(name, baseName, body, line)
    }

    private fun parseTry(): Stmt {
        val line = peek().line
        advance() // try
        val tryBody = parseBlock("try")
        skipNewlines()
        var exceptType: String? = null
        var exceptVar: String? = null
        var exceptBody: List<Stmt>? = null
        if (peek().type == TokenType.EXCEPT) {
            advance()
            if (peek().type == TokenType.IDENTIFIER) {
                exceptType = advance().lexeme
                if (match(TokenType.AS)) {
                    exceptVar = expect(TokenType.IDENTIFIER, "نام متغیر خطا معتبر نیست.").lexeme
                }
            }
            exceptBody = parseBlock("except")
            skipNewlines()
        }
        val finallyBody = if (peek().type == TokenType.FINALLY) {
            advance()
            parseBlock("finally")
        } else null
        return TryStmt(tryBody, exceptType, exceptVar, exceptBody, finallyBody, line)
    }

    private fun parseTupleOrExpr(): Expr {
        val first = parseExpression()
        if (peek().type != TokenType.COMMA) return first
        val items = mutableListOf(first)
        while (match(TokenType.COMMA)) {
            if (peek().type == TokenType.NEWLINE || peek().type == TokenType.RPAREN ||
                peek().type == TokenType.ASSIGN || peek().type == TokenType.COLON || peek().type == TokenType.EOF
            ) {
                break
            }
            items.add(parseExpression())
        }
        return TupleExpr(items, first.line)
    }

    fun parseExpression(): Expr {
        if (peek().type == TokenType.LAMBDA) {
            val line = peek().line
            advance()
            val params = mutableListOf<FuncParam>()
            if (peek().type != TokenType.COLON) {
                do {
                    val pName = expect(TokenType.IDENTIFIER, "نام پارامتر lambda معتبر نیست.").lexeme
                    val defVal = if (match(TokenType.ASSIGN)) parseExpression() else null
                    params.add(FuncParam(pName, defVal))
                } while (match(TokenType.COMMA))
            }
            expect(TokenType.COLON, "در عبارت lambda بعد از پارامترها باید دونقطه (:) بگذاری.")
            val body = parseExpression()
            return LambdaExpr(params, body, line)
        }
        val expr = parseOr()
        if (match(TokenType.IF)) {
            val cond = parseOr()
            expect(TokenType.ELSE, "در عبارت شرطی تک‌خطی باید کلمه else را بنویسی.")
            val elseExpr = parseExpression()
            return TernaryExpr(cond, expr, elseExpr, expr.line)
        }
        return expr
    }

    private fun parseOr(): Expr {
        var left = parseAnd()
        while (match(TokenType.OR)) {
            val right = parseAnd()
            left = BinaryExpr(left, "or", right, left.line)
        }
        return left
    }

    private fun parseAnd(): Expr {
        var left = parseNot()
        while (match(TokenType.AND)) {
            val right = parseNot()
            left = BinaryExpr(left, "and", right, left.line)
        }
        return left
    }

    private fun parseNot(): Expr {
        if (peek().type == TokenType.NOT) {
            val line = peek().line
            advance()
            return UnaryExpr("not", parseNot(), line)
        }
        return parseComparison()
    }

    private fun parseComparison(): Expr {
        val left = parseAddSub()
        val ops = mutableListOf<Pair<String, Expr>>()
        while (true) {
            val op = when (peek().type) {
                TokenType.EQ -> { advance(); "==" }
                TokenType.NEQ -> { advance(); "!=" }
                TokenType.LT -> { advance(); "<" }
                TokenType.LTE -> { advance(); "<=" }
                TokenType.GT -> { advance(); ">" }
                TokenType.GTE -> { advance(); ">=" }
                TokenType.IN -> { advance(); "in" }
                TokenType.NOT if peek(1).type == TokenType.IN -> { advance(); advance(); "not in" }
                TokenType.IS if peek(1).type == TokenType.NOT -> { advance(); advance(); "is not" }
                TokenType.IS -> { advance(); "is" }
                else -> break
            }
            ops.add(op to parseAddSub())
        }
        return if (ops.isEmpty()) left else CompareExpr(left, ops, left.line)
    }

    private fun parseAddSub(): Expr {
        var left = parseMulDiv()
        while (peek().type == TokenType.PLUS || peek().type == TokenType.MINUS) {
            val op = advance().lexeme
            left = BinaryExpr(left, op, parseMulDiv(), left.line)
        }
        return left
    }

    private fun parseMulDiv(): Expr {
        var left = parseUnary()
        while (peek().type in setOf(TokenType.STAR, TokenType.SLASH, TokenType.DOUBLE_SLASH, TokenType.PERCENT)) {
            val op = advance().lexeme
            left = BinaryExpr(left, op, parseUnary(), left.line)
        }
        return left
    }

    private fun parseUnary(): Expr {
        if (peek().type == TokenType.MINUS || peek().type == TokenType.PLUS) {
            val tok = advance()
            return UnaryExpr(tok.lexeme, parseUnary(), tok.line)
        }
        return parsePower()
    }

    private fun parsePower(): Expr {
        val base = parsePostfix()
        if (match(TokenType.DOUBLE_STAR)) {
            return BinaryExpr(base, "**", parseUnary(), base.line)
        }
        return base
    }

    private fun parsePostfix(): Expr {
        var expr = parsePrimary()
        while (true) {
            when (peek().type) {
                TokenType.LPAREN -> {
                    val line = peek().line
                    advance()
                    val args = mutableListOf<CallArg>()
                    if (peek().type != TokenType.RPAREN) {
                        do {
                            if (peek().type == TokenType.RPAREN) break
                            if (peek().type == TokenType.IDENTIFIER && peek(1).type == TokenType.ASSIGN) {
                                val kw = advance().lexeme
                                advance() // =
                                args.add(CallArg(kw, parseExpression()))
                            } else {
                                args.add(CallArg(null, parseExpression()))
                            }
                        } while (match(TokenType.COMMA))
                    }
                    expect(TokenType.RPAREN, "پرانتز فراخوانی تابع در خط $line بسته نشده است.")
                    expr = CallExpr(expr, args, line)
                }
                TokenType.DOT -> {
                    val line = peek().line
                    advance()
                    val attr = expect(TokenType.IDENTIFIER, "بعد از نقطه (.) باید نام ویژگی یا متد را بنویسی.").lexeme
                    expr = AttrExpr(expr, attr, line)
                }
                TokenType.LBRACKET -> {
                    val line = peek().line
                    advance()
                    var start: Expr? = null
                    var stop: Expr? = null
                    var step: Expr? = null
                    var isSlice = false
                    if (peek().type != TokenType.COLON) {
                        start = parseExpression()
                    }
                    if (match(TokenType.COLON)) {
                        isSlice = true
                        if (peek().type != TokenType.COLON && peek().type != TokenType.RBRACKET) {
                            stop = parseExpression()
                        }
                        if (match(TokenType.COLON)) {
                            if (peek().type != TokenType.RBRACKET) {
                                step = parseExpression()
                            }
                        }
                    }
                    expect(TokenType.RBRACKET, "براکت [ در خط $line بسته نشده است.")
                    expr = if (isSlice) SliceExpr(expr, start, stop, step, line) else IndexExpr(expr, start!!, line)
                }
                else -> break
            }
        }
        return expr
    }

    private fun parsePrimary(): Expr {
        val tok = peek()
        return when (tok.type) {
            TokenType.INT -> {
                advance()
                LiteralExpr(tok.lexeme.toLongOrNull() ?: tok.lexeme.toDouble(), tok.line)
            }
            TokenType.FLOAT -> {
                advance()
                LiteralExpr(tok.lexeme.toDouble(), tok.line)
            }
            TokenType.STRING -> {
                advance()
                LiteralExpr(tok.lexeme, tok.line)
            }
            TokenType.FSTRING -> {
                advance()
                FStringExpr(tok.lexeme, tok.line)
            }
            TokenType.TRUE -> { advance(); LiteralExpr(true, tok.line) }
            TokenType.FALSE -> { advance(); LiteralExpr(false, tok.line) }
            TokenType.NONE -> { advance(); LiteralExpr(null, tok.line) }
            TokenType.IDENTIFIER -> { advance(); VarExpr(tok.lexeme, tok.line) }
            TokenType.LPAREN -> {
                advance()
                if (match(TokenType.RPAREN)) return TupleExpr(emptyList(), tok.line)
                val first = parseExpression()
                if (match(TokenType.COMMA)) {
                    val items = mutableListOf(first)
                    if (peek().type != TokenType.RPAREN) {
                        do {
                            if (peek().type == TokenType.RPAREN) break
                            items.add(parseExpression())
                        } while (match(TokenType.COMMA))
                    }
                    expect(TokenType.RPAREN, "پرانتز بسته نشده است.")
                    TupleExpr(items, tok.line)
                } else {
                    expect(TokenType.RPAREN, "پرانتز بسته نشده است.")
                    first
                }
            }
            TokenType.LBRACKET -> parseListOrComp()
            TokenType.LBRACE -> parseDictOrSet()
            else -> throw PythonRuntimeException(
                "SyntaxError",
                "unexpected token '${tok.lexeme}'",
                "ساختار کد در خط ${tok.line} نزدیک '${tok.lexeme}' نامعتبر است.",
                tok.line,
            )
        }
    }

    private fun parseListOrComp(): Expr {
        val line = peek().line
        advance() // [
        if (match(TokenType.RBRACKET)) return ListExpr(emptyList(), line)
        val first = parseExpression()
        if (match(TokenType.FOR)) {
            val varName = expect(TokenType.IDENTIFIER, "در List Comprehension بعد از for نام متغیر لازم است.").lexeme
            expect(TokenType.IN, "در List Comprehension باید کلمه in وجود داشته باشد.")
            val iter = parseOr()
            val filter = if (match(TokenType.IF)) parseExpression() else null
            expect(TokenType.RBRACKET, "براکت لیست بسته نشده است.")
            return ListCompExpr(first, varName, iter, filter, line)
        }
        val items = mutableListOf(first)
        while (match(TokenType.COMMA)) {
            if (peek().type == TokenType.RBRACKET) break
            items.add(parseExpression())
        }
        expect(TokenType.RBRACKET, "براکت لیست ] بسته نشده است.")
        return ListExpr(items, line)
    }

    private fun parseDictOrSet(): Expr {
        val line = peek().line
        advance() // {
        if (match(TokenType.RBRACE)) return DictExpr(emptyList(), line)
        val first = parseExpression()
        if (match(TokenType.COLON)) {
            val firstVal = parseExpression()
            val entries = mutableListOf(first to firstVal)
            while (match(TokenType.COMMA)) {
                if (peek().type == TokenType.RBRACE) break
                val k = parseExpression()
                expect(TokenType.COLON, "بین کلید و مقدار در دیکشنری باید دونقطه (:) بگذاری.")
                val v = parseExpression()
                entries.add(k to v)
            }
            expect(TokenType.RBRACE, "آکولاد دیکشنری } بسته نشده است.")
            return DictExpr(entries, line)
        } else {
            val items = mutableListOf(first)
            while (match(TokenType.COMMA)) {
                if (peek().type == TokenType.RBRACE) break
                items.add(parseExpression())
            }
            expect(TokenType.RBRACE, "آکولاد مجموعه } بسته نشده است.")
            return SetExpr(items, line)
        }
    }
}
