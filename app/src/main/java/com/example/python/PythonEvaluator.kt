package com.example.python

import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

class PythonEvaluator(private val stdinLines: List<String> = emptyList()) {
    private val stdout = StringBuilder()
    private var stdinIndex = 0
    private var steps = 0
    private var recursionDepth = 0
    private val maxSteps = 60_000
    private val maxRecursion = 100

    private val globalEnv = Env(null)

    private class ReturnSignal(val value: Any?) : RuntimeException()
    private class BreakSignal : RuntimeException()
    private class ContinueSignal : RuntimeException()

    class Env(val parent: Env?) {
        val vars = linkedMapOf<String, Any?>()
        fun get(name: String, line: Int): Any? {
            if (vars.containsKey(name)) return vars[name]
            if (parent != null) return parent.get(name, line)
            throw PythonRuntimeException(
                "NameError",
                "name '$name' is not defined",
                "نام '$name' تعریف نشده است! مطمئن شو قبل از استفاده آن را مقداردهی کرده‌ای یا املای آن درست است.",
                line,
            )
        }

        fun set(name: String, value: Any?) {
            vars[name] = value
        }
    }

    class PyTuple(val items: List<Any?>) {
        override fun equals(other: Any?): Boolean = other is PyTuple && items == other.items
        override fun hashCode(): Int = items.hashCode()
    }

    class PyRange(val start: Long, val stop: Long, val step: Long) : Iterable<Long> {
        override fun iterator(): Iterator<Long> = object : Iterator<Long> {
            private var cur = start
            override fun hasNext(): Boolean = if (step > 0) cur < stop else cur > stop
            override fun next(): Long {
                val res = cur
                cur += step
                return res
            }
        }
    }

    interface PyCallable {
        fun call(args: List<Any?>, kwargs: Map<String, Any?>, line: Int): Any?
    }

    inner class PyFunction(
        val name: String,
        private val params: List<FuncParam>,
        private val body: List<Stmt>,
        private val closure: Env,
    ) : PyCallable {
        override fun call(args: List<Any?>, kwargs: Map<String, Any?>, line: Int): Any? {
            recursionDepth++
            if (recursionDepth > maxRecursion) {
                recursionDepth--
                throw PythonRuntimeException(
                    "RecursionError",
                    "maximum recursion depth exceeded",
                    "تابع '$name' بیش از حد خودش را صدا زده است (حلقه بازگشتی بی‌نهایت). شرط توقف (Base Case) را بررسی کن.",
                    line,
                )
            }
            val fnEnv = Env(closure)
            for ((idx, param) in params.withIndex()) {
                val value = when {
                    idx < args.size -> args[idx]
                    kwargs.containsKey(param.name) -> kwargs[param.name]
                    param.defaultExpr != null -> evalExpr(param.defaultExpr, closure)
                    else -> {
                        recursionDepth--
                        throw PythonRuntimeException(
                            "TypeError",
                            "$name() missing required positional argument: '${param.name}'",
                            "هنگام صدا زدن تابع '$name' مقدار پارامتر '${param.name}' را نفرستادی.",
                            line,
                        )
                    }
                }
                fnEnv.set(param.name, value)
            }
            return try {
                execBlock(body, fnEnv)
                null
            } catch (r: ReturnSignal) {
                r.value
            } finally {
                recursionDepth--
            }
        }
    }

    inner class PyLambda(
        private val params: List<FuncParam>,
        private val body: Expr,
        private val closure: Env,
    ) : PyCallable {
        override fun call(args: List<Any?>, kwargs: Map<String, Any?>, line: Int): Any? {
            val fnEnv = Env(closure)
            for ((idx, param) in params.withIndex()) {
                val value = when {
                    idx < args.size -> args[idx]
                    kwargs.containsKey(param.name) -> kwargs[param.name]
                    param.defaultExpr != null -> evalExpr(param.defaultExpr, closure)
                    else -> throw PythonRuntimeException("TypeError", "lambda missing argument '${param.name}'", "آرگومان تابع lambda کامل نیست.", line)
                }
                fnEnv.set(param.name, value)
            }
            return evalExpr(body, fnEnv)
        }
    }

    inner class PyClass(
        val name: String,
        val base: PyClass?,
        val methods: Map<String, PyFunction>,
    ) : PyCallable {
        fun findMethod(methodName: String): PyFunction? =
            methods[methodName] ?: base?.findMethod(methodName)

        override fun call(args: List<Any?>, kwargs: Map<String, Any?>, line: Int): Any? {
            val instance = PyInstance(this)
            val init = findMethod("__init__")
            if (init != null) {
                init.call(listOf(instance) + args, kwargs, line)
            }
            return instance
        }
    }

    class PyInstance(val pyClass: PyClass) {
        val fields = linkedMapOf<String, Any?>()
        override fun toString(): String = "<${pyClass.name} object>"
    }

    class PyModule(val name: String, val members: Map<String, Any?>)

    init {
        registerBuiltins()
    }

    fun getOutput(): String = stdout.toString().trimEnd('\n')

    fun execute(program: ProgramNode) {
        execBlock(program.statements, globalEnv)
    }

    private fun tick(line: Int) {
        steps++
        if (steps > maxSteps) {
            throw PythonRuntimeException(
                "TimeoutError",
                "execution step limit exceeded",
                "اجرای برنامه بیش از حد طول کشید (احتمالاً حلقه while بی‌نهایت داری). شرط توقف حلقه را بررسی کن.",
                line,
            )
        }
    }

    private fun execBlock(stmts: List<Stmt>, env: Env) {
        for (stmt in stmts) {
            execStmt(stmt, env)
        }
    }

    private fun execStmt(stmt: Stmt, env: Env) {
        tick(stmt.line)
        when (stmt) {
            is ExprStmt -> evalExpr(stmt.expr, env)
            is PassStmt -> Unit
            is BreakStmt -> throw BreakSignal()
            is ContinueStmt -> throw ContinueSignal()
            is ReturnStmt -> throw ReturnSignal(stmt.value?.let { evalExpr(it, env) })
            is AssignStmt -> {
                val value = evalExpr(stmt.value, env)
                if (stmt.targets.size == 1) {
                    assignTarget(stmt.targets[0], value, env, stmt.line)
                } else {
                    val items = toList(value, stmt.line)
                    if (items.size != stmt.targets.size) {
                        throw PythonRuntimeException(
                            "ValueError",
                            "not enough/too many values to unpack",
                            "تعداد متغیرها با تعداد مقادیر سمت راست برابر نیست.",
                            stmt.line,
                        )
                    }
                    stmt.targets.forEachIndexed { idx, t ->
                        assignTarget(t, items[idx], env, stmt.line)
                    }
                }
            }
            is AugAssignStmt -> {
                val cur = when (val t = stmt.target) {
                    is AssignTarget.Var -> env.get(t.name, stmt.line)
                    is AssignTarget.Index -> evalIndexGet(evalExpr(t.target, env), evalExpr(t.index, env), stmt.line)
                    is AssignTarget.Attr -> evalAttrGet(evalExpr(t.target, env), t.attr, stmt.line)
                }
                val rhs = evalExpr(stmt.value, env)
                val updated = evalBinaryOp(cur, stmt.op, rhs, stmt.line)
                assignTarget(stmt.target, updated, env, stmt.line)
            }
            is IfStmt -> {
                for ((cond, body) in stmt.branches) {
                    if (isTruthy(evalExpr(cond, env))) {
                        execBlock(body, env)
                        return
                    }
                }
                if (stmt.elseBody != null) {
                    execBlock(stmt.elseBody, env)
                }
            }
            is WhileStmt -> {
                while (isTruthy(evalExpr(stmt.condition, env))) {
                    tick(stmt.line)
                    try {
                        execBlock(stmt.body, env)
                    } catch (_: BreakSignal) {
                        break
                    } catch (_: ContinueSignal) {
                        continue
                    }
                }
            }
            is ForStmt -> {
                val iterVal = evalExpr(stmt.iterable, env)
                val items = toList(iterVal, stmt.line)
                for (item in items) {
                    tick(stmt.line)
                    if (stmt.targets.size == 1) {
                        env.set(stmt.targets[0], item)
                    } else {
                        val sub = toList(item, stmt.line)
                        if (sub.size != stmt.targets.size) {
                            throw PythonRuntimeException("ValueError", "cannot unpack loop variable", "تعداد متغیرهای حلقه با آیتم مطابقت ندارد.", stmt.line)
                        }
                        stmt.targets.forEachIndexed { i, n -> env.set(n, sub[i]) }
                    }
                    try {
                        execBlock(stmt.body, env)
                    } catch (_: BreakSignal) {
                        break
                    } catch (_: ContinueSignal) {
                        continue
                    }
                }
            }
            is DefStmt -> {
                val fn = PyFunction(stmt.name, stmt.params, stmt.body, env)
                env.set(stmt.name, fn)
            }
            is ClassStmt -> {
                val baseClass = stmt.baseName?.let {
                    env.get(it, stmt.line) as? PyClass
                        ?: throw PythonRuntimeException("TypeError", "base is not a class", "کلاس والد معتبر نیست.", stmt.line)
                }
                val methods = linkedMapOf<String, PyFunction>()
                val classEnv = Env(env)
                for (memberStmt in stmt.body) {
                    if (memberStmt is DefStmt) {
                        methods[memberStmt.name] = PyFunction(memberStmt.name, memberStmt.params, memberStmt.body, env)
                    } else {
                        execStmt(memberStmt, classEnv)
                    }
                }
                env.set(stmt.name, PyClass(stmt.name, baseClass, methods))
            }
            is ImportStmt -> {
                val mod = loadModule(stmt.moduleName, stmt.line)
                env.set(stmt.alias ?: stmt.moduleName, mod)
            }
            is FromImportStmt -> {
                val mod = loadModule(stmt.moduleName, stmt.line)
                for ((name, alias) in stmt.names) {
                    if (name == "*") {
                        mod.members.forEach { (k, v) -> env.set(k, v) }
                    } else {
                        val member = mod.members[name]
                            ?: throw PythonRuntimeException("ImportError", "cannot import name '$name' from '${stmt.moduleName}'", "نام '$name' در ماژول '${stmt.moduleName}' پیدا نشد.", stmt.line)
                        env.set(alias ?: name, member)
                    }
                }
            }
            is TryStmt -> {
                try {
                    execBlock(stmt.tryBody, env)
                } catch (e: PythonRuntimeException) {
                    if (stmt.exceptBody != null && (stmt.exceptType == null || stmt.exceptType == e.errorType || stmt.exceptType == "Exception")) {
                        if (stmt.exceptVar != null) env.set(stmt.exceptVar, e.message)
                        execBlock(stmt.exceptBody, env)
                    } else {
                        throw e
                    }
                } finally {
                    stmt.finallyBody?.let { execBlock(it, env) }
                }
            }
            is RaiseStmt -> {
                val msg = stmt.expr?.let { pyStr(evalExpr(it, env)) } ?: "Raised exception"
                throw PythonRuntimeException("Exception", msg, "خطا با دستور raise ایجاد شد: $msg", stmt.line)
            }
            is AssertStmt -> {
                if (!isTruthy(evalExpr(stmt.condition, env))) {
                    val msg = stmt.message?.let { pyStr(evalExpr(it, env)) } ?: "Assertion failed"
                    throw PythonRuntimeException("AssertionError", msg, "شرط assert برقرار نبود: $msg", stmt.line)
                }
            }
        }
    }

    private fun assignTarget(target: AssignTarget, value: Any?, env: Env, line: Int) {
        when (target) {
            is AssignTarget.Var -> env.set(target.name, value)
            is AssignTarget.Index -> {
                val container = evalExpr(target.target, env)
                val idx = evalExpr(target.index, env)
                when (container) {
                    is MutableList<*> -> {
                        @Suppress("UNCHECKED_CAST")
                        val list = container as MutableList<Any?>
                        val i = resolveIndex(toLong(idx, line), list.size, line)
                        list[i] = value
                    }
                    is MutableMap<*, *> -> {
                        @Suppress("UNCHECKED_CAST")
                        val map = container as MutableMap<Any?, Any?>
                        map[idx] = value
                    }
                    else -> throw PythonRuntimeException("TypeError", "object does not support item assignment", "این نوع داده امکان تغییر مستقیم با اندیس را ندارد.", line)
                }
            }
            is AssignTarget.Attr -> {
                val obj = evalExpr(target.target, env)
                if (obj is PyInstance) {
                    obj.fields[target.attr] = value
                } else {
                    throw PythonRuntimeException("AttributeError", "cannot set attribute '${target.attr}'", "ویژگی '${target.attr}' قابل تغییر نیست.", line)
                }
            }
        }
    }

    private fun evalExpr(expr: Expr, env: Env): Any? {
        tick(expr.line)
        return when (expr) {
            is LiteralExpr -> expr.value
            is VarExpr -> env.get(expr.name, expr.line)
            is FStringExpr -> evalFString(expr.template, env, expr.line)
            is UnaryExpr -> {
                val v = evalExpr(expr.operand, env)
                when (expr.op) {
                    "not" -> !isTruthy(v)
                    "-" -> when (v) {
                        is Long -> -v
                        is Double -> -v
                        is Boolean -> if (v) -1L else 0L
                        else -> throw PythonRuntimeException("TypeError", "bad operand type for unary -", "علامت منفی روی این نوع داده قابل اعمال نیست.", expr.line)
                    }
                    "+" -> v
                    else -> v
                }
            }
            is BinaryExpr -> {
                if (expr.op == "and") {
                    val left = evalExpr(expr.left, env)
                    return if (!isTruthy(left)) left else evalExpr(expr.right, env)
                }
                if (expr.op == "or") {
                    val left = evalExpr(expr.left, env)
                    return if (isTruthy(left)) left else evalExpr(expr.right, env)
                }
                val l = evalExpr(expr.left, env)
                val r = evalExpr(expr.right, env)
                evalBinaryOp(l, expr.op, r, expr.line)
            }
            is CompareExpr -> {
                var cur = evalExpr(expr.left, env)
                for ((op, rightExpr) in expr.ops) {
                    val nxt = evalExpr(rightExpr, env)
                    if (!evalComparison(cur, op, nxt, expr.line)) return false
                    cur = nxt
                }
                true
            }
            is TernaryExpr -> {
                if (isTruthy(evalExpr(expr.condition, env))) evalExpr(expr.ifTrue, env) else evalExpr(expr.ifFalse, env)
            }
            is ListExpr -> expr.elements.map { evalExpr(it, env) }.toMutableList()
            is TupleExpr -> PyTuple(expr.elements.map { evalExpr(it, env) })
            is SetExpr -> expr.elements.map { evalExpr(it, env) }.toMutableSet()
            is DictExpr -> {
                val map = linkedMapOf<Any?, Any?>()
                for ((k, v) in expr.entries) {
                    map[evalExpr(k, env)] = evalExpr(v, env)
                }
                map
            }
            is ListCompExpr -> {
                val items = toList(evalExpr(expr.iterable, env), expr.line)
                val out = mutableListOf<Any?>()
                val compEnv = Env(env)
                for (item in items) {
                    compEnv.set(expr.varName, item)
                    if (expr.filter == null || isTruthy(evalExpr(expr.filter, compEnv))) {
                        out.add(evalExpr(expr.expr, compEnv))
                    }
                }
                out
            }
            is LambdaExpr -> PyLambda(expr.params, expr.body, env)
            is CallExpr -> {
                val callee = evalExpr(expr.callee, env)
                val posArgs = mutableListOf<Any?>()
                val kwArgs = linkedMapOf<String, Any?>()
                for (arg in expr.args) {
                    val v = evalExpr(arg.value, env)
                    if (arg.name != null) kwArgs[arg.name] = v else posArgs.add(v)
                }
                if (callee is PyCallable) {
                    callee.call(posArgs, kwArgs, expr.line)
                } else {
                    throw PythonRuntimeException("TypeError", "'${pyTypeName(callee)}' object is not callable", "این مقدار یک تابع نیست و نمی‌توان آن را مثل تابع صدا زد.", expr.line)
                }
            }
            is AttrExpr -> evalAttrGet(evalExpr(expr.target, env), expr.attr, expr.line)
            is IndexExpr -> evalIndexGet(evalExpr(expr.target, env), evalExpr(expr.index, env), expr.line)
            is SliceExpr -> {
                val target = evalExpr(expr.target, env)
                val start = expr.start?.let { toLong(evalExpr(it, env), expr.line).toInt() }
                val stop = expr.stop?.let { toLong(evalExpr(it, env), expr.line).toInt() }
                val step = expr.step?.let { toLong(evalExpr(it, env), expr.line).toInt() } ?: 1
                evalSlice(target, start, stop, step, expr.line)
            }
        }
    }

    private fun evalFString(template: String, env: Env, line: Int): String {
        val sb = StringBuilder()
        var idx = 0
        while (idx < template.length) {
            val ch = template[idx]
            if (ch == '{') {
                if (idx + 1 < template.length && template[idx + 1] == '{') {
                    sb.append('{')
                    idx += 2
                    continue
                }
                val end = template.indexOf('}', idx + 1)
                if (end == -1) {
                    throw PythonRuntimeException("SyntaxError", "f-string: expecting '}'", "آکولاد داخل f-string بسته نشده است.", line)
                }
                val rawInner = template.substring(idx + 1, end)
                val colonPos = rawInner.indexOf(':')
                val exprSource = if (colonPos >= 0) rawInner.substring(0, colonPos) else rawInner
                val formatSpec = if (colonPos >= 0) rawInner.substring(colonPos + 1) else null
                val exprTokens = PythonLexer(exprSource.trim()).tokenize()
                val parsed = PythonParser(exprTokens).parseExpression()
                val value = evalExpr(parsed, env)
                if (formatSpec != null && formatSpec.endsWith("f") && value is Number) {
                    val decimals = formatSpec.drop(1).dropLast(1).toIntOrNull() ?: 2
                    sb.append("%.${decimals}f".format(value.toDouble()))
                } else {
                    sb.append(pyStr(value))
                }
                idx = end + 1
            } else if (ch == '}' && idx + 1 < template.length && template[idx + 1] == '}') {
                sb.append('}')
                idx += 2
            } else {
                sb.append(ch)
                idx++
            }
        }
        return sb.toString()
    }

    private fun evalBinaryOp(l: Any?, op: String, r: Any?, line: Int): Any? {
        return when (op) {
            "+" -> when {
                l is Long && r is Long -> l + r
                (l is Number && r is Number) -> l.toDouble() + r.toDouble()
                l is String && r is String -> l + r
                l is MutableList<*> && r is MutableList<*> -> (l + r).toMutableList()
                l is PyTuple && r is PyTuple -> PyTuple(l.items + r.items)
                else -> throw PythonRuntimeException("TypeError", "unsupported operand type(s) for +: '${pyTypeName(l)}' and '${pyTypeName(r)}'", "نمی‌توان '${pyTypeName(l)}' را با '${pyTypeName(r)}' جمع کرد. برای ترکیب متن و عدد از str() یا f-string استفاده کن.", line)
            }
            "-" -> when {
                l is Long && r is Long -> l - r
                l is Number && r is Number -> l.toDouble() - r.toDouble()
                else -> throw PythonRuntimeException("TypeError", "unsupported operand for -", "عملگر تفریق برای این نوع داده پشتیبانی نمی‌شود.", line)
            }
            "*" -> when {
                l is Long && r is Long -> l * r
                l is Number && r is Number -> l.toDouble() * r.toDouble()
                l is String && r is Long -> l.repeat(r.toInt().coerceAtLeast(0))
                l is Long && r is String -> r.repeat(l.toInt().coerceAtLeast(0))
                l is MutableList<*> && r is Long -> {
                    val out = mutableListOf<Any?>()
                    repeat(r.toInt().coerceAtLeast(0)) { out.addAll(l) }
                    out
                }
                else -> throw PythonRuntimeException("TypeError", "unsupported operand for *", "عملگر ضرب برای این مقادیر نامعتبر است.", line)
            }
            "/" -> {
                val rd = toDouble(r, line)
                if (rd == 0.0) throw PythonRuntimeException("ZeroDivisionError", "division by zero", "تقسیم بر صفر در ریاضیات و پایتون مجاز نیست!", line)
                toDouble(l, line) / rd
            }
            "//" -> {
                if (l is Long && r is Long) {
                    if (r == 0L) throw PythonRuntimeException("ZeroDivisionError", "integer division by zero", "تقسیم صحیح بر صفر مجاز نیست!", line)
                    Math.floorDiv(l, r)
                } else {
                    val rd = toDouble(r, line)
                    if (rd == 0.0) throw PythonRuntimeException("ZeroDivisionError", "division by zero", "تقسیم بر صفر مجاز نیست!", line)
                    floor(toDouble(l, line) / rd)
                }
            }
            "%" -> {
                if (l is Long && r is Long) {
                    if (r == 0L) throw PythonRuntimeException("ZeroDivisionError", "modulo by zero", "باقی‌مانده تقسیم بر صفر مجاز نیست!", line)
                    Math.floorMod(l, r)
                } else {
                    val rd = toDouble(r, line)
                    if (rd == 0.0) throw PythonRuntimeException("ZeroDivisionError", "modulo by zero", "باقی‌مانده تقسیم بر صفر مجاز نیست!", line)
                    toDouble(l, line) % rd
                }
            }
            "**" -> {
                if (l is Long && r is Long && r >= 0) {
                    l.toDouble().pow(r.toDouble()).toLong()
                } else {
                    toDouble(l, line).pow(toDouble(r, line))
                }
            }
            else -> throw PythonRuntimeException("SyntaxError", "unknown operator $op", "عملگر ناشناخته $op", line)
        }
    }

    private fun evalComparison(l: Any?, op: String, r: Any?, line: Int): Boolean {
        return when (op) {
            "==" -> pyEquals(l, r)
            "!=" -> !pyEquals(l, r)
            "is" -> l === r || (l == null && r == null) || (l is Boolean && r is Boolean && l == r)
            "is not" -> !(l === r || (l == null && r == null) || (l is Boolean && r is Boolean && l == r))
            "<" -> compareValues(l, r, line) < 0
            "<=" -> compareValues(l, r, line) <= 0
            ">" -> compareValues(l, r, line) > 0
            ">=" -> compareValues(l, r, line) >= 0
            "in" -> containsItem(r, l, line)
            "not in" -> !containsItem(r, l, line)
            else -> false
        }
    }

    private fun containsItem(container: Any?, item: Any?, line: Int): Boolean {
        return when (container) {
            is String -> container.contains(pyStr(item))
            is List<*> -> container.any { pyEquals(it, item) }
            is PyTuple -> container.items.any { pyEquals(it, item) }
            is Set<*> -> container.any { pyEquals(it, item) }
            is Map<*, *> -> container.keys.any { pyEquals(it, item) }
            is PyRange -> item is Long && item in container
            else -> throw PythonRuntimeException("TypeError", "argument is not iterable", "عملگر in فقط روی رشته‌ها، لیست‌ها، تاپل‌ها، مجموعه‌ها و دیکشنری‌ها کار می‌کند.", line)
        }
    }

    private fun compareValues(l: Any?, r: Any?, line: Int): Int {
        return when {
            l is Number && r is Number -> toDouble(l, line).compareTo(toDouble(r, line))
            l is String && r is String -> l.compareTo(r)
            else -> throw PythonRuntimeException("TypeError", "'<' not supported between instances of '${pyTypeName(l)}' and '${pyTypeName(r)}'", "مقایسه ترتیبی بین '${pyTypeName(l)}' و '${pyTypeName(r)}' ممکن نیست.", line)
        }
    }

    private fun evalIndexGet(container: Any?, idx: Any?, line: Int): Any? {
        return when (container) {
            is String -> {
                val i = resolveIndex(toLong(idx, line), container.length, line)
                container[i].toString()
            }
            is List<*> -> {
                val i = resolveIndex(toLong(idx, line), container.size, line)
                container[i]
            }
            is PyTuple -> {
                val i = resolveIndex(toLong(idx, line), container.items.size, line)
                container.items[i]
            }
            is Map<*, *> -> {
                if (!container.containsKey(idx)) {
                    throw PythonRuntimeException("KeyError", "key '$idx' not found", "کلید '${pyStr(idx)}' در دیکشنری پیدا نشد. می‌توانی از .get() استفاده کنی.", line)
                }
                container[idx]
            }
            else -> throw PythonRuntimeException("TypeError", "'${pyTypeName(container)}' object is not subscriptable", "این نوع داده از اندیس‌گذاری [] پشتیبانی نمی‌کند.", line)
        }
    }

    private fun resolveIndex(rawIdx: Long, size: Int, line: Int): Int {
        val i = if (rawIdx < 0) size + rawIdx.toInt() else rawIdx.toInt()
        if (i !in 0 until size) {
            throw PythonRuntimeException("IndexError", "index out of range", "اندیس $rawIdx خارج از محدوده است (طول برابر $size است).", line)
        }
        return i
    }

    private fun evalSlice(container: Any?, start: Int?, stop: Int?, step: Int, line: Int): Any? {
        if (step == 0) throw PythonRuntimeException("ValueError", "slice step cannot be zero", "گام برش (step) نمی‌تواند صفر باشد.", line)
        val items: List<Any?> = when (container) {
            is String -> container.map { it.toString() }
            is List<*> -> container
            is PyTuple -> container.items
            else -> throw PythonRuntimeException("TypeError", "object is not subscriptable", "برش (Slicing) روی این نوع داده ممکن نیست.", line)
        }
        val n = items.size
        val res = mutableListOf<Any?>()
        if (step > 0) {
            val s = ((start ?: 0).let { if (it < 0) n + it else it }).coerceIn(0, n)
            val e = ((stop ?: n).let { if (it < 0) n + it else it }).coerceIn(0, n)
            var i = s
            while (i < e) {
                res.add(items[i])
                i += step
            }
        } else {
            val s = ((start ?: (n - 1)).let { if (it < 0) n + it else it }).coerceIn(-1, n - 1)
            val e = ((stop ?: (-n - 1)).let { if (it < 0) n + it else it }).coerceIn(-1, n - 1)
            var i = s
            while (i > e) {
                res.add(items[i])
                i += step
            }
        }
        return when (container) {
            is String -> res.joinToString("")
            is PyTuple -> PyTuple(res)
            else -> res
        }
    }

    private fun evalAttrGet(target: Any?, attr: String, line: Int): Any? {
        if (target is PyModule) {
            return target.members[attr] ?: throw PythonRuntimeException("AttributeError", "module '${target.name}' has no attribute '$attr'", "در ماژول '${target.name}' عضو '$attr' وجود ندارد.", line)
        }
        if (target is PyInstance) {
            if (target.fields.containsKey(attr)) return target.fields[attr]
            val method = target.pyClass.findMethod(attr)
            if (method != null) {
                return object : PyCallable {
                    override fun call(args: List<Any?>, kwargs: Map<String, Any?>, line: Int): Any? {
                        return method.call(listOf(target) + args, kwargs, line)
                    }
                }
            }
            throw PythonRuntimeException("AttributeError", "'${target.pyClass.name}' object has no attribute '$attr'", "شیء از کلاس '${target.pyClass.name}' ویژگی یا متدی به نام '$attr' ندارد.", line)
        }
        return when (target) {
            is String -> stringMethod(target, attr, line)
            is MutableList<*> -> listMethod(target, attr, line)
            is MutableMap<*, *> -> dictMethod(target, attr, line)
            is MutableSet<*> -> setMethod(target, attr, line)
            else -> throw PythonRuntimeException("AttributeError", "'${pyTypeName(target)}' object has no attribute '$attr'", "ویژگی '$attr' برای این نوع داده تعریف نشده است.", line)
        }
    }

    private fun stringMethod(s: String, name: String, line: Int): PyCallable {
        return object : PyCallable {
            override fun call(args: List<Any?>, kwargs: Map<String, Any?>, line: Int): Any? = when (name) {
                "upper" -> s.uppercase()
                "lower" -> s.lowercase()
                "title" -> s.split(" ").joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
                "capitalize" -> s.lowercase().replaceFirstChar { it.uppercase() }
                "strip" -> s.trim()
                "lstrip" -> s.trimStart()
                "rstrip" -> s.trimEnd()
                "split" -> {
                    val sep = args.firstOrNull()?.let { pyStr(it) }
                    (if (sep == null) s.trim().split(Regex("\\s+")).filter { it.isNotEmpty() } else s.split(sep)).toMutableList()
                }
                "join" -> {
                    val items = toList(args.firstOrNull() ?: emptyList<Any?>(), line)
                    items.joinToString(s) { pyStr(it) }
                }
                "replace" -> {
                    val old = pyStr(args.getOrNull(0) ?: "")
                    val new = pyStr(args.getOrNull(1) ?: "")
                    s.replace(old, new)
                }
                "find" -> s.indexOf(pyStr(args.getOrNull(0) ?: "")).toLong()
                "count" -> {
                    val sub = pyStr(args.getOrNull(0) ?: "")
                    if (sub.isEmpty()) (s.length + 1).toLong() else s.windowed(sub.length).count { it == sub }.toLong()
                }
                "startswith" -> s.startsWith(pyStr(args.getOrNull(0) ?: ""))
                "endswith" -> s.endsWith(pyStr(args.getOrNull(0) ?: ""))
                "isdigit" -> s.isNotEmpty() && s.all { it.isDigit() }
                "isalpha" -> s.isNotEmpty() && s.all { it.isLetter() }
                "format" -> {
                    var res = s
                    args.forEach { arg -> res = res.replaceFirst("{}", pyStr(arg)) }
                    res
                }
                else -> throw PythonRuntimeException("AttributeError", "'str' object has no attribute '$name'", "رشته متدی به نام '$name' ندارد.", line)
            }
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun listMethod(list: MutableList<*>, name: String, line: Int): PyCallable {
        val mList = list as MutableList<Any?>
        return object : PyCallable {
            override fun call(args: List<Any?>, kwargs: Map<String, Any?>, line: Int): Any? = when (name) {
                "append" -> { mList.add(args.firstOrNull()); null }
                "extend" -> { mList.addAll(toList(args.firstOrNull(), line)); null }
                "insert" -> {
                    val idx = toLong(args.getOrNull(0), line).toInt().coerceIn(0, mList.size)
                    mList.add(idx, args.getOrNull(1))
                    null
                }
                "pop" -> {
                    if (mList.isEmpty()) throw PythonRuntimeException("IndexError", "pop from empty list", "لیست خالی است و نمی‌توان از آن pop کرد.", line)
                    val idx = if (args.isEmpty()) mList.lastIndex else resolveIndex(toLong(args[0], line), mList.size, line)
                    mList.removeAt(idx)
                }
                "remove" -> {
                    val target = args.firstOrNull()
                    val pos = mList.indexOfFirst { pyEquals(it, target) }
                    if (pos == -1) throw PythonRuntimeException("ValueError", "list.remove(x): x not in list", "مقدار مورد نظر در لیست وجود ندارد.", line)
                    mList.removeAt(pos)
                    null
                }
                "clear" -> { mList.clear(); null }
                "reverse" -> { mList.reverse(); null }
                "sort" -> {
                    val reverse = isTruthy(kwargs["reverse"] ?: false)
                    mList.sortWith { a, b ->
                        val cmp = compareValues(a, b, line)
                        if (reverse) -cmp else cmp
                    }
                    null
                }
                "count" -> mList.count { pyEquals(it, args.firstOrNull()) }.toLong()
                "index" -> {
                    val pos = mList.indexOfFirst { pyEquals(it, args.firstOrNull()) }
                    if (pos == -1) throw PythonRuntimeException("ValueError", "value not in list", "مقدار در لیست پیدا نشد.", line)
                    pos.toLong()
                }
                "copy" -> mList.toMutableList()
                else -> throw PythonRuntimeException("AttributeError", "'list' object has no attribute '$name'", "لیست متدی به نام '$name' ندارد.", line)
            }
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun dictMethod(map: MutableMap<*, *>, name: String, line: Int): PyCallable {
        val mMap = map as MutableMap<Any?, Any?>
        return object : PyCallable {
            override fun call(args: List<Any?>, kwargs: Map<String, Any?>, line: Int): Any? = when (name) {
                "keys" -> mMap.keys.toMutableList()
                "values" -> mMap.values.toMutableList()
                "items" -> mMap.entries.map { PyTuple(listOf(it.key, it.value)) }.toMutableList()
                "get" -> {
                    val key = args.getOrNull(0)
                    if (mMap.containsKey(key)) mMap[key] else args.getOrNull(1)
                }
                "pop" -> {
                    val key = args.getOrNull(0)
                    if (mMap.containsKey(key)) mMap.remove(key)
                    else if (args.size > 1) args[1]
                    else throw PythonRuntimeException("KeyError", "key '$key' not found", "کلید در دیکشنری وجود ندارد.", line)
                }
                "update" -> {
                    val other = args.firstOrNull() as? Map<*, *>
                        ?: throw PythonRuntimeException("TypeError", "update() expects a dict", "ورودی متد update باید دیکشنری باشد.", line)
                    other.forEach { (k, v) -> mMap[k] = v }
                    null
                }
                "clear" -> { mMap.clear(); null }
                else -> throw PythonRuntimeException("AttributeError", "'dict' object has no attribute '$name'", "دیکشنری متدی به نام '$name' ندارد.", line)
            }
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun setMethod(set: MutableSet<*>, name: String, line: Int): PyCallable {
        val mSet = set as MutableSet<Any?>
        return object : PyCallable {
            override fun call(args: List<Any?>, kwargs: Map<String, Any?>, line: Int): Any? = when (name) {
                "add" -> { mSet.add(args.firstOrNull()); null }
                "remove" -> {
                    if (!mSet.remove(args.firstOrNull())) throw PythonRuntimeException("KeyError", "element not in set", "این عضو در مجموعه نیست.", line)
                    null
                }
                "discard" -> { mSet.remove(args.firstOrNull()); null }
                "clear" -> { mSet.clear(); null }
                "union" -> (mSet + toList(args.firstOrNull(), line)).toMutableSet()
                "intersection" -> mSet.intersect(toList(args.firstOrNull(), line).toSet()).toMutableSet()
                else -> throw PythonRuntimeException("AttributeError", "'set' object has no attribute '$name'", "مجموعه متدی به نام '$name' ندارد.", line)
            }
        }
    }

    private fun registerBuiltins() {
        fun fn(block: (List<Any?>, Map<String, Any?>, Int) -> Any?): PyCallable = object : PyCallable {
            override fun call(args: List<Any?>, kwargs: Map<String, Any?>, line: Int): Any? = block(args, kwargs, line)
        }

        globalEnv.set("print", fn { args, kwargs, _ ->
            val sep = kwargs["sep"]?.let { pyStr(it) } ?: " "
            val end = kwargs["end"]?.let { pyStr(it) } ?: "\n"
            stdout.append(args.joinToString(sep) { pyStr(it) }).append(end)
            null
        })

        globalEnv.set("input", fn { args, _, _ ->
            if (args.isNotEmpty()) stdout.append(pyStr(args[0]))
            if (stdinIndex < stdinLines.size) stdinLines[stdinIndex++] else ""
        })

        globalEnv.set("len", fn { args, _, line ->
            val obj = args.firstOrNull()
            when (obj) {
                is String -> obj.length.toLong()
                is List<*> -> obj.size.toLong()
                is PyTuple -> obj.items.size.toLong()
                is Set<*> -> obj.size.toLong()
                is Map<*, *> -> obj.size.toLong()
                is PyRange -> obj.count().toLong()
                else -> throw PythonRuntimeException("TypeError", "object has no len()", "تابع len() برای این نوع داده کار نمی‌کند.", line)
            }
        })

        globalEnv.set("range", fn { args, _, line ->
            when (args.size) {
                1 -> PyRange(0L, toLong(args[0], line), 1L)
                2 -> PyRange(toLong(args[0], line), toLong(args[1], line), 1L)
                3 -> {
                    val step = toLong(args[2], line)
                    if (step == 0L) throw PythonRuntimeException("ValueError", "range() arg 3 must not be zero", "گام range نمی‌تواند صفر باشد.", line)
                    PyRange(toLong(args[0], line), toLong(args[1], line), step)
                }
                else -> throw PythonRuntimeException("TypeError", "range expected 1 to 3 arguments", "تابع range بین ۱ تا ۳ ورودی عددی می‌گیرد.", line)
            }
        })

        globalEnv.set("type", fn { args, _, _ -> "<class '${pyTypeName(args.firstOrNull())}'>" })
        globalEnv.set("int", fn { args, _, line ->
            val v = args.firstOrNull()
            when (v) {
                is Long -> v
                is Double -> v.toLong()
                is Boolean -> if (v) 1L else 0L
                is String -> v.trim().toLongOrNull()
                    ?: throw PythonRuntimeException("ValueError", "invalid literal for int(): '$v'", "رشته '$v' قابل تبدیل به عدد صحیح (int) نیست.", line)
                else -> throw PythonRuntimeException("TypeError", "int() argument must be a string or a number", "این مقدار قابل تبدیل به int نیست.", line)
            }
        })
        globalEnv.set("float", fn { args, _, line ->
            val v = args.firstOrNull()
            when (v) {
                is Long -> v.toDouble()
                is Double -> v
                is Boolean -> if (v) 1.0 else 0.0
                is String -> v.trim().toDoubleOrNull()
                    ?: throw PythonRuntimeException("ValueError", "could not convert string to float: '$v'", "رشته '$v' قابل تبدیل به عدد اعشاری (float) نیست.", line)
                else -> throw PythonRuntimeException("TypeError", "cannot convert to float", "این مقدار قابل تبدیل به float نیست.", line)
            }
        })
        globalEnv.set("str", fn { args, _, _ -> if (args.isEmpty()) "" else pyStr(args[0]) })
        globalEnv.set("bool", fn { args, _, _ -> if (args.isEmpty()) false else isTruthy(args[0]) })
        globalEnv.set("list", fn { args, _, line -> if (args.isEmpty()) mutableListOf<Any?>() else toList(args[0], line).toMutableList() })
        globalEnv.set("tuple", fn { args, _, line -> if (args.isEmpty()) PyTuple(emptyList()) else PyTuple(toList(args[0], line)) })
        globalEnv.set("set", fn { args, _, line -> if (args.isEmpty()) mutableSetOf<Any?>() else toList(args[0], line).toMutableSet() })
        globalEnv.set("dict", fn { _, _, _ -> linkedMapOf<Any?, Any?>() })
        globalEnv.set("abs", fn { args, _, line ->
            when (val v = args.firstOrNull()) {
                is Long -> abs(v)
                is Double -> abs(v)
                else -> throw PythonRuntimeException("TypeError", "bad operand type for abs()", "abs() فقط برای اعداد استفاده می‌شود.", line)
            }
        })
        globalEnv.set("round", fn { args, _, line ->
            val num = toDouble(args.firstOrNull(), line)
            val digits = args.getOrNull(1)?.let { toLong(it, line).toInt() }
            if (digits == null) num.roundToLong() else {
                val factor = 10.0.pow(digits)
                (num * factor).roundToLong() / factor
            }
        })
        globalEnv.set("sum", fn { args, _, line ->
            val items = toList(args.firstOrNull(), line)
            var totalL = 0L
            var totalD = 0.0
            var hasDouble = false
            for (item in items) {
                when (item) {
                    is Long -> { totalL += item; totalD += item }
                    is Double -> { hasDouble = true; totalD += item }
                    else -> throw PythonRuntimeException("TypeError", "sum() requires numeric items", "اعضای sum() باید عددی باشند.", line)
                }
            }
            if (hasDouble) totalD else totalL
        })
        globalEnv.set("min", fn { args, _, line ->
            val items = if (args.size == 1) toList(args[0], line) else args
            if (items.isEmpty()) throw PythonRuntimeException("ValueError", "min() arg is an empty sequence", "مجموعه خالی است.", line)
            items.minWith { a, b -> compareValues(a, b, line) }
        })
        globalEnv.set("max", fn { args, _, line ->
            val items = if (args.size == 1) toList(args[0], line) else args
            if (items.isEmpty()) throw PythonRuntimeException("ValueError", "max() arg is an empty sequence", "مجموعه خالی است.", line)
            items.maxWith { a, b -> compareValues(a, b, line) }
        })
        globalEnv.set("sorted", fn { args, kwargs, line ->
            val items = toList(args.firstOrNull(), line).toMutableList()
            val reverse = isTruthy(kwargs["reverse"] ?: false)
            items.sortWith { a, b ->
                val cmp = compareValues(a, b, line)
                if (reverse) -cmp else cmp
            }
            items
        })
        globalEnv.set("reversed", fn { args, _, line -> toList(args.firstOrNull(), line).reversed().toMutableList() })
        globalEnv.set("enumerate", fn { args, _, line ->
            val start = args.getOrNull(1)?.let { toLong(it, line) } ?: 0L
            toList(args.firstOrNull(), line).mapIndexed { idx, v -> PyTuple(listOf(start + idx, v)) }.toMutableList()
        })
        globalEnv.set("zip", fn { args, _, line ->
            val lists = args.map { toList(it, line) }
            val minSize = lists.minOfOrNull { it.size } ?: 0
            (0 until minSize).map { i -> PyTuple(lists.map { it[i] }) }.toMutableList()
        })
        globalEnv.set("map", fn { args, _, line ->
            val callable = args.getOrNull(0) as? PyCallable ?: throw PythonRuntimeException("TypeError", "first arg to map must be callable", "ورودی اول map باید تابع باشد.", line)
            val items = toList(args.getOrNull(1), line)
            items.map { callable.call(listOf(it), emptyMap(), line) }.toMutableList()
        })
        globalEnv.set("filter", fn { args, _, line ->
            val callable = args.getOrNull(0) as? PyCallable ?: throw PythonRuntimeException("TypeError", "first arg to filter must be callable", "ورودی اول filter باید تابع باشد.", line)
            val items = toList(args.getOrNull(1), line)
            items.filter { isTruthy(callable.call(listOf(it), emptyMap(), line)) }.toMutableList()
        })
        globalEnv.set("any", fn { args, _, line -> toList(args.firstOrNull(), line).any { isTruthy(it) } })
        globalEnv.set("all", fn { args, _, line -> toList(args.firstOrNull(), line).all { isTruthy(it) } })
        globalEnv.set("ord", fn { args, _, line ->
            val s = args.firstOrNull() as? String ?: throw PythonRuntimeException("TypeError", "ord() expected string", "ord() یک کاراکتر متنی می‌گیرد.", line)
            s.first().code.toLong()
        })
        globalEnv.set("chr", fn { args, _, line -> toLong(args.firstOrNull(), line).toInt().toChar().toString() })
    }

    private fun loadModule(name: String, line: Int): PyModule {
        fun fn(block: (List<Any?>, Map<String, Any?>, Int) -> Any?): PyCallable = object : PyCallable {
            override fun call(args: List<Any?>, kwargs: Map<String, Any?>, line: Int): Any? = block(args, kwargs, line)
        }
        return when (name) {
            "math" -> PyModule("math", mapOf(
                "pi" to Math.PI,
                "e" to Math.E,
                "sqrt" to fn { a, _, l -> sqrt(toDouble(a.firstOrNull(), l)) },
                "pow" to fn { a, _, l -> toDouble(a.getOrNull(0), l).pow(toDouble(a.getOrNull(1), l)) },
                "floor" to fn { a, _, l -> floor(toDouble(a.firstOrNull(), l)).toLong() },
                "ceil" to fn { a, _, l -> ceil(toDouble(a.firstOrNull(), l)).toLong() },
                "sin" to fn { a, _, l -> sin(toDouble(a.firstOrNull(), l)) },
                "cos" to fn { a, _, l -> cos(toDouble(a.firstOrNull(), l)) },
                "fabs" to fn { a, _, l -> abs(toDouble(a.firstOrNull(), l)) },
            ))
            "random" -> PyModule("random", mapOf(
                "randint" to fn { a, _, l ->
                    val lo = toLong(a.getOrNull(0), l)
                    val hi = toLong(a.getOrNull(1), l)
                    Random.nextLong(lo, hi + 1)
                },
                "random" to fn { _, _, _ -> Random.nextDouble() },
                "choice" to fn { a, _, l ->
                    val items = toList(a.firstOrNull(), l)
                    if (items.isEmpty()) throw PythonRuntimeException("IndexError", "cannot choose from empty sequence", "لیست ورودی برای random.choice خالی است.", l)
                    items[Random.nextInt(items.size)]
                },
            ))
            "datetime" -> {
                val cal = java.util.Calendar.getInstance()
                val dateObj = PyModule("date", mapOf(
                    "today" to fn { _, _, _ ->
                        "%04d-%02d-%02d".format(
                            cal.get(java.util.Calendar.YEAR),
                            cal.get(java.util.Calendar.MONTH) + 1,
                            cal.get(java.util.Calendar.DAY_OF_MONTH)
                        )
                    }
                ))
                PyModule("datetime", mapOf("date" to dateObj))
            }
            "json" -> PyModule("json", mapOf(
                "dumps" to fn { a, _, _ -> pyRepr(a.firstOrNull()).replace("'", "\"") },
            ))
            "re" -> PyModule("re", mapOf(
                "findall" to fn { a, _, _ ->
                    val pat = pyStr(a.getOrNull(0) ?: "")
                    val text = pyStr(a.getOrNull(1) ?: "")
                    Regex(pat).findAll(text).map { it.value }.toMutableList()
                },
                "search" to fn { a, _, _ ->
                    val pat = pyStr(a.getOrNull(0) ?: "")
                    val text = pyStr(a.getOrNull(1) ?: "")
                    Regex(pat).find(text)?.value
                },
            ))
            else -> throw PythonRuntimeException(
                "ModuleNotFoundError",
                "No module named '$name'",
                "ماژول '$name' در محیط آفلاین کدتو موجود نیست. ماژول‌های داخلی math، random، datetime، json و re پشتیبانی می‌شوند.",
                line,
            )
        }
    }

    private fun isTruthy(v: Any?): Boolean = when (v) {
        null -> false
        is Boolean -> v
        is Long -> v != 0L
        is Double -> v != 0.0
        is String -> v.isNotEmpty()
        is Collection<*> -> v.isNotEmpty()
        is Map<*, *> -> v.isNotEmpty()
        is PyTuple -> v.items.isNotEmpty()
        else -> true
    }

    private fun pyEquals(a: Any?, b: Any?): Boolean = when {
        a is Long && b is Double -> a.toDouble() == b
        a is Double && b is Long -> a == b.toDouble()
        else -> a == b
    }

    private fun toLong(v: Any?, line: Int): Long = when (v) {
        is Long -> v
        is Boolean -> if (v) 1L else 0L
        is Double -> v.toLong()
        else -> throw PythonRuntimeException("TypeError", "expected integer, got ${pyTypeName(v)}", "در اینجا عدد صحیح (int) لازم است.", line)
    }

    private fun toDouble(v: Any?, line: Int): Double = when (v) {
        is Long -> v.toDouble()
        is Double -> v
        is Boolean -> if (v) 1.0 else 0.0
        else -> throw PythonRuntimeException("TypeError", "expected number, got ${pyTypeName(v)}", "در اینجا مقدار عددی لازم است.", line)
    }

    private fun toList(v: Any?, line: Int): List<Any?> = when (v) {
        is List<*> -> v
        is PyTuple -> v.items
        is Set<*> -> v.toList()
        is PyRange -> v.toList()
        is String -> v.map { it.toString() }
        is Map<*, *> -> v.keys.toList()
        else -> throw PythonRuntimeException("TypeError", "'${pyTypeName(v)}' object is not iterable", "این نوع داده قابل پیمایش (Iterable) نیست.", line)
    }

    private fun pyTypeName(v: Any?): String = when (v) {
        null -> "NoneType"
        is Boolean -> "bool"
        is Long -> "int"
        is Double -> "float"
        is String -> "str"
        is List<*> -> "list"
        is PyTuple -> "tuple"
        is Set<*> -> "set"
        is Map<*, *> -> "dict"
        is PyRange -> "range"
        is PyCallable -> "function"
        is PyInstance -> v.pyClass.name
        else -> "object"
    }

    private fun pyStr(v: Any?): String = when (v) {
        null -> "None"
        true -> "True"
        false -> "False"
        is List<*> -> "[${v.joinToString(", ") { pyRepr(it) }}]"
        is PyTuple -> if (v.items.size == 1) "(${pyRepr(v.items[0])},)" else "(${v.items.joinToString(", ") { pyRepr(it) }})"
        is Set<*> -> if (v.isEmpty()) "set()" else "{${v.joinToString(", ") { pyRepr(it) }}}"
        is Map<*, *> -> "{${v.entries.joinToString(", ") { "${pyRepr(it.key)}: ${pyRepr(it.value)}" }}}"
        is Double -> if (v % 1.0 == 0.0 && abs(v) < 1e15) "${v.toLong()}.0" else v.toString()
        else -> v.toString()
    }

    private fun pyRepr(v: Any?): String = when (v) {
        is String -> "'$v'"
        else -> pyStr(v)
    }
}
