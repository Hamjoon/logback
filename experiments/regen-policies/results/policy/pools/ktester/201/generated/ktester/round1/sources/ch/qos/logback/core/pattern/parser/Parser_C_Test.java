package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.InOrder;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import ch.qos.logback.core.spi.ScanException;
import java.util.function.Supplier;
import static org.mockito.ArgumentMatchers.anyString;

@ExtendWith(MockitoExtension.class)
class Parser_C_Test {

    /**
     * Helper to create a mocked {@link Token}.
     */
//     private Token mockToken(int type, Object value) {
//         Token token = mock(Token.class);
//         when(token.getType()).thenReturn(type);
//         when(token.getValue()).thenReturn(value);
//         return token;
//     }

    /**
     * Verify that when the current token is a SIMPLE_KEYWORD, {@code C()} delegates to {@code SINGLE()}
     * and returns a {@link SimpleKeywordNode} containing the expected keyword.
     */
    @Test
    void whenSimpleKeyword_thenCReturnsSimpleKeywordNode() throws ScanException {
        // pattern: %msg  -> tokens: PERCENT, SIMPLE_KEYWORD("msg")
        Parser<Object> parser = new Parser<>("%msg");
        // Move the pointer from the PERCENT token to the SIMPLE_KEYWORD token
        // now current token is SIMPLE_KEYWORD
        parser.advanceTokenPointer();
        FormattingNode result = parser.C();
        assertNotNull(result, "C() should not return null");
        assertTrue(result instanceof SimpleKeywordNode, "Result should be a SimpleKeywordNode for a simple keyword");
        SimpleKeywordNode skNode = (SimpleKeywordNode) result;
        assertEquals("msg", skNode.getValue().toString(), "Keyword stored in SimpleKeywordNode should match the pattern");
    }

    /**
     * Verify that when the current token is a COMPOSITE_KEYWORD, {@code C()} delegates to {@code COMPOSITE()}
     * and returns a {@link CompositeNode} whose child is the expected {@link SimpleKeywordNode}.
     */
    @Test
    void whenCompositeKeyword_thenCReturnsCompositeNode() throws ScanException {
        // pattern: %(%child)  -> tokens: PERCENT, COMPOSITE_KEYWORD(BARE), LEFT_PARENTHESIS, SIMPLE_KEYWORD("child"), RIGHT_PARENTHESIS
        Parser<Object> parser = new Parser<>("%(%child)");
        // Advance past the leading PERCENT token so that the current token is the COMPOSITE_KEYWORD token
        // now current token is COMPOSITE_KEYWORD
        parser.advanceTokenPointer();
        FormattingNode result = parser.C();
        assertNotNull(result, "C() should not return null");
        assertTrue(result instanceof CompositeNode, "Result should be a CompositeNode for a composite keyword");
        CompositeNode compNode = (CompositeNode) result;
        // The composite keyword for a bare composite is stored in the token value; it should be the same as BARE
        String expectedBare = Token.BARE_COMPOSITE_KEYWORD_TOKEN.getValue().toString();
        assertEquals(expectedBare, compNode.getValue().toString(), "CompositeNode keyword should be the bare composite keyword");
        // Verify the child node
        Node child = compNode.getChildNode();
        assertNotNull(child, "CompositeNode should have a child node");
        assertTrue(child instanceof SimpleKeywordNode, "Child of CompositeNode should be a SimpleKeywordNode");
        SimpleKeywordNode childSk = (SimpleKeywordNode) child;
        assertEquals("child", childSk.getValue().toString(), "Child SimpleKeywordNode should contain the keyword from the pattern");
    }

//     @Test
//     @DisplayName("C() throws IllegalArgumentException when current token is null")
//     void whenCurrentTokenIsNull_thenExpectNotNullThrows() {
//         Parser<Object> realParser = new Parser<>("");
//         Parser<Object> parser = spy(realParser);
//         // stub getCurentToken() to return null
//         doReturn(null).when(parser).getCurentToken();
//         // The real expectNotNull implementation should raise an IllegalArgumentException (or subclass)
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, parser::C, "C() should propagate the IllegalArgumentException from expectNotNull");
//         assertTrue(thrown.getMessage().contains("a LEFT_PARENTHESIS or KEYWORD"));
//     }

//     @Test
//     @DisplayName("C() delegates to SINGLE() for SIMPLE_KEYWORD and returns its result")
//     void whenSimpleKeyword_thenCallsSingleAndReturnsResult() throws Exception {
//         Parser<Object> realParser = new Parser<>("");
//         Parser<Object> parser = spy(realParser);
//         Token simpleToken = mockToken(Token.SIMPLE_KEYWORD, "myKeyword");
//         doReturn(simpleToken).when(parser).getCurentToken();
//         FormattingNode mockNode = mock(FormattingNode.class);
//         doReturn(mockNode).when(parser).SINGLE();
//         FormattingNode result = parser.C();
//         // verify SINGLE() was called exactly once and advanceTokenPointer() was NOT called
//         verify(parser, times(1)).SINGLE();
//         verify(parser, never()).advanceTokenPointer();
//         assertSame(mockNode, result, "C() should return the FormattingNode produced by SINGLE()");
//     }

//     @Test
//     @DisplayName("C() delegates to COMPOSITE() for COMPOSITE_KEYWORD, advances pointer first")
//     void whenCompositeKeyword_thenAdvancesThenCallsComposite() throws Exception {
//         Parser<Object> realParser = new Parser<>("");
//         Parser<Object> parser = spy(realParser);
//         Token compToken = mockToken(Token.COMPOSITE_KEYWORD, "myComposite");
//         doReturn(compToken).when(parser).getCurentToken();
//         FormattingNode mockNode = mock(FormattingNode.class);
//         doReturn(mockNode).when(parser).COMPOSITE(anyString());
//         FormattingNode result = parser.C();
//         // verify order: advanceTokenPointer() -> COMPOSITE()
//         InOrder inOrder = inOrder(parser);
//         inOrder.verify(parser).advanceTokenPointer();
//         inOrder.verify(parser).COMPOSITE("myComposite");
//         assertSame(mockNode, result, "C() should return the FormattingNode produced by COMPOSITE()");
//     }

//     @Test
//     @DisplayName("C() throws IllegalStateException for unexpected token type")
//     void whenUnexpectedToken_thenIllegalStateException() {
//         Parser<Object> realParser = new Parser<>("");
//         Parser<Object> parser = spy(realParser);
//         // use a type that is neither SIMPLE_KEYWORD nor COMPOSITE_KEYWORD
//         Token unexpected = mockToken(999, "foo");
//         doReturn(unexpected).when(parser).getCurentToken();
//         IllegalStateException ex = assertThrows(IllegalStateException.class, parser::C, "C() should throw IllegalStateException for unknown token types");
//         assertTrue(ex.getMessage().contains("Unexpected token"));
//     }

//     @Test
//     @DisplayName("C() propagates ScanException thrown by SINGLE()")
//     void whenSingleThrowsScanException_thenPropagates() throws Exception {
//         Parser<Object> realParser = new Parser<>("");
//         Parser<Object> parser = spy(realParser);
//         Token simpleToken = mockToken(Token.SIMPLE_KEYWORD, "kw");
//         doReturn(simpleToken).when(parser).getCurentToken();
//         ScanException scanEx = new ScanException("boom");
//         doThrow(scanEx).when(parser).SINGLE();
//         ScanException thrown = assertThrows(ScanException.class, parser::C, "C() must let ScanException from SINGLE() bubble up");
//         assertSame(scanEx, thrown);
//     }

//     @Test
//     @DisplayName("C() propagates ScanException thrown by COMPOSITE()")
//     void whenCompositeThrowsScanException_thenPropagates() throws Exception {
//         Parser<Object> realParser = new Parser<>("");
//         Parser<Object> parser = spy(realParser);
//         Token compToken = mockToken(Token.COMPOSITE_KEYWORD, "kw");
//         doReturn(compToken).when(parser).getCurentToken();
//         ScanException scanEx = new ScanException("boom");
//         doThrow(scanEx).when(parser).COMPOSITE(anyString());
//         ScanException thrown = assertThrows(ScanException.class, parser::C, "C() must let ScanException from COMPOSITE() bubble up");
//         assertSame(scanEx, thrown);
//     }

//     @Test
//     @DisplayName("Pointer is unchanged after processing SIMPLE_KEYWORD")
//     void whenSimpleKeyword_pointerUnchanged() throws Exception {
//         Parser<Object> realParser = new Parser<>("");
//         Parser<Object> parser = spy(realParser);
//         // explicit start value
//         parser.pointer = 0;
//         Token simpleToken = mockToken(Token.SIMPLE_KEYWORD, "kw");
//         doReturn(simpleToken).when(parser).getCurentToken();
//         doReturn(mock(FormattingNode.class)).when(parser).SINGLE();
//         parser.C();
//         assertEquals(0, parser.pointer, "Pointer must stay at 0 after SIMPLE_KEYWORD processing");
//     }

//     @Test
//     @DisplayName("Pointer is incremented after processing COMPOSITE_KEYWORD")
//     void whenCompositeKeyword_pointerIncremented() throws Exception {
//         Parser<Object> realParser = new Parser<>("");
//         Parser<Object> parser = spy(realParser);
//         // start at 0
//         parser.pointer = 0;
//         Token compToken = mockToken(Token.COMPOSITE_KEYWORD, "kw");
//         doReturn(compToken).when(parser).getCurentToken();
//         doReturn(mock(FormattingNode.class)).when(parser).COMPOSITE(anyString());
//         parser.C();
//         assertEquals(1, parser.pointer, "Pointer must be incremented by advanceTokenPointer()");
//     }

//     @Test
//     @DisplayName("C() forwards empty string keyword to COMPOSITE()")
//     void whenCompositeKeywordEmptyString_thenForwarded() throws Exception {
//         Parser<Object> realParser = new Parser<>("");
//         Parser<Object> parser = spy(realParser);
//         Token compToken = mockToken(Token.COMPOSITE_KEYWORD, "");
//         doReturn(compToken).when(parser).getCurentToken();
//         FormattingNode mockNode = mock(FormattingNode.class);
//         doReturn(mockNode).when(parser).COMPOSITE("");
//         FormattingNode result = parser.C();
//         verify(parser).COMPOSITE("");
//         assertSame(mockNode, result);
//     }

//     @Test
//     @DisplayName("C() forwards the special keyword \"replace\" to COMPOSITE()")
//     void whenCompositeKeywordReplace_thenForwarded() throws Exception {
//         Parser<Object> realParser = new Parser<>("");
//         Parser<Object> parser = spy(realParser);
//         Token compToken = mockToken(Token.COMPOSITE_KEYWORD, Parser.REPLACE_CONVERTER_WORD);
//         doReturn(compToken).when(parser).getCurentToken();
//         FormattingNode mockNode = mock(FormattingNode.class);
//         doReturn(mockNode).when(parser).COMPOSITE(Parser.REPLACE_CONVERTER_WORD);
//         FormattingNode result = parser.C();
//         verify(parser).COMPOSITE(Parser.REPLACE_CONVERTER_WORD);
//         assertSame(mockNode, result);
//     }

//     @Test
//     @DisplayName("C() forwards a keyword containing spaces to COMPOSITE()")
//     void whenCompositeKeywordWithSpaces_thenForwarded() throws Exception {
//         Parser<Object> realParser = new Parser<>("");
//         Parser<Object> parser = spy(realParser);
//         String spaced = "key with spaces";
//         Token compToken = mockToken(Token.COMPOSITE_KEYWORD, spaced);
//         doReturn(compToken).when(parser).getCurentToken();
//         FormattingNode mockNode = mock(FormattingNode.class);
//         doReturn(mockNode).when(parser).COMPOSITE(spaced);
//         FormattingNode result = parser.C();
//         verify(parser).COMPOSITE(spaced);
//         assertSame(mockNode, result);
//     }

//     @Test
//     @DisplayName("C() throws NullPointerException when COMPOSITE keyword token value is null")
//     void whenCompositeKeywordNullValue_thenNPE() {
//         Parser<Object> realParser = new Parser<>("");
//         Parser<Object> parser = spy(realParser);
//         Token compToken = mockToken(Token.COMPOSITE_KEYWORD, null);
//         doReturn(compToken).when(parser).getCurentToken();
//         // advanceTokenPointer() is allowed to run (real implementation)
//         // The NPE will happen inside C() when t.getValue().toString() is evaluated
//         assertThrows(NullPointerException.class, parser::C, "C() should propagate NullPointerException when token value is null");
//     }

//     @Test
//     @DisplayName("C() propagates RuntimeException thrown by advanceTokenPointer()")
//     void whenAdvanceTokenPointerThrows_thenPropagates() {
//         Parser<Object> realParser = new Parser<>("");
//         Parser<Object> parser = spy(realParser);
//         Token compToken = mockToken(Token.COMPOSITE_KEYWORD, "kw");
//         doReturn(compToken).when(parser).getCurentToken();
//         doThrow(new IllegalStateException("pointer broken")).when(parser).advanceTokenPointer();
//         IllegalStateException ex = assertThrows(IllegalStateException.class, parser::C, "C() must let exceptions from advanceTokenPointer() bubble up");
//         assertEquals("pointer broken", ex.getMessage());
//     }
}