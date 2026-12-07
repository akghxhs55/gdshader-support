package kr.jaehoyi.gdshader.highlighting

import com.intellij.codeInsight.daemon.impl.HighlightInfo
import com.intellij.codeInsight.daemon.impl.analysis.ErrorQuickFixProvider
import com.intellij.codeInsight.highlighting.HighlightErrorFilter
import com.intellij.psi.PsiErrorElement
import kr.jaehoyi.gdshader.psi.GdsFile

class GdsSyntaxErrorFilter : HighlightErrorFilter() {
    override fun shouldHighlightErrorElement(element: PsiErrorElement): Boolean = element.containingFile !is GdsFile || !GdsSuppression.isSuppressed(element, GdsInspectionUtil.SYNTAX_ERROR)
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
