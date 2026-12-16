package kr.jaehoyi.gdshader.parser

import com.intellij.lang.PsiBuilder
import com.intellij.lang.parser.GeneratedParserUtilBase
import com.intellij.lang.parser.GeneratedParserUtilBase.ErrorState
import com.intellij.lang.parser.GeneratedParserUtilBase.Parser
import com.intellij.psi.TokenType
import kr.jaehoyi.gdshader.model.ShaderType
import kr.jaehoyi.gdshader.psi.GdsTokenSets
import kr.jaehoyi.gdshader.psi.GdsTypes

class GdsParserUtil : GeneratedParserUtilBase() {
    companion object {
        /**
         * Guards `local_variable_declaration` against reading two unrelated identifiers on
         * consecutive lines as "struct type + variable name".
         *
         * While a statement is being typed, the file often looks like this:
         *
         *     foo
         *     COLOR = vec4(1.0);
         *
         * Without this check it parses as a declaration of a local variable `COLOR` of struct type `foo`,
         * which re-colours `foo` as a struct and every later `COLOR` as a local variable.
         *
         * Returns false only for `IDENTIFIER <line break> IDENTIFIER`; built-in types are unambiguous
         * and are never rejected.
         */
        @JvmStatic
        @Suppress("UNUSED_PARAMETER")
        fun structTypeNameOnSameLine(
            builder: PsiBuilder,
            level: Int,
        ): Boolean {
            if (builder.tokenType != GdsTypes.IDENTIFIER || builder.lookAhead(1) != GdsTypes.IDENTIFIER) return true

            // Only whitespace and comments can sit between the two identifiers.
            var steps = 1
            while (true) {
                val tokenType = builder.rawLookup(steps) ?: return true
                if (tokenType == GdsTypes.IDENTIFIER) break
                steps++
            }

            val gapStart = builder.rawTokenTypeStart(1)
            val gapEnd = builder.rawTokenTypeStart(steps)
            return !builder.originalText.subSequence(gapStart, gapEnd).contains('\n')
        }

        /**
         * Parses [parser] and, if it fails, reports [message] in place of Grammar-Kit's
         * "<variants> expected, got 'x'". `%s` in [message] is replaced with the previous token.
         *
         * The parse result is passed through unchanged, so recovery works exactly as for a plain
         * element. Use it only after the rule's pin: an unpinned rule may fail silently and let
         * another alternative try.
         *
         * Only pass tokens. Grammar-Kit generates no PSI accessor for a rule passed to an external
         * rule, so a rule is checked with [expectNext] in front of it instead.
         */
        @JvmStatic
        fun expect(
            builder: PsiBuilder,
            level: Int,
            parser: Parser,
            message: String,
        ): Boolean {
            if (parser.parse(builder, level)) return true
            reportExpected(builder, message.replace("%s", previousTokenText(builder)))
            return false
        }

        /** Like [expect], but only looks ahead and always succeeds; the element itself follows it in the grammar. */
        @JvmStatic
        fun expectNext(
            builder: PsiBuilder,
            level: Int,
            parser: Parser,
            message: String,
        ): Boolean {
            // Errors inside the look-ahead are rolled back, so the frame must not remember them either.
            val frame = ErrorState.get(builder).currentFrame ?: return true
            val errorReportedAt = frame.errorReportedAt
            val lastVariantAt = frame.lastVariantAt
            val marker = builder.mark()
            val parsed = parser.parse(builder, level)
            marker.rollbackTo()
            frame.errorReportedAt = errorReportedAt
            frame.lastVariantAt = lastVariantAt
            if (!parsed) reportExpected(builder, message)
            return true
        }

        @JvmStatic
        @Suppress("UNUSED_PARAMETER")
        fun expectShaderTypeName(
            builder: PsiBuilder,
            level: Int,
        ): Boolean {
            if (builder.tokenType != GdsTypes.IDENTIFIER) {
                val validTypes = ShaderType.entries.joinToString(", ") { "'${it.text}'" }
                reportExpected(builder, "Expected an identifier after 'shader_type', indicating the type of shader. Valid types are: $validTypes.")
            }
            return true
        }

        // Marking the frame as reported keeps Grammar-Kit from adding its own error at the same token.
        // When an earlier element got further before failing, as `.` in `COLOR.` does, Grammar-Kit
        // reports there instead, which points closer to the real problem.
        private fun reportExpected(
            builder: PsiBuilder,
            message: String,
        ) {
            val frame = ErrorState.get(builder).currentFrame ?: return
            val position = builder.rawTokenIndex()
            if (frame.errorReportedAt >= position || frame.lastVariantAt > position) return
            builder.error(message)
            frame.errorReportedAt = position
        }

        private fun previousTokenText(builder: PsiBuilder): String {
            var steps = -1
            while (true) {
                val tokenType = builder.rawLookup(steps) ?: return ""
                if (tokenType != TokenType.WHITE_SPACE && tokenType !in GdsTokenSets.COMMENTS) break
                steps--
            }
            return builder.originalText.subSequence(builder.rawTokenTypeStart(steps), builder.rawTokenTypeStart(steps + 1)).toString()
        }
    }
}
