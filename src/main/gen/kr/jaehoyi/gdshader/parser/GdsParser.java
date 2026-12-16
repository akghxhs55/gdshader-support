// This is a generated file. Not intended for manual editing.
package kr.jaehoyi.gdshader.parser;

import com.intellij.lang.PsiBuilder;
import com.intellij.lang.PsiBuilder.Marker;
import static kr.jaehoyi.gdshader.psi.GdsTypes.*;
import static kr.jaehoyi.gdshader.parser.GdsParserUtil.*;
import com.intellij.psi.tree.IElementType;
import com.intellij.lang.ASTNode;
import com.intellij.psi.tree.TokenSet;
import com.intellij.lang.PsiParser;
import com.intellij.lang.LightPsiParser;

@SuppressWarnings({"SimplifiableIfStatement", "UnusedAssignment"})
public class GdsParser implements PsiParser, LightPsiParser {

  public ASTNode parse(IElementType t, PsiBuilder b) {
    parseLight(t, b);
    return b.getTreeBuilt();
  }

  public void parseLight(IElementType t, PsiBuilder b) {
    boolean r;
    b = adapt_builder_(t, b, this, null);
    Marker m = enter_section_(b, 0, _COLLAPSE_, null);
    r = parse_root_(t, b);
    exit_section_(b, 0, m, t, r, true, TRUE_CONDITION);
  }

  protected boolean parse_root_(IElementType t, PsiBuilder b) {
    return parse_root_(t, b, 0);
  }

  static boolean parse_root_(IElementType t, PsiBuilder b, int l) {
    return gdShaderFile(b, l + 1);
  }

  /* ********************************************************** */
  // multiplicative_expr ((OP_ADD | OP_SUB) multiplicative_expr)*
  public static boolean additive_expr(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "additive_expr")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, ADDITIVE_EXPR, "<expression>");
    r = multiplicative_expr(b, l + 1);
    r = r && additive_expr_1(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  // ((OP_ADD | OP_SUB) multiplicative_expr)*
  private static boolean additive_expr_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "additive_expr_1")) return false;
    while (true) {
      int c = current_position_(b);
      if (!additive_expr_1_0(b, l + 1)) break;
      if (!empty_element_parsed_guard_(b, "additive_expr_1", c)) break;
    }
    return true;
  }

  // (OP_ADD | OP_SUB) multiplicative_expr
  private static boolean additive_expr_1_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "additive_expr_1_0")) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = additive_expr_1_0_0(b, l + 1);
    r = r && multiplicative_expr(b, l + 1);
    exit_section_(b, m, null, r);
    return r;
  }

  // OP_ADD | OP_SUB
  private static boolean additive_expr_1_0_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "additive_expr_1_0_0")) return false;
    boolean r;
    r = consumeTokenFast(b, OP_ADD);
    if (!r) r = consumeTokenFast(b, OP_SUB);
    return r;
  }

  /* ********************************************************** */
  // [ initializer (COMMA initializer)* ]
  public static boolean argument_list(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "argument_list")) return false;
    Marker m = enter_section_(b, l, _NONE_, ARGUMENT_LIST, "<argument list>");
    argument_list_0(b, l + 1);
    exit_section_(b, l, m, true, false, null);
    return true;
  }

  // initializer (COMMA initializer)*
  private static boolean argument_list_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "argument_list_0")) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_);
    r = initializer(b, l + 1);
    p = r; // pin = 1
    r = r && argument_list_0_1(b, l + 1);
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  // (COMMA initializer)*
  private static boolean argument_list_0_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "argument_list_0_1")) return false;
    while (true) {
      int c = current_position_(b);
      if (!argument_list_0_1_0(b, l + 1)) break;
      if (!empty_element_parsed_guard_(b, "argument_list_0_1", c)) break;
    }
    return true;
  }

  // COMMA initializer
  private static boolean argument_list_0_1_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "argument_list_0_1_0")) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_);
    r = consumeToken(b, COMMA);
    p = r; // pin = 1
    r = r && initializer(b, l + 1);
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  /* ********************************************************** */
  // BRACKET_OPEN expression? BRACKET_CLOSE
  public static boolean array_size(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "array_size")) return false;
    if (!nextTokenIs(b, BRACKET_OPEN)) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = consumeToken(b, BRACKET_OPEN);
    r = r && array_size_1(b, l + 1);
    r = r && consumeToken(b, BRACKET_CLOSE);
    exit_section_(b, m, ARRAY_SIZE, r);
    return r;
  }

  // expression?
  private static boolean array_size_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "array_size_1")) return false;
    expression(b, l + 1);
    return true;
  }

  /* ********************************************************** */
  // conditional_expr (assignment_operator conditional_expr)*
  public static boolean assign_expr(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "assign_expr")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, ASSIGN_EXPR, "<expression>");
    r = conditional_expr(b, l + 1);
    r = r && assign_expr_1(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  // (assignment_operator conditional_expr)*
  private static boolean assign_expr_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "assign_expr_1")) return false;
    while (true) {
      int c = current_position_(b);
      if (!assign_expr_1_0(b, l + 1)) break;
      if (!empty_element_parsed_guard_(b, "assign_expr_1", c)) break;
    }
    return true;
  }

  // assignment_operator conditional_expr
  private static boolean assign_expr_1_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "assign_expr_1_0")) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = assignment_operator(b, l + 1);
    r = r && conditional_expr(b, l + 1);
    exit_section_(b, m, null, r);
    return r;
  }

  /* ********************************************************** */
  // OP_ASSIGN | OP_ASSIGN_ADD | OP_ASSIGN_SUB | OP_ASSIGN_MUL | OP_ASSIGN_DIV 
  //                         | OP_ASSIGN_MOD | OP_ASSIGN_SHIFT_LEFT | OP_ASSIGN_SHIFT_RIGHT | OP_ASSIGN_BIT_AND
  //                         | OP_ASSIGN_BIT_OR | OP_ASSIGN_BIT_XOR
  public static boolean assignment_operator(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "assignment_operator")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, ASSIGNMENT_OPERATOR, "<assignment operator>");
    r = consumeTokenFast(b, OP_ASSIGN);
    if (!r) r = consumeTokenFast(b, OP_ASSIGN_ADD);
    if (!r) r = consumeTokenFast(b, OP_ASSIGN_SUB);
    if (!r) r = consumeTokenFast(b, OP_ASSIGN_MUL);
    if (!r) r = consumeTokenFast(b, OP_ASSIGN_DIV);
    if (!r) r = consumeTokenFast(b, OP_ASSIGN_MOD);
    if (!r) r = consumeTokenFast(b, OP_ASSIGN_SHIFT_LEFT);
    if (!r) r = consumeTokenFast(b, OP_ASSIGN_SHIFT_RIGHT);
    if (!r) r = consumeTokenFast(b, OP_ASSIGN_BIT_AND);
    if (!r) r = consumeTokenFast(b, OP_ASSIGN_BIT_OR);
    if (!r) r = consumeTokenFast(b, OP_ASSIGN_BIT_XOR);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  /* ********************************************************** */
  // equality_expr (OP_BIT_AND equality_expr)*
  public static boolean bitwise_and_expr(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "bitwise_and_expr")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, BITWISE_AND_EXPR, "<expression>");
    r = equality_expr(b, l + 1);
    r = r && bitwise_and_expr_1(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  // (OP_BIT_AND equality_expr)*
  private static boolean bitwise_and_expr_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "bitwise_and_expr_1")) return false;
    while (true) {
      int c = current_position_(b);
      if (!bitwise_and_expr_1_0(b, l + 1)) break;
      if (!empty_element_parsed_guard_(b, "bitwise_and_expr_1", c)) break;
    }
    return true;
  }

  // OP_BIT_AND equality_expr
  private static boolean bitwise_and_expr_1_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "bitwise_and_expr_1_0")) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = consumeTokenFast(b, OP_BIT_AND);
    r = r && equality_expr(b, l + 1);
    exit_section_(b, m, null, r);
    return r;
  }

  /* ********************************************************** */
  // bitwise_xor_expr (OP_BIT_OR bitwise_xor_expr)*
  public static boolean bitwise_or_expr(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "bitwise_or_expr")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, BITWISE_OR_EXPR, "<expression>");
    r = bitwise_xor_expr(b, l + 1);
    r = r && bitwise_or_expr_1(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  // (OP_BIT_OR bitwise_xor_expr)*
  private static boolean bitwise_or_expr_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "bitwise_or_expr_1")) return false;
    while (true) {
      int c = current_position_(b);
      if (!bitwise_or_expr_1_0(b, l + 1)) break;
      if (!empty_element_parsed_guard_(b, "bitwise_or_expr_1", c)) break;
    }
    return true;
  }

  // OP_BIT_OR bitwise_xor_expr
  private static boolean bitwise_or_expr_1_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "bitwise_or_expr_1_0")) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = consumeTokenFast(b, OP_BIT_OR);
    r = r && bitwise_xor_expr(b, l + 1);
    exit_section_(b, m, null, r);
    return r;
  }

  /* ********************************************************** */
  // bitwise_and_expr (OP_BIT_XOR bitwise_and_expr)*
  public static boolean bitwise_xor_expr(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "bitwise_xor_expr")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, BITWISE_XOR_EXPR, "<expression>");
    r = bitwise_and_expr(b, l + 1);
    r = r && bitwise_xor_expr_1(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  // (OP_BIT_XOR bitwise_and_expr)*
  private static boolean bitwise_xor_expr_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "bitwise_xor_expr_1")) return false;
    while (true) {
      int c = current_position_(b);
      if (!bitwise_xor_expr_1_0(b, l + 1)) break;
      if (!empty_element_parsed_guard_(b, "bitwise_xor_expr_1", c)) break;
    }
    return true;
  }

  // OP_BIT_XOR bitwise_and_expr
  private static boolean bitwise_xor_expr_1_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "bitwise_xor_expr_1_0")) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = consumeTokenFast(b, OP_BIT_XOR);
    r = r && bitwise_and_expr(b, l + 1);
    exit_section_(b, m, null, r);
    return r;
  }

  /* ********************************************************** */
  // CURLY_BRACKET_OPEN block_body CURLY_BRACKET_CLOSE
  public static boolean block(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "block")) return false;
    if (!nextTokenIs(b, CURLY_BRACKET_OPEN)) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_, BLOCK, null);
    r = consumeToken(b, CURLY_BRACKET_OPEN);
    p = r; // pin = 1
    r = r && report_error_(b, block_body(b, l + 1));
    r = p && consumeToken(b, CURLY_BRACKET_CLOSE) && r;
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  /* ********************************************************** */
  // statement_item*
  public static boolean block_body(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "block_body")) return false;
    Marker m = enter_section_(b, l, _NONE_, BLOCK_BODY, "<block body>");
    while (true) {
      int c = current_position_(b);
      if (!statement_item(b, l + 1)) break;
      if (!empty_element_parsed_guard_(b, "block_body", c)) break;
    }
    exit_section_(b, l, m, true, false, GdsParser::block_body_recover);
    return true;
  }

  /* ********************************************************** */
  // !(CURLY_BRACKET_CLOSE)
  static boolean block_body_recover(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "block_body_recover")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NOT_);
    r = !consumeToken(b, CURLY_BRACKET_CLOSE);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  /* ********************************************************** */
  // statement_item*
  public static boolean case_body(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "case_body")) return false;
    Marker m = enter_section_(b, l, _NONE_, CASE_BODY, "<case body>");
    while (true) {
      int c = current_position_(b);
      if (!statement_item(b, l + 1)) break;
      if (!empty_element_parsed_guard_(b, "case_body", c)) break;
    }
    exit_section_(b, l, m, true, false, null);
    return true;
  }

  /* ********************************************************** */
  // CF_CASE expression <<expect COLON "Expected a ':'.">> case_body | CF_DEFAULT <<expect COLON "Expected a ':'.">> case_body
  public static boolean case_clause(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "case_clause")) return false;
    if (!nextTokenIs(b, "<case clause>", CF_CASE, CF_DEFAULT)) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, CASE_CLAUSE, "<case clause>");
    r = case_clause_0(b, l + 1);
    if (!r) r = case_clause_1(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  // CF_CASE expression <<expect COLON "Expected a ':'.">> case_body
  private static boolean case_clause_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "case_clause_0")) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_);
    r = consumeToken(b, CF_CASE);
    p = r; // pin = 1
    r = r && report_error_(b, expression(b, l + 1));
    r = p && report_error_(b, expect(b, l + 1, COLON_parser_, "Expected a ':'.")) && r;
    r = p && case_body(b, l + 1) && r;
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  // CF_DEFAULT <<expect COLON "Expected a ':'.">> case_body
  private static boolean case_clause_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "case_clause_1")) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_);
    r = consumeToken(b, CF_DEFAULT);
    p = r; // pin = 1
    r = r && report_error_(b, expect(b, l + 1, COLON_parser_, "Expected a ':'."));
    r = p && case_body(b, l + 1) && r;
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  /* ********************************************************** */
  // logic_or_expr (QUESTION expression COLON expression)?
  public static boolean conditional_expr(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "conditional_expr")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, CONDITIONAL_EXPR, "<expression>");
    r = logic_or_expr(b, l + 1);
    r = r && conditional_expr_1(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  // (QUESTION expression COLON expression)?
  private static boolean conditional_expr_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "conditional_expr_1")) return false;
    conditional_expr_1_0(b, l + 1);
    return true;
  }

  // QUESTION expression COLON expression
  private static boolean conditional_expr_1_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "conditional_expr_1_0")) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = consumeTokenFast(b, QUESTION);
    r = r && expression(b, l + 1);
    r = r && consumeToken(b, COLON);
    r = r && expression(b, l + 1);
    exit_section_(b, m, null, r);
    return r;
  }

  /* ********************************************************** */
  // CONST precision? <<expectNext type "Expected data type.">> type array_size? <<expectNext IDENTIFIER "Expected an identifier or '[' after type.">> constant_declarator_list
  // 						 <<expect SEMICOLON "Expected a ',' or ';'.">>
  public static boolean constant_declaration(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "constant_declaration")) return false;
    if (!nextTokenIs(b, CONST)) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_, CONSTANT_DECLARATION, null);
    r = consumeToken(b, CONST);
    p = r; // pin = 1
    r = r && report_error_(b, constant_declaration_1(b, l + 1));
    r = p && report_error_(b, expectNext(b, l + 1, GdsParser::type, "Expected data type.")) && r;
    r = p && report_error_(b, type(b, l + 1)) && r;
    r = p && report_error_(b, constant_declaration_4(b, l + 1)) && r;
    r = p && report_error_(b, expectNext(b, l + 1, IDENTIFIER_parser_, "Expected an identifier or '[' after type.")) && r;
    r = p && report_error_(b, constant_declarator_list(b, l + 1)) && r;
    r = p && expect(b, l + 1, SEMICOLON_parser_, "Expected a ',' or ';'.") && r;
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  // precision?
  private static boolean constant_declaration_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "constant_declaration_1")) return false;
    precision(b, l + 1);
    return true;
  }

  // array_size?
  private static boolean constant_declaration_4(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "constant_declaration_4")) return false;
    array_size(b, l + 1);
    return true;
  }

  /* ********************************************************** */
  // variable_name_decl array_size? <<expect OP_ASSIGN "Expected initialization of constant.">> precision? initializer
  public static boolean constant_declarator(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "constant_declarator")) return false;
    if (!nextTokenIs(b, IDENTIFIER)) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_, CONSTANT_DECLARATOR, null);
    r = variable_name_decl(b, l + 1);
    p = r; // pin = 1
    r = r && report_error_(b, constant_declarator_1(b, l + 1));
    r = p && report_error_(b, expect(b, l + 1, OP_ASSIGN_parser_, "Expected initialization of constant.")) && r;
    r = p && report_error_(b, constant_declarator_3(b, l + 1)) && r;
    r = p && initializer(b, l + 1) && r;
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  // array_size?
  private static boolean constant_declarator_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "constant_declarator_1")) return false;
    array_size(b, l + 1);
    return true;
  }

  // precision?
  private static boolean constant_declarator_3(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "constant_declarator_3")) return false;
    precision(b, l + 1);
    return true;
  }

  /* ********************************************************** */
  // constant_declarator (COMMA constant_declarator)*
  public static boolean constant_declarator_list(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "constant_declarator_list")) return false;
    if (!nextTokenIs(b, IDENTIFIER)) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_, CONSTANT_DECLARATOR_LIST, null);
    r = constant_declarator(b, l + 1);
    p = r; // pin = 1
    r = r && constant_declarator_list_1(b, l + 1);
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  // (COMMA constant_declarator)*
  private static boolean constant_declarator_list_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "constant_declarator_list_1")) return false;
    while (true) {
      int c = current_position_(b);
      if (!constant_declarator_list_1_0(b, l + 1)) break;
      if (!empty_element_parsed_guard_(b, "constant_declarator_list_1", c)) break;
    }
    return true;
  }

  // COMMA constant_declarator
  private static boolean constant_declarator_list_1_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "constant_declarator_list_1_0")) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_);
    r = consumeToken(b, COMMA);
    p = r; // pin = 1
    r = r && constant_declarator(b, l + 1);
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  /* ********************************************************** */
  // if_statement
  // 					| for_statement
  // 					| while_statement
  // 					| do_while_statement
  // 					| switch_statement
  public static boolean control_statement(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "control_statement")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, CONTROL_STATEMENT, "<control statement>");
    r = if_statement(b, l + 1);
    if (!r) r = for_statement(b, l + 1);
    if (!r) r = while_statement(b, l + 1);
    if (!r) r = do_while_statement(b, l + 1);
    if (!r) r = switch_statement(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  /* ********************************************************** */
  // CF_DO statement_body <<expect CF_WHILE "Expected a 'while' after 'do'.">> <<expect PARENTHESIS_OPEN "Expected a '(' after 'while'.">> expression
  // 					   <<expect PARENTHESIS_CLOSE "Expected a ')'.">> <<expect SEMICOLON "Expected a ';'.">>
  public static boolean do_while_statement(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "do_while_statement")) return false;
    if (!nextTokenIs(b, CF_DO)) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_, DO_WHILE_STATEMENT, null);
    r = consumeToken(b, CF_DO);
    p = r; // pin = 1
    r = r && report_error_(b, statement_body(b, l + 1));
    r = p && report_error_(b, expect(b, l + 1, CF_WHILE_parser_, "Expected a 'while' after 'do'.")) && r;
    r = p && report_error_(b, expect(b, l + 1, PARENTHESIS_OPEN_parser_, "Expected a '(' after 'while'.")) && r;
    r = p && report_error_(b, expression(b, l + 1)) && r;
    r = p && report_error_(b, expect(b, l + 1, PARENTHESIS_CLOSE_parser_, "Expected a ')'.")) && r;
    r = p && expect(b, l + 1, SEMICOLON_parser_, "Expected a ';'.") && r;
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  /* ********************************************************** */
  // CF_ELSE (if_statement | statement_body)
  public static boolean else_clause(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "else_clause")) return false;
    if (!nextTokenIs(b, CF_ELSE)) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_, ELSE_CLAUSE, null);
    r = consumeToken(b, CF_ELSE);
    p = r; // pin = 1
    r = r && else_clause_1(b, l + 1);
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  // if_statement | statement_body
  private static boolean else_clause_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "else_clause_1")) return false;
    boolean r;
    r = if_statement(b, l + 1);
    if (!r) r = statement_body(b, l + 1);
    return r;
  }

  /* ********************************************************** */
  // HINT_ENUM <<expect PARENTHESIS_OPEN "Expected a '(' after 'hint_enum'.">> enum_hint_value (COMMA enum_hint_value)* <<expect PARENTHESIS_CLOSE "Expected a ')'.">>
  public static boolean enum_hint(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "enum_hint")) return false;
    if (!nextTokenIs(b, HINT_ENUM)) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_, ENUM_HINT, null);
    r = consumeToken(b, HINT_ENUM);
    p = r; // pin = 1
    r = r && report_error_(b, expect(b, l + 1, PARENTHESIS_OPEN_parser_, "Expected a '(' after 'hint_enum'."));
    r = p && report_error_(b, enum_hint_value(b, l + 1)) && r;
    r = p && report_error_(b, enum_hint_3(b, l + 1)) && r;
    r = p && expect(b, l + 1, PARENTHESIS_CLOSE_parser_, "Expected a ')'.") && r;
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  // (COMMA enum_hint_value)*
  private static boolean enum_hint_3(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "enum_hint_3")) return false;
    while (true) {
      int c = current_position_(b);
      if (!enum_hint_3_0(b, l + 1)) break;
      if (!empty_element_parsed_guard_(b, "enum_hint_3", c)) break;
    }
    return true;
  }

  // COMMA enum_hint_value
  private static boolean enum_hint_3_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "enum_hint_3_0")) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_);
    r = consumeToken(b, COMMA);
    p = r; // pin = 1
    r = r && enum_hint_value(b, l + 1);
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  /* ********************************************************** */
  // STRING_CONSTANT | macro_invocation
  static boolean enum_hint_value(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "enum_hint_value")) return false;
    boolean r;
    r = consumeToken(b, STRING_CONSTANT);
    if (!r) r = macro_invocation(b, l + 1);
    return r;
  }

  /* ********************************************************** */
  // relational_expr ((OP_EQUAL | OP_NOT_EQUAL) relational_expr)*
  public static boolean equality_expr(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "equality_expr")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, EQUALITY_EXPR, "<expression>");
    r = relational_expr(b, l + 1);
    r = r && equality_expr_1(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  // ((OP_EQUAL | OP_NOT_EQUAL) relational_expr)*
  private static boolean equality_expr_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "equality_expr_1")) return false;
    while (true) {
      int c = current_position_(b);
      if (!equality_expr_1_0(b, l + 1)) break;
      if (!empty_element_parsed_guard_(b, "equality_expr_1", c)) break;
    }
    return true;
  }

  // (OP_EQUAL | OP_NOT_EQUAL) relational_expr
  private static boolean equality_expr_1_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "equality_expr_1_0")) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = equality_expr_1_0_0(b, l + 1);
    r = r && relational_expr(b, l + 1);
    exit_section_(b, m, null, r);
    return r;
  }

  // OP_EQUAL | OP_NOT_EQUAL
  private static boolean equality_expr_1_0_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "equality_expr_1_0_0")) return false;
    boolean r;
    r = consumeTokenFast(b, OP_EQUAL);
    if (!r) r = consumeTokenFast(b, OP_NOT_EQUAL);
    return r;
  }

  /* ********************************************************** */
  // assign_expr
  public static boolean expression(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "expression")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, EXPRESSION, "<expression>");
    r = assign_expr(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  /* ********************************************************** */
  // !CURLY_BRACKET_OPEN expression <<expect SEMICOLON "Expected a ';'.">>
  public static boolean expression_statement(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "expression_statement")) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_, EXPRESSION_STATEMENT, "<expression statement>");
    r = expression_statement_0(b, l + 1);
    r = r && expression(b, l + 1);
    p = r; // pin = 2
    r = r && expect(b, l + 1, SEMICOLON_parser_, "Expected a ';'.");
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  // !CURLY_BRACKET_OPEN
  private static boolean expression_statement_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "expression_statement_0")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NOT_);
    r = !consumeToken(b, CURLY_BRACKET_OPEN);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  /* ********************************************************** */
  // expression (COMMA expression)*
  public static boolean for_condition(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "for_condition")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, FOR_CONDITION, "<for condition>");
    r = expression(b, l + 1);
    r = r && for_condition_1(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  // (COMMA expression)*
  private static boolean for_condition_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "for_condition_1")) return false;
    while (true) {
      int c = current_position_(b);
      if (!for_condition_1_0(b, l + 1)) break;
      if (!empty_element_parsed_guard_(b, "for_condition_1", c)) break;
    }
    return true;
  }

  // COMMA expression
  private static boolean for_condition_1_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "for_condition_1_0")) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = consumeToken(b, COMMA);
    r = r && expression(b, l + 1);
    exit_section_(b, m, null, r);
    return r;
  }

  /* ********************************************************** */
  // CONST? precision? type local_variable_declarator_list
  public static boolean for_init(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "for_init")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, FOR_INIT, "<for init>");
    r = for_init_0(b, l + 1);
    r = r && for_init_1(b, l + 1);
    r = r && type(b, l + 1);
    r = r && local_variable_declarator_list(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  // CONST?
  private static boolean for_init_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "for_init_0")) return false;
    consumeToken(b, CONST);
    return true;
  }

  // precision?
  private static boolean for_init_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "for_init_1")) return false;
    precision(b, l + 1);
    return true;
  }

  /* ********************************************************** */
  // expression (COMMA expression)*
  public static boolean for_iteration(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "for_iteration")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, FOR_ITERATION, "<for iteration>");
    r = expression(b, l + 1);
    r = r && for_iteration_1(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  // (COMMA expression)*
  private static boolean for_iteration_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "for_iteration_1")) return false;
    while (true) {
      int c = current_position_(b);
      if (!for_iteration_1_0(b, l + 1)) break;
      if (!empty_element_parsed_guard_(b, "for_iteration_1", c)) break;
    }
    return true;
  }

  // COMMA expression
  private static boolean for_iteration_1_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "for_iteration_1_0")) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = consumeToken(b, COMMA);
    r = r && expression(b, l + 1);
    exit_section_(b, m, null, r);
    return r;
  }

  /* ********************************************************** */
  // CF_FOR <<expect PARENTHESIS_OPEN "Expected a '(' after 'for'.">> for_init? SEMICOLON for_condition? SEMICOLON for_iteration?
  // 				  <<expect PARENTHESIS_CLOSE "Expected a ')'.">> statement_body
  public static boolean for_statement(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "for_statement")) return false;
    if (!nextTokenIs(b, CF_FOR)) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_, FOR_STATEMENT, null);
    r = consumeToken(b, CF_FOR);
    p = r; // pin = 1
    r = r && report_error_(b, expect(b, l + 1, PARENTHESIS_OPEN_parser_, "Expected a '(' after 'for'."));
    r = p && report_error_(b, for_statement_2(b, l + 1)) && r;
    r = p && report_error_(b, consumeToken(b, SEMICOLON)) && r;
    r = p && report_error_(b, for_statement_4(b, l + 1)) && r;
    r = p && report_error_(b, consumeToken(b, SEMICOLON)) && r;
    r = p && report_error_(b, for_statement_6(b, l + 1)) && r;
    r = p && report_error_(b, expect(b, l + 1, PARENTHESIS_CLOSE_parser_, "Expected a ')'.")) && r;
    r = p && statement_body(b, l + 1) && r;
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  // for_init?
  private static boolean for_statement_2(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "for_statement_2")) return false;
    for_init(b, l + 1);
    return true;
  }

  // for_condition?
  private static boolean for_statement_4(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "for_statement_4")) return false;
    for_condition(b, l + 1);
    return true;
  }

  // for_iteration?
  private static boolean for_statement_6(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "for_statement_6")) return false;
    for_iteration(b, l + 1);
    return true;
  }

  /* ********************************************************** */
  // (function_name_ref | type) array_size? PARENTHESIS_OPEN argument_list <<expect PARENTHESIS_CLOSE "Expected ',' or ')' after argument.">>
  public static boolean function_call(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "function_call")) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_, FUNCTION_CALL, "<function call>");
    r = function_call_0(b, l + 1);
    r = r && function_call_1(b, l + 1);
    r = r && consumeToken(b, PARENTHESIS_OPEN);
    p = r; // pin = PARENTHESIS_OPEN
    r = r && report_error_(b, argument_list(b, l + 1));
    r = p && expect(b, l + 1, PARENTHESIS_CLOSE_parser_, "Expected ',' or ')' after argument.") && r;
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  // function_name_ref | type
  private static boolean function_call_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "function_call_0")) return false;
    boolean r;
    r = function_name_ref(b, l + 1);
    if (!r) r = type(b, l + 1);
    return r;
  }

  // array_size?
  private static boolean function_call_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "function_call_1")) return false;
    array_size(b, l + 1);
    return true;
  }

  /* ********************************************************** */
  // function_call SEMICOLON
  public static boolean function_call_statement(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "function_call_statement")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, FUNCTION_CALL_STATEMENT, "<function call statement>");
    r = function_call(b, l + 1);
    r = r && consumeToken(b, SEMICOLON);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  /* ********************************************************** */
  // (precision? type array_size?) function_name_decl PARENTHESIS_OPEN parameter_list? <<expect PARENTHESIS_CLOSE "Expected a ',' or ')'.">>
  // 						 <<expectNext CURLY_BRACKET_OPEN "Expected a '{' to begin function.">> block
  public static boolean function_declaration(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "function_declaration")) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_, FUNCTION_DECLARATION, "<function declaration>");
    r = function_declaration_0(b, l + 1);
    r = r && function_name_decl(b, l + 1);
    r = r && consumeToken(b, PARENTHESIS_OPEN);
    p = r; // pin = 3
    r = r && report_error_(b, function_declaration_3(b, l + 1));
    r = p && report_error_(b, expect(b, l + 1, PARENTHESIS_CLOSE_parser_, "Expected a ',' or ')'.")) && r;
    r = p && report_error_(b, expectNext(b, l + 1, CURLY_BRACKET_OPEN_parser_, "Expected a '{' to begin function.")) && r;
    r = p && block(b, l + 1) && r;
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  // precision? type array_size?
  private static boolean function_declaration_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "function_declaration_0")) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = function_declaration_0_0(b, l + 1);
    r = r && type(b, l + 1);
    r = r && function_declaration_0_2(b, l + 1);
    exit_section_(b, m, null, r);
    return r;
  }

  // precision?
  private static boolean function_declaration_0_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "function_declaration_0_0")) return false;
    precision(b, l + 1);
    return true;
  }

  // array_size?
  private static boolean function_declaration_0_2(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "function_declaration_0_2")) return false;
    array_size(b, l + 1);
    return true;
  }

  // parameter_list?
  private static boolean function_declaration_3(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "function_declaration_3")) return false;
    parameter_list(b, l + 1);
    return true;
  }

  /* ********************************************************** */
  // IDENTIFIER
  public static boolean function_name_decl(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "function_name_decl")) return false;
    if (!nextTokenIs(b, IDENTIFIER)) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = consumeToken(b, IDENTIFIER);
    exit_section_(b, m, FUNCTION_NAME_DECL, r);
    return r;
  }

  /* ********************************************************** */
  // IDENTIFIER
  public static boolean function_name_ref(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "function_name_ref")) return false;
    if (!nextTokenIs(b, IDENTIFIER)) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = consumeToken(b, IDENTIFIER);
    exit_section_(b, m, FUNCTION_NAME_REF, r);
    return r;
  }

  /* ********************************************************** */
  // item_with_recover*
  static boolean gdShaderFile(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "gdShaderFile")) return false;
    while (true) {
      int c = current_position_(b);
      if (!item_with_recover(b, l + 1)) break;
      if (!empty_element_parsed_guard_(b, "gdShaderFile", c)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // simple_hint
  // 	   | range_hint
  // 	   | enum_hint
  // 	   | instance_index_hint
  // 	   | macro_invocation
  public static boolean hint(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "hint")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, HINT, "<hint>");
    r = simple_hint(b, l + 1);
    if (!r) r = range_hint(b, l + 1);
    if (!r) r = enum_hint(b, l + 1);
    if (!r) r = instance_index_hint(b, l + 1);
    if (!r) r = macro_invocation(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  /* ********************************************************** */
  // HINT_DEFAULT_WHITE_TEXTURE
  // 			      | HINT_DEFAULT_BLACK_TEXTURE
  // 			      | HINT_DEFAULT_TRANSPARENT_TEXTURE
  // 			      | HINT_NORMAL_TEXTURE
  // 			      | HINT_ROUGHNESS_NORMAL_TEXTURE
  // 			      | HINT_ROUGHNESS_R
  // 			      | HINT_ROUGHNESS_G
  // 			      | HINT_ROUGHNESS_B
  // 			      | HINT_ROUGHNESS_A
  // 			      | HINT_ROUGHNESS_GRAY
  // 			      | HINT_ANISOTROPY_TEXTURE
  // 			      | HINT_SOURCE_COLOR
  // 			      | HINT_COLOR_CONVERSION_DISABLED	
  // 			      | HINT_SCREEN_TEXTURE
  // 			      | HINT_NORMAL_ROUGHNESS_TEXTURE
  // 			      | HINT_DEPTH_TEXTURE
  // 			      | HINT_BLIT_SOURCE0
  // 			      | HINT_BLIT_SOURCE1
  // 			      | HINT_BLIT_SOURCE2
  // 			      | HINT_BLIT_SOURCE3
  // 			      | FILTER_NEAREST
  // 			      | FILTER_LINEAR
  // 			      | FILTER_NEAREST_MIPMAP
  // 			      | FILTER_LINEAR_MIPMAP
  // 			      | FILTER_NEAREST_MIPMAP_ANISOTROPIC
  // 			      | FILTER_LINEAR_MIPMAP_ANISOTROPIC
  // 			      | REPEAT_ENABLE
  // 			      | REPEAT_DISABLE
  // 			      | HINT_NO_STORAGE
  // 			      | HINT_NO_EDITOR
  public static boolean hint_identifier(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "hint_identifier")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, HINT_IDENTIFIER, "<hint identifier>");
    r = consumeToken(b, HINT_DEFAULT_WHITE_TEXTURE);
    if (!r) r = consumeToken(b, HINT_DEFAULT_BLACK_TEXTURE);
    if (!r) r = consumeToken(b, HINT_DEFAULT_TRANSPARENT_TEXTURE);
    if (!r) r = consumeToken(b, HINT_NORMAL_TEXTURE);
    if (!r) r = consumeToken(b, HINT_ROUGHNESS_NORMAL_TEXTURE);
    if (!r) r = consumeToken(b, HINT_ROUGHNESS_R);
    if (!r) r = consumeToken(b, HINT_ROUGHNESS_G);
    if (!r) r = consumeToken(b, HINT_ROUGHNESS_B);
    if (!r) r = consumeToken(b, HINT_ROUGHNESS_A);
    if (!r) r = consumeToken(b, HINT_ROUGHNESS_GRAY);
    if (!r) r = consumeToken(b, HINT_ANISOTROPY_TEXTURE);
    if (!r) r = consumeToken(b, HINT_SOURCE_COLOR);
    if (!r) r = consumeToken(b, HINT_COLOR_CONVERSION_DISABLED);
    if (!r) r = consumeToken(b, HINT_SCREEN_TEXTURE);
    if (!r) r = consumeToken(b, HINT_NORMAL_ROUGHNESS_TEXTURE);
    if (!r) r = consumeToken(b, HINT_DEPTH_TEXTURE);
    if (!r) r = consumeToken(b, HINT_BLIT_SOURCE0);
    if (!r) r = consumeToken(b, HINT_BLIT_SOURCE1);
    if (!r) r = consumeToken(b, HINT_BLIT_SOURCE2);
    if (!r) r = consumeToken(b, HINT_BLIT_SOURCE3);
    if (!r) r = consumeToken(b, FILTER_NEAREST);
    if (!r) r = consumeToken(b, FILTER_LINEAR);
    if (!r) r = consumeToken(b, FILTER_NEAREST_MIPMAP);
    if (!r) r = consumeToken(b, FILTER_LINEAR_MIPMAP);
    if (!r) r = consumeToken(b, FILTER_NEAREST_MIPMAP_ANISOTROPIC);
    if (!r) r = consumeToken(b, FILTER_LINEAR_MIPMAP_ANISOTROPIC);
    if (!r) r = consumeToken(b, REPEAT_ENABLE);
    if (!r) r = consumeToken(b, REPEAT_DISABLE);
    if (!r) r = consumeToken(b, HINT_NO_STORAGE);
    if (!r) r = consumeToken(b, HINT_NO_EDITOR);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  /* ********************************************************** */
  // hint (COMMA hint)*
  public static boolean hint_list(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "hint_list")) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_, HINT_LIST, "<hint list>");
    r = hint(b, l + 1);
    p = r; // pin = 1
    r = r && hint_list_1(b, l + 1);
    exit_section_(b, l, m, r, p, GdsParser::hint_list_recover);
    return r || p;
  }

  // (COMMA hint)*
  private static boolean hint_list_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "hint_list_1")) return false;
    while (true) {
      int c = current_position_(b);
      if (!hint_list_1_0(b, l + 1)) break;
      if (!empty_element_parsed_guard_(b, "hint_list_1", c)) break;
    }
    return true;
  }

  // COMMA hint
  private static boolean hint_list_1_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "hint_list_1_0")) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_);
    r = consumeToken(b, COMMA);
    p = r; // pin = 1
    r = r && hint(b, l + 1);
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  /* ********************************************************** */
  // !(SEMICOLON | OP_ASSIGN)
  static boolean hint_list_recover(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "hint_list_recover")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NOT_);
    r = !hint_list_recover_0(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  // SEMICOLON | OP_ASSIGN
  private static boolean hint_list_recover_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "hint_list_recover_0")) return false;
    boolean r;
    r = consumeToken(b, SEMICOLON);
    if (!r) r = consumeToken(b, OP_ASSIGN);
    return r;
  }

  /* ********************************************************** */
  // COLON <<expectNext hint "Expected valid type hint after ':'.">> hint_list
  public static boolean hint_section(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "hint_section")) return false;
    if (!nextTokenIs(b, COLON)) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_, HINT_SECTION, null);
    r = consumeToken(b, COLON);
    p = r; // pin = 1
    r = r && report_error_(b, expectNext(b, l + 1, GdsParser::hint, "Expected valid type hint after ':'."));
    r = p && hint_list(b, l + 1) && r;
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  /* ********************************************************** */
  // CF_IF <<expect PARENTHESIS_OPEN "Expected a '(' after 'if'.">> expression <<expect PARENTHESIS_CLOSE "Expected a ')'.">> statement_body else_clause?
  public static boolean if_statement(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "if_statement")) return false;
    if (!nextTokenIs(b, CF_IF)) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_, IF_STATEMENT, null);
    r = consumeToken(b, CF_IF);
    p = r; // pin = 1
    r = r && report_error_(b, expect(b, l + 1, PARENTHESIS_OPEN_parser_, "Expected a '(' after 'if'."));
    r = p && report_error_(b, expression(b, l + 1)) && r;
    r = p && report_error_(b, expect(b, l + 1, PARENTHESIS_CLOSE_parser_, "Expected a ')'.")) && r;
    r = p && report_error_(b, statement_body(b, l + 1)) && r;
    r = p && if_statement_5(b, l + 1) && r;
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  // else_clause?
  private static boolean if_statement_5(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "if_statement_5")) return false;
    else_clause(b, l + 1);
    return true;
  }

  /* ********************************************************** */
  // initializer_list &(COMMA | SEMICOLON | PARENTHESIS_CLOSE) | expression
  public static boolean initializer(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "initializer")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, INITIALIZER, "<expression>");
    r = initializer_0(b, l + 1);
    if (!r) r = expression(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  // initializer_list &(COMMA | SEMICOLON | PARENTHESIS_CLOSE)
  private static boolean initializer_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "initializer_0")) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = initializer_list(b, l + 1);
    r = r && initializer_0_1(b, l + 1);
    exit_section_(b, m, null, r);
    return r;
  }

  // &(COMMA | SEMICOLON | PARENTHESIS_CLOSE)
  private static boolean initializer_0_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "initializer_0_1")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _AND_);
    r = initializer_0_1_0(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  // COMMA | SEMICOLON | PARENTHESIS_CLOSE
  private static boolean initializer_0_1_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "initializer_0_1_0")) return false;
    boolean r;
    r = consumeToken(b, COMMA);
    if (!r) r = consumeToken(b, SEMICOLON);
    if (!r) r = consumeToken(b, PARENTHESIS_CLOSE);
    return r;
  }

  /* ********************************************************** */
  // CURLY_BRACKET_OPEN expression (COMMA expression)* CURLY_BRACKET_CLOSE
  public static boolean initializer_list(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "initializer_list")) return false;
    if (!nextTokenIs(b, CURLY_BRACKET_OPEN)) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_, INITIALIZER_LIST, null);
    r = consumeToken(b, CURLY_BRACKET_OPEN);
    p = r; // pin = 1
    r = r && report_error_(b, expression(b, l + 1));
    r = p && report_error_(b, initializer_list_2(b, l + 1)) && r;
    r = p && consumeToken(b, CURLY_BRACKET_CLOSE) && r;
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  // (COMMA expression)*
  private static boolean initializer_list_2(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "initializer_list_2")) return false;
    while (true) {
      int c = current_position_(b);
      if (!initializer_list_2_0(b, l + 1)) break;
      if (!empty_element_parsed_guard_(b, "initializer_list_2", c)) break;
    }
    return true;
  }

  // COMMA expression
  private static boolean initializer_list_2_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "initializer_list_2_0")) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_);
    r = consumeToken(b, COMMA);
    p = r; // pin = 1
    r = r && expression(b, l + 1);
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  /* ********************************************************** */
  // HINT_INSTANCE_INDEX <<expect PARENTHESIS_OPEN "Expected a '(' after 'instance_index'.">> (INT_CONSTANT | UINT_CONSTANT) <<expect PARENTHESIS_CLOSE "Expected a ')'.">>
  public static boolean instance_index_hint(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "instance_index_hint")) return false;
    if (!nextTokenIs(b, HINT_INSTANCE_INDEX)) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_, INSTANCE_INDEX_HINT, null);
    r = consumeToken(b, HINT_INSTANCE_INDEX);
    p = r; // pin = 1
    r = r && report_error_(b, expect(b, l + 1, PARENTHESIS_OPEN_parser_, "Expected a '(' after 'instance_index'."));
    r = p && report_error_(b, instance_index_hint_2(b, l + 1)) && r;
    r = p && expect(b, l + 1, PARENTHESIS_CLOSE_parser_, "Expected a ')'.") && r;
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  // INT_CONSTANT | UINT_CONSTANT
  private static boolean instance_index_hint_2(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "instance_index_hint_2")) return false;
    boolean r;
    r = consumeToken(b, INT_CONSTANT);
    if (!r) r = consumeToken(b, UINT_CONSTANT);
    return r;
  }

  /* ********************************************************** */
  // INTERPOLATION_FLAT | INTERPOLATION_SMOOTH
  public static boolean interpolation_qualifier(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "interpolation_qualifier")) return false;
    if (!nextTokenIs(b, "<interpolation qualifier>", INTERPOLATION_FLAT, INTERPOLATION_SMOOTH)) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, INTERPOLATION_QUALIFIER, "<interpolation qualifier>");
    r = consumeToken(b, INTERPOLATION_FLAT);
    if (!r) r = consumeToken(b, INTERPOLATION_SMOOTH);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  /* ********************************************************** */
  // top_level_declaration
  public static boolean item(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "item")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, ITEM, "<declaration>");
    r = top_level_declaration(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  /* ********************************************************** */
  // !(SHADER_TYPE | RENDER_MODE | STENCIL_MODE | UNIFORM_GROUP | UNIFORM | GLOBAL | INSTANCE
  // 						 | CONST | VARYING | STRUCT | precision | type)
  static boolean item_recover(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "item_recover")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NOT_);
    r = !item_recover_0(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  // SHADER_TYPE | RENDER_MODE | STENCIL_MODE | UNIFORM_GROUP | UNIFORM | GLOBAL | INSTANCE
  // 						 | CONST | VARYING | STRUCT | precision | type
  private static boolean item_recover_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "item_recover_0")) return false;
    boolean r;
    r = consumeToken(b, SHADER_TYPE);
    if (!r) r = consumeToken(b, RENDER_MODE);
    if (!r) r = consumeToken(b, STENCIL_MODE);
    if (!r) r = consumeToken(b, UNIFORM_GROUP);
    if (!r) r = consumeToken(b, UNIFORM);
    if (!r) r = consumeToken(b, GLOBAL);
    if (!r) r = consumeToken(b, INSTANCE);
    if (!r) r = consumeToken(b, CONST);
    if (!r) r = consumeToken(b, VARYING);
    if (!r) r = consumeToken(b, STRUCT);
    if (!r) r = precision(b, l + 1);
    if (!r) r = type(b, l + 1);
    return r;
  }

  /* ********************************************************** */
  // !<<eof>> item
  static boolean item_with_recover(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "item_with_recover")) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_);
    r = item_with_recover_0(b, l + 1);
    p = r; // pin = 1
    r = r && item(b, l + 1);
    exit_section_(b, l, m, r, p, GdsParser::item_recover);
    return r || p;
  }

  // !<<eof>>
  private static boolean item_with_recover_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "item_with_recover_0")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NOT_);
    r = !eof(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  /* ********************************************************** */
  // TRUE
  // 		  | FALSE
  // 		  | FLOAT_CONSTANT
  // 		  | INT_CONSTANT
  // 		  | UINT_CONSTANT
  public static boolean literal(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "literal")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, LITERAL, "<literal>");
    r = consumeToken(b, TRUE);
    if (!r) r = consumeToken(b, FALSE);
    if (!r) r = consumeToken(b, FLOAT_CONSTANT);
    if (!r) r = consumeToken(b, INT_CONSTANT);
    if (!r) r = consumeToken(b, UINT_CONSTANT);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  /* ********************************************************** */
  // precision? <<structTypeNameOnSameLine>> type array_size? local_variable_declarator_list <<expect SEMICOLON "Expected a ',' or ';'.">>
  public static boolean local_variable_declaration(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "local_variable_declaration")) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_, LOCAL_VARIABLE_DECLARATION, "<local variable declaration>");
    r = local_variable_declaration_0(b, l + 1);
    r = r && structTypeNameOnSameLine(b, l + 1);
    r = r && type(b, l + 1);
    r = r && local_variable_declaration_3(b, l + 1);
    r = r && local_variable_declarator_list(b, l + 1);
    p = r; // pin = 5
    r = r && expect(b, l + 1, SEMICOLON_parser_, "Expected a ',' or ';'.");
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  // precision?
  private static boolean local_variable_declaration_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "local_variable_declaration_0")) return false;
    precision(b, l + 1);
    return true;
  }

  // array_size?
  private static boolean local_variable_declaration_3(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "local_variable_declaration_3")) return false;
    array_size(b, l + 1);
    return true;
  }

  /* ********************************************************** */
  // variable_name_decl array_size? (OP_ASSIGN precision? initializer)?
  public static boolean local_variable_declarator(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "local_variable_declarator")) return false;
    if (!nextTokenIs(b, IDENTIFIER)) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = variable_name_decl(b, l + 1);
    r = r && local_variable_declarator_1(b, l + 1);
    r = r && local_variable_declarator_2(b, l + 1);
    exit_section_(b, m, LOCAL_VARIABLE_DECLARATOR, r);
    return r;
  }

  // array_size?
  private static boolean local_variable_declarator_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "local_variable_declarator_1")) return false;
    array_size(b, l + 1);
    return true;
  }

  // (OP_ASSIGN precision? initializer)?
  private static boolean local_variable_declarator_2(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "local_variable_declarator_2")) return false;
    local_variable_declarator_2_0(b, l + 1);
    return true;
  }

  // OP_ASSIGN precision? initializer
  private static boolean local_variable_declarator_2_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "local_variable_declarator_2_0")) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = consumeToken(b, OP_ASSIGN);
    r = r && local_variable_declarator_2_0_1(b, l + 1);
    r = r && initializer(b, l + 1);
    exit_section_(b, m, null, r);
    return r;
  }

  // precision?
  private static boolean local_variable_declarator_2_0_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "local_variable_declarator_2_0_1")) return false;
    precision(b, l + 1);
    return true;
  }

  /* ********************************************************** */
  // local_variable_declarator (COMMA local_variable_declarator)*
  public static boolean local_variable_declarator_list(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "local_variable_declarator_list")) return false;
    if (!nextTokenIs(b, IDENTIFIER)) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_, LOCAL_VARIABLE_DECLARATOR_LIST, null);
    r = local_variable_declarator(b, l + 1);
    p = r; // pin = 1
    r = r && local_variable_declarator_list_1(b, l + 1);
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  // (COMMA local_variable_declarator)*
  private static boolean local_variable_declarator_list_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "local_variable_declarator_list_1")) return false;
    while (true) {
      int c = current_position_(b);
      if (!local_variable_declarator_list_1_0(b, l + 1)) break;
      if (!empty_element_parsed_guard_(b, "local_variable_declarator_list_1", c)) break;
    }
    return true;
  }

  // COMMA local_variable_declarator
  private static boolean local_variable_declarator_list_1_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "local_variable_declarator_list_1_0")) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_);
    r = consumeToken(b, COMMA);
    p = r; // pin = 1
    r = r && local_variable_declarator(b, l + 1);
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  /* ********************************************************** */
  // bitwise_or_expr (OP_AND bitwise_or_expr)*
  public static boolean logic_and_expr(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "logic_and_expr")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, LOGIC_AND_EXPR, "<expression>");
    r = bitwise_or_expr(b, l + 1);
    r = r && logic_and_expr_1(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  // (OP_AND bitwise_or_expr)*
  private static boolean logic_and_expr_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "logic_and_expr_1")) return false;
    while (true) {
      int c = current_position_(b);
      if (!logic_and_expr_1_0(b, l + 1)) break;
      if (!empty_element_parsed_guard_(b, "logic_and_expr_1", c)) break;
    }
    return true;
  }

  // OP_AND bitwise_or_expr
  private static boolean logic_and_expr_1_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "logic_and_expr_1_0")) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = consumeTokenFast(b, OP_AND);
    r = r && bitwise_or_expr(b, l + 1);
    exit_section_(b, m, null, r);
    return r;
  }

  /* ********************************************************** */
  // logic_and_expr (OP_OR logic_and_expr)*
  public static boolean logic_or_expr(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "logic_or_expr")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, LOGIC_OR_EXPR, "<expression>");
    r = logic_and_expr(b, l + 1);
    r = r && logic_or_expr_1(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  // (OP_OR logic_and_expr)*
  private static boolean logic_or_expr_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "logic_or_expr_1")) return false;
    while (true) {
      int c = current_position_(b);
      if (!logic_or_expr_1_0(b, l + 1)) break;
      if (!empty_element_parsed_guard_(b, "logic_or_expr_1", c)) break;
    }
    return true;
  }

  // OP_OR logic_and_expr
  private static boolean logic_or_expr_1_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "logic_or_expr_1_0")) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = consumeTokenFast(b, OP_OR);
    r = r && logic_and_expr(b, l + 1);
    exit_section_(b, m, null, r);
    return r;
  }

  /* ********************************************************** */
  // function_call | variable_name_ref
  public static boolean macro_invocation(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "macro_invocation")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, MACRO_INVOCATION, "<macro invocation>");
    r = function_call(b, l + 1);
    if (!r) r = variable_name_ref(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  /* ********************************************************** */
  // unary_expr ((OP_MUL | OP_DIV | OP_MOD) unary_expr)*
  public static boolean multiplicative_expr(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "multiplicative_expr")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, MULTIPLICATIVE_EXPR, "<expression>");
    r = unary_expr(b, l + 1);
    r = r && multiplicative_expr_1(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  // ((OP_MUL | OP_DIV | OP_MOD) unary_expr)*
  private static boolean multiplicative_expr_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "multiplicative_expr_1")) return false;
    while (true) {
      int c = current_position_(b);
      if (!multiplicative_expr_1_0(b, l + 1)) break;
      if (!empty_element_parsed_guard_(b, "multiplicative_expr_1", c)) break;
    }
    return true;
  }

  // (OP_MUL | OP_DIV | OP_MOD) unary_expr
  private static boolean multiplicative_expr_1_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "multiplicative_expr_1_0")) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = multiplicative_expr_1_0_0(b, l + 1);
    r = r && unary_expr(b, l + 1);
    exit_section_(b, m, null, r);
    return r;
  }

  // OP_MUL | OP_DIV | OP_MOD
  private static boolean multiplicative_expr_1_0_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "multiplicative_expr_1_0_0")) return false;
    boolean r;
    r = consumeTokenFast(b, OP_MUL);
    if (!r) r = consumeTokenFast(b, OP_DIV);
    if (!r) r = consumeTokenFast(b, OP_MOD);
    return r;
  }

  /* ********************************************************** */
  // parameter_qualifier? precision? type array_size? variable_name_decl array_size?
  public static boolean parameter(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "parameter")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, PARAMETER, "<parameter>");
    r = parameter_0(b, l + 1);
    r = r && parameter_1(b, l + 1);
    r = r && type(b, l + 1);
    r = r && parameter_3(b, l + 1);
    r = r && variable_name_decl(b, l + 1);
    r = r && parameter_5(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  // parameter_qualifier?
  private static boolean parameter_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "parameter_0")) return false;
    parameter_qualifier(b, l + 1);
    return true;
  }

  // precision?
  private static boolean parameter_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "parameter_1")) return false;
    precision(b, l + 1);
    return true;
  }

  // array_size?
  private static boolean parameter_3(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "parameter_3")) return false;
    array_size(b, l + 1);
    return true;
  }

  // array_size?
  private static boolean parameter_5(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "parameter_5")) return false;
    array_size(b, l + 1);
    return true;
  }

  /* ********************************************************** */
  // parameter (COMMA (&PARENTHESIS_CLOSE | parameter))*
  public static boolean parameter_list(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "parameter_list")) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_, PARAMETER_LIST, "<parameter list>");
    r = parameter(b, l + 1);
    p = r; // pin = 1
    r = r && parameter_list_1(b, l + 1);
    exit_section_(b, l, m, r, p, GdsParser::parameter_list_recover);
    return r || p;
  }

  // (COMMA (&PARENTHESIS_CLOSE | parameter))*
  private static boolean parameter_list_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "parameter_list_1")) return false;
    while (true) {
      int c = current_position_(b);
      if (!parameter_list_1_0(b, l + 1)) break;
      if (!empty_element_parsed_guard_(b, "parameter_list_1", c)) break;
    }
    return true;
  }

  // COMMA (&PARENTHESIS_CLOSE | parameter)
  private static boolean parameter_list_1_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "parameter_list_1_0")) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_);
    r = consumeToken(b, COMMA);
    p = r; // pin = 1
    r = r && parameter_list_1_0_1(b, l + 1);
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  // &PARENTHESIS_CLOSE | parameter
  private static boolean parameter_list_1_0_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "parameter_list_1_0_1")) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = parameter_list_1_0_1_0(b, l + 1);
    if (!r) r = parameter(b, l + 1);
    exit_section_(b, m, null, r);
    return r;
  }

  // &PARENTHESIS_CLOSE
  private static boolean parameter_list_1_0_1_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "parameter_list_1_0_1_0")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _AND_);
    r = consumeToken(b, PARENTHESIS_CLOSE);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  /* ********************************************************** */
  // !(PARENTHESIS_CLOSE | CURLY_BRACKET_OPEN)
  static boolean parameter_list_recover(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "parameter_list_recover")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NOT_);
    r = !parameter_list_recover_0(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  // PARENTHESIS_CLOSE | CURLY_BRACKET_OPEN
  private static boolean parameter_list_recover_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "parameter_list_recover_0")) return false;
    boolean r;
    r = consumeToken(b, PARENTHESIS_CLOSE);
    if (!r) r = consumeToken(b, CURLY_BRACKET_OPEN);
    return r;
  }

  /* ********************************************************** */
  // CONST? ARG_IN | CONST | ARG_OUT | ARG_INOUT
  public static boolean parameter_qualifier(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "parameter_qualifier")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, PARAMETER_QUALIFIER, "<parameter qualifier>");
    r = parameter_qualifier_0(b, l + 1);
    if (!r) r = consumeToken(b, CONST);
    if (!r) r = consumeToken(b, ARG_OUT);
    if (!r) r = consumeToken(b, ARG_INOUT);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  // CONST? ARG_IN
  private static boolean parameter_qualifier_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "parameter_qualifier_0")) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = parameter_qualifier_0_0(b, l + 1);
    r = r && consumeToken(b, ARG_IN);
    exit_section_(b, m, null, r);
    return r;
  }

  // CONST?
  private static boolean parameter_qualifier_0_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "parameter_qualifier_0_0")) return false;
    consumeToken(b, CONST);
    return true;
  }

  /* ********************************************************** */
  // primary (PERIOD function_call | PERIOD struct_member_name_ref | BRACKET_OPEN expression BRACKET_CLOSE)* (OP_INCREMENT | OP_DECREMENT)?
  public static boolean postfix_expr(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "postfix_expr")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, POSTFIX_EXPR, "<expression>");
    r = primary(b, l + 1);
    r = r && postfix_expr_1(b, l + 1);
    r = r && postfix_expr_2(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  // (PERIOD function_call | PERIOD struct_member_name_ref | BRACKET_OPEN expression BRACKET_CLOSE)*
  private static boolean postfix_expr_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "postfix_expr_1")) return false;
    while (true) {
      int c = current_position_(b);
      if (!postfix_expr_1_0(b, l + 1)) break;
      if (!empty_element_parsed_guard_(b, "postfix_expr_1", c)) break;
    }
    return true;
  }

  // PERIOD function_call | PERIOD struct_member_name_ref | BRACKET_OPEN expression BRACKET_CLOSE
  private static boolean postfix_expr_1_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "postfix_expr_1_0")) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = postfix_expr_1_0_0(b, l + 1);
    if (!r) r = postfix_expr_1_0_1(b, l + 1);
    if (!r) r = postfix_expr_1_0_2(b, l + 1);
    exit_section_(b, m, null, r);
    return r;
  }

  // PERIOD function_call
  private static boolean postfix_expr_1_0_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "postfix_expr_1_0_0")) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = consumeTokenFast(b, PERIOD);
    r = r && function_call(b, l + 1);
    exit_section_(b, m, null, r);
    return r;
  }

  // PERIOD struct_member_name_ref
  private static boolean postfix_expr_1_0_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "postfix_expr_1_0_1")) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = consumeTokenFast(b, PERIOD);
    r = r && struct_member_name_ref(b, l + 1);
    exit_section_(b, m, null, r);
    return r;
  }

  // BRACKET_OPEN expression BRACKET_CLOSE
  private static boolean postfix_expr_1_0_2(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "postfix_expr_1_0_2")) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = consumeTokenFast(b, BRACKET_OPEN);
    r = r && expression(b, l + 1);
    r = r && consumeToken(b, BRACKET_CLOSE);
    exit_section_(b, m, null, r);
    return r;
  }

  // (OP_INCREMENT | OP_DECREMENT)?
  private static boolean postfix_expr_2(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "postfix_expr_2")) return false;
    postfix_expr_2_0(b, l + 1);
    return true;
  }

  // OP_INCREMENT | OP_DECREMENT
  private static boolean postfix_expr_2_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "postfix_expr_2_0")) return false;
    boolean r;
    r = consumeTokenFast(b, OP_INCREMENT);
    if (!r) r = consumeTokenFast(b, OP_DECREMENT);
    return r;
  }

  /* ********************************************************** */
  // PRECISION_LOW | PRECISION_MEDIUM | PRECISION_HIGH
  public static boolean precision(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "precision")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, PRECISION, "<precision>");
    r = consumeToken(b, PRECISION_LOW);
    if (!r) r = consumeToken(b, PRECISION_MEDIUM);
    if (!r) r = consumeToken(b, PRECISION_HIGH);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  /* ********************************************************** */
  // literal
  // 		  | function_call
  // 		  | variable_name_ref
  // 		  | PARENTHESIS_OPEN expression PARENTHESIS_CLOSE
  // 		  | initializer_list
  public static boolean primary(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "primary")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, PRIMARY, "<expression>");
    r = literal(b, l + 1);
    if (!r) r = function_call(b, l + 1);
    if (!r) r = variable_name_ref(b, l + 1);
    if (!r) r = primary_3(b, l + 1);
    if (!r) r = initializer_list(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  // PARENTHESIS_OPEN expression PARENTHESIS_CLOSE
  private static boolean primary_3(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "primary_3")) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = consumeToken(b, PARENTHESIS_OPEN);
    r = r && expression(b, l + 1);
    r = r && consumeToken(b, PARENTHESIS_CLOSE);
    exit_section_(b, m, null, r);
    return r;
  }

  /* ********************************************************** */
  // TYPE_VOID
  // 			     | TYPE_BOOL
  // 			     | TYPE_BVEC2
  // 			     | TYPE_BVEC3
  // 			     | TYPE_BVEC4
  // 			     | TYPE_INT
  // 			     | TYPE_IVEC2
  // 			     | TYPE_IVEC3
  // 			     | TYPE_IVEC4
  // 			     | TYPE_UINT
  // 			     | TYPE_UVEC2
  // 			     | TYPE_UVEC3
  // 			     | TYPE_UVEC4
  // 			     | TYPE_FLOAT
  // 			     | TYPE_VEC2
  // 			     | TYPE_VEC3
  // 			     | TYPE_VEC4
  // 			     | TYPE_MAT2
  // 			     | TYPE_MAT3
  // 			     | TYPE_MAT4
  public static boolean primitive_type(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "primitive_type")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, PRIMITIVE_TYPE, "<type>");
    r = consumeToken(b, TYPE_VOID);
    if (!r) r = consumeToken(b, TYPE_BOOL);
    if (!r) r = consumeToken(b, TYPE_BVEC2);
    if (!r) r = consumeToken(b, TYPE_BVEC3);
    if (!r) r = consumeToken(b, TYPE_BVEC4);
    if (!r) r = consumeToken(b, TYPE_INT);
    if (!r) r = consumeToken(b, TYPE_IVEC2);
    if (!r) r = consumeToken(b, TYPE_IVEC3);
    if (!r) r = consumeToken(b, TYPE_IVEC4);
    if (!r) r = consumeToken(b, TYPE_UINT);
    if (!r) r = consumeToken(b, TYPE_UVEC2);
    if (!r) r = consumeToken(b, TYPE_UVEC3);
    if (!r) r = consumeToken(b, TYPE_UVEC4);
    if (!r) r = consumeToken(b, TYPE_FLOAT);
    if (!r) r = consumeToken(b, TYPE_VEC2);
    if (!r) r = consumeToken(b, TYPE_VEC3);
    if (!r) r = consumeToken(b, TYPE_VEC4);
    if (!r) r = consumeToken(b, TYPE_MAT2);
    if (!r) r = consumeToken(b, TYPE_MAT3);
    if (!r) r = consumeToken(b, TYPE_MAT4);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  /* ********************************************************** */
  // uniform_qualifier <<expect UNIFORM "Expected a 'uniform' after '%s'.">>
  static boolean qualified_uniform_header(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "qualified_uniform_header")) return false;
    if (!nextTokenIs(b, "", GLOBAL, INSTANCE)) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_);
    r = uniform_qualifier(b, l + 1);
    p = r; // pin = 1
    r = r && expect(b, l + 1, UNIFORM_parser_, "Expected a 'uniform' after '%s'.");
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  /* ********************************************************** */
  // HINT_RANGE <<expect PARENTHESIS_OPEN "Expected a '(' after 'hint_range'.">> expression <<expect COMMA "Expected a ','.">> expression (COMMA expression)?
  // 			   <<expect PARENTHESIS_CLOSE "Expected a ')'.">>
  public static boolean range_hint(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "range_hint")) return false;
    if (!nextTokenIs(b, HINT_RANGE)) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_, RANGE_HINT, null);
    r = consumeToken(b, HINT_RANGE);
    p = r; // pin = 1
    r = r && report_error_(b, expect(b, l + 1, PARENTHESIS_OPEN_parser_, "Expected a '(' after 'hint_range'."));
    r = p && report_error_(b, expression(b, l + 1)) && r;
    r = p && report_error_(b, expect(b, l + 1, COMMA_parser_, "Expected a ','.")) && r;
    r = p && report_error_(b, expression(b, l + 1)) && r;
    r = p && report_error_(b, range_hint_5(b, l + 1)) && r;
    r = p && expect(b, l + 1, PARENTHESIS_CLOSE_parser_, "Expected a ')'.") && r;
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  // (COMMA expression)?
  private static boolean range_hint_5(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "range_hint_5")) return false;
    range_hint_5_0(b, l + 1);
    return true;
  }

  // COMMA expression
  private static boolean range_hint_5_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "range_hint_5_0")) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_);
    r = consumeToken(b, COMMA);
    p = r; // pin = 1
    r = r && expression(b, l + 1);
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  /* ********************************************************** */
  // shift_expr ((OP_LESS | OP_LESS_EQUAL | OP_GREATER | OP_GREATER_EQUAL) shift_expr)*
  public static boolean relational_expr(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "relational_expr")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, RELATIONAL_EXPR, "<expression>");
    r = shift_expr(b, l + 1);
    r = r && relational_expr_1(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  // ((OP_LESS | OP_LESS_EQUAL | OP_GREATER | OP_GREATER_EQUAL) shift_expr)*
  private static boolean relational_expr_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "relational_expr_1")) return false;
    while (true) {
      int c = current_position_(b);
      if (!relational_expr_1_0(b, l + 1)) break;
      if (!empty_element_parsed_guard_(b, "relational_expr_1", c)) break;
    }
    return true;
  }

  // (OP_LESS | OP_LESS_EQUAL | OP_GREATER | OP_GREATER_EQUAL) shift_expr
  private static boolean relational_expr_1_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "relational_expr_1_0")) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = relational_expr_1_0_0(b, l + 1);
    r = r && shift_expr(b, l + 1);
    exit_section_(b, m, null, r);
    return r;
  }

  // OP_LESS | OP_LESS_EQUAL | OP_GREATER | OP_GREATER_EQUAL
  private static boolean relational_expr_1_0_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "relational_expr_1_0_0")) return false;
    boolean r;
    r = consumeTokenFast(b, OP_LESS);
    if (!r) r = consumeTokenFast(b, OP_LESS_EQUAL);
    if (!r) r = consumeTokenFast(b, OP_GREATER);
    if (!r) r = consumeTokenFast(b, OP_GREATER_EQUAL);
    return r;
  }

  /* ********************************************************** */
  // RENDER_MODE <<expectNext IDENTIFIER "Expected an identifier for render mode.">> render_mode_declarator_list SEMICOLON
  public static boolean render_mode_declaration(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "render_mode_declaration")) return false;
    if (!nextTokenIs(b, RENDER_MODE)) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_, RENDER_MODE_DECLARATION, null);
    r = consumeToken(b, RENDER_MODE);
    p = r; // pin = 1
    r = r && report_error_(b, expectNext(b, l + 1, IDENTIFIER_parser_, "Expected an identifier for render mode."));
    r = p && report_error_(b, render_mode_declarator_list(b, l + 1)) && r;
    r = p && consumeToken(b, SEMICOLON) && r;
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  /* ********************************************************** */
  // render_mode_name (COMMA <<expectNext IDENTIFIER "Expected an identifier for render mode.">> render_mode_name)*
  public static boolean render_mode_declarator_list(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "render_mode_declarator_list")) return false;
    if (!nextTokenIs(b, IDENTIFIER)) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_, RENDER_MODE_DECLARATOR_LIST, null);
    r = render_mode_name(b, l + 1);
    p = r; // pin = 1
    r = r && render_mode_declarator_list_1(b, l + 1);
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  // (COMMA <<expectNext IDENTIFIER "Expected an identifier for render mode.">> render_mode_name)*
  private static boolean render_mode_declarator_list_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "render_mode_declarator_list_1")) return false;
    while (true) {
      int c = current_position_(b);
      if (!render_mode_declarator_list_1_0(b, l + 1)) break;
      if (!empty_element_parsed_guard_(b, "render_mode_declarator_list_1", c)) break;
    }
    return true;
  }

  // COMMA <<expectNext IDENTIFIER "Expected an identifier for render mode.">> render_mode_name
  private static boolean render_mode_declarator_list_1_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "render_mode_declarator_list_1_0")) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_);
    r = consumeToken(b, COMMA);
    p = r; // pin = 1
    r = r && report_error_(b, expectNext(b, l + 1, IDENTIFIER_parser_, "Expected an identifier for render mode."));
    r = p && render_mode_name(b, l + 1) && r;
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  /* ********************************************************** */
  // IDENTIFIER
  public static boolean render_mode_name(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "render_mode_name")) return false;
    if (!nextTokenIs(b, IDENTIFIER)) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = consumeToken(b, IDENTIFIER);
    exit_section_(b, m, RENDER_MODE_NAME, r);
    return r;
  }

  /* ********************************************************** */
  // CF_RETURN expression? <<expect SEMICOLON "Expected a ';' after 'return'.">>
  public static boolean return_statement(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "return_statement")) return false;
    if (!nextTokenIs(b, CF_RETURN)) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_, RETURN_STATEMENT, null);
    r = consumeToken(b, CF_RETURN);
    p = r; // pin = 1
    r = r && report_error_(b, return_statement_1(b, l + 1));
    r = p && expect(b, l + 1, SEMICOLON_parser_, "Expected a ';' after 'return'.") && r;
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  // expression?
  private static boolean return_statement_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "return_statement_1")) return false;
    expression(b, l + 1);
    return true;
  }

  /* ********************************************************** */
  // SHADER_TYPE <<expectShaderTypeName>> shader_type_name <<expect SEMICOLON "Expected a ';' after 'shader_type %s'.">>
  public static boolean shader_type_declaration(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "shader_type_declaration")) return false;
    if (!nextTokenIs(b, SHADER_TYPE)) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_, SHADER_TYPE_DECLARATION, null);
    r = consumeToken(b, SHADER_TYPE);
    p = r; // pin = 1
    r = r && report_error_(b, expectShaderTypeName(b, l + 1));
    r = p && report_error_(b, shader_type_name(b, l + 1)) && r;
    r = p && expect(b, l + 1, SEMICOLON_parser_, "Expected a ';' after 'shader_type %s'.") && r;
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  /* ********************************************************** */
  // IDENTIFIER
  public static boolean shader_type_name(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "shader_type_name")) return false;
    if (!nextTokenIs(b, IDENTIFIER)) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = consumeToken(b, IDENTIFIER);
    exit_section_(b, m, SHADER_TYPE_NAME, r);
    return r;
  }

  /* ********************************************************** */
  // additive_expr ((OP_SHIFT_LEFT | OP_SHIFT_RIGHT) additive_expr)*
  public static boolean shift_expr(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "shift_expr")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, SHIFT_EXPR, "<expression>");
    r = additive_expr(b, l + 1);
    r = r && shift_expr_1(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  // ((OP_SHIFT_LEFT | OP_SHIFT_RIGHT) additive_expr)*
  private static boolean shift_expr_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "shift_expr_1")) return false;
    while (true) {
      int c = current_position_(b);
      if (!shift_expr_1_0(b, l + 1)) break;
      if (!empty_element_parsed_guard_(b, "shift_expr_1", c)) break;
    }
    return true;
  }

  // (OP_SHIFT_LEFT | OP_SHIFT_RIGHT) additive_expr
  private static boolean shift_expr_1_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "shift_expr_1_0")) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = shift_expr_1_0_0(b, l + 1);
    r = r && additive_expr(b, l + 1);
    exit_section_(b, m, null, r);
    return r;
  }

  // OP_SHIFT_LEFT | OP_SHIFT_RIGHT
  private static boolean shift_expr_1_0_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "shift_expr_1_0_0")) return false;
    boolean r;
    r = consumeTokenFast(b, OP_SHIFT_LEFT);
    if (!r) r = consumeTokenFast(b, OP_SHIFT_RIGHT);
    return r;
  }

  /* ********************************************************** */
  // hint_identifier
  public static boolean simple_hint(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "simple_hint")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, SIMPLE_HINT, "<simple hint>");
    r = hint_identifier(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  /* ********************************************************** */
  // (CF_BREAK | CF_CONTINUE | CF_DISCARD) <<expect SEMICOLON "Expected a ';' after '%s'.">>
  public static boolean simple_statement(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "simple_statement")) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_, SIMPLE_STATEMENT, "<simple statement>");
    r = simple_statement_0(b, l + 1);
    p = r; // pin = 1
    r = r && expect(b, l + 1, SEMICOLON_parser_, "Expected a ';' after '%s'.");
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  // CF_BREAK | CF_CONTINUE | CF_DISCARD
  private static boolean simple_statement_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "simple_statement_0")) return false;
    boolean r;
    r = consumeToken(b, CF_BREAK);
    if (!r) r = consumeToken(b, CF_CONTINUE);
    if (!r) r = consumeToken(b, CF_DISCARD);
    return r;
  }

  /* ********************************************************** */
  // control_statement
  // 			| return_statement
  // 			| simple_statement
  // 			| constant_declaration
  // 			| function_call_statement
  // 			| local_variable_declaration
  // 			| expression_statement
  // 			| SEMICOLON
  public static boolean statement(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "statement")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, STATEMENT, "<statement>");
    r = control_statement(b, l + 1);
    if (!r) r = return_statement(b, l + 1);
    if (!r) r = simple_statement(b, l + 1);
    if (!r) r = constant_declaration(b, l + 1);
    if (!r) r = function_call_statement(b, l + 1);
    if (!r) r = local_variable_declaration(b, l + 1);
    if (!r) r = expression_statement(b, l + 1);
    if (!r) r = consumeToken(b, SEMICOLON);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  /* ********************************************************** */
  // statement
  // 				 | block
  public static boolean statement_body(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "statement_body")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, STATEMENT_BODY, "<statement>");
    r = statement(b, l + 1);
    if (!r) r = block(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  /* ********************************************************** */
  // !(CURLY_BRACKET_CLOSE | CF_CASE | CF_DEFAULT | <<eof>>) statement_body
  static boolean statement_item(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "statement_item")) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_);
    r = statement_item_0(b, l + 1);
    p = r; // pin = 1
    r = r && statement_body(b, l + 1);
    exit_section_(b, l, m, r, p, GdsParser::statement_recover);
    return r || p;
  }

  // !(CURLY_BRACKET_CLOSE | CF_CASE | CF_DEFAULT | <<eof>>)
  private static boolean statement_item_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "statement_item_0")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NOT_);
    r = !statement_item_0_0(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  // CURLY_BRACKET_CLOSE | CF_CASE | CF_DEFAULT | <<eof>>
  private static boolean statement_item_0_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "statement_item_0_0")) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = consumeToken(b, CURLY_BRACKET_CLOSE);
    if (!r) r = consumeToken(b, CF_CASE);
    if (!r) r = consumeToken(b, CF_DEFAULT);
    if (!r) r = eof(b, l + 1);
    exit_section_(b, m, null, r);
    return r;
  }

  /* ********************************************************** */
  // !(SEMICOLON | CURLY_BRACKET_OPEN | CURLY_BRACKET_CLOSE
  // 							  | CF_IF | CF_FOR | CF_WHILE | CF_DO | CF_SWITCH | CF_CASE | CF_DEFAULT
  // 							  | CF_RETURN | CF_BREAK | CF_CONTINUE | CF_DISCARD
  // 							  | CONST | precision | type | literal | PARENTHESIS_OPEN
  // 							  | OP_INCREMENT | OP_DECREMENT | OP_NOT | OP_BIT_INVERT | OP_ADD | OP_SUB)
  static boolean statement_recover(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "statement_recover")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NOT_);
    r = !statement_recover_0(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  // SEMICOLON | CURLY_BRACKET_OPEN | CURLY_BRACKET_CLOSE
  // 							  | CF_IF | CF_FOR | CF_WHILE | CF_DO | CF_SWITCH | CF_CASE | CF_DEFAULT
  // 							  | CF_RETURN | CF_BREAK | CF_CONTINUE | CF_DISCARD
  // 							  | CONST | precision | type | literal | PARENTHESIS_OPEN
  // 							  | OP_INCREMENT | OP_DECREMENT | OP_NOT | OP_BIT_INVERT | OP_ADD | OP_SUB
  private static boolean statement_recover_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "statement_recover_0")) return false;
    boolean r;
    r = consumeToken(b, SEMICOLON);
    if (!r) r = consumeToken(b, CURLY_BRACKET_OPEN);
    if (!r) r = consumeToken(b, CURLY_BRACKET_CLOSE);
    if (!r) r = consumeToken(b, CF_IF);
    if (!r) r = consumeToken(b, CF_FOR);
    if (!r) r = consumeToken(b, CF_WHILE);
    if (!r) r = consumeToken(b, CF_DO);
    if (!r) r = consumeToken(b, CF_SWITCH);
    if (!r) r = consumeToken(b, CF_CASE);
    if (!r) r = consumeToken(b, CF_DEFAULT);
    if (!r) r = consumeToken(b, CF_RETURN);
    if (!r) r = consumeToken(b, CF_BREAK);
    if (!r) r = consumeToken(b, CF_CONTINUE);
    if (!r) r = consumeToken(b, CF_DISCARD);
    if (!r) r = consumeToken(b, CONST);
    if (!r) r = precision(b, l + 1);
    if (!r) r = type(b, l + 1);
    if (!r) r = literal(b, l + 1);
    if (!r) r = consumeToken(b, PARENTHESIS_OPEN);
    if (!r) r = consumeToken(b, OP_INCREMENT);
    if (!r) r = consumeToken(b, OP_DECREMENT);
    if (!r) r = consumeToken(b, OP_NOT);
    if (!r) r = consumeToken(b, OP_BIT_INVERT);
    if (!r) r = consumeToken(b, OP_ADD);
    if (!r) r = consumeToken(b, OP_SUB);
    return r;
  }

  /* ********************************************************** */
  // STENCIL_MODE <<expectNext stencil_mode_name "Expected an identifier for stencil mode.">> stencil_mode_declarator_list SEMICOLON
  public static boolean stencil_mode_declaration(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "stencil_mode_declaration")) return false;
    if (!nextTokenIs(b, STENCIL_MODE)) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_, STENCIL_MODE_DECLARATION, null);
    r = consumeToken(b, STENCIL_MODE);
    p = r; // pin = 1
    r = r && report_error_(b, expectNext(b, l + 1, GdsParser::stencil_mode_name, "Expected an identifier for stencil mode."));
    r = p && report_error_(b, stencil_mode_declarator_list(b, l + 1)) && r;
    r = p && consumeToken(b, SEMICOLON) && r;
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  /* ********************************************************** */
  // stencil_mode_name (COMMA <<expectNext stencil_mode_name "Expected an identifier for stencil mode.">> stencil_mode_name)*
  public static boolean stencil_mode_declarator_list(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "stencil_mode_declarator_list")) return false;
    if (!nextTokenIs(b, "<stencil mode declarator list>", IDENTIFIER, INT_CONSTANT)) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_, STENCIL_MODE_DECLARATOR_LIST, "<stencil mode declarator list>");
    r = stencil_mode_name(b, l + 1);
    p = r; // pin = 1
    r = r && stencil_mode_declarator_list_1(b, l + 1);
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  // (COMMA <<expectNext stencil_mode_name "Expected an identifier for stencil mode.">> stencil_mode_name)*
  private static boolean stencil_mode_declarator_list_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "stencil_mode_declarator_list_1")) return false;
    while (true) {
      int c = current_position_(b);
      if (!stencil_mode_declarator_list_1_0(b, l + 1)) break;
      if (!empty_element_parsed_guard_(b, "stencil_mode_declarator_list_1", c)) break;
    }
    return true;
  }

  // COMMA <<expectNext stencil_mode_name "Expected an identifier for stencil mode.">> stencil_mode_name
  private static boolean stencil_mode_declarator_list_1_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "stencil_mode_declarator_list_1_0")) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_);
    r = consumeToken(b, COMMA);
    p = r; // pin = 1
    r = r && report_error_(b, expectNext(b, l + 1, GdsParser::stencil_mode_name, "Expected an identifier for stencil mode."));
    r = p && stencil_mode_name(b, l + 1) && r;
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  /* ********************************************************** */
  // IDENTIFIER | INT_CONSTANT
  public static boolean stencil_mode_name(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "stencil_mode_name")) return false;
    if (!nextTokenIs(b, "<stencil mode name>", IDENTIFIER, INT_CONSTANT)) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, STENCIL_MODE_NAME, "<stencil mode name>");
    r = consumeToken(b, IDENTIFIER);
    if (!r) r = consumeToken(b, INT_CONSTANT);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  /* ********************************************************** */
  // CURLY_BRACKET_OPEN struct_member_list CURLY_BRACKET_CLOSE
  public static boolean struct_block(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "struct_block")) return false;
    if (!nextTokenIs(b, CURLY_BRACKET_OPEN)) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_, STRUCT_BLOCK, null);
    r = consumeToken(b, CURLY_BRACKET_OPEN);
    p = r; // pin = 1
    r = r && report_error_(b, struct_member_list(b, l + 1));
    r = p && consumeToken(b, CURLY_BRACKET_CLOSE) && r;
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  /* ********************************************************** */
  // STRUCT struct_name_decl <<expectNext CURLY_BRACKET_OPEN "Expected a '{'.">> struct_block <<expect SEMICOLON "Expected a ';'.">>
  public static boolean struct_declaration(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "struct_declaration")) return false;
    if (!nextTokenIs(b, STRUCT)) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_, STRUCT_DECLARATION, null);
    r = consumeToken(b, STRUCT);
    p = r; // pin = 1
    r = r && report_error_(b, struct_name_decl(b, l + 1));
    r = p && report_error_(b, expectNext(b, l + 1, CURLY_BRACKET_OPEN_parser_, "Expected a '{'.")) && r;
    r = p && report_error_(b, struct_block(b, l + 1)) && r;
    r = p && expect(b, l + 1, SEMICOLON_parser_, "Expected a ';'.") && r;
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  /* ********************************************************** */
  // precision? type array_size? <<expectNext IDENTIFIER "Expected an identifier or '['.">> struct_member_declarator (COMMA struct_member_declarator)*
  // 				  <<expect SEMICOLON "Expected a ',' or ';'.">>
  public static boolean struct_member(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "struct_member")) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_, STRUCT_MEMBER, "<struct member>");
    r = struct_member_0(b, l + 1);
    r = r && type(b, l + 1);
    p = r; // pin = 2
    r = r && report_error_(b, struct_member_2(b, l + 1));
    r = p && report_error_(b, expectNext(b, l + 1, IDENTIFIER_parser_, "Expected an identifier or '['.")) && r;
    r = p && report_error_(b, struct_member_declarator(b, l + 1)) && r;
    r = p && report_error_(b, struct_member_5(b, l + 1)) && r;
    r = p && expect(b, l + 1, SEMICOLON_parser_, "Expected a ',' or ';'.") && r;
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  // precision?
  private static boolean struct_member_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "struct_member_0")) return false;
    precision(b, l + 1);
    return true;
  }

  // array_size?
  private static boolean struct_member_2(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "struct_member_2")) return false;
    array_size(b, l + 1);
    return true;
  }

  // (COMMA struct_member_declarator)*
  private static boolean struct_member_5(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "struct_member_5")) return false;
    while (true) {
      int c = current_position_(b);
      if (!struct_member_5_0(b, l + 1)) break;
      if (!empty_element_parsed_guard_(b, "struct_member_5", c)) break;
    }
    return true;
  }

  // COMMA struct_member_declarator
  private static boolean struct_member_5_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "struct_member_5_0")) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = consumeToken(b, COMMA);
    r = r && struct_member_declarator(b, l + 1);
    exit_section_(b, m, null, r);
    return r;
  }

  /* ********************************************************** */
  // struct_member_name_decl array_size?
  public static boolean struct_member_declarator(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "struct_member_declarator")) return false;
    if (!nextTokenIs(b, IDENTIFIER)) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = struct_member_name_decl(b, l + 1);
    r = r && struct_member_declarator_1(b, l + 1);
    exit_section_(b, m, STRUCT_MEMBER_DECLARATOR, r);
    return r;
  }

  // array_size?
  private static boolean struct_member_declarator_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "struct_member_declarator_1")) return false;
    array_size(b, l + 1);
    return true;
  }

  /* ********************************************************** */
  // !(CURLY_BRACKET_CLOSE | <<eof>>) struct_member
  static boolean struct_member_item(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "struct_member_item")) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_);
    r = struct_member_item_0(b, l + 1);
    p = r; // pin = 1
    r = r && struct_member(b, l + 1);
    exit_section_(b, l, m, r, p, GdsParser::struct_member_recover);
    return r || p;
  }

  // !(CURLY_BRACKET_CLOSE | <<eof>>)
  private static boolean struct_member_item_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "struct_member_item_0")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NOT_);
    r = !struct_member_item_0_0(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  // CURLY_BRACKET_CLOSE | <<eof>>
  private static boolean struct_member_item_0_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "struct_member_item_0_0")) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = consumeToken(b, CURLY_BRACKET_CLOSE);
    if (!r) r = eof(b, l + 1);
    exit_section_(b, m, null, r);
    return r;
  }

  /* ********************************************************** */
  // struct_member_item*
  public static boolean struct_member_list(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "struct_member_list")) return false;
    Marker m = enter_section_(b, l, _NONE_, STRUCT_MEMBER_LIST, "<struct member list>");
    while (true) {
      int c = current_position_(b);
      if (!struct_member_item(b, l + 1)) break;
      if (!empty_element_parsed_guard_(b, "struct_member_list", c)) break;
    }
    exit_section_(b, l, m, true, false, GdsParser::struct_member_list_recover);
    return true;
  }

  /* ********************************************************** */
  // !(CURLY_BRACKET_CLOSE)
  static boolean struct_member_list_recover(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "struct_member_list_recover")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NOT_);
    r = !consumeToken(b, CURLY_BRACKET_CLOSE);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  /* ********************************************************** */
  // IDENTIFIER
  public static boolean struct_member_name_decl(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "struct_member_name_decl")) return false;
    if (!nextTokenIs(b, IDENTIFIER)) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = consumeToken(b, IDENTIFIER);
    exit_section_(b, m, STRUCT_MEMBER_NAME_DECL, r);
    return r;
  }

  /* ********************************************************** */
  // IDENTIFIER
  public static boolean struct_member_name_ref(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "struct_member_name_ref")) return false;
    if (!nextTokenIs(b, IDENTIFIER)) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = consumeToken(b, IDENTIFIER);
    exit_section_(b, m, STRUCT_MEMBER_NAME_REF, r);
    return r;
  }

  /* ********************************************************** */
  // !(CURLY_BRACKET_CLOSE | precision | type)
  static boolean struct_member_recover(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "struct_member_recover")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NOT_);
    r = !struct_member_recover_0(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  // CURLY_BRACKET_CLOSE | precision | type
  private static boolean struct_member_recover_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "struct_member_recover_0")) return false;
    boolean r;
    r = consumeToken(b, CURLY_BRACKET_CLOSE);
    if (!r) r = precision(b, l + 1);
    if (!r) r = type(b, l + 1);
    return r;
  }

  /* ********************************************************** */
  // IDENTIFIER
  public static boolean struct_name_decl(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "struct_name_decl")) return false;
    if (!nextTokenIs(b, IDENTIFIER)) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = consumeToken(b, IDENTIFIER);
    exit_section_(b, m, STRUCT_NAME_DECL, r);
    return r;
  }

  /* ********************************************************** */
  // IDENTIFIER
  public static boolean struct_name_ref(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "struct_name_ref")) return false;
    if (!nextTokenIs(b, IDENTIFIER)) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = consumeToken(b, IDENTIFIER);
    exit_section_(b, m, STRUCT_NAME_REF, r);
    return r;
  }

  /* ********************************************************** */
  // CURLY_BRACKET_OPEN switch_body CURLY_BRACKET_CLOSE
  public static boolean switch_block(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "switch_block")) return false;
    if (!nextTokenIs(b, CURLY_BRACKET_OPEN)) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_, SWITCH_BLOCK, null);
    r = consumeToken(b, CURLY_BRACKET_OPEN);
    p = r; // pin = 1
    r = r && report_error_(b, switch_body(b, l + 1));
    r = p && consumeToken(b, CURLY_BRACKET_CLOSE) && r;
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  /* ********************************************************** */
  // case_clause*
  public static boolean switch_body(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "switch_body")) return false;
    Marker m = enter_section_(b, l, _NONE_, SWITCH_BODY, "<switch body>");
    while (true) {
      int c = current_position_(b);
      if (!case_clause(b, l + 1)) break;
      if (!empty_element_parsed_guard_(b, "switch_body", c)) break;
    }
    exit_section_(b, l, m, true, false, GdsParser::switch_body_recover);
    return true;
  }

  /* ********************************************************** */
  // !(CURLY_BRACKET_CLOSE)
  static boolean switch_body_recover(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "switch_body_recover")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NOT_);
    r = !consumeToken(b, CURLY_BRACKET_CLOSE);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  /* ********************************************************** */
  // CF_SWITCH <<expect PARENTHESIS_OPEN "Expected a '(' after 'switch'.">> expression <<expect PARENTHESIS_CLOSE "Expected a ')'.">>
  // 					 <<expectNext CURLY_BRACKET_OPEN "Expected a '{' after 'switch'.">> switch_block
  public static boolean switch_statement(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "switch_statement")) return false;
    if (!nextTokenIs(b, CF_SWITCH)) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_, SWITCH_STATEMENT, null);
    r = consumeToken(b, CF_SWITCH);
    p = r; // pin = 1
    r = r && report_error_(b, expect(b, l + 1, PARENTHESIS_OPEN_parser_, "Expected a '(' after 'switch'."));
    r = p && report_error_(b, expression(b, l + 1)) && r;
    r = p && report_error_(b, expect(b, l + 1, PARENTHESIS_CLOSE_parser_, "Expected a ')'.")) && r;
    r = p && report_error_(b, expectNext(b, l + 1, CURLY_BRACKET_OPEN_parser_, "Expected a '{' after 'switch'.")) && r;
    r = p && switch_block(b, l + 1) && r;
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  /* ********************************************************** */
  // shader_type_declaration
  // 		    		    | render_mode_declaration
  // 		    		    | stencil_mode_declaration
  // 		    		    | uniform_group_declaration
  // 		    		    | uniform_declaration
  // 		    		    | constant_declaration
  // 		    		    | varying_declaration
  // 		    		    | function_declaration
  // 		    		    | struct_declaration
  public static boolean top_level_declaration(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "top_level_declaration")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, TOP_LEVEL_DECLARATION, "<declaration>");
    r = shader_type_declaration(b, l + 1);
    if (!r) r = render_mode_declaration(b, l + 1);
    if (!r) r = stencil_mode_declaration(b, l + 1);
    if (!r) r = uniform_group_declaration(b, l + 1);
    if (!r) r = uniform_declaration(b, l + 1);
    if (!r) r = constant_declaration(b, l + 1);
    if (!r) r = varying_declaration(b, l + 1);
    if (!r) r = function_declaration(b, l + 1);
    if (!r) r = struct_declaration(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  /* ********************************************************** */
  // primitive_type
  //        | TYPE_SAMPLER2D
  //        | TYPE_ISAMPLER2D
  //        | TYPE_USAMPLER2D
  //        | TYPE_SAMPLER2DARRAY
  //        | TYPE_ISAMPLER2DARRAY
  //        | TYPE_USAMPLER2DARRAY
  //        | TYPE_SAMPLER3D
  //        | TYPE_ISAMPLER3D
  //        | TYPE_USAMPLER3D
  //        | TYPE_SAMPLERCUBE
  //        | TYPE_SAMPLERCUBEARRAY
  //        | TYPE_SAMPLEREXT
  //        | struct_name_ref
  public static boolean type(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "type")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, TYPE, "<type>");
    r = primitive_type(b, l + 1);
    if (!r) r = consumeToken(b, TYPE_SAMPLER2D);
    if (!r) r = consumeToken(b, TYPE_ISAMPLER2D);
    if (!r) r = consumeToken(b, TYPE_USAMPLER2D);
    if (!r) r = consumeToken(b, TYPE_SAMPLER2DARRAY);
    if (!r) r = consumeToken(b, TYPE_ISAMPLER2DARRAY);
    if (!r) r = consumeToken(b, TYPE_USAMPLER2DARRAY);
    if (!r) r = consumeToken(b, TYPE_SAMPLER3D);
    if (!r) r = consumeToken(b, TYPE_ISAMPLER3D);
    if (!r) r = consumeToken(b, TYPE_USAMPLER3D);
    if (!r) r = consumeToken(b, TYPE_SAMPLERCUBE);
    if (!r) r = consumeToken(b, TYPE_SAMPLERCUBEARRAY);
    if (!r) r = consumeToken(b, TYPE_SAMPLEREXT);
    if (!r) r = struct_name_ref(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  /* ********************************************************** */
  // (OP_NOT | OP_BIT_INVERT | OP_ADD | OP_SUB) unary_expr | (OP_INCREMENT | OP_DECREMENT)? postfix_expr
  public static boolean unary_expr(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "unary_expr")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _COLLAPSE_, UNARY_EXPR, "<expression>");
    r = unary_expr_0(b, l + 1);
    if (!r) r = unary_expr_1(b, l + 1);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  // (OP_NOT | OP_BIT_INVERT | OP_ADD | OP_SUB) unary_expr
  private static boolean unary_expr_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "unary_expr_0")) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = unary_expr_0_0(b, l + 1);
    r = r && unary_expr(b, l + 1);
    exit_section_(b, m, null, r);
    return r;
  }

  // OP_NOT | OP_BIT_INVERT | OP_ADD | OP_SUB
  private static boolean unary_expr_0_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "unary_expr_0_0")) return false;
    boolean r;
    r = consumeTokenFast(b, OP_NOT);
    if (!r) r = consumeTokenFast(b, OP_BIT_INVERT);
    if (!r) r = consumeTokenFast(b, OP_ADD);
    if (!r) r = consumeTokenFast(b, OP_SUB);
    return r;
  }

  // (OP_INCREMENT | OP_DECREMENT)? postfix_expr
  private static boolean unary_expr_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "unary_expr_1")) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = unary_expr_1_0(b, l + 1);
    r = r && postfix_expr(b, l + 1);
    exit_section_(b, m, null, r);
    return r;
  }

  // (OP_INCREMENT | OP_DECREMENT)?
  private static boolean unary_expr_1_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "unary_expr_1_0")) return false;
    unary_expr_1_0_0(b, l + 1);
    return true;
  }

  // OP_INCREMENT | OP_DECREMENT
  private static boolean unary_expr_1_0_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "unary_expr_1_0_0")) return false;
    boolean r;
    r = consumeTokenFast(b, OP_INCREMENT);
    if (!r) r = consumeTokenFast(b, OP_DECREMENT);
    return r;
  }

  /* ********************************************************** */
  // uniform_header precision? <<expectNext type "Expected data type.">> type array_size? <<expectNext IDENTIFIER "Expected an identifier or '['.">> variable_name_decl array_size? hint_section?
  // 						(OP_ASSIGN expression)? <<expect SEMICOLON "Expected a ';'.">>
  public static boolean uniform_declaration(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "uniform_declaration")) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_, UNIFORM_DECLARATION, "<uniform declaration>");
    r = uniform_header(b, l + 1);
    p = r; // pin = 1
    r = r && report_error_(b, uniform_declaration_1(b, l + 1));
    r = p && report_error_(b, expectNext(b, l + 1, GdsParser::type, "Expected data type.")) && r;
    r = p && report_error_(b, type(b, l + 1)) && r;
    r = p && report_error_(b, uniform_declaration_4(b, l + 1)) && r;
    r = p && report_error_(b, expectNext(b, l + 1, IDENTIFIER_parser_, "Expected an identifier or '['.")) && r;
    r = p && report_error_(b, variable_name_decl(b, l + 1)) && r;
    r = p && report_error_(b, uniform_declaration_7(b, l + 1)) && r;
    r = p && report_error_(b, uniform_declaration_8(b, l + 1)) && r;
    r = p && report_error_(b, uniform_declaration_9(b, l + 1)) && r;
    r = p && expect(b, l + 1, SEMICOLON_parser_, "Expected a ';'.") && r;
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  // precision?
  private static boolean uniform_declaration_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "uniform_declaration_1")) return false;
    precision(b, l + 1);
    return true;
  }

  // array_size?
  private static boolean uniform_declaration_4(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "uniform_declaration_4")) return false;
    array_size(b, l + 1);
    return true;
  }

  // array_size?
  private static boolean uniform_declaration_7(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "uniform_declaration_7")) return false;
    array_size(b, l + 1);
    return true;
  }

  // hint_section?
  private static boolean uniform_declaration_8(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "uniform_declaration_8")) return false;
    hint_section(b, l + 1);
    return true;
  }

  // (OP_ASSIGN expression)?
  private static boolean uniform_declaration_9(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "uniform_declaration_9")) return false;
    uniform_declaration_9_0(b, l + 1);
    return true;
  }

  // OP_ASSIGN expression
  private static boolean uniform_declaration_9_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "uniform_declaration_9_0")) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = consumeToken(b, OP_ASSIGN);
    r = r && expression(b, l + 1);
    exit_section_(b, m, null, r);
    return r;
  }

  /* ********************************************************** */
  // UNIFORM_GROUP uniform_group_name? (PERIOD uniform_group_name)* SEMICOLON
  public static boolean uniform_group_declaration(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "uniform_group_declaration")) return false;
    if (!nextTokenIs(b, UNIFORM_GROUP)) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_, UNIFORM_GROUP_DECLARATION, null);
    r = consumeToken(b, UNIFORM_GROUP);
    p = r; // pin = 1
    r = r && report_error_(b, uniform_group_declaration_1(b, l + 1));
    r = p && report_error_(b, uniform_group_declaration_2(b, l + 1)) && r;
    r = p && consumeToken(b, SEMICOLON) && r;
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  // uniform_group_name?
  private static boolean uniform_group_declaration_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "uniform_group_declaration_1")) return false;
    uniform_group_name(b, l + 1);
    return true;
  }

  // (PERIOD uniform_group_name)*
  private static boolean uniform_group_declaration_2(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "uniform_group_declaration_2")) return false;
    while (true) {
      int c = current_position_(b);
      if (!uniform_group_declaration_2_0(b, l + 1)) break;
      if (!empty_element_parsed_guard_(b, "uniform_group_declaration_2", c)) break;
    }
    return true;
  }

  // PERIOD uniform_group_name
  private static boolean uniform_group_declaration_2_0(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "uniform_group_declaration_2_0")) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = consumeToken(b, PERIOD);
    r = r && uniform_group_name(b, l + 1);
    exit_section_(b, m, null, r);
    return r;
  }

  /* ********************************************************** */
  // IDENTIFIER
  public static boolean uniform_group_name(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "uniform_group_name")) return false;
    if (!nextTokenIs(b, IDENTIFIER)) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = consumeToken(b, IDENTIFIER);
    exit_section_(b, m, UNIFORM_GROUP_NAME, r);
    return r;
  }

  /* ********************************************************** */
  // qualified_uniform_header | UNIFORM
  public static boolean uniform_header(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "uniform_header")) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, UNIFORM_HEADER, "<uniform header>");
    r = qualified_uniform_header(b, l + 1);
    if (!r) r = consumeToken(b, UNIFORM);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  /* ********************************************************** */
  // GLOBAL | INSTANCE
  public static boolean uniform_qualifier(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "uniform_qualifier")) return false;
    if (!nextTokenIs(b, "<uniform qualifier>", GLOBAL, INSTANCE)) return false;
    boolean r;
    Marker m = enter_section_(b, l, _NONE_, UNIFORM_QUALIFIER, "<uniform qualifier>");
    r = consumeToken(b, GLOBAL);
    if (!r) r = consumeToken(b, INSTANCE);
    exit_section_(b, l, m, r, false, null);
    return r;
  }

  /* ********************************************************** */
  // IDENTIFIER
  public static boolean variable_name_decl(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "variable_name_decl")) return false;
    if (!nextTokenIs(b, IDENTIFIER)) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = consumeToken(b, IDENTIFIER);
    exit_section_(b, m, VARIABLE_NAME_DECL, r);
    return r;
  }

  /* ********************************************************** */
  // IDENTIFIER
  public static boolean variable_name_ref(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "variable_name_ref")) return false;
    if (!nextTokenIs(b, IDENTIFIER)) return false;
    boolean r;
    Marker m = enter_section_(b);
    r = consumeToken(b, IDENTIFIER);
    exit_section_(b, m, VARIABLE_NAME_REF, r);
    return r;
  }

  /* ********************************************************** */
  // VARYING interpolation_qualifier? precision? <<expectNext type "Expected data type.">> type array_size? <<expectNext IDENTIFIER "Expected an identifier or '['.">> variable_name_decl array_size?
  // 						<<expect SEMICOLON "Expected a ';'.">>
  public static boolean varying_declaration(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "varying_declaration")) return false;
    if (!nextTokenIs(b, VARYING)) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_, VARYING_DECLARATION, null);
    r = consumeToken(b, VARYING);
    p = r; // pin = 1
    r = r && report_error_(b, varying_declaration_1(b, l + 1));
    r = p && report_error_(b, varying_declaration_2(b, l + 1)) && r;
    r = p && report_error_(b, expectNext(b, l + 1, GdsParser::type, "Expected data type.")) && r;
    r = p && report_error_(b, type(b, l + 1)) && r;
    r = p && report_error_(b, varying_declaration_5(b, l + 1)) && r;
    r = p && report_error_(b, expectNext(b, l + 1, IDENTIFIER_parser_, "Expected an identifier or '['.")) && r;
    r = p && report_error_(b, variable_name_decl(b, l + 1)) && r;
    r = p && report_error_(b, varying_declaration_8(b, l + 1)) && r;
    r = p && expect(b, l + 1, SEMICOLON_parser_, "Expected a ';'.") && r;
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  // interpolation_qualifier?
  private static boolean varying_declaration_1(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "varying_declaration_1")) return false;
    interpolation_qualifier(b, l + 1);
    return true;
  }

  // precision?
  private static boolean varying_declaration_2(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "varying_declaration_2")) return false;
    precision(b, l + 1);
    return true;
  }

  // array_size?
  private static boolean varying_declaration_5(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "varying_declaration_5")) return false;
    array_size(b, l + 1);
    return true;
  }

  // array_size?
  private static boolean varying_declaration_8(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "varying_declaration_8")) return false;
    array_size(b, l + 1);
    return true;
  }

  /* ********************************************************** */
  // CF_WHILE <<expect PARENTHESIS_OPEN "Expected a '(' after 'while'.">> expression <<expect PARENTHESIS_CLOSE "Expected a ')'.">> statement_body
  public static boolean while_statement(PsiBuilder b, int l) {
    if (!recursion_guard_(b, l, "while_statement")) return false;
    if (!nextTokenIs(b, CF_WHILE)) return false;
    boolean r, p;
    Marker m = enter_section_(b, l, _NONE_, WHILE_STATEMENT, null);
    r = consumeToken(b, CF_WHILE);
    p = r; // pin = 1
    r = r && report_error_(b, expect(b, l + 1, PARENTHESIS_OPEN_parser_, "Expected a '(' after 'while'."));
    r = p && report_error_(b, expression(b, l + 1)) && r;
    r = p && report_error_(b, expect(b, l + 1, PARENTHESIS_CLOSE_parser_, "Expected a ')'.")) && r;
    r = p && statement_body(b, l + 1) && r;
    exit_section_(b, l, m, r, p, null);
    return r || p;
  }

  static final Parser CF_WHILE_parser_ = (b, l) -> consumeToken(b, CF_WHILE);
  static final Parser COLON_parser_ = (b, l) -> consumeToken(b, COLON);
  static final Parser COMMA_parser_ = (b, l) -> consumeToken(b, COMMA);
  static final Parser CURLY_BRACKET_OPEN_parser_ = (b, l) -> consumeToken(b, CURLY_BRACKET_OPEN);
  static final Parser IDENTIFIER_parser_ = (b, l) -> consumeToken(b, IDENTIFIER);
  static final Parser OP_ASSIGN_parser_ = (b, l) -> consumeToken(b, OP_ASSIGN);
  static final Parser PARENTHESIS_CLOSE_parser_ = (b, l) -> consumeToken(b, PARENTHESIS_CLOSE);
  static final Parser PARENTHESIS_OPEN_parser_ = (b, l) -> consumeToken(b, PARENTHESIS_OPEN);
  static final Parser SEMICOLON_parser_ = (b, l) -> consumeToken(b, SEMICOLON);
  static final Parser UNIFORM_parser_ = (b, l) -> consumeToken(b, UNIFORM);
}
