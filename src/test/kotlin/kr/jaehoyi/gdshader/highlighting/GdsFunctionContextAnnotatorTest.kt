package kr.jaehoyi.gdshader.highlighting

import com.intellij.testFramework.fixtures.BasePlatformTestCase

class GdsFunctionContextAnnotatorTest : BasePlatformTestCase() {
    fun `test discard`() {
        doHighlightTest(
            """
            shader_type particles;
            void helper() { <error descr="Use of 'discard' is not supported for the 'particles' shader type.">discard;</error> }
            void process() {}
            """,
        )
        doHighlightTest(
            """
            shader_type spatial;
            void inner() { <error descr="'discard' cannot be used here, because 'inner' is called by the 'vertex' processor function (which is not allowed).">discard;</error> }
            void outer() { inner(); }
            void unused() { discard; }
            void vertex() { outer(); }
            void fragment() { unused(); discard; }
            """,
        )
    }

    fun `test fragment-only functions`() {
        doHighlightTest(
            """
            shader_type spatial;
            float deriv(float x) { return <error descr="'dFdx' cannot be used here, because 'deriv' is called by the 'vertex' processor function (which is not allowed).">dFdx</error>(x); }
            void vertex() {
                float a = deriv(1.0);
                float b = <error descr="'fwidth' cannot be used within the 'vertex' processor function.">fwidth</error>(1.0);
            }
            void fragment() { float c = dFdx(UV.x) + deriv(1.0); }
            """,
        )
        doHighlightTest(
            """
            shader_type particles;
            void process() { float d = <error descr="Built-in function 'dFdx' is not supported for the 'particles' shader type.">dFdx</error>(1.0); }
            """,
        )
        doHighlightTest(
            """
            shader_type sky;
            void sky() { float d = dFdx(SKY_COORDS.x); }
            """,
        )
    }

    fun `test textureGather component`() {
        doHighlightTest(
            """
            shader_type spatial;
            uniform sampler2D tex;
            const int C = 2;
            void fragment() {
                int n = 1;
                vec4 a = textureGather(tex, UV, C);
                vec4 b = textureGather(tex, UV);
                vec4 c = textureGather(tex, UV, <error descr="Expected integer constant within [0..3] range.">4</error>);
                vec4 d = textureGather(tex, UV, <error descr="Expected integer constant within [0..3] range.">n</error>);
            }
            """,
        )
    }

    fun `test varying declarations`() {
        doHighlightTest(
            """
            shader_type particles;
            <error descr="Varyings cannot be used in 'particles' shaders.">varying float v;</error>
            void process() {}
            """,
        )
        doHighlightTest(
            """
            shader_type spatial;
            varying <error descr="Invalid data type for varying.">sampler2D</error> s;
            varying <error descr="Interpolation modifier 'flat' cannot be used with boolean types.">flat</error> bool b;
            varying int <error descr="Varying with integer data type must be declared with `flat` interpolation qualifier.">i</error>;
            varying int j;
            varying flat int k;
            void vertex() { i = 1; k = 1; }
            void fragment() { j = 1; }
            """,
        )
    }

    fun `test varying assignments`() {
        doHighlightTest(
            """
            shader_type spatial;
            varying float v;
            varying vec2 w;
            varying bool b;
            void helper() { <error descr="Varying may not be assigned in the 'helper' function.">v</error> = 1.0; }
            void vertex() { v = 1.0; <error descr="Varying with 'bool' data type may only be assigned in the 'fragment' function.">b</error> = true; }
            void light() { <error descr="Varying may not be assigned in the 'light' function.">w</error>.x = 1.0; float r = v; }
            """,
        )
    }

    fun `test varying used by a call in vertex before its assignment`() {
        doHighlightTest(
            """
            shader_type spatial;
            varying vec2 v;
            void vertex() { UV = sin(<error descr="'v' cannot be used within the 'vertex' processor function.">v</error>); }
            """,
        )
        doHighlightTest(
            """
            shader_type spatial;
            varying vec2 v;
            void vertex() { UV = <error descr="'v' cannot be used within the 'vertex' processor function.">v</error>; UV.x = sin(1.0); }
            """,
        )
        doHighlightTest(
            """
            shader_type spatial;
            varying vec2 v;
            void vertex() { <error descr="'v' cannot be used within the 'vertex' processor function.">v</error>.x = sin(1.0); }
            """,
        )
        doHighlightTest(
            """
            shader_type spatial;
            varying vec2 v[2];
            void vertex() { <error descr="'v' cannot be used within the 'vertex' processor function.">v</error>[0].x = 1.0; UV.x = sin(1.0); }
            """,
        )
        doHighlightTest(
            """
            shader_type spatial;
            varying vec2 v;
            void fragment() { v = vec2(1.0); }
            void vertex() { UV = sin(<error descr="'v' cannot be used within the 'vertex' processor function.">v</error>); }
            """,
        )
        doHighlightTest(
            """
            shader_type spatial;
            varying vec2 v;
            vec2 h() { return <error descr="'v' cannot be used here, because 'h' is called by the 'vertex' processor function (which is not allowed).">v</error>; }
            vec2 g() { return h(); }
            void vertex() { UV = g(); }
            """,
        )
    }

    fun `test varying that Godot accepts in vertex`() {
        doHighlightTest(
            """
            shader_type spatial;
            varying vec2 v;
            void vertex() { UV = v; }
            """,
        )
        doHighlightTest(
            """
            shader_type spatial;
            varying vec2 v;
            float g() { return 1.0; }
            void vertex() { UV.x = g(); UV = v; }
            """,
        )
        doHighlightTest(
            """
            shader_type spatial;
            varying vec2 v;
            void vertex() { UV = vec2(v.x, 1.0); }
            """,
        )
        doHighlightTest(
            """
            shader_type spatial;
            varying vec2 v;
            struct S { vec2 a; };
            void vertex() { S s = S(v); UV = s.a; }
            """,
        )
        doHighlightTest(
            """
            shader_type spatial;
            varying vec2 v;
            void vertex() { v = sin(v); }
            """,
        )
        doHighlightTest(
            """
            shader_type spatial;
            varying vec2 v;
            void vertex() { v.x = 1.0; UV.x = sin(1.0); }
            """,
        )
        doHighlightTest(
            """
            shader_type spatial;
            varying float v;
            void vertex() { v++; UV.x = sin(1.0); }
            """,
        )
        doHighlightTest(
            """
            shader_type spatial;
            varying mat3 v;
            void vertex() { v[0] = sin(vec3(1.0)); }
            """,
        )
        doHighlightTest(
            """
            shader_type spatial;
            varying vec2 a;
            varying vec2 b;
            vec2 g() { return a + b; }
            void vertex() { a = vec2(1.0); UV = sin(b) + g(); }
            """,
        )
        doHighlightTest(
            """
            shader_type spatial;
            varying vec2 v;
            vec2 g(vec2 x) { return x; }
            vec2 g(float x) { return v; }
            void vertex() { UV = g(vec2(1.0)); }
            """,
        )
    }

    fun `test varying assigned through a macro is not reported`() {
        doHighlightTest(
            """
            shader_type spatial;
            varying vec2 v;
            #define INIT v = vec2(1.0)
            void vertex() { INIT; UV = sin(v); }
            """,
        )
        doHighlightTest(
            """
            shader_type spatial;
            varying vec2 v;
            #define SET(x) x = vec2(1.0)
            void vertex() { SET(v); UV = sin(v); }
            """,
        )
    }

    fun `test varying reassigned in another stage`() {
        doHighlightTest(
            """
            shader_type spatial;
            varying vec2 v;
            void vertex() { v = vec2(1.0); }
            void fragment() { <error descr="Varyings which assigned in 'vertex' function may not be reassigned in 'fragment' or 'light'.">v</error> = vec2(0.0); }
            """,
        )
        doHighlightTest(
            """
            shader_type spatial;
            varying vec2 v;
            void vertex() { v = vec2(1.0); }
            void fragment() { <error descr="Varyings which assigned in 'vertex' function may not be reassigned in 'fragment' or 'light'.">v</error> *= 2.0; <error descr="Varyings which assigned in 'vertex' function may not be reassigned in 'fragment' or 'light'.">v</error>.x = 0.0; }
            """,
        )
        doHighlightTest(
            """
            shader_type spatial;
            varying float v;
            void vertex() { v = 1.0; }
            void fragment() { <error descr="Varyings which assigned in 'vertex' function may not be reassigned in 'fragment' or 'light'.">v</error>++; }
            """,
        )
        doHighlightTest(
            """
            shader_type spatial;
            varying vec2 v;
            void fragment() { v = vec2(1.0); }
            void vertex() { <error descr="Varyings which assigned in 'fragment' function may not be reassigned in 'vertex' or 'light'.">v</error> = vec2(1.0); }
            """,
        )
        doHighlightTest(
            """
            shader_type spatial;
            varying vec2 v;
            #if CURRENT_RENDERER == RENDERER_MOBILE
            void vertex() { v = vec2(1.0); }
            #else
            void fragment() { v = vec2(1.0); }
            #endif
            """,
        )
    }

    fun `test boolean varying read before its assignment`() {
        doHighlightTest(
            """
            shader_type spatial;
            varying bool v;
            void fragment() { ALPHA = <error descr="Varying 'v' must be assigned in the 'fragment' function first.">v</error> ? 1.0 : 0.0; }
            """,
        )
        doHighlightTest(
            """
            shader_type spatial;
            varying bool v;
            void vertex() { UV.x = <error descr="Varying with 'bool' data type may only be used in the 'fragment' function.">v</error> ? 1.0 : 0.0; }
            """,
        )
        doHighlightTest(
            """
            shader_type spatial;
            varying bool v;
            void fragment() { v = true; ALPHA = v ? 1.0 : 0.0; }
            """,
        )
    }

    fun `test varying passed to an out parameter`() {
        doHighlightTest(
            """
            shader_type spatial;
            varying vec2 v;
            void go(out vec2 o) { o = vec2(1.0); }
            void gio(inout vec2 o) { o = vec2(1.0); }
            void gi(vec2 o) {}
            void helper() { go(<error descr="Varying 'v' cannot be passed for the 'out' parameter in that context.">v</error>); }
            void fragment() { go(<error descr="Varying 'v' cannot be passed for the 'out' parameter in that context.">v</error>); gio((<error descr="Varying 'v' cannot be passed for the 'inout' parameter in that context.">v</error>)); }
            """,
        )
        doHighlightTest(
            """
            shader_type spatial;
            varying vec2 v;
            void go(out vec2 o) { o = vec2(1.0); }
            void gio(inout vec2 o) { o = vec2(1.0); }
            void gi(vec2 o) {}
            void vertex() { v = vec2(1.0); go(v); gio(v); }
            void helper() { go(<error descr="Varying 'v' cannot be passed for the 'out' parameter in that context.">v</error>); }
            void fragment() { go(<error descr="Varying 'v' cannot be passed for the 'out' parameter in that context.">v</error>); }
            void light() { gio(<error descr="Varying 'v' cannot be passed for the 'inout' parameter in that context.">v</error>); }
            """,
        )
        doHighlightTest(
            """
            shader_type spatial;
            varying vec2 v;
            void go(out vec2 o) { o = vec2(1.0); }
            void gio(inout vec2 o) { o = vec2(1.0); }
            void gi(vec2 o) {}
            void fragment() { v = vec2(1.0); go(v); gio(v); }
            void light() { go(<error descr="Varying 'v' cannot be passed for the 'out' parameter in that context.">v</error>); }
            """,
        )
        doHighlightTest(
            """
            shader_type canvas_item;
            varying vec2 v;
            void go(out vec2 o) { o = vec2(1.0); }
            void gio(inout vec2 o) { o = vec2(1.0); }
            void gi(vec2 o) {}
            void fragment() { go(<error descr="Varying 'v' cannot be passed for the 'out' parameter in that context.">v</error>); }
            """,
        )
        doHighlightTest(
            """
            shader_type spatial;
            varying vec2 v[2];
            void go(out vec2 o) { o = vec2(1.0); }
            void all_of(out vec2 o[2]) { o[0] = vec2(1.0); }
            void fragment() { go(<error descr="Varying 'v' cannot be passed for the 'out' parameter in that context.">v</error>[0]); all_of(<error descr="Varying 'v' cannot be passed for the 'out' parameter in that context.">v</error>); }
            """,
        )
        doHighlightTest(
            """
            shader_type spatial;
            varying vec2 v;
            varying float w;
            void over(vec2 a) {}
            void over(out float a) { a = 1.0; }
            void fragment() { over(v); over(<error descr="Varying 'w' cannot be passed for the 'out' parameter in that context.">w</error>); }
            """,
        )
    }

    fun `test varying passed to an in parameter`() {
        doHighlightTest(
            """
            shader_type spatial;
            varying vec2 v;
            void go(out vec2 o) { o = vec2(1.0); }
            void gio(inout vec2 o) { o = vec2(1.0); }
            void gi(vec2 o) {}
            void fragment() { v = vec2(1.0); gi(v); }
            void helper() { gi(<error descr="Varying 'v' cannot be passed for the 'in' parameter in that context.">v</error>); gi(v + 1.0); }
            void light() { gi(v); }
            """,
        )
        doHighlightTest(
            """
            shader_type spatial;
            varying vec2 v;
            void go(out vec2 o) { o = vec2(1.0); }
            void gio(inout vec2 o) { o = vec2(1.0); }
            void gi(vec2 o) {}
            void vertex() { v = vec2(1.0); gi(v); }
            void helper() { gi(v); }
            void fragment() { gi(v); }
            """,
        )
    }

    fun `test varying passed to a builtin out parameter`() {
        doHighlightTest(
            """
            shader_type spatial;
            varying vec2 v;
            void vertex() { v = modf(vec2(1.5), <error descr="Varyings cannot be passed for the 'out' parameter.">v</error>); }
            void fragment() { vec2 x = modf(v, <error descr="Varyings cannot be passed for the 'out' parameter.">v</error>); x.x = modf(1.5, v.x); }
            """,
        )
    }

    fun `test varying argument that Godot accepts`() {
        doHighlightTest(
            """
            shader_type spatial;
            varying vec2 v;
            void one(out float o) { o = 1.0; }
            void fragment() { one(v.x); }
            """,
        )
        doHighlightTest(
            """
            shader_type spatial;
            varying vec2 v;
            void go(out vec2 o) { o = vec2(1.0); }
            void gio(inout vec2 o) { o = vec2(1.0); }
            void gi(vec2 o) {}
            #if CURRENT_RENDERER == RENDERER_MOBILE
            void vertex() { v = vec2(1.0); }
            #else
            void fragment() { v = vec2(1.0); go(v); }
            #endif
            """,
        )
        doHighlightTest(
            """
            shader_type spatial;
            varying vec2 v;
            void go(out vec2 o) { o = vec2(1.0); }
            void gio(inout vec2 o) { o = vec2(1.0); }
            void gi(vec2 o) {}
            #define ASSIGN(x) x = vec2(1.0)
            void fragment() { ASSIGN(v); go(v); }
            """,
        )
    }

    private fun doHighlightTest(code: String) {
        myFixture.configureByText("test_shader.gdshader", code.trimIndent())
        myFixture.checkHighlighting(false, false, true)
    }
}
