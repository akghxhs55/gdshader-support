package kr.jaehoyi.gdshader.highlighting

import com.intellij.testFramework.fixtures.BasePlatformTestCase

class GdsValidationSuppressionTest : BasePlatformTestCase() {
    fun `test suppressed by comment above statement`() {
        doHighlightTest(
            """
            shader_type spatial;
            void fragment() {
                // noinspection GdsStatementValidation
                if (1.0) {
                }
                // noinspection GdsUnresolvedReference
                float x = unknown_var;
                // noinspection GdsExpressionValidation
                bool b = 1.0 + true;
                // noinspection GdsFunctionCallValidation
                float y = sin(1.0, 2.0);
            }
            """.trimIndent(),
        )
    }

    fun `test suppressed by trailing comment`() {
        doHighlightTest(
            """
            shader_type spatial;
            void fragment() {
                float x = unknown_var; // noinspection GdsUnresolvedReference
            }
            """.trimIndent(),
        )
    }

    fun `test suppressed by comment above top-level declaration`() {
        doHighlightTest(
            """
            shader_type spatial;
            // noinspection GdsDeclarationValidation
            uniform float ALBEDO;
            """.trimIndent(),
        )
    }

    fun `test comment above function covers its body`() {
        doHighlightTest(
            """
            shader_type spatial;
            // noinspection GdsUnresolvedReference
            void helper() {
                if (true) {
                    float x = unknown_var;
                }
            }
            void fragment() {
                float y = <error descr="Unresolved reference 'other_var'">other_var</error>;
            }
            """.trimIndent(),
        )
    }

    fun `test suppression is per inspection`() {
        doHighlightTest(
            """
            shader_type spatial;
            void fragment() {
                // noinspection GdsStatementValidation
                float x = <error descr="Unresolved reference 'unknown_var'">unknown_var</error>;
                // noinspection ALL
                float y = unknown_var;
            }
            """.trimIndent(),
        )
    }

    fun `test suppress statement fix`() {
        doFixTest(
            STATEMENT_FIX,
            """
            shader_type spatial;
            void fragment() {
                float x = unknown_<caret>var;
            }
            """.trimIndent(),
            """
            shader_type spatial;
            void fragment() {
                // noinspection GdsUnresolvedReference
                float x = unknown_var;
            }
            """.trimIndent(),
        )
    }

    fun `test suppress function fix`() {
        doFixTest(
            FUNCTION_FIX,
            """
            shader_type spatial;
            void fragment() {
                if (1<caret>.0) {
                }
            }
            """.trimIndent(),
            """
            shader_type spatial;
            // noinspection GdsStatementValidation
            void fragment() {
                if (1.0) {
                }
            }
            """.trimIndent(),
        )
    }

    fun `test suppress declaration fix`() {
        doFixTest(
            DECLARATION_FIX,
            """
            shader_type spatial;
            uniform float ALBE<caret>DO;
            """.trimIndent(),
            """
            shader_type spatial;
            // noinspection GdsDeclarationValidation
            uniform float ALBEDO;
            """.trimIndent(),
        )
        assertEmpty(myFixture.filterAvailableIntentions(STATEMENT_FIX))
        assertEmpty(myFixture.filterAvailableIntentions(FUNCTION_FIX))
    }

    fun `test suppress fix merges into existing comment`() {
        doFixTest(
            STATEMENT_FIX,
            """
            shader_type spatial;
            void fragment() {
                // noinspection GdsStatementValidation
                float x = unknown_<caret>var;
            }
            """.trimIndent(),
            """
            shader_type spatial;
            void fragment() {
                // noinspection GdsStatementValidation,GdsUnresolvedReference
                float x = unknown_var;
            }
            """.trimIndent(),
        )
    }

    private fun doHighlightTest(code: String) {
        myFixture.configureByText("test_shader.gdshader", code)
        myFixture.checkHighlighting(false, false, true)
    }

    private fun doFixTest(
        fix: String,
        before: String,
        after: String,
    ) {
        myFixture.configureByText("test_shader.gdshader", before)
        myFixture.launchAction(myFixture.findSingleIntention(fix))
        myFixture.checkResult(after)
        myFixture.checkHighlighting(false, false, true)
    }

    companion object {
        private const val STATEMENT_FIX = "Suppress for statement"
        private const val FUNCTION_FIX = "Suppress for function"
        private const val DECLARATION_FIX = "Suppress for declaration"
    }
}
