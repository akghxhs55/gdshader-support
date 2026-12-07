package kr.jaehoyi.gdshader.resolve

import com.intellij.openapi.util.Key
import com.intellij.openapi.util.RecursionManager
import com.intellij.psi.PsiElement
import com.intellij.psi.tree.TokenSet
import com.intellij.psi.util.CachedValue
import com.intellij.psi.util.CachedValueProvider
import com.intellij.psi.util.CachedValuesManager
import com.intellij.psi.util.PsiModificationTracker
import com.intellij.psi.util.PsiTreeUtil
import kr.jaehoyi.gdshader.model.DataType
import kr.jaehoyi.gdshader.psi.GdsConstantEvaluator
import kr.jaehoyi.gdshader.psi.GdsElementFactory
import kr.jaehoyi.gdshader.psi.GdsEnumHint
import kr.jaehoyi.gdshader.psi.GdsExpression
import kr.jaehoyi.gdshader.psi.GdsExpressionTypeInference
import kr.jaehoyi.gdshader.psi.GdsFile
import kr.jaehoyi.gdshader.psi.GdsFunctionCall
import kr.jaehoyi.gdshader.psi.GdsHint
import kr.jaehoyi.gdshader.psi.GdsMacroInvocation
import kr.jaehoyi.gdshader.psi.GdsTypes
import kr.jaehoyi.gdshader.psi.GdsUniformDeclaration
import kr.jaehoyi.gdshader.psi.GdsVariableNameRef
import kr.jaehoyi.gdshader.psi.impl.GdsMacroElement

object GdsMacroExpansion {
    private val EXPANSION_KEY = Key.create<CachedValue<GdsExpression?>>("GDS_MACRO_EXPANSION")

    // A macro is not re-expanded inside its own expansion, matching C preprocessor semantics.
    private val typeGuard = RecursionManager.createGuard<GdsMacroElement>("gds.macro.type")
    private val evaluationGuard = RecursionManager.createGuard<GdsMacroElement>("gds.macro.evaluation")
    private val listGuard = RecursionManager.createGuard<GdsMacroElement>("gds.macro.list")

    private val LIST_ITEMS_KEY = Key.create<CachedValue<List<PsiElement>?>>("GDS_MACRO_LIST_ITEMS")
    private val ENUM_VALUE_TYPES = TokenSet.create(GdsTypes.STRING_CONSTANT, GdsTypes.MACRO_INVOCATION)

    fun expansionSite(element: PsiElement): PsiElement {
        var current = element
        while (true) {
            val file = current.containingFile as? GdsFile ?: return current
            current = file.expansionContext ?: return current
        }
    }

    fun inferType(site: PsiElement): DataType? {
        val macro = resolveMacro(site) ?: return null
        return typeGuard.doPreventingRecursion(macro, false) {
            expand(site)?.let { GdsExpressionTypeInference.inferType(it) }
        }
    }

    fun evaluate(site: PsiElement): Any? {
        val macro = resolveMacro(site) ?: return null
        return evaluationGuard.doPreventingRecursion(macro, false) {
            expand(site)?.let { GdsConstantEvaluator.evaluate(it) }
        }
    }

    fun expand(site: PsiElement): GdsExpression? =
        CachedValuesManager.getCachedValue(site, EXPANSION_KEY) {
            CachedValueProvider.Result.create(computeExpansion(site), PsiModificationTracker.MODIFICATION_COUNT)
        }

    private fun resolveMacro(site: PsiElement): GdsMacroElement? =
        when (site) {
            is GdsVariableNameRef -> site.reference.resolve() as? GdsMacroElement
            is GdsFunctionCall -> site.functionNameRef?.reference?.resolve() as? GdsMacroElement
            else -> null
        }

    // Hints and enum hint strings with nested macro invocations already expanded; null if the expansion is not valid there.
    fun expandListItems(invocation: GdsMacroInvocation): List<PsiElement>? =
        CachedValuesManager.getCachedValue(invocation, LIST_ITEMS_KEY) {
            CachedValueProvider.Result.create(computeListItems(invocation), PsiModificationTracker.MODIFICATION_COUNT)
        }

    fun expandHints(hint: GdsHint): List<GdsHint> {
        val invocation = hint.macroInvocation ?: return listOf(hint)
        return expandListItems(invocation)?.filterIsInstance<GdsHint>().orEmpty()
    }

    private fun computeListItems(invocation: GdsMacroInvocation): List<PsiElement>? {
        val site = invocation.functionCall ?: invocation.variableNameRef ?: return null
        val macro = resolveMacro(site) ?: return null
        return listGuard.doPreventingRecursion(macro, false) {
            val text = expansionText(site) ?: return@doPreventingRecursion null
            when (invocation.parent) {
                is GdsHint -> parseHints(site, text)
                is GdsEnumHint -> parseEnumValues(site, text)
                else -> null
            }
        }
    }

    private fun parseHints(
        site: PsiElement,
        text: String,
    ): List<PsiElement>? {
        val declaration = parseUniform(site, "uniform int dummy : $text;") ?: return null
        val hints = declaration.hintSection?.hintList?.hintList ?: return null
        return hints.flatMap { hint ->
            val nested = hint.macroInvocation ?: return@flatMap listOf(hint)
            expandListItems(nested) ?: return null
        }
    }

    private fun parseEnumValues(
        site: PsiElement,
        text: String,
    ): List<PsiElement>? {
        val declaration = parseUniform(site, "uniform int dummy : hint_enum($text);") ?: return null
        val enumHint =
            declaration.hintSection
                ?.hintList
                ?.hintList
                ?.singleOrNull()
                ?.enumHint ?: return null
        return enumHint.node.getChildren(ENUM_VALUE_TYPES).flatMap { node ->
            val nested = node.psi as? GdsMacroInvocation ?: return@flatMap listOf(node.psi)
            expandListItems(nested) ?: return null
        }
    }

    private fun parseUniform(
        site: PsiElement,
        text: String,
    ): GdsUniformDeclaration? {
        val declaration = GdsElementFactory.createUniformDeclaration(site.project, text) ?: return null
        val file = declaration.containingFile as? GdsFile ?: return null
        if (PsiTreeUtil.hasErrorElements(file)) return null
        file.expansionContext = site
        return declaration
    }

    private fun expansionText(site: PsiElement): String? {
        val macro = resolveMacro(site)?.macro ?: return null
        val text =
            when (site) {
                is GdsVariableNameRef -> macro.bodyText.takeIf { !macro.isFunctionLike }
                is GdsFunctionCall -> {
                    val arguments = site.argumentList?.initializerList?.map { it.text } ?: emptyList()
                    if (macro.isFunctionLike) {
                        macro.substitute(arguments)
                    } else {
                        "${macro.bodyText}(${arguments.joinToString(", ")})"
                    }
                }
                else -> null
            }
        return text?.takeIf { it.isNotBlank() }
    }

    private fun computeExpansion(site: PsiElement): GdsExpression? {
        val text = expansionText(site) ?: return null
        val expression = GdsElementFactory.createExpression(site.project, text) ?: return null
        val file = expression.containingFile as? GdsFile ?: return null
        if (PsiTreeUtil.hasErrorElements(file)) return null
        file.expansionContext = site
        return expression
    }
}
