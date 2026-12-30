package kr.jaehoyi.gdshader.psi

import com.intellij.openapi.util.RecursionManager
import com.intellij.psi.PsiElement
import com.intellij.psi.SyntaxTraverser
import com.intellij.psi.util.PsiTreeUtil
import kr.jaehoyi.gdshader.model.*
import kr.jaehoyi.gdshader.psi.impl.GdsMacroElement
import kr.jaehoyi.gdshader.resolve.GdsConditionalDirectives
import kr.jaehoyi.gdshader.resolve.GdsResolver

object GdsDataTypeFactory {
    fun createFromUniformDeclaration(declaration: GdsUniformDeclaration): DataType? {
        val typeNode = declaration.type ?: return null
        val baseType = getBaseType(declaration.precision?.text, typeNode) ?: return null

        return withArraySize(baseType, declaration.arraySizeList.firstOrNull())
    }

    fun createFromConstantDeclaration(declarator: GdsConstantDeclarator): DataType? {
        val declaration = declarator.parent?.parent as? GdsConstantDeclaration ?: return null

        val typeNode = declaration.type ?: return null
        val baseType = getBaseType(declaration.precision?.text, typeNode) ?: return null

        val sizeSource = if (declarator.arraySize != null) declarator else declaration.constantDeclaratorList?.constantDeclaratorList?.firstOrNull()
        return withArraySize(baseType, declarator.arraySize ?: declaration.arraySize, sizeSource?.initializer)
    }

    fun createFromVaryingDeclaration(declaration: GdsVaryingDeclaration): DataType? {
        val typeNode = declaration.type ?: return null
        val baseType = getBaseType(declaration.precision?.text, typeNode) ?: return null

        return withArraySize(baseType, declaration.arraySizeList.firstOrNull())
    }

    fun createFromLocalVariableDeclaration(declarator: GdsLocalVariableDeclarator): DataType? {
        val declaration = declarator.parent?.parent as? GdsLocalVariableDeclaration ?: return null

        val baseType = getBaseType(declaration.precision?.text, declaration.type) ?: return null

        val sizeSource = if (declarator.arraySize != null) declarator else declaration.localVariableDeclaratorList?.localVariableDeclaratorList?.firstOrNull()
        return withArraySize(baseType, declarator.arraySize ?: declaration.arraySize, sizeSource?.initializer)
    }

    fun createFromForInit(declarator: GdsLocalVariableDeclarator): DataType? {
        val declaration = declarator.parent?.parent as? GdsForInit ?: return null

        val baseType = getBaseType(declaration.precision?.text, declaration.type) ?: return null
        return withArraySize(baseType, declarator.arraySize, declarator.initializer)
    }

    fun createFromParameter(parameter: GdsParameter): DataType? {
        val typeNode = parameter.type
        val baseType = getBaseType(parameter.precision?.text, typeNode) ?: return null

        return withArraySize(baseType, parameter.arraySizeList.firstOrNull())
    }

    fun createFromFunctionDeclaration(declaration: GdsFunctionDeclaration): DataType? {
        val baseType = getBaseType(declaration.precision?.text, declaration.type) ?: return null
        return withArraySize(baseType, declaration.arraySize)
    }

    fun createFromType(typeNode: GdsType): DataType? = getBaseType(null, typeNode)

    fun createFromStructDeclaration(declaration: GdsStructDeclaration): StructType? = createStructType(declaration, mutableSetOf())

    fun createFromStructName(
        context: PsiElement,
        name: String,
    ): StructType? {
        var result: StructType? = null
        GdsResolver.processStructDeclaration(context) { decl ->
            if (decl.name != name) return@processStructDeclaration true
            result = (decl.parent as? GdsStructDeclaration)?.let { createFromStructDeclaration(it) }
            false
        }
        return result
    }

    private fun getBaseType(
        precisionText: String?,
        typeNode: GdsType,
        visiting: MutableSet<GdsStructDeclaration> = mutableSetOf(),
    ): DataType? {
        val typeText = typeNode.text
        var baseType = Builtins.getType(typeText)

        if (baseType == null) {
            baseType = resolveStructType(typeNode, visiting) ?: resolveMacroType(typeNode)
        }

        if (baseType == null) return null

        if (precisionText != null) {
            val precision = Precision.fromText(precisionText)
            baseType = baseType.withPrecision(precision)
        }
        return baseType
    }

    private fun resolveMacroType(typeNode: GdsType): DataType? {
        val structRef = typeNode.structNameRef ?: return null
        val macro = (structRef.reference.resolve() as? GdsMacroElement)?.macro ?: return null
        val typeName = macro.body.singleOrNull()?.text ?: return null
        return Builtins.getType(typeName) ?: createFromStructName(structRef, typeName)
    }

    private fun resolveStructType(
        typeNode: GdsType,
        visiting: MutableSet<GdsStructDeclaration>,
    ): StructType? {
        val structRef = typeNode.structNameRef ?: return null
        val structDecl = structRef.reference.resolve() as? GdsStructNameDecl ?: return null
        val structDeclaration = structDecl.parent as? GdsStructDeclaration ?: return null

        return createStructType(structDeclaration, visiting)
    }

    private fun createStructType(
        structDeclaration: GdsStructDeclaration,
        visiting: MutableSet<GdsStructDeclaration>,
    ): StructType? {
        val structName = structDeclaration.structNameDecl?.text ?: return null
        // Mutually including files can still make struct members refer to each other.
        if (!visiting.add(structDeclaration)) return null

        try {
            val structBlock = structDeclaration.structBlock
            val members = mutableMapOf<String, DataType>()
            var hasUnresolvedMembers = structBlock == null || PsiTreeUtil.hasErrorElements(structBlock)

            structBlock?.structMemberList?.structMemberList?.forEach { member ->
                val memberBaseType = getBaseType(member.precision?.text, member.type, visiting)
                for (declarator in member.structMemberDeclaratorList) {
                    val memberName = declarator.structMemberNameDecl.text
                    if (memberBaseType == null || memberName in members) {
                        hasUnresolvedMembers = true
                        continue
                    }

                    val memberType = withArraySize(memberBaseType, member.arraySize ?: declarator.arraySize)
                    if (memberType is ArrayType && memberType.containerSize == null) {
                        hasUnresolvedMembers = true
                    }
                    members[memberName] = memberType
                }
            }

            return StructType(structName, members, hasUnresolvedMembers)
        } finally {
            visiting.remove(structDeclaration)
        }
    }

    private fun withArraySize(
        baseType: DataType,
        arraySize: GdsArraySize?,
        initializer: GdsInitializer? = null,
    ): DataType =
        when {
            arraySize == null -> baseType
            arraySize.expression == null && initializer != null -> ArrayType(baseType, inferInitializerSize(initializer))
            else -> ArrayType(baseType, GdsConstantEvaluator.evaluateArraySize(arraySize))
        }

    private fun inferInitializerSize(initializer: GdsInitializer): Int? {
        initializer.initializerList?.let { return countElements(it) }
        val expression = initializer.expression ?: return null
        val type = RecursionManager.doPreventingRecursion(initializer, false) { GdsExpressionTypeInference.inferType(expression) }
        return (type as? ArrayType)?.containerSize
    }

    // Returns null when the preprocessor could change the number of elements.
    private fun countElements(list: GdsInitializerList): Int? {
        if (PsiTreeUtil.hasErrorElements(list)) return null
        if (SyntaxTraverser.psiTraverser(list).any { it.node.elementType in GdsConditionalDirectives.DIRECTIVES }) return null
        val hasMacro =
            PsiTreeUtil.findChildrenOfAnyType(list, GdsVariableNameRef::class.java, GdsFunctionNameRef::class.java).any {
                it.reference?.resolve() is GdsMacroElement
            }
        if (hasMacro) return null
        return list.expressionList.size.takeIf { it > 0 }
    }
}
