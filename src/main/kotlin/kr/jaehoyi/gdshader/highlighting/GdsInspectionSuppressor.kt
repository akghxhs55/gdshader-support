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
import com.intellij.psi.PsiErrorElement
import com.intellij.psi.PsiFile
import com.intellij.psi.PsiWhiteSpace
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.psi.util.elementType
import com.intellij.psi.util.parentOfType
import com.intellij.psi.util.parentOfTypes
import kr.jaehoyi.gdshader.GdsBundle
import kr.jaehoyi.gdshader.psi.GdsBlockBody
import kr.jaehoyi.gdshader.psi.GdsCaseBody
import kr.jaehoyi.gdshader.psi.GdsItem
import kr.jaehoyi.gdshader.psi.GdsParameter
import kr.jaehoyi.gdshader.psi.GdsStatement
import kr.jaehoyi.gdshader.psi.GdsSwitchBody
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
    FILE("inspection.suppress.for.file"),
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
    // Comments before the first code in a file cover the whole file.
    fun isSuppressed(
        element: PsiElement,
        toolId: String,
    ): Boolean {
        if (headerComments(element.containingFile).any { mentions(it, toolId) }) return true
        if (isSyntaxError(element) && isSuppressedOnLines(element, toolId)) return true
        val innermost = findContainer(element) ?: return false
        if (findTrailingComment(innermost)?.let { mentions(it, toolId) } == true) return true
        return generateSequence(innermost) { findContainer(it.parent) }
            .any { container -> findCommentAbove(container)?.let { mentions(it, toolId) } == true }
    }

    fun scopes(element: PsiElement): List<GdsSuppressionScope> = GdsSuppressionScope.entries.filter { findContainer(element, it) != null }

    fun fixes(
        element: PsiElement,
        toolId: String,
    ): List<GdsSuppressAnnotationFix> =
        GdsSuppressionScope.entries.mapNotNull { scope ->
            findContainer(element, scope)?.let { GdsSuppressAnnotationFix(it, toolId, scope) }
        }

    // A line comment cannot be put before a parameter without breaking the signature across lines, so parameters have no scope of their own.
    fun findContainer(
        element: PsiElement,
        scope: GdsSuppressionScope,
    ): PsiElement? =
        when (scope) {
            GdsSuppressionScope.STATEMENT ->
                findContainer(element) as? GdsStatement
                    ?: orphanErrorLine(element) {
                        val nearest = it.parentOfTypes(GdsStatement::class, GdsBlockBody::class, GdsCaseBody::class, GdsSwitchBody::class)
                        nearest != null && nearest !is GdsStatement
                    }
            GdsSuppressionScope.FUNCTION -> element.parentOfType<GdsItem>(withSelf = true)?.takeIf { it.topLevelDeclaration.functionDeclaration != null }
            GdsSuppressionScope.DECLARATION ->
                element.parentOfType<GdsItem>(withSelf = true)?.takeIf { it.topLevelDeclaration.functionDeclaration == null }
                    ?: orphanErrorLine(element) { it.parentOfType<GdsItem>() == null }
            GdsSuppressionScope.FILE -> element.containingFile
        }

    fun insertComment(
        project: Project,
        container: PsiElement,
        toolId: String,
    ) {
        val document = container.containingFile.viewProvider.document ?: return
        val manager = PsiDocumentManager.getInstance(project)
        manager.doPostponedOperationsAndUnblockDocument(document)

        if (container is PsiFile) {
            val existing = headerComments(container).firstNotNullOfOrNull { comment -> suppressedIdsEnd(comment, toolId)?.let { comment.textRange.startOffset + it } }
            if (existing != null) {
                document.insertString(existing, ",$toolId")
            } else {
                document.insertString(0, "// ${SuppressionUtilCore.SUPPRESS_INSPECTIONS_TAG_NAME} $toolId\n")
            }
            manager.commitDocument(document)
            return
        }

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

    // Tokens skipped by parser recovery belong to no statement or declaration, so the line they start on stands in for one.
    private fun orphanErrorLine(
        element: PsiElement,
        isOrphan: (PsiElement) -> Boolean,
    ): PsiElement? = element.takeIf { isSyntaxError(it) && isOrphan(it) }?.let(::lineStartLeaf)

    // A bad token is reported on itself and is often left outside any error element by recovery.
    private fun isSyntaxError(element: PsiElement): Boolean = element is PsiErrorElement || element.elementType in GdsLexicalErrorAnnotator.LEXICAL_ERRORS

    // A macro can break the syntax so badly that no container survives, so syntax errors also honor comments around their lines.
    private fun isSuppressedOnLines(
        error: PsiElement,
        toolId: String,
    ): Boolean {
        val above = lineStartLeaf(error)?.let(::findCommentAbove)
        val trailing = lineEndLeaf(error)?.let(::findTrailingComment)
        return listOfNotNull(above, trailing).any { mentions(it, toolId) }
    }

    private fun lineStartLeaf(element: PsiElement): PsiElement? = lineCodeLeaves(PsiTreeUtil.firstChild(element)) { PsiTreeUtil.prevLeaf(it) }.lastOrNull()

    private fun lineEndLeaf(element: PsiElement): PsiElement? = lineCodeLeaves(PsiTreeUtil.lastChild(element)) { PsiTreeUtil.nextLeaf(it) }.lastOrNull()

    private fun lineCodeLeaves(
        start: PsiElement,
        next: (PsiElement) -> PsiElement?,
    ): Sequence<PsiElement> =
        generateSequence(start, next)
            .takeWhile { !(it is PsiWhiteSpace && it.textContains('\n')) }
            .filter { it !is PsiWhiteSpace && it !is PsiComment }

    private fun headerComments(file: PsiFile): Sequence<PsiElement> =
        generateSequence(PsiTreeUtil.firstChild(file)) { PsiTreeUtil.nextLeaf(it) }
            .takeWhile { it is PsiWhiteSpace || it is PsiComment }
            .filter { it.elementType == GdsTypes.LINE_COMMENT }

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
