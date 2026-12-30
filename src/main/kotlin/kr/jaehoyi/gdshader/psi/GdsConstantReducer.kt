package kr.jaehoyi.gdshader.psi

import com.intellij.openapi.util.RecursionManager
import com.intellij.psi.PsiElement
import com.intellij.psi.tree.IElementType
import com.intellij.psi.tree.TokenSet
import com.intellij.psi.util.PsiTreeUtil
import kr.jaehoyi.gdshader.model.ArrayType
import kr.jaehoyi.gdshader.model.BoolType
import kr.jaehoyi.gdshader.model.DataType
import kr.jaehoyi.gdshader.model.FloatType
import kr.jaehoyi.gdshader.model.IntType
import kr.jaehoyi.gdshader.model.MatrixType
import kr.jaehoyi.gdshader.model.Scalar
import kr.jaehoyi.gdshader.model.UIntType
import kr.jaehoyi.gdshader.model.VectorType
import kr.jaehoyi.gdshader.psi.impl.GdsMacroElement

// Mirrors ShaderLanguage::_reduce_expression, _eval_operator, convert_constant and convert_operator in Godot 4.8.
// Scalars are Float (float), Int (int), Long in 0..0xFFFFFFFF (uint) and Boolean (bool).
object GdsConstantReducer {
    sealed interface Result

    data class Constant(
        val type: DataType,
        val values: List<Any>,
    ) : Result

    // An operator node in Godot: an operator, call, index or constructor that was not folded into a constant.
    // Built-in functions convert it by its evaluated value, or by type alone when Godot did not evaluate it.
    // A plain variable is not an operator node, so Godot accepts sin(i * 2) but rejects sin(i).
    data class Operator(
        val evaluated: Constant? = null,
    ) : Result

    data object NotConstant : Result

    // Macros, or code Godot rejects for another reason.
    data object Unknown : Result

    private const val UINT_MASK = 0xFFFFFFFFL

    private val EVALUATED_OPERATORS =
        TokenSet.orSet(
            GdsTokenSets.ADDITIVE_OPERATORS,
            GdsTokenSets.MULTIPLICATIVE_OPERATORS,
            GdsTokenSets.SHIFT_OPERATORS,
            GdsTokenSets.BITWISE_OPERATORS,
        )

    fun reduce(element: PsiElement): Result {
        chainOperands(element)?.let { return reduceChain(element, it) }
        return when (element) {
            is GdsExpression -> reduce(element.assignExpr)
            is GdsAssignExpr ->
                if (element.assignmentOperatorList.isNotEmpty()) {
                    Unknown
                } else {
                    element.conditionalExprList.firstOrNull()?.let { reduce(it) } ?: Unknown
                }
            is GdsConditionalExpr ->
                if (element.expressionList.isNotEmpty()) {
                    operatorOf((listOf(element.logicOrExpr) + element.expressionList).map { reduce(it) })
                } else {
                    reduce(element.logicOrExpr)
                }
            is GdsUnaryExpr -> reduceUnary(element)
            is GdsPostfixExpr -> reducePostfix(element)
            is GdsPrimary -> reducePrimary(element)
            else -> Unknown
        }
    }

    fun reduceArguments(functionCall: GdsFunctionCall): List<Result> =
        functionCall.argumentList?.initializerList.orEmpty().map { initializer ->
            initializer.expression?.let { reduce(it) } ?: NotConstant
        }

    // Mirrors which expressions keep a value for ShaderLanguage::_parse_numeric_constant_expression.
    // Returns null when that cannot be known, or when the expression is reported for another reason.
    fun hasConstantValue(element: PsiElement): Boolean? {
        chainOperands(element)?.let { operands ->
            val results = operands.map { hasConstantValue(it) }
            return if (results.isEmpty() || null in results) null else results.all { it == true }
        }
        return when (element) {
            is GdsExpression -> hasConstantValue(element.assignExpr)
            is GdsAssignExpr ->
                if (element.assignmentOperatorList.isEmpty()) element.conditionalExprList.firstOrNull()?.let { hasConstantValue(it) } else null
            is GdsConditionalExpr ->
                if (element.expressionList.isEmpty()) hasConstantValue(element.logicOrExpr) else isFolded(element)
            is GdsUnaryExpr -> {
                val nested = element.unaryExpr
                when {
                    nested == null -> if (hasIncrement(element)) null else element.postfixExpr?.let { hasConstantValue(it) }
                    element.node.findChildByType(GdsTypes.OP_ADD) != null -> hasConstantValue(nested)
                    else -> isFolded(element)
                }
            }
            is GdsPostfixExpr -> if (element.children.size == 1 && !hasIncrement(element)) hasConstantValue(element.primary) else isFolded(element)
            is GdsPrimary -> {
                val ref = element.variableNameRef
                val nested = element.expression
                when {
                    ref != null -> constantVariableHasValue(ref)
                    nested != null -> hasConstantValue(nested)
                    else -> isFolded(element)
                }
            }
            else -> null
        }
    }

    private fun isFolded(element: PsiElement): Boolean? =
        when (reduce(element)) {
            is Constant -> true
            Unknown -> null
            else -> false
        }

    private fun constantVariableHasValue(ref: GdsVariableNameRef): Boolean? {
        val declaration = (ref.reference.resolve() as? GdsVariableNameDecl)?.parent ?: return null
        if (declaration is GdsUniformDeclaration) return false
        val initializer = (declaration as? GdsConstantDeclarator)?.initializer?.expression ?: return null
        return RecursionManager.doPreventingRecursion(declaration, false) { hasConstantValue(initializer) }
    }

    fun convertConstant(
        constant: Constant,
        to: DataType,
    ): Boolean {
        if (constant.type.name == to.name) return true
        val from = constant.type as? Scalar ?: return false
        val toScalar = to as? Scalar ?: return false
        return convertScalar(constant.values.first(), from, toScalar) != null
    }

    fun convertType(
        from: Scalar,
        to: Scalar,
    ): Boolean = from.name == to.name || (from is IntType || from is UIntType) && to !is BoolType

    private fun chainOperands(element: PsiElement): List<PsiElement>? =
        when (element) {
            is GdsLogicOrExpr -> element.logicAndExprList
            is GdsLogicAndExpr -> element.bitwiseOrExprList
            is GdsBitwiseOrExpr -> element.bitwiseXorExprList
            is GdsBitwiseXorExpr -> element.bitwiseAndExprList
            is GdsBitwiseAndExpr -> element.equalityExprList
            is GdsEqualityExpr -> element.relationalExprList
            is GdsRelationalExpr -> element.shiftExprList
            is GdsShiftExpr -> element.additiveExprList
            is GdsAdditiveExpr -> element.multiplicativeExprList
            is GdsMultiplicativeExpr -> element.unaryExprList
            else -> null
        }

    private fun reduceChain(
        chain: PsiElement,
        operands: List<PsiElement>,
    ): Result {
        if (operands.isEmpty()) return Unknown
        if (operands.size == 1) return reduce(operands[0])

        val results = operands.map { reduce(it) }
        if (results.any { it is Unknown }) return Unknown

        val operators = chain.node.getChildren(EVALUATED_OPERATORS)
        if (operators.size != operands.size - 1 || skipsEvaluation(chain)) return Operator()

        var value = integerValue(operands[0], results[0]) ?: return Operator()
        for (i in operators.indices) {
            val next = integerValue(operands[i + 1], results[i + 1]) ?: return Operator()
            value = evaluate(operators[i].elementType, value, next) ?: return Unknown
        }
        return Operator(Constant(if (value is Int) IntType else UIntType, listOf(value)))
    }

    private fun evaluate(
        operator: IElementType,
        a: Any,
        b: Any,
    ): Any? =
        when {
            a is Int && b is Int ->
                when (operator) {
                    GdsTypes.OP_ADD -> a + b
                    GdsTypes.OP_SUB -> a - b
                    GdsTypes.OP_MUL -> a * b
                    GdsTypes.OP_DIV -> if (b == 0) null else a / b
                    GdsTypes.OP_MOD -> if (b == 0) null else a % b
                    GdsTypes.OP_SHIFT_LEFT -> a shl b
                    GdsTypes.OP_SHIFT_RIGHT -> a shr b
                    GdsTypes.OP_BIT_AND -> a and b
                    GdsTypes.OP_BIT_OR -> a or b
                    GdsTypes.OP_BIT_XOR -> a xor b
                    else -> null
                }
            a is Long && b is Long ->
                when (operator) {
                    GdsTypes.OP_ADD -> a + b
                    GdsTypes.OP_SUB -> a - b
                    GdsTypes.OP_MUL -> a * b
                    GdsTypes.OP_DIV -> if (b == 0L) null else a / b
                    GdsTypes.OP_MOD -> if (b == 0L) null else a % b
                    GdsTypes.OP_SHIFT_LEFT -> a shl (b and 31).toInt()
                    GdsTypes.OP_SHIFT_RIGHT -> a ushr (b and 31).toInt()
                    GdsTypes.OP_BIT_AND -> a and b
                    GdsTypes.OP_BIT_OR -> a or b
                    GdsTypes.OP_BIT_XOR -> a xor b
                    else -> null
                }?.and(UINT_MASK)
            else -> null
        }

    private fun integerValue(
        operand: PsiElement,
        result: Result,
    ): Any? =
        when (result) {
            is Constant -> integerValue(result)
            is Operator -> result.evaluated?.let { integerValue(it) }
            NotConstant -> constantVariableValue(operand)
            Unknown -> null
        }

    private fun integerValue(constant: Constant): Any? = if (constant.type is IntType || constant.type is UIntType) constant.values.singleOrNull() else null

    private fun constantVariableValue(operand: PsiElement): Any? {
        val ref = bareVariable(operand) ?: return null
        val declarator = (ref.reference.resolve() as? GdsVariableNameDecl)?.parent as? GdsConstantDeclarator ?: return null
        if (declarator.arraySize != null || PsiTreeUtil.getParentOfType(declarator, GdsConstantDeclaration::class.java)?.arraySize != null) {
            return null
        }
        val expression = declarator.initializer?.expression ?: return null
        val isGlobal = PsiTreeUtil.getParentOfType(declarator, GdsBlock::class.java) == null

        val value =
            RecursionManager.doPreventingRecursion(declarator, false) {
                when (val result = reduce(expression)) {
                    is Constant -> integerValue(result)
                    is Operator -> result.evaluated?.let { integerValue(it) }
                    NotConstant -> if (isGlobal) constantVariableValue(expression) else null
                    Unknown -> null
                }
            } ?: return null

        return when (GdsExpressionTypeInference.inferType(ref)) {
            is IntType -> (value as? Int) ?: (value as? Long)?.toInt()
            is UIntType -> (value as? Long) ?: (value as? Int)?.toLong()?.and(UINT_MASK)
            else -> null
        }
    }

    private fun bareVariable(element: PsiElement): GdsVariableNameRef? {
        chainOperands(element)?.let { return it.singleOrNull()?.let(::bareVariable) }
        return when (element) {
            is GdsExpression -> bareVariable(element.assignExpr)
            is GdsAssignExpr -> if (element.assignmentOperatorList.isEmpty()) element.conditionalExprList.singleOrNull()?.let(::bareVariable) else null
            is GdsConditionalExpr -> if (element.expressionList.isEmpty()) bareVariable(element.logicOrExpr) else null
            is GdsUnaryExpr ->
                when {
                    element.unaryExpr != null ->
                        if (element.node.findChildByType(GdsTypes.OP_ADD) != null) bareVariable(element.unaryExpr!!) else null
                    hasIncrement(element) -> null
                    else -> element.postfixExpr?.let(::bareVariable)
                }
            is GdsPostfixExpr -> if (element.children.size == 1 && !hasIncrement(element)) bareVariable(element.primary) else null
            is GdsPrimary -> element.variableNameRef ?: element.expression?.let(::bareVariable)
            else -> null
        }
    }

    // Godot stops evaluating operators at '=' of a non-const local variable until its first nested expression ends.
    private fun skipsEvaluation(chain: PsiElement): Boolean {
        val declarator = PsiTreeUtil.getParentOfType(chain, GdsLocalVariableDeclarator::class.java) ?: return false
        val forInit = declarator.parent?.parent as? GdsForInit
        if (forInit?.node?.findChildByType(GdsTypes.CONST) != null) return false
        val initializer = declarator.initializer?.expression ?: return false
        if (!PsiTreeUtil.isAncestor(initializer, chain, false)) return false

        var first: PsiElement = initializer
        while (true) {
            first = firstNestedExpression(first) ?: break
        }
        return nestedExpressionOf(chain) == first
    }

    private fun firstNestedExpression(element: PsiElement): PsiElement? {
        for (child in element.children) {
            if (isNestedExpression(child)) return child
            firstNestedExpression(child)?.let { return it }
        }
        return null
    }

    private fun nestedExpressionOf(element: PsiElement): PsiElement? {
        var current: PsiElement? = element
        while (current != null && !isNestedExpression(current)) {
            current = current.parent
        }
        return current
    }

    private fun isNestedExpression(element: PsiElement): Boolean =
        when (element) {
            is GdsExpression -> element.parent !is GdsConditionalExpr
            is GdsFunctionCall -> element.parent is GdsPostfixExpr
            else -> false
        }

    private fun reduceUnary(unary: GdsUnaryExpr): Result {
        val nested = unary.unaryExpr
        if (nested == null) {
            val postfix = unary.postfixExpr ?: return Unknown
            if (hasIncrement(unary)) return Unknown
            return reduce(postfix)
        }

        val inner = reduce(nested)
        // Godot folds only the negation of a constant; its unary evaluation yields no int or uint value.
        return when {
            unary.node.findChildByType(GdsTypes.OP_ADD) != null -> inner
            unary.node.findChildByType(GdsTypes.OP_SUB) != null -> negate(inner)
            else -> operatorOf(listOf(inner))
        }
    }

    private fun negate(result: Result): Result {
        if (result !is Constant) return operatorOf(listOf(result))
        // Godot rejects negating bool and matrix types before reduction.
        if (result.type is MatrixType || scalarOf(result.type) is BoolType) return Unknown
        val values =
            result.values.map { value ->
                when (value) {
                    is Int -> -value
                    is Long -> (0L - value) and UINT_MASK
                    is Float -> -value
                    else -> return Unknown
                }
            }
        return Constant(result.type, values)
    }

    private fun reducePostfix(postfix: GdsPostfixExpr): Result {
        val primary = reduce(postfix.primary)
        if (hasIncrement(postfix)) return Unknown

        val accesses = postfix.children.filter { it != postfix.primary }
        if (accesses.isEmpty()) return primary
        if (primary is Unknown) return Unknown

        // Godot builds an index operator unless the index directly follows an array variable or array member.
        val last = accesses.last() as? GdsExpression ?: return NotConstant
        val previous = accesses.getOrNull(accesses.size - 2)
        val followsName = if (previous == null) postfix.primary.variableNameRef != null else previous is GdsStructMemberNameRef
        if (!followsName) return Operator()
        val indexedType = GdsExpressionTypeInference.inferTypeBefore(postfix, last) ?: return Unknown
        return if (indexedType is ArrayType) NotConstant else Operator()
    }

    private fun hasIncrement(element: PsiElement): Boolean =
        element.node.findChildByType(GdsTypes.OP_INCREMENT) != null ||
            element.node.findChildByType(GdsTypes.OP_DECREMENT) != null

    private fun reducePrimary(primary: GdsPrimary): Result {
        primary.literal?.let { return reduceLiteral(it) }
        primary.functionCall?.let { return reduceFunctionCall(it) }
        primary.variableNameRef?.let { ref ->
            return if (ref.reference.resolve() is GdsMacroElement) Unknown else NotConstant
        }
        primary.expression?.let { return reduce(it) }
        return Unknown
    }

    private fun reduceLiteral(literal: GdsLiteral): Result {
        val type = GdsExpressionTypeInference.inferType(literal) as? Scalar ?: return Unknown
        val value = GdsConstantEvaluator.evaluate(literal) ?: return Unknown
        val valid =
            when (type) {
                is FloatType -> value is Float
                is IntType -> value is Int
                is UIntType -> value is Long
                is BoolType -> value is Boolean
            }
        return if (valid) Constant(type, listOf(value)) else Unknown
    }

    private fun reduceFunctionCall(call: GdsFunctionCall): Result {
        val nameRef = call.functionNameRef
        if (nameRef != null) {
            return if (nameRef.reference.resolve() is GdsMacroElement) Unknown else Operator()
        }
        if (call.arraySize != null) return Unknown

        val typeNode = call.type ?: return Unknown
        val type = GdsDataTypeFactory.createFromType(typeNode) ?: return Unknown
        val base = scalarOf(type) ?: return Unknown
        val cardinality = cardinalityOf(type) ?: return Unknown

        val initializers = call.argumentList?.initializerList ?: return Unknown
        val arguments = initializers.map { initializer -> initializer.expression?.let { reduce(it) } ?: Unknown }
        if (arguments.isEmpty() || arguments.any { it !is Constant }) return operatorOf(arguments)

        val values = mutableListOf<Any>()
        for (argument in arguments) {
            argument as Constant
            val argumentBase = scalarOf(argument.type) ?: return Unknown
            when {
                argumentBase.name == base.name -> values.addAll(argument.values)
                // Godot accepts a bool here but leaves the converted value unset.
                argument.type is BoolType && type !is Scalar -> return Unknown
                argument.type is Scalar -> values += convertScalar(argument.values.first(), argumentBase, base) ?: return Operator()
                else -> return Operator()
            }
        }

        if (values.size == 1) {
            val value = values.first()
            val result =
                if (type is MatrixType) {
                    val size = type.containerSize
                    List(size * size) { index -> if (index / size == index % size) value else 0f }
                } else {
                    List(cardinality) { value }
                }
            return Constant(type, result)
        }
        if (values.size != cardinality) {
            // mat3(mat2) and similar are valid but not reduced; other mismatches are invalid constructors.
            val fromMatrix = type is MatrixType && arguments.size == 1 && (arguments[0] as Constant).type is MatrixType
            return if (fromMatrix) Operator() else Unknown
        }
        return Constant(type, values)
    }

    private fun operatorOf(results: List<Result>): Result = if (results.any { it is Unknown }) Unknown else Operator()

    private fun convertScalar(
        value: Any,
        from: Scalar,
        to: Scalar,
    ): Any? =
        when {
            from.name == to.name -> value
            from is IntType && to is FloatType -> (value as Int).toFloat()
            from is UIntType && to is FloatType -> (value as Long).toFloat()
            from is IntType && to is UIntType -> (value as Int).takeIf { it >= 0 }?.toLong()
            from is UIntType && to is IntType -> (value as Long).takeIf { it <= 0x7FFFFFFFL }?.toInt()
            else -> null
        }

    private fun scalarOf(type: DataType): Scalar? =
        when (type) {
            is Scalar -> type
            is VectorType -> type.elementType
            is MatrixType -> FloatType.DEFAULT
            else -> null
        }

    private fun cardinalityOf(type: DataType): Int? =
        when (type) {
            is Scalar -> 1
            is VectorType -> type.containerSize
            is MatrixType -> type.containerSize * type.containerSize
            else -> null
        }
}
