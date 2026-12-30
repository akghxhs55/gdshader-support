package kr.jaehoyi.gdshader.highlighting

import com.intellij.testFramework.fixtures.BasePlatformTestCase

class GdsGlobalDeclarationAnnotatorTest : BasePlatformTestCase() {
    fun `test shader type`() {
        doHighlightTest(
            """
            shader_type <error descr="Invalid shader type. Valid types are: 'spatial', 'canvas_item', 'particles', 'sky', 'fog', 'texture_blit'">foo</error>;
            """,
        )
        doHighlightTest(
            """
            shader_type spatial;
            <error descr="Shader type is already defined.">shader_type spatial;</error>
            """,
        )
    }

    fun `test render modes`() {
        doHighlightTest(
            """
            shader_type spatial;
            render_mode blend_add, unshaded_foo, cull_back;
            render_mode <error descr="Invalid render mode: 'use_debanding'.">use_debanding</error>;
            render_mode <error descr="Duplicated render mode: 'cull_back'.">cull_back</error>;
            render_mode <error descr="Redefinition of render mode: 'blend_mix'. The 'blend' mode has already been set to 'blend_add'.">blend_mix</error>;
            """,
        )
    }

    fun `test stencil modes`() {
        doHighlightTest(
            """
            shader_type spatial;
            stencil_mode write, compare_less, 1, write_if_depth_fail;
            stencil_mode <error descr="Duplicated stencil mode reference value: '2'.">2</error>;
            """,
        )
        doHighlightTest(
            """
            shader_type spatial;
            stencil_mode <error descr="Stencil mode reference value cannot be greater than 255: '256'.">256</error>;
            """,
        )
        doHighlightTest(
            """
            shader_type canvas_item;
            stencil_mode <error descr="Invalid stencil mode: 'read'.">read</error>;
            """,
        )
    }

    fun `test uniform groups`() {
        doHighlightTest(
            """
            shader_type spatial;
            group_uniforms colors.base;
            uniform vec4 albedo;
            group_uniforms;
            <error descr="Group needs to be opened before.">group_uniforms;</error>
            <error descr="Expected an uniform group identifier.">group_uniforms .x;</error>
            """,
        )
    }

    fun `test uniform qualifiers`() {
        doHighlightTest(
            """
            shader_type spatial;
            instance uniform vec4 tint;
            <error descr="The 'SCOPE_INSTANCE' qualifier is not supported for sampler types.">instance</error> uniform sampler2D tex;
            <error descr="The 'SCOPE_INSTANCE' qualifier is not supported for matrix types.">instance</error> uniform mat4 m;
            <error descr="The 'SCOPE_INSTANCE' qualifier is not supported for uniform arrays.">instance</error> uniform float a[2];
            <error descr="The 'SCOPE_GLOBAL' qualifier is not supported for uniform arrays.">global</error> uniform float g[2];
            """,
        )
        doHighlightTest(
            """
            shader_type sky;
            <error descr="Uniform instances are not yet implemented for 'sky' shaders.">instance</error> uniform vec4 tint;
            void sky() {}
            """,
        )
    }

    fun `test uniform hints`() {
        doHighlightTest(
            """
            shader_type spatial;
            uniform vec4 c : source_color, color_conversion_disabled;
            uniform sampler2D t : source_color, hint_default_white, filter_linear, repeat_enable, instance_index(1);
            uniform sampler2D ta[2] : source_color, filter_nearest;
            uniform float f1 : <error descr="Source color hint is for 'vec3', 'vec4' or sampler types only.">source_color</error>;
            uniform float f2 : <error descr="This hint is only for sampler types.">filter_linear</error>;
            uniform float f3[2] : <error descr="This hint is not supported for uniform arrays.">hint_range(0.0, 1.0)</error>;
            uniform vec4 c2 : <error descr="Hint 'color_conversion_disabled' should be preceded by 'source_color'.">color_conversion_disabled</error>;
            uniform sampler2D t2 : hint_default_white, <error descr="Redefinition of hint: 'hint_default_black'. The hint has already been set to 'hint_default_white'.">hint_default_black</error>;
            uniform sampler2D t3 : filter_linear, <error descr="Duplicated filter mode: 'filter_linear'.">filter_linear</error>;
            uniform sampler2D t4 : source_color, <error descr="Duplicated hint: 'source_color'.">source_color</error>;
            uniform vec2 i : <error descr="Range hint is for 'float' and 'int' only.">hint_range(0, 1)</error>;
            uniform float e : <error descr="Enum hint is for 'int' only.">hint_enum("A", "B")</error>;
            """,
        )
        doHighlightTest(
            """
            shader_type canvas_item;
            uniform sampler2D screen : hint_screen_texture;
            uniform sampler2D depth : <error descr="'hint_depth_texture' is not supported in 'canvas_item' shaders.">hint_depth_texture</error>;
            """,
        )
        doHighlightTest(
            """
            shader_type particles;
            uniform sampler2D screen : <error descr="'hint_screen_texture' is not supported in 'particles' shaders.">hint_screen_texture</error>;
            void process() {}
            """,
        )
    }

    fun `test property usage hints`() {
        doHighlightTest(
            """
            shader_type spatial;
            uniform float a : no_storage;
            uniform mat4 b : no_editor, no_storage;
            uniform vec4 c[2] : source_color, no_storage, no_editor;
            uniform sampler2D d : hint_default_white, no_editor;
            instance uniform float e : instance_index(0), no_storage;
            global uniform vec4 f : no_editor;
            uniform float g : no_storage, <error descr="Duplicated property usage flag 'no_storage'.">no_storage</error>;
            """,
        )
    }

    fun `test instance index range`() {
        doHighlightTest(
            """
            shader_type spatial;
            instance uniform float a : instance_index(15);
            instance uniform float b : instance_index(15u);
            instance uniform float c : instance_index(0xF);
            instance uniform float d : <error descr="Allowed instance uniform indices must be within [0..15] range.">instance_index(16)</error>;
            instance uniform float e : <error descr="Allowed instance uniform indices must be within [0..15] range.">instance_index(0x10)</error>;
            instance uniform float f : <error descr="Allowed instance uniform indices must be within [0..15] range.">instance_index(16u)</error>;
            instance uniform float g : instance_index(1), <error descr="Can only specify 'instance_index' once.">instance_index(2)</error>;
            """,
        )
    }

    fun `test too many instance uniforms`() {
        val autoIndexed = (0 until 16).joinToString("\n") { "instance uniform float a$it;" }
        doHighlightTest(
            """
            |shader_type spatial;
            |$autoIndexed
            |instance uniform float explicit : instance_index(3);
            |<error descr="Too many 'instance' uniforms in shader, maximum supported is 16.">instance</error> uniform float overflow;
            """.trimMargin(),
        )
    }

    fun `test macros in uniform hints`() {
        doHighlightTest(
            """
            shader_type canvas_item;
            #define HINT_ENUM hint_enum("hint_enum1", "hint_enum2")
            #define HINT_ENUM_STRINGS "hint_string1", "hint_string2"
            #define NESTED_ENUM hint_enum(HINT_ENUM_STRINGS, "c")
            #define RANGE(lo, hi) hint_range(lo, hi)
            #define SAMPLER_HINTS source_color, filter_linear
            #define NOT_A_HINT 1.0
            uniform int uniform_enum : HINT_ENUM = 0;
            uniform int uniform_enum_strings : hint_enum(HINT_ENUM_STRINGS) = 0;
            uniform int nested : NESTED_ENUM;
            uniform float ranged : RANGE(0.0, 1.0);
            uniform sampler2D tex : SAMPLER_HINTS, repeat_enable;
            uniform float wrong_type : <error descr="Enum hint is for 'int' only.">HINT_ENUM</error>;
            uniform sampler2D duplicated : SAMPLER_HINTS, <error descr="Duplicated filter mode: 'filter_linear'.">filter_linear</error>;
            uniform float invalid : <error descr="Macro 'NOT_A_HINT' does not expand to valid hints.">NOT_A_HINT</error>;
            uniform int invalid_enum : hint_enum(<error descr="Macro 'HINT_ENUM' does not expand to valid string constants.">HINT_ENUM</error>);
            uniform float not_macro : <error descr="Expected a hint, got 'ranged'.">ranged</error>;
            uniform float unresolved : <error descr="Unresolved reference 'UNKNOWN'">UNKNOWN</error>;
            """,
        )
    }

    fun `test range hint arguments`() {
        doHighlightTest(
            """
            shader_type spatial;
            const float B = 1.0;
            const int I = 3;
            const bool FLAG = true;
            const vec2 V = vec2(0.0, 1.0);
            const float S = sin(1.0);
            uniform float u;
            #define HIGH 2.0
            #define RANGE(hi) hint_range(0.0, hi)
            uniform float a1 : hint_range(0.0, 2.0 * PI);
            uniform float a2 : hint_range(0.0, PI);
            uniform float a3 : hint_range((0.0), (B), 0.1);
            uniform float a4 : hint_range(-1.0, float(3));
            uniform float a5 : hint_range(0u, B * 2.0);
            uniform float a6 : hint_range(0.0, HIGH);
            uniform float a7 : RANGE(1.0);
            uniform int a8 : hint_range(0, 1 << 4);
            uniform int a9 : hint_range(0, I);
            uniform float b1 : hint_range(<error descr="Expected a valid numeric expression.">true</error>, 1.0);
            uniform float b2 : hint_range(0.0, <error descr="Expected a valid numeric expression after ','.">2.0 == 1.0</error>);
            uniform float b3 : hint_range(0.0, 1.0, <error descr="Expected a valid numeric expression after ','.">1.0 < 2.0</error>);
            uniform float b4 : hint_range(0.0, <error descr="Expected a valid numeric expression after ','.">vec2(1.0)</error>);
            uniform float b5 : hint_range(0.0, <error descr="Expected a valid numeric expression after ','.">FLAG</error>);
            uniform float b6 : hint_range(<error descr="Expected a valid numeric expression.">-B</error>, B);
            uniform float b7 : hint_range(0.0, <error descr="Expected a valid numeric expression after ','.">V.y</error>);
            uniform float b8 : hint_range(<error descr="Expected a valid numeric expression.">sin(0.0)</error>, 1.0);
            uniform float b9 : hint_range(0.0, <error descr="Expected a valid numeric expression after ','.">S</error>);
            uniform float c1 : hint_range(<error descr="Expected a valid numeric expression.">u</error>, 1.0);
            uniform float c2 : hint_range(0.0, <error descr="Expected a valid numeric expression after ','.">float(I)</error>);
            uniform float c3 : hint_range(0.0, <error descr="Expected a valid numeric expression after ','.">true ? 1.0 : 2.0</error>);
            uniform float c4 : <error descr="Expected a valid numeric expression after ','.">RANGE(true)</error>;
            """,
        )
    }

    private fun doHighlightTest(code: String) {
        myFixture.configureByText("test_shader.gdshader", code.trimIndent())
        myFixture.checkHighlighting(false, false, true)
    }
}
