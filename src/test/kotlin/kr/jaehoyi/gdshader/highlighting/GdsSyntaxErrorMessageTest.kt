package kr.jaehoyi.gdshader.highlighting

import com.intellij.lang.annotation.HighlightSeverity
import com.intellij.psi.PsiErrorElement
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class GdsSyntaxErrorMessageTest : BasePlatformTestCase() {
    // === top-level declarations ===

    fun `test missing shader type name`() {
        assertParseErrors(
            "shader_type ;",
            "Expected an identifier after 'shader_type', indicating the type of shader. " +
                "Valid types are: 'spatial', 'canvas_item', 'particles', 'sky', 'fog', 'texture_blit'.",
        )
    }

    fun `test missing semicolon after shader type`() {
        assertParseErrors(
            """
            shader_type spatial
            uniform float a;
            """,
            "Expected a ';' after 'shader_type spatial'.",
        )
    }

    fun `test missing render mode`() {
        assertParseErrors("render_mode ;", "Expected an identifier for render mode.")
        assertParseErrors("render_mode unshaded, ;", "Expected an identifier for render mode.")
    }

    fun `test missing stencil mode`() {
        assertParseErrors("stencil_mode ;", "Expected an identifier for stencil mode.")
    }

    fun `test incomplete uniform`() {
        assertParseErrors("uniform ;", "Expected data type.")
        assertParseErrors("uniform float ;", "Expected an identifier or '['.")
        assertParseErrors(
            """
            uniform float a
            uniform float b;
            """,
            "Expected a ';'.",
        )
        assertParseErrors("instance float a;", "Expected a 'uniform' after 'instance'.")
    }

    fun `test incomplete hint`() {
        assertParseErrors("uniform float a : ;", "Expected valid type hint after ':'.")
        assertParseErrors("uniform float a : hint_range 0.0, 1.0);", "Expected a '(' after 'hint_range'.")
        assertParseErrors("uniform float a : hint_range(0.0 1.0);", "Expected a ','.")
        assertParseErrors("uniform float a : hint_range(0.0, 1.0;", "Expected a ')'.")
        assertParseErrors("uniform int a : hint_enum \"A\");", "Expected a '(' after 'hint_enum'.")
        assertParseErrors("uniform int a : hint_enum(\"A\", \"B\";", "Expected a ')'.")
        assertParseErrors("instance uniform float a : instance_index 0);", "Expected a '(' after 'instance_index'.")
        assertParseErrors("instance uniform float a : instance_index(0;", "Expected a ')'.")
    }

    fun `test incomplete constant`() {
        assertParseErrors("const ;", "Expected data type.")
        assertParseErrors("const float ;", "Expected an identifier or '[' after type.")
        assertParseErrors("const float a;", "Expected initialization of constant.")
        assertParseErrors(
            """
            const float a = 1.0
            const float b = 2.0;
            """,
            "Expected a ',' or ';'.",
        )
    }

    fun `test incomplete varying`() {
        assertParseErrors("varying ;", "Expected data type.")
        assertParseErrors("varying float ;", "Expected an identifier or '['.")
        assertParseErrors(
            """
            varying float a
            varying float b;
            """,
            "Expected a ';'.",
        )
    }

    fun `test incomplete function`() {
        assertParseErrors("void foo( {}", "Expected a ',' or ')'.")
        assertParseErrors("void foo(int a {}", "Expected a ',' or ')'.")
        assertParseErrors("void foo();", "Expected a '{' to begin function.")
    }

    fun `test incomplete struct`() {
        assertParseErrors("struct S;", "Expected a '{'.")
        assertParseErrors(
            """
            struct S { float a; }
            uniform float b;
            """,
            "Expected a ';'.",
        )
        assertParseErrors("struct S { float ; };", "Expected an identifier or '['.")
        assertParseErrors("struct S { float a float b; };", "Expected a ',' or ';'.")
    }

    // === statements ===

    fun `test missing semicolon after expression`() {
        assertStatementErrors(
            """
            ALBEDO = vec3(1.0)
            ALPHA = 1.0;
            """,
            "Expected a ';'.",
        )
    }

    fun `test missing semicolon after local variable`() {
        assertStatementErrors(
            """
            float a = 1.0
            float b = 2.0;
            """,
            "Expected a ',' or ';'.",
        )
    }

    fun `test missing semicolon after jump`() {
        assertStatementErrors("return\n}\nvoid foo() {", "Expected a ';' after 'return'.")
        assertStatementErrors("for (int i = 0; i < 1; i++) { break }", "Expected a ';' after 'break'.")
        assertStatementErrors("for (int i = 0; i < 1; i++) { continue }", "Expected a ';' after 'continue'.")
        assertStatementErrors("discard\n", "Expected a ';' after 'discard'.")
    }

    fun `test incomplete if`() {
        assertStatementErrors("if true) {}", "Expected a '(' after 'if'.")
        assertStatementErrors("if (true {}", "Expected a ')'.")
    }

    fun `test incomplete loops`() {
        assertStatementErrors("for int i = 0; i < 1; i++) {}", "Expected a '(' after 'for'.")
        assertStatementErrors("for (int i = 0; i < 1; i++ {}", "Expected a ')'.")
        assertStatementErrors("while true) {}", "Expected a '(' after 'while'.")
        assertStatementErrors("while (true {}", "Expected a ')'.")
        assertStatementErrors("do {} (true);", "Expected a 'while' after 'do'.")
        assertStatementErrors("do {} while true);", "Expected a '(' after 'while'.")
        assertStatementErrors("do {} while (true;", "Expected a ')'.")
        assertStatementErrors("do {} while (true)\n", "Expected a ';'.")
    }

    fun `test incomplete switch`() {
        assertStatementErrors("switch 1) {}", "Expected a '(' after 'switch'.")
        assertStatementErrors("switch (1 {}", "Expected a ')'.")
        assertStatementErrors("switch (1)", "Expected a '{' after 'switch'.")
        assertStatementErrors("switch (1) { case 1 break; }", "Expected a ':'.")
        assertStatementErrors("switch (1) { default break; }", "Expected a ':'.")
    }

    fun `test missing parenthesis after arguments`() {
        assertStatementErrors("float a = sin(1.0;", "Expected ',' or ')' after argument.")
    }

    fun `test fallback message names the missing element`() {
        assertStatementErrors("float a = ;", "<expression> or <precision> expected, got ';'")
    }

    // === lexical errors ===

    fun `test unknown character`() {
        assertHighlightedErrors(
            """
            shader_type spatial;
            void fragment() {
                float a = 1.0 @;
            }
            """,
            "Unknown character '@'.",
        )
    }

    fun `test unterminated string`() {
        assertHighlightedErrors(
            """
            shader_type spatial;
            uniform int a : hint_enum("A);
            uniform int b;
            """,
            "Unexpected end of string.",
        )
        assertHighlightedErrors(
            """
            shader_type spatial;
            uniform int a : hint_enum("A
            """.trimIndent().trimEnd(),
            "EOF reached before string termination.",
        )
    }

    fun `test lexical error suppressed by comment`() {
        assertHighlightedErrors(
            """
            shader_type spatial;
            void fragment() {
                // noinspection GdsSyntaxError
                float a = 1.0 @;
            }
            """,
        )
    }

    fun `test macro that stands for a whole statement`() {
        assertHighlightedErrors(
            """
            shader_type spatial;
            #define BLOCK { ALPHA = 0.5; }
            #define SET(v) ALPHA = v;
            #define NESTED SET(max(0.1, 0.2))
            #define ALIAS BLOCK
            #define EMPTY
            void fragment() {
                BLOCK
                SET(0.5)
                NESTED
                ALIAS
                EMPTY
                if (UV.x > 0.5) BLOCK
                else SET(0.1)
                ROUGHNESS = 1.0;
            }
            """,
        )
    }

    fun `test macro that still needs a semicolon`() {
        for (statement in listOf("ASSIGN", "CALL(0.5)", "PASS(UV)", "SELF")) {
            assertHighlightedErrors(
                """
                shader_type spatial;
                #define ASSIGN ALPHA = 0.5
                #define CALL(v) helper(v)
                #define PASS(BLOCK) BLOCK
                #define BLOCK { ALPHA = 0.5; }
                #define SELF SELF
                void helper(float v) {}
                void fragment() {
                    $statement
                }
                """,
                "Expected a ';'.",
            )
        }
    }

    private fun assertStatementErrors(
        body: String,
        vararg expected: String,
    ) = assertParseErrors("shader_type spatial;\nvoid fragment() {\n${body.trimIndent()}\n}", *expected)

    private fun assertParseErrors(
        code: String,
        vararg expected: String,
    ) {
        val file = myFixture.configureByText("test_shader.gdshader", code.trimIndent())
        val actual = PsiTreeUtil.collectElementsOfType(file, PsiErrorElement::class.java).map { it.errorDescription }
        assertEquals(code, expected.toList(), actual)
    }

    private fun assertHighlightedErrors(
        code: String,
        vararg expected: String,
    ) {
        myFixture.configureByText("test_shader.gdshader", code.trimIndent())
        val actual = myFixture.doHighlighting(HighlightSeverity.ERROR).map { it.description }
        assertEquals(code, expected.toList(), actual)
    }
}
