package kr.jaehoyi.gdshader.highlighting

import com.intellij.codeInsight.daemon.ChangeLocalityDetector
import com.intellij.codeInsight.intention.LowPriorityAction
import com.intellij.codeInspection.InspectionSuppressor
import com.intellij.codeInspection.LocalQuickFixAndIntentionActionOnPsiElement
import com.intellij.codeInspection.ProblemDescriptor
import com.intellij.codeInspection.SuppressQuickFix
import com.intellij.codeInspection.SuppressionUtil
import com.intellij.codeInspection.SuppressionUtilCore
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.project.Project
import com.intellij.psi.PsiComment
import com.intellij.psi.PsiDocumentManager
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.psi.PsiWhiteSpace
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.psi.util.elementType
import com.intellij.psi.util.parentOfType
import com.intellij.psi.util.parentOfTypes
import kr.jaehoyi.gdshader.GdsBundle
import kr.jaehoyi.gdshader.psi.GdsItem
import kr.jaehoyi.gdshader.psi.GdsParameter
import kr.jaehoyi.gdshader.psi.GdsStatement
import kr.jaehoyi.gdshader.psi.GdsTypes
import java.util.regex.Pattern

class GdsInspectionSuppressor : InspectionSuppressor {
    override fun isSuppressedFor(
        element: PsiElement,
        toolId: String,
    ): Boolean = toolId == GdsInspectionUtil.UNUSED_SYMBOL && GdsSuppression.isSuppressed(element, toolId)

    override fun getSuppressActions(
        element: PsiElement?,
        toolId: String,
    ): Array<SuppressQuickFix> {
        if (toolId != GdsInspectionUtil.UNUSED_SYMBOL || element == null) return SuppressQuickFix.EMPTY_ARRAY
        return GdsSuppression.scopes(element).map { GdsSuppressByCommentFix(toolId, it) }.toTypedArray()
    }
}

// The platform re-highlights only the edited comment, which would leave the declaration next to it stale.
class GdsSuppressionChangeLocalityDetector : ChangeLocalityDetector {
    override fun getChangeHighlightingDirtyScopeFor(changedElement: PsiElement): PsiElement? = if (changedElement.elementType == GdsTypes.LINE_COMMENT) changedElement.parent else null
}

enum class GdsSuppressionScope(
    private val messageKey: String,
) {
    STATEMENT("inspection.suppress.for.statement"),
    FUNCTION("inspection.suppress.for.function"),
    DECLARATION("inspection.suppress.for.declaration"),
    ;

    val text: String get() = GdsBundle.message(messageKey)
}

class GdsSuppressByCommentFix(
    private val toolId: String,
    private val scope: GdsSuppressionScope,
) : SuppressQuickFix {
    override fun getFamilyName(): String = scope.text

    override fun isAvailable(
        project: Project,
        context: PsiElement,
    ): Boolean = GdsSuppression.findContainer(context, scope) != null

    override fun isSuppressAll(): Boolean = false

    override fun applyFix(
        project: Project,
        descriptor: ProblemDescriptor,
    ) {
        val container = descriptor.psiElement?.let { GdsSuppression.findContainer(it, scope) } ?: return
        GdsSuppression.insertComment(project, container, toolId)
    }
}

// Annotations do not go through InspectionSuppressor, so their suppress actions are attached as regular fixes.
class GdsSuppressAnnotationFix(
    container: PsiElement,
    private val toolId: String,
    private val scope: GdsSuppressionScope,
) : LocalQuickFixAndIntentionActionOnPsiElement(container),
    LowPriorityAction {
    override fun getFamilyName(): String = scope.text

    override fun getText(): String = scope.text

    override fun invoke(
        project: Project,
        psiFile: PsiFile,
        editor: Editor?,
        startElement: PsiElement,
        endElement: PsiElement,
    ) = GdsSuppression.insertComment(project, startElement, toolId)
}

object GdsSuppression {
    private val PATTERN = Pattern.compile("//" + SuppressionUtil.COMMON_SUPPRESS_REGEXP + ".*")

    // A comment above a container also covers everything nested in it; a trailing comment covers only the innermost one.
    fun isSuppressed(
        element: PsiElement,
        toolId: String,
    ): Boolean {
        val innermost = findContainer(element) ?: return false
        if (findTrailingComment(innermost)?.let { mentions(it, toolId) } == true) return true
        return generateSequence(innermost) { findContainer(it.parent) }
            .any { container -> findCommentAbove(container)?.let { mentions(it, toolId) } == true }
    }

    fun scopes(element: PsiElement): List<GdsSuppressionScope> = GdsSuppressionScope.entries.filter { findContainer(element, it) != null }

    // A line comment cannot be put before a parameter without breaking the signature across lines, so parameters have no scope of their own.
    fun findContainer(
        element: PsiElement,
        scope: GdsSuppressionScope,
    ): PsiElement? =
        when (scope) {
            GdsSuppressionScope.STATEMENT -> findContainer(element) as? GdsStatement
            GdsSuppressionScope.FUNCTION -> element.parentOfType<GdsItem>(withSelf = true)?.takeIf { it.topLevelDeclaration.functionDeclaration != null }
            GdsSuppressionScope.DECLARATION -> element.parentOfType<GdsItem>(withSelf = true)?.takeIf { it.topLevelDeclaration.functionDeclaration == null }
        }

    fun insertComment(
        project: Project,
        container: PsiElement,
        toolId: String,
    ) {
        val document = container.containingFile.viewProvider.document ?: return
        val manager = PsiDocumentManager.getInstance(project)
        manager.doPostponedOperationsAndUnblockDocument(document)

        // Inserting through PSI would reformat the new line with the code style indentation.
        val above = findCommentAbove(container)
        val idsEnd = above?.let { suppressedIdsEnd(it, toolId) }
        if (above != null && idsEnd != null) {
            document.insertString(above.textRange.startOffset + idsEnd, ",$toolId")
        } else {
            val first = firstCodeLeaf(container) ?: return
            val offset = first.textRange.startOffset
            val lineStart = document.getLineStartOffset(document.getLineNumber(offset))
            val indent = document.charsSequence.subSequence(lineStart, offset).takeWhile { it == ' ' || it == '\t' }
            val comment = "// ${SuppressionUtilCore.SUPPRESS_INSPECTIONS_TAG_NAME} $toolId"
            val previous = PsiTreeUtil.prevLeaf(first)
            if (previous == null || (previous is PsiWhiteSpace && previous.textContains('\n'))) {
                document.insertString(offset, "$comment\n$indent")
            } else {
                val start = if (previous is PsiWhiteSpace) previous.textRange.startOffset else offset
                document.replaceString(start, offset, "\n$indent$comment\n$indent")
            }
        }
        manager.commitDocument(document)
    }

    private fun findContainer(element: PsiElement?): PsiElement? = element?.parentOfTypes(GdsParameter::class, GdsStatement::class, GdsItem::class, withSelf = true)

    private fun firstCodeLeaf(container: PsiElement): PsiElement? =
        generateSequence(PsiTreeUtil.firstChild(container)) { PsiTreeUtil.nextLeaf(it) }
            .takeWhile { PsiTreeUtil.isAncestor(container, it, false) }
            .firstOrNull { it !is PsiWhiteSpace && it !is PsiComment }

    private fun lastCodeLeaf(container: PsiElement): PsiElement? =
        generateSequence(PsiTreeUtil.lastChild(container)) { PsiTreeUtil.prevLeaf(it) }
            .takeWhile { PsiTreeUtil.isAncestor(container, it, false) }
            .firstOrNull { it !is PsiWhiteSpace && it !is PsiComment }

    private fun findCommentAbove(container: PsiElement): PsiElement? {
        val first = firstCodeLeaf(container) ?: return null
        val space = PsiTreeUtil.prevLeaf(first) as? PsiWhiteSpace ?: return null
        val comment = PsiTreeUtil.prevLeaf(space) ?: return null
        if (comment.elementType != GdsTypes.LINE_COMMENT) return null
        val before = PsiTreeUtil.prevLeaf(comment)
        if (before != null && !(before is PsiWhiteSpace && before.textContains('\n'))) return null
        return comment
    }

    private fun findTrailingComment(container: PsiElement): PsiElement? {
        val last = lastCodeLeaf(container) ?: return null
        var next = PsiTreeUtil.nextLeaf(last)
        if (next is PsiWhiteSpace) {
            if (next.textContains('\n')) return null
            next = PsiTreeUtil.nextLeaf(next)
        }
        return next?.takeIf { it.elementType == GdsTypes.LINE_COMMENT }
    }

    private fun mentions(
        comment: PsiElement,
        toolId: String,
    ): Boolean {
        val matcher = PATTERN.matcher(comment.text)
        return matcher.matches() && SuppressionUtil.isInspectionToolIdMentioned(matcher.group(1), toolId)
    }

    private fun suppressedIdsEnd(
        comment: PsiElement,
        toolId: String,
    ): Int? {
        val matcher = PATTERN.matcher(comment.text)
        if (!matcher.matches() || SuppressionUtil.isInspectionToolIdMentioned(matcher.group(1), toolId)) return null
        return matcher.end(1)
    }
}
