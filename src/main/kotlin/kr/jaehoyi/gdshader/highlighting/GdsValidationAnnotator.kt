package kr.jaehoyi.gdshader.highlighting

import com.intellij.lang.annotation.AnnotationHolder
import com.intellij.lang.annotation.Annotator
import com.intellij.lang.annotation.HighlightSeverity
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement

abstract class GdsValidationAnnotator(
    private val toolId: String,
) : Annotator,
    DumbAware {
    final override fun annotate(
        element: PsiElement,
        holder: AnnotationHolder,
    ) {
        if (GdsInspectionUtil.isEnabled(element, toolId)) validate(element, holder)
    }

    protected abstract fun validate(
        element: PsiElement,
        holder: AnnotationHolder,
    )

    protected fun AnnotationHolder.report(
        target: PsiElement,
        message: String,
        range: TextRange = target.textRange,
        severity: HighlightSeverity = HighlightSeverity.ERROR,
    ) {
        if (GdsSuppression.isSuppressed(target, toolId)) return
        val builder = newAnnotation(severity, message).range(range)
        for (scope in GdsSuppression.scopes(target)) {
            val container = GdsSuppression.findContainer(target, scope) ?: continue
            builder.withFix(GdsSuppressAnnotationFix(container, toolId, scope))
        }
        builder.create()
    }
}
