package kr.jaehoyi.gdshader.highlighting

import com.intellij.openapi.util.Key
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.psi.SyntaxTraverser
import com.intellij.psi.util.CachedValue
import com.intellij.psi.util.CachedValueProvider
import com.intellij.psi.util.CachedValuesManager
import com.intellij.psi.util.PsiModificationTracker
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.psi.util.elementType
import com.intellij.psi.util.parentOfType
import kr.jaehoyi.gdshader.model.ArrayType
import kr.jaehoyi.gdshader.model.BoolType
import kr.jaehoyi.gdshader.model.FunctionSpec
import kr.jaehoyi.gdshader.model.GeneratedBuiltins
import kr.jaehoyi.gdshader.model.ParameterQualifier
import kr.jaehoyi.gdshader.model.ShaderType
import kr.jaehoyi.gdshader.model.VectorType
import kr.jaehoyi.gdshader.psi.GdsAssignExpr
import kr.jaehoyi.gdshader.psi.GdsDataTypeFactory
import kr.jaehoyi.gdshader.psi.GdsExpression
import kr.jaehoyi.gdshader.psi.GdsExpressionTypeInference
import kr.jaehoyi.gdshader.psi.GdsFunctionCall
import kr.jaehoyi.gdshader.psi.GdsFunctionDeclaration
import kr.jaehoyi.gdshader.psi.GdsFunctionNameDecl
import kr.jaehoyi.gdshader.psi.GdsPostfixExpr
import kr.jaehoyi.gdshader.psi.GdsSimpleStatement
import kr.jaehoyi.gdshader.psi.GdsStructNameDecl
import kr.jaehoyi.gdshader.psi.GdsTokenSets
import kr.jaehoyi.gdshader.psi.GdsTypes
import kr.jaehoyi.gdshader.psi.GdsUnaryExpr
import kr.jaehoyi.gdshader.psi.GdsVariableNameDecl
import kr.jaehoyi.gdshader.psi.GdsVariableNameRef
import kr.jaehoyi.gdshader.psi.GdsVaryingDeclaration
import kr.jaehoyi.gdshader.psi.impl.GdsLightFunction
import kr.jaehoyi.gdshader.psi.impl.GdsMacroElement
import kr.jaehoyi.gdshader.psi.impl.GdsPsiImplUtil
import kr.jaehoyi.gdshader.resolve.GdsConditionalDirectives
import kr.jaehoyi.gdshader.resolve.GdsIncludeManager
import kr.jaehoyi.gdshader.resolve.GdsPathUtil

// Mirrors ShaderLanguage::_validate_varying_assign, _validate_restricted_func and the varying argument checks in Godot 4.8. Godot parses a file once,
// so whether a varying may be used depends on the assignments before it in the text, not on the order of execution.
object GdsVaryingStages {
    private val PROBLEMS_KEY = Key.create<CachedValue<Map<GdsVariableNameRef, String>>>("GDS_VARYING_STAGE_PROBLEMS")
    private val IDENTIFIER_REGEX = Regex("[A-Za-z_][A-Za-z0-9_]*")
    private val FRAGMENT_ONLY_FUNCTIONS: Set<String> by lazy { GeneratedBuiltins.fragmentOnlyFunctions.map { it.name }.toSet() }
    private val INCREMENTS = setOf(GdsTypes.OP_INCREMENT, GdsTypes.OP_DECREMENT)

    fun problemAt(ref: GdsVariableNameRef): String? {
        val file = ref.containingFile ?: return null
        return CachedValuesManager
            .getCachedValue(file, PROBLEMS_KEY) {
                CachedValueProvider.Result.create(findProblems(file), PsiModificationTracker.MODIFICATION_COUNT)
            }[ref]
    }

    fun isAssignmentTarget(ref: GdsVariableNameRef): Boolean = assignmentOf(ref) != null

    private fun assignmentOf(ref: GdsVariableNameRef): GdsAssignExpr? {
        val postfix = ref.parentOfType<GdsPostfixExpr>() ?: return null
        if (postfix.primary.variableNameRef != ref) return null
        if (postfix.functionCallList.isNotEmpty()) return null
        val assign = PsiTreeUtil.getParentOfType(postfix, GdsAssignExpr::class.java) ?: return null
        val target = assign.conditionalExprList.firstOrNull() ?: return null
        return assign.takeIf { it.assignmentOperatorList.isNotEmpty() && target.textRange == postfix.textRange }
    }

    private fun findProblems(file: PsiFile): Map<GdsVariableNameRef, String> {
        val shaderType = GdsPsiImplUtil.getShaderType(file)
        if (shaderType != ShaderType.SPATIAL && shaderType != ShaderType.CANVAS_ITEM) return emptyMap()

        val varyings =
            PsiTreeUtil
                .findChildrenOfType(file, GdsVaryingDeclaration::class.java)
                .mapNotNull { it.variableNameDecl?.name }
                .toMutableSet()
        val includes = SyntaxTraverser.psiTraverser(file).filter { it.elementType == GdsTypes.PP_INCLUDE_LINE }.toList()
        if (includes.any { line -> GdsPathUtil.findIncludePath(line)?.let { GdsPathUtil.resolvePath(file, it.path) } == null }) return emptyMap()
        val includedFiles = includes.flatMap { GdsIncludeManager.getFilesIncludedBy(it) }
        for (included in includedFiles) {
            PsiTreeUtil.findChildrenOfType(included, GdsVaryingDeclaration::class.java).mapNotNullTo(varyings) { it.variableNameDecl?.name }
        }
        if (varyings.isEmpty()) return emptyMap()

        // Macros and included files can assign a varying out of sight.
        val hidden = mutableSetOf<String>()
        for (included in includedFiles) {
            PsiTreeUtil.findChildrenOfType(included, GdsVariableNameRef::class.java).mapTo(hidden) { it.text }
        }
        for (source in includedFiles + file) {
            SyntaxTraverser.psiTraverser(source).filter { it.elementType == GdsTypes.PP_DEFINE_LINE }.forEach { define ->
                IDENTIFIER_REGEX.findAll(define.text).mapTo(hidden) { it.value }
            }
        }
        for (call in PsiTreeUtil.findChildrenOfType(file, GdsFunctionCall::class.java)) {
            if (call.functionNameRef?.reference?.resolve() !is GdsMacroElement) continue
            PsiTreeUtil.findChildrenOfType(call.argumentList, GdsVariableNameRef::class.java).mapTo(hidden) { it.text }
        }
        return Analysis(varyings, hidden).run(file)
    }

    private class Assignment(
        val ref: GdsVariableNameRef,
        val stage: String,
    )

    private sealed interface FirstItem {
        class Varying(
            val ref: GdsVariableNameRef,
            val declaration: GdsVaryingDeclaration,
        ) : FirstItem

        // Something else decides the outcome, or a macro hides what comes first.
        data object Other : FirstItem
    }

    private class FunctionInfo(
        val name: String,
    ) {
        var firstItem: FirstItem? = null
        val calls = mutableListOf<FunctionInfo>()
    }

    private class Event(
        val offset: Int,
        val isAssignment: Boolean = false,
        val action: () -> Unit,
    )

    private class Analysis(
        private val varyings: Set<String>,
        private val hidden: Set<String>,
    ) {
        private val macrosHideVaryings = varyings.any { it in hidden }
        private val problems = mutableMapOf<GdsVariableNameRef, String>()
        private val assignments = mutableMapOf<GdsVaryingDeclaration, MutableList<Assignment>>()
        private val functions = mutableMapOf<String, MutableList<FunctionInfo>>()

        fun run(file: PsiFile): Map<GdsVariableNameRef, String> {
            for (function in PsiTreeUtil.findChildrenOfType(file, GdsFunctionDeclaration::class.java)) {
                val info = FunctionInfo(function.functionNameDecl.name)
                events(function, info).sortedWith(compareBy({ it.offset }, { it.isAssignment })).forEach { it.action() }
                functions.getOrPut(info.name) { mutableListOf() } += info
            }
            return problems
        }

        private fun events(
            function: GdsFunctionDeclaration,
            info: FunctionInfo,
        ): List<Event> {
            val events = mutableListOf<Event>()
            val elements =
                PsiTreeUtil.findChildrenOfAnyType(function, GdsVariableNameRef::class.java, GdsFunctionCall::class.java, GdsSimpleStatement::class.java)
            for (element in elements) {
                when (element) {
                    is GdsVariableNameRef -> addVariableEvents(element, info, events)
                    is GdsFunctionCall -> addCallEvent(element, info, events)
                    is GdsSimpleStatement ->
                        if (element.firstChild?.elementType == GdsTypes.CF_DISCARD) {
                            events += Event(element.textRange.startOffset) { info.firstItem = info.firstItem ?: FirstItem.Other }
                        }
                }
            }
            return events
        }

        private fun addVariableEvents(
            ref: GdsVariableNameRef,
            info: FunctionInfo,
            events: MutableList<Event>,
        ) {
            val start = ref.textRange.startOffset
            val resolved = ref.reference.resolve()
            if (resolved is GdsMacroElement) {
                if (macrosHideVaryings) events += Event(start) { info.firstItem = info.firstItem ?: FirstItem.Other }
                return
            }
            if (ref.text !in varyings) return
            val declaration = (resolved as? GdsVariableNameDecl)?.parent as? GdsVaryingDeclaration ?: return
            if (ref.text in hidden) {
                events += Event(start) { info.firstItem = info.firstItem ?: FirstItem.Other }
                return
            }

            val isDirect = isDirectlyAssigned(ref)
            events +=
                Event(start) {
                    info.firstItem = info.firstItem ?: FirstItem.Varying(ref, declaration)
                    if (isDirect) assign(ref, declaration, info) else checkBooleanRead(ref, declaration, info)
                }
            if (isDirect) return
            val end = indirectAssignment(ref, declaration)?.textRange?.endOffset ?: return
            events += Event(end, isAssignment = true) { assign(ref, declaration, info) }
        }

        private fun addCallEvent(
            call: GdsFunctionCall,
            info: FunctionInfo,
            events: MutableList<Event>,
        ) {
            val nameRef = call.functionNameRef ?: return
            val name = nameRef.text
            val resolved = nameRef.reference.resolve()
            when (resolved) {
                is GdsMacroElement -> {
                    if (macrosHideVaryings) events += Event(call.textRange.startOffset) { info.firstItem = info.firstItem ?: FirstItem.Other }
                    return
                }
                is GdsStructNameDecl -> return
            }
            events +=
                Event(call.textRange.endOffset) {
                    // Godot tells overloads apart here, so an overloaded callee is left alone.
                    val callee = functions[name]?.singleOrNull()
                    if (callee != null) info.calls += callee
                    if (name in FRAGMENT_ONLY_FUNCTIONS) info.firstItem = info.firstItem ?: FirstItem.Other
                    if (info.name == "vertex") {
                        if (callee != null) checkRestricted(callee, call, mutableSetOf())
                        checkFirstItem(info, call)
                    }
                    when (resolved) {
                        is GdsFunctionNameDecl -> resolved.functionSpec?.let { checkArguments(call, it, info) }
                        is GdsLightFunction -> checkBuiltinArguments(call, resolved.functionSpec)
                    }
                }
        }

        private fun checkArguments(
            call: GdsFunctionCall,
            spec: FunctionSpec,
            info: FunctionInfo,
        ) {
            val arguments = call.argumentList?.initializerList?.map { it.expression ?: return } ?: return
            if (arguments.map { GdsExpressionTypeInference.inferType(it) } != spec.parameters.map { it.type }) return
            for ((argument, parameter) in arguments.zip(spec.parameters)) {
                val postfix = plainPostfix(argument) ?: continue
                if (postfix.children.size > 1 && !isArrayElement(postfix)) continue
                val ref = postfix.primary.variableNameRef ?: continue
                val declaration = varyingDeclaration(ref) ?: continue
                val stages =
                    assignments[declaration]
                        .orEmpty()
                        .filterNot { GdsConditionalDirectives.areExclusive(it.ref, ref) }
                        .map { it.stage }
                        .ifEmpty { listOf(null) }
                if (stages.any { canPass(parameter.qualifier, it, info.name) }) continue
                problems.putIfAbsent(ref, "Varying '${ref.text}' cannot be passed for the '${parameter.qualifier.text}' parameter in that context.")
            }
        }

        private fun canPass(
            qualifier: ParameterQualifier,
            stage: String?,
            function: String,
        ): Boolean =
            if (qualifier == ParameterQualifier.OUT || qualifier == ParameterQualifier.INOUT) {
                stage == function
            } else {
                stage != "fragment" || function == "fragment" || function == "light"
            }

        private fun checkBuiltinArguments(
            call: GdsFunctionCall,
            spec: FunctionSpec,
        ) {
            val arguments = call.argumentList?.initializerList ?: return
            if (arguments.size != spec.parameters.size) return
            for ((argument, parameter) in arguments.zip(spec.parameters)) {
                if (parameter.qualifier != ParameterQualifier.OUT) continue
                val postfix = argument.expression?.let { plainPostfix(it) } ?: continue
                if (postfix.children.size > 1) continue
                val ref = postfix.primary.variableNameRef ?: continue
                if (varyingDeclaration(ref) == null) continue
                problems.putIfAbsent(ref, "Varyings cannot be passed for the 'out' parameter.")
            }
        }

        private fun varyingDeclaration(ref: GdsVariableNameRef): GdsVaryingDeclaration? {
            if (ref.text !in varyings || ref.text in hidden) return null
            return (ref.reference.resolve() as? GdsVariableNameDecl)?.parent as? GdsVaryingDeclaration
        }

        private fun plainPostfix(expression: GdsExpression): GdsPostfixExpr? {
            var current: PsiElement = expression
            while (current !is GdsPostfixExpr) {
                current = current.children.singleOrNull()?.takeIf { it.textRange == expression.textRange } ?: return null
            }
            if (hasIncrement(current)) return null
            val inner = current.primary.expression ?: return current
            return if (current.children.size == 1) plainPostfix(inner) else null
        }

        private fun isArrayElement(postfix: GdsPostfixExpr): Boolean {
            val index = postfix.children.getOrNull(1) as? GdsExpression ?: return false
            return postfix.children.size == 2 && GdsExpressionTypeInference.inferTypeBefore(postfix, index) is ArrayType
        }

        private fun assign(
            ref: GdsVariableNameRef,
            declaration: GdsVaryingDeclaration,
            info: FunctionInfo,
        ) {
            if (info.name != "vertex" && info.name != "fragment") return
            val previous = assignments.getOrPut(declaration) { mutableListOf() }
            val conflict = previous.firstOrNull { it.stage != info.name && !GdsConditionalDirectives.areExclusive(it.ref, ref) }
            if (conflict != null) {
                val other = if (conflict.stage == "vertex") "fragment" else "vertex"
                problems[ref] = "Varyings which assigned in '${conflict.stage}' function may not be reassigned in '$other' or 'light'."
            }
            previous += Assignment(ref, info.name)
        }

        private fun checkBooleanRead(
            ref: GdsVariableNameRef,
            declaration: GdsVaryingDeclaration,
            info: FunctionInfo,
        ) {
            if (declaration in assignments || !isBoolean(declaration)) return
            problems[ref] =
                if (info.name == "vertex") {
                    "Varying with '${declaration.type?.text}' data type may only be used in the 'fragment' function."
                } else {
                    "Varying '${ref.text}' must be assigned in the 'fragment' function first."
                }
        }

        private fun checkRestricted(
            callee: FunctionInfo,
            call: GdsFunctionCall,
            visited: MutableSet<FunctionInfo>,
        ) {
            if (!visited.add(callee)) return
            callee.calls.forEach { checkRestricted(it, call, visited) }
            checkFirstItem(callee, call)
        }

        private fun checkFirstItem(
            info: FunctionInfo,
            call: GdsFunctionCall,
        ) {
            val item = info.firstItem as? FirstItem.Varying ?: return
            if (assignments[item.declaration].orEmpty().any { it.stage == "vertex" }) return
            if (GdsConditionalDirectives.areExclusive(item.ref, call)) return
            problems.putIfAbsent(
                item.ref,
                if (info.name == "vertex") {
                    "'${item.ref.text}' cannot be used within the 'vertex' processor function."
                } else {
                    "'${item.ref.text}' cannot be used here, because '${info.name}' is called by the 'vertex' processor function (which is not allowed)."
                },
            )
        }

        private fun isBoolean(declaration: GdsVaryingDeclaration): Boolean {
            val type = declaration.type?.let { GdsDataTypeFactory.createFromType(it) }
            return type is BoolType || (type is VectorType && type.elementType is BoolType)
        }

        // Godot only looks at the token after the name, or after a single-token index.
        private fun isDirectlyAssigned(ref: GdsVariableNameRef): Boolean {
            var next = nextToken(ref)
            if (next.elementType == GdsTypes.BRACKET_OPEN) next = nextToken(nextToken(nextToken(next)))
            return next != null && next.elementType in GdsTokenSets.ASSIGNMENT_OPERATORS
        }

        private fun nextToken(element: PsiElement?): PsiElement? = element?.let { PsiTreeUtil.nextCodeLeaf(it) }

        private fun indirectAssignment(
            ref: GdsVariableNameRef,
            declaration: GdsVaryingDeclaration,
        ): PsiElement? {
            val postfix = ref.parentOfType<GdsPostfixExpr>() ?: return null
            // Godot does not track assignments to an element of a varying array.
            if (declaration.arraySizeList.isNotEmpty() && postfix.children.getOrNull(1) is GdsExpression) return null
            assignmentOf(ref)?.let { return it }
            if (postfix.primary.variableNameRef != ref) return null
            if (hasIncrement(postfix)) return postfix
            return (postfix.parent as? GdsUnaryExpr)?.takeIf { hasIncrement(it) }
        }

        private fun hasIncrement(element: PsiElement): Boolean = generateSequence(element.firstChild) { it.nextSibling }.any { it.elementType in INCREMENTS }
    }
}
