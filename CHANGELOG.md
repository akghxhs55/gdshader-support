# Changelog

All notable changes to this project will be documented in this file.

---

## Unreleased
- Improved error messages
- Fixed unsized array types to take their size from the initializer
- Added `hint_range` argument check
- Added varying stage check
- Added varying argument check
- Fixed built-ins such as `TIME` being accepted outside functions
- Fixed false missing semicolon errors after macros that expand to whole statements
- Fixed macros defined before an `#include` being treated as unknown after it

## 1.3.2 (2026-12-11)
- Updated to Godot 4.8
- Fixed macro line breaking

## 1.3.1 (2026-12-07)
- Aligned while condition type check with Godot
- Added preprocessor signature validation
- Added missing return check
- Added sampler return type check
- Added uniform and varying type check
- Added switch-case validation
- Added `instance_index` check
- Added macro definition tooltip
- Fixed trailing comma validation
- Added macro supports in uniform hints (#24)
- Added suppression comments for all inspections (#24)
- Added suppression comments for syntax errors and whole files (#24)

## 1.3.0 (2026-11-27)

- Validate function calls in include files (#20)
- Aligned struct constructor call with Godot
- Aligned uniform initialization logic with Godot
- Aligned array initializers and argument checks with Godot
- Fixed struct member resolution
- Fixed constructor call symbol resolution (#21)
- Fixed null pointer exception when open macro documentation (#23)
- Generated built-in functions and variables from the Godot 4.7.2 engine source
- Added `texture_blit` shader type
- Added conditional preprocessor directive evaluation
- Aligned built-in function overload resolution with Godot
- Aligned grammar with Godot (multiple struct members, `hint_range` expressions, comma lists in `for`, line continuation)
- Aligned render modes, stencil modes, uniform hints and file templates with Godot
- Added Godot validations for declarations, shader stages, varyings, constants and literals
- Support highlighting and inspections in unindexed files (#22)
- Support built-in preprocessor defines
- Report unresolved references as errors
- Added option to report unused top-level symbols in include files
- Report unused uniforms, varyings and structs
- Added unused symbol check suppression

## 1.2.2 (2026-11-24)

- Aligned include path resolution with Godot (#17)
- Fixed struct resolution logic (#18, #19)
- Added include reference handler
- Improved `#define` macro evaluation
- Fixed chained expression evaluation
- Fixed leading-zero integer literals evaluation
- Aligned uint and shift evaluation with Godot
- Aligned operator and assignment validation with Godot
- Fixed more minor bugs

## 1.2.1 (2026-11-17)

- Added file creation template for empty .gdshader file
- Fixed built-in resolution for files with no `shader_type` (#16)
- Fixed built-in resolution in global context
- Treated 'in' built-ins as read-only

## 1.2.0 (2026-11-14)

- Improved syntax highlighting logic and fix default colors
- Fixed struct name completion

## 1.1.3 (2026-11-13)

- Fixed color picker to handle various numeric literals
- Fixed language name conflict with JetBrains official plugin
- Changed default indentation to use tab character

## 1.1.2 (2026-10-05)

- Replaced deprecated API usages
- Fixed various bugs and improve stability

## 1.1.1 (2026-08-28)

- Fixed to parse chained assignments left to right
- Fixed type inference for constant conversion and expression chains
- Added Godot 4.6 and 4.7 builtins

## 1.1.0 (2026-08-28)

- Added internationalization for inspection settings
- Added Chinese translations
- Fixed resolution of symbols declared in included files regardless of position
- Added self-healing nesting rules on startup

## 1.0.2 (2026-06-20)

- Added configuration for indentation
- Added configuration for inspections

## 1.0.1 (2026-05-26)

- Added basic define macro support
- Removed unsupported matrix constructors
- Added sampler uniform hint completions
- Fixed color picker detection logic
- Fixed to keep processing function template completions available for exact matches

## 1.0.0 (2026-04-07)

- Added Korean, German translations
- Fixed various bugs and improved stability

## 0.8.0-beta (2026-03-24)

- Added syntax validations for various contexts
- Added spell checking support
- Added code inspection for unused variables and functions
- Added quick fix for removing unused symbols

## 0.7.0-beta (2026-02-27)

- Added commenter support
- Added formatting and code style settings
- Added uniform hint documentation support
- Added inlay parameter hints feature
- Added surround with support

## 0.6.0-beta (2026-02-07)

- Added parameter info support
- Added struct member reference and completion support
- Added structure view feature
- Added breadcrumbs support
- Added structure-aware navigation bar feature
- Added documentation feature
- Minor feature improvements

## 0.5.0-beta (2026-01-22)

- Added completion prioritization
- Added find usages feature
- Added folding support
- Added go to symbols feature
- Fixed bugs

## 0.4.0-beta (2026-01-18)

- Added color picker for color values
- Added code completion for custom variables, functions and structs
- Added refactoring support (rename symbol)
- Added line markers for processing functions

## 0.3.2-beta (2025-12-27)

- Improved code completions
- Improved grammar
- Fix bugs

## 0.3.1-beta (2025-09-23)

- Added support for Godot 4.5 (Stencil Mode)
- Added file type support for GDShader include files (.gdshaderinc)
- Improved grammar for various contexts
- Improved syntax highlighting
- Fix bugs

## 0.3.0-beta (2025-09-15)

- Added basic code completion for keywords
- Added code formatting support
- Improved grammar

## 0.2.1-beta (2025-08-01)

- Lowered minimum supported IDE version to 2023.1

## 0.2.0-beta (2025-08-01)

- Added creation of new GDShader files from templates via context (right-click) menu
- Improved syntax highlighting for GDShader files
- Improved grammar support for GDShader files

## 0.1.0-beta (2025-07-19)

- Initial release
