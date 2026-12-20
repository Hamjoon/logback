package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.ScanException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import org.junit.jupiter.params.provider.Arguments;

class Parser_C_Test {

    /**
     * Creates a {@link Parser} instance with the supplied token list.
     */
    private Parser<Object> createParserWithTokens(List<Token> tokens) throws Exception {
        // The real constructor expects a pattern string; we can pass an empty one.
        Parser<Object> parser = new Parser<>("");
        // Inject the token list via reflection.
        Field tokenListField = Parser.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);
        tokenListField.set(parser, tokens);
        // Reset pointer to the start.
        Field pointerField = Parser.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        pointerField.setInt(parser, 0);
        return parser;
    }

    /**
     * Reads the private {@code pointer} field from a parser instance.
     */
    private int getPointer(Parser<?> parser) throws Exception {
        Field pointerField = Parser.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        return pointerField.getInt(parser);
    }

    /**
     * Creates a mock {@link Token} with the given type and value (may be null).
     */
//     private Token mockToken(int type, Object value) {
//         Token token = mock(Token.class);
//         when(token.getType()).thenReturn(type);
//         when(token.getValue()).thenReturn(value);
//         return token;
//     }

    static Stream<Arguments> simpleKeywordProvider() {
        // tokenValue, expectException, exceptionClass
        return Stream.of(// normal value
        Arguments.of("any", false, null), // null value – still valid
        Arguments.of(null, false, null));
    }

    static Stream<Arguments> compositeKeywordProvider() {
        // tokenValue, expectException, exceptionClass
        return Stream.of(Arguments.of("replace", false, null), Arguments.of("custom", false, null), // empty string
        Arguments.of("", false, null), // null -> NPE
        Arguments.of(null, true, NullPointerException.class));
    }

    /**
     * Test the {@code C()} method when the current token is a SIMPLE_KEYWORD.
     * The method should delegate to {@code SINGLE()} and return a {@link SimpleKeywordNode}
     * representing the keyword.
     */
//     @Test
//     void testCWithSimpleKeyword() throws Exception {
//         Token token = mockToken(Token.SIMPLE_KEYWORD, tokenValue);
//         Parser<Object> realParser = createParserWithTokens(Collections.singletonList(token));
//         Parser<Object> parser = Mockito.spy(realParser);
//         FormattingNode expectedNode = mock(FormattingNode.class);
//         doReturn(expectedNode).when(parser).SINGLE();
//         if (expectException) {
//             assertThrows(excClass, parser::C);
//         } else {
//             FormattingNode result = parser.C();
//             assertSame(expectedNode, result, "C() should return the node produced by SINGLE()");
//             verify(parser, times(1)).SINGLE();
//             verify(parser, never()).COMPOSITE(anyString());
//         }
//     }

    /**
     * Test the {@code C()} method when the current token is a COMPOSITE_KEYWORD.
     * The method should advance the pointer and return a {@link CompositeNode}
     * whose child node corresponds to the keyword.
     */
//     @Test
//     void testCWithCompositeKeyword() throws Exception {
//         // Pattern "%(%child)" -> tokens: PERCENT, LEFT_PARENTHESIS, COMPOSITE_KEYWORD("child"), RIGHT_PARENTHESIS
//         Parser<Object> parser = new Parser<>("%(%child)");
//         // Move past PERCENT
//         parser.advanceTokenPointer();
//         // Move past LEFT_PARENTHESIS, now at COMPOSITE_KEYWORD("child")
//         parser.advanceTokenPointer();
//         // invoke the method under test
//         FormattingNode node = parser.C();
//         assertNotNull(node, "C() should not return null");
//         assertTrue(node instanceof CompositeNode, "When the token is COMPOSITE_KEYWORD, C() must return a CompositeNode");
//         CompositeNode compNode = (CompositeNode) node;
//         // The CompositeNode should contain a child node representing the keyword "child"
//         assertNotNull(compNode.getChildNode(), "CompositeNode must have a child node");
//         assertTrue(compNode.getChildNode() instanceof SimpleKeywordNode, "The child of the CompositeNode must be a SimpleKeywordNode");
//         SimpleKeywordNode child = (SimpleKeywordNode) compNode.getChildNode();
//         assertEquals("child", child.getKeyword(), "The keyword of the child node must match the COMPOSITE_KEYWORD token value");
//     }

//     @Test
//     void testCWithUnexpectedToken() throws Exception {
//         // Use a token type that is not SIMPLE_KEYWORD or COMPOSITE_KEYWORD.
//         Token token = mockToken(-1, "foo");
//         Parser<Object> parser = Mockito.spy(createParserWithTokens(Collections.singletonList(token)));
//         IllegalStateException ise = assertThrows(IllegalStateException.class, parser::C);
//         assertTrue(ise.getMessage().contains("Unexpected token"), "Exception message should mention 'Unexpected token'");
//         verify(parser, never()).SINGLE();
//         verify(parser, never()).COMPOSITE(anyString());
//     }

    @Test
    void testCWithNullCurrentToken() throws Exception {
        Parser<Object> parser = Mockito.spy(createParserWithTokens(Collections.emptyList()));
        // The method expectNotNull throws IllegalArgumentException (or ScanException);
        // we only assert that an exception is thrown and its message contains the hint.
        Exception ex = assertThrows(RuntimeException.class, parser::C);
        assertTrue(ex.getMessage().contains("LEFT_PARENTHESIS or KEYWORD"), "Exception message should mention required LEFT_PARENTHESIS or KEYWORD");
    }

//     @Test
//     void testCPropagatesScanExceptionFromSingle() throws Exception {
//         Token token = mockToken(Token.SIMPLE_KEYWORD, "any");
//         Parser<Object> parser = Mockito.spy(createParserWithTokens(Collections.singletonList(token)));
//         doThrow(new ScanException("single error")).when(parser).SINGLE();
//         ScanException se = assertThrows(ScanException.class, parser::C);
//         assertEquals("single error", se.getMessage());
//     }

//     @Test
//     void testCPropagatesScanExceptionFromComposite() throws Exception {
//         Token token = mockToken(Token.COMPOSITE_KEYWORD, "replace");
//         Parser<Object> parser = Mockito.spy(createParserWithTokens(Collections.singletonList(token)));
//         doThrow(new ScanException("composite error")).when(parser).COMPOSITE(eq("replace"));
//         ScanException se = assertThrows(ScanException.class, parser::C);
//         assertEquals("composite error", se.getMessage());
//         verify(parser, times(1)).advanceTokenPointer();
//     }

//     @Test
//     void testCMultipleTokensPointerAdvance() throws Exception {
//         Token first = mockToken(Token.COMPOSITE_KEYWORD, "replace");
//         Token second = mockToken(Token.SIMPLE_KEYWORD, "next");
//         List<Token> tokens = Arrays.asList(first, second);
//         Parser<Object> parser = Mockito.spy(createParserWithTokens(tokens));
//         FormattingNode compositeNode = mock(FormattingNode.class);
//         doReturn(compositeNode).when(parser).COMPOSITE(eq("replace"));
//         FormattingNode result = parser.C();
//         assertSame(compositeNode, result);
//         // After processing the first token, pointer should point to the second token.
//         assertEquals(1, getPointer(parser), "Pointer should advance to the second token");
//         // Verify that the current token is now the SIMPLE_KEYWORD.
//         assertEquals(Token.SIMPLE_KEYWORD, parser.getCurentToken().getType());
//     }

    @Test
    void testCWithNullTokenList() throws Exception {
        Parser<Object> parser = Mockito.spy(new Parser<>(""));
        // Force internal tokenList to null via reflection.
        Field tokenListField = Parser.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);
        tokenListField.set(parser, null);
        // Expect a NullPointerException when getCurentToken() tries to access the list.
        assertThrows(NullPointerException.class, parser::C);
    }
}