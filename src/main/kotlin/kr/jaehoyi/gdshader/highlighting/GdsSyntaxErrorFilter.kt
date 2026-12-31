package kr.jaehoyi.gdshader.highlighting

import com.intellij.codeInsight.daemon.impl.HighlightInfo
import com.intellij.codeInsight.daemon.impl.analysis.ErrorQuickFixProvider
import com.intellij.codeInsight.highlighting.HighlightErrorFilter
import com.intellij.psi.PsiComment
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiErrorElement
import com.intellij.psi.PsiWhiteSpace
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.psi.util.elementType
import kr.jaehoyi.gdshader.psi.GdsExpression
import kr.jaehoyi.gdshader.psi.GdsExpressionStatement
import kr.jaehoyi.gdshader.psi.GdsFile
import kr.jaehoyi.gdshader.psi.GdsFunctionCall
import kr.jaehoyi.gdshader.psi.GdsTypes
import kr.jaehoyi.gdshader.psi.GdsVariableNameRef
import kr.jaehoyi.gdshader.psi.impl.GdsMacroElement
import kr.jaehoyi.gdshader.resolve.GdsPreprocessorDefinitions
import kr.jaehoyi.gdshader.resolve.GdsPreprocessorDefinitions.GdsMacro

class GdsSyntaxErrorFilter : HighlightErrorFilter() {
    override fun shouldHighlightErrorElement(element: PsiErrorElement): Boolean {
        if (element.containingFile !is GdsFile) return true
        if (GdsSuppression.isSuppressed(element, GdsInspectionUtil.SYNTAX_ERROR)) return false
        return !isCausedByLexicalError(element) && !isAfterStatementMacro(element)
    }

    // GdsLexicalErrorAnnotator already explains a bad token, so the parser's complaint about it, or about
    // what is missing right after it, is noise.
    private fun isCausedByLexicalError(element: PsiErrorElement): Boolean {
        val offending = if (element.textLength == 0) PsiTreeUtil.nextLeaf(element) else PsiTreeUtil.firstChild(element)
        if (significant(offending) { PsiTreeUtil.nextLeaf(it) }.elementType in GdsLexicalErrorAnnotator.LEXICAL_ERRORS) return true
        return element.textLength == 0 &&
            significant(PsiTreeUtil.prevLeaf(element)) { PsiTreeUtil.prevLeaf(it) }.elementType in GdsLexicalErrorAnnotator.LEXICAL_ERRORS
    }

    // The parser sees macros unexpanded, so it asks for a ';' that the expansion already has or does not need.
    private fun isAfterStatementMacro(element: PsiErrorElement): Boolean {
        val statement = element.parent as? GdsExpressionStatement ?: return false
        val expression = PsiTreeUtil.getChildOfType(statement, GdsExpression::class.java) ?: return false
        val site =
            PsiTreeUtil
                .findChildrenOfAnyType(expression, GdsFunctionCall::class.java, GdsVariableNameRef::class.java)
                .firstOrNull { it.textRange == expression.textRange } ?: return false
        val macro =
            when (site) {
                is GdsFunctionCall -> (site.functionNameRef?.reference?.resolve() as? GdsMacroElement)?.macro?.takeIf { it.isFunctionLike }
                is GdsVariableNameRef -> (site.reference.resolve() as? GdsMacroElement)?.macro
                else -> null
            }
        return macro != null && endsStatement(macro, element, mutableSetOf())
    }

    private fun endsStatement(
        macro: GdsMacro,
        place: PsiElement,
        visited: MutableSet<GdsMacro>,
    ): Boolean {
        if (!visited.add(macro)) return false
        val body = macro.body
        val last = body.lastOrNull() ?: return true
        if (last.type == GdsTypes.SEMICOLON || last.type == GdsTypes.CURLY_BRACKET_CLOSE) return true

        val isCall = last.type == GdsTypes.PARENTHESIS_CLOSE
        val name = (if (isCall) body.getOrNull(openingParenthesis(body) - 1) else last)?.takeIf { it.type == GdsTypes.IDENTIFIER } ?: return false
        if (name.text in macro.parameters.orEmpty()) return false
        val nested = GdsPreprocessorDefinitions.resolveCallableMacro(place, name.text)?.macro ?: return false
        return nested.isFunctionLike == isCall && endsStatement(nested, place, visited)
    }

    private fun openingParenthesis(body: List<GdsPreprocessorDefinitions.MacroToken>): Int {
        var depth = 0
        return body.indices.reversed().firstOrNull { index ->
            when (body[index].type) {
                GdsTypes.PARENTHESIS_CLOSE -> depth++
                GdsTypes.PARENTHESIS_OPEN -> depth--
            }
            depth == 0
        } ?: -1
    }

    private fun significant(
        start: PsiElement?,
        next: (PsiElement) -> PsiElement?,
    ): PsiElement? = generateSequence(start, next).firstOrNull { it !is PsiWhiteSpace && it !is PsiComment && it.textLength > 0 }
}

class GdsSyntaxErrorQuickFixProvider : ErrorQuickFixProvider {
    override fun registerErrorQuickFix(
        errorElement: PsiErrorElement,
        builder: HighlightInfo.Builder,
    ) {
        if (errorElement.containingFile !is GdsFile) return
        for (fix in GdsSuppression.fixes(errorElement, GdsInspectionUtil.SYNTAX_ERROR)) {
            builder.registerFix(fix, null, null, null, null)
        }
    }
}
