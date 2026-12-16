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
import kr.jaehoyi.gdshader.psi.GdsFile

class GdsSyntaxErrorFilter : HighlightErrorFilter() {
    override fun shouldHighlightErrorElement(element: PsiErrorElement): Boolean {
        if (element.containingFile !is GdsFile) return true
        if (GdsSuppression.isSuppressed(element, GdsInspectionUtil.SYNTAX_ERROR)) return false
        return !isCausedByLexicalError(element)
    }

    // GdsLexicalErrorAnnotator already explains a bad token, so the parser's complaint about it, or about
    // what is missing right after it, is noise.
    private fun isCausedByLexicalError(element: PsiErrorElement): Boolean {
        val offending = if (element.textLength == 0) PsiTreeUtil.nextLeaf(element) else PsiTreeUtil.firstChild(element)
        if (significant(offending) { PsiTreeUtil.nextLeaf(it) }.elementType in GdsLexicalErrorAnnotator.LEXICAL_ERRORS) return true
        return element.textLength == 0 &&
            significant(PsiTreeUtil.prevLeaf(element)) { PsiTreeUtil.prevLeaf(it) }.elementType in GdsLexicalErrorAnnotator.LEXICAL_ERRORS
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
