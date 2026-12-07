package kr.jaehoyi.gdshader.highlighting

import com.intellij.codeInsight.daemon.HighlightDisplayKey
import com.intellij.lang.annotation.HighlightSeverity
import com.intellij.profile.codeInspection.InspectionProjectProfileManager
import com.intellij.psi.PsiElement

object GdsInspectionUtil {
    const val DECLARATION_VALIDATION = "GdsDeclarationValidation"
    const val EXPRESSION_VALIDATION = "GdsExpressionValidation"
    const val FUNCTION_CALL_VALIDATION = "GdsFunctionCallValidation"
    const val STATEMENT_VALIDATION = "GdsStatementValidation"
    const val UNRESOLVED_REFERENCE = "GdsUnresolvedReference"
    const val UNUSED_SYMBOL = "GdsUnusedSymbol"

    // Not a registered inspection, so it can only be suppressed by comments.
    const val SYNTAX_ERROR = "GdsSyntaxError"

    fun isEnabled(
        element: PsiElement,
        shortName: String,
    ): Boolean {
        val key = HighlightDisplayKey.find(shortName) ?: return true
        val profile = InspectionProjectProfileManager.getInstance(element.project).currentProfile
        return profile.isToolEnabled(key, element)
    }

    fun severity(
        element: PsiElement,
        shortName: String,
    ): HighlightSeverity {
        val key = HighlightDisplayKey.find(shortName) ?: return HighlightSeverity.ERROR
        val profile = InspectionProjectProfileManager.getInstance(element.project).currentProfile
        return profile.getErrorLevel(key, element).severity
    }
}
