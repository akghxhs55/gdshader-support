package kr.jaehoyi.gdshader.highlighting

import com.intellij.lang.ASTNode
import com.intellij.lang.annotation.AnnotationHolder
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiErrorElement
import com.intellij.psi.TokenType
import com.intellij.psi.tree.TokenSet
import kr.jaehoyi.gdshader.psi.GdsTypes

class GdsLexicalErrorAnnotator : GdsValidationAnnotator(GdsInspectionUtil.SYNTAX_ERROR) {
    // A bad character belongs to no language, so annotators never visit it; its parent reports it instead.
    override fun validate(
        element: PsiElement,
        holder: AnnotationHolder,
    ) {
        for (token in element.node?.getChildren(LEXICAL_ERRORS).orEmpty()) {
            // Suppression comments are matched against the error element a bad token usually ends up in.
            val target = element as? PsiErrorElement ?: token.psi
            holder.report(target, message(token, element.containingFile.textLength), token.textRange)
        }
    }

    private fun message(
        token: ASTNode,
        fileLength: Int,
    ): String =
        when {
            token.elementType == TokenType.BAD_CHARACTER -> "Unknown character '${token.text}'."
            token.textRange.endOffset == fileLength -> "EOF reached before string termination."
            else -> "Unexpected end of string."
        }

    companion object {
        val LEXICAL_ERRORS = TokenSet.create(TokenType.BAD_CHARACTER, GdsTypes.UNTERMINATED_STRING_CONSTANT)
    }
}
