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
        // The real constructor expects a non‑empty pattern string; we can pass a dummy one.
        Parser<Object> parser = new Parser<>("dummy");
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
     * Creates a mock {@link Token} with the given type and value (may be null).
     */
//     private Token mockToken(int type, Object value) {
//         Token token = Mockito.mock(Token.class);
//         Mockito.when(token.getType()).thenReturn(type);
//         Mockito.when(token.getValue()).thenReturn(value);
//         return token;
//     }

    @Test
    void testCWithNullCurrentToken() throws Exception {
        Parser<Object> parser = Mockito.spy(createParserWithTokens(Collections.emptyList()));
        // The method expectNotNull throws IllegalArgumentException (or ScanException);
        // we only assert that an exception is thrown and its message contains the hint.
        Exception ex = assertThrows(RuntimeException.class, parser::C);
        assertTrue(ex.getMessage().contains("LEFT_PARENTHESIS or KEYWORD"), "Exception message should mention required LEFT_PARENTHESIS or KEYWORD");
    }

    @Test
    void testCWithNullTokenList() throws Exception {
        // Use a non‑empty pattern to avoid constructor validation failure.
        Parser<Object> parser = Mockito.spy(new Parser<>("dummy"));
        // Force internal tokenList to null via reflection.
        Field tokenListField = Parser.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);
        tokenListField.set(parser, null);
        // Expect a NullPointerException when getCurentToken() tries to access the list.
        assertThrows(NullPointerException.class, parser::C);
    }

    /**
     * Test the {@code C()} method when the current token is a SIMPLE_KEYWORD.
     * The method should delegate to {@code SINGLE()} and return a {@link SimpleKeywordNode}
     * representing the keyword.
     */
    @ParameterizedTest
    @MethodSource("simpleKeywordProvider")
    void testCWithSimpleKeyword(String tokenValue, boolean expectException, Class<? extends Exception> excClass) throws Exception {
        Token token = mockToken(Token.SIMPLE_KEYWORD, tokenValue);
        Parser<Object> realParser = createParserWithTokens(Collections.singletonList(token));
        Parser<Object> parser = Mockito.spy(realParser);
        FormattingNode expectedNode = Mockito.mock(FormattingNode.class);
        Mockito.doReturn(expectedNode).when(parser).SINGLE();
        if (expectException) {
            assertThrows(excClass, parser::C);
        } else {
            FormattingNode result = parser.C();
            assertSame(expectedNode, result, "C() should return the node produced by SINGLE()");
            Mockito.verify(parser, Mockito.times(1)).SINGLE();
            Mockito.verify(parser, Mockito.never()).COMPOSITE(anyString());
        }
    }

    /**
     * Test the {@code C()} method when the current token is a COMPOSITE_KEYWORD.
     * The method should advance the pointer and return a {@link CompositeNode}
     * whose child node corresponds to the keyword.
     */
    @ParameterizedTest
    @MethodSource("compositeKeywordProvider")
    void testCWithCompositeKeyword(String tokenValue, boolean expectException, Class<? extends Exception> excClass) throws Exception {
        Token token = mockToken(Token.COMPOSITE_KEYWORD, tokenValue);
        Parser<Object> realParser = createParserWithTokens(Collections.singletonList(token));
        Parser<Object> parser = Mockito.spy(realParser);
        FormattingNode expectedNode = Mockito.mock(FormattingNode.class);
        Mockito.doReturn(expectedNode).when(parser).COMPOSITE(eq(tokenValue));
        if (expectException) {
            assertThrows(excClass, parser::C);
        } else {
            FormattingNode result = parser.C();
            assertSame(expectedNode, result, "C() should return the node produced by COMPOSITE()");
            Mockito.verify(parser, Mockito.times(1)).COMPOSITE(eq(tokenValue));
            Mockito.verify(parser, Mockito.never()).SINGLE();
        }
    }

    @Test
    void testCPropagatesScanExceptionFromSingle() throws Exception {
        Token token = mockToken(Token.SIMPLE_KEYWORD, "any");
        Parser<Object> parser = Mockito.spy(createParserWithTokens(Collections.singletonList(token)));
        Mockito.doThrow(new ScanException("single error")).when(parser).SINGLE();
        ScanException se = assertThrows(ScanException.class, parser::C);
        assertEquals("single error", se.getMessage());
    }

    @Test
    void testCPropagatesScanExceptionFromComposite() throws Exception {
        Token token = mockToken(Token.COMPOSITE_KEYWORD, "replace");
        Parser<Object> parser = Mockito.spy(createParserWithTokens(Collections.singletonList(token)));
        Mockito.doThrow(new ScanException("composite error")).when(parser).COMPOSITE(eq("replace"));
        ScanException se = assertThrows(ScanException.class, parser::C);
        assertEquals("composite error", se.getMessage());
        Mockito.verify(parser, Mockito.times(1)).advanceTokenPointer();
    }

    @Test
    void testCMultipleTokensPointerAdvance() throws Exception {
        Token first = mockToken(Token.COMPOSITE_KEYWORD, "replace");
        Token second = mockToken(Token.SIMPLE_KEYWORD, "next");
        List<Token> tokens = Arrays.asList(first, second);
        Parser<Object> parser = Mockito.spy(createParserWithTokens(tokens));
        FormattingNode compositeNode = Mockito.mock(FormattingNode.class);
        Mockito.doReturn(compositeNode).when(parser).COMPOSITE(eq("replace"));
        FormattingNode result = parser.C();
        assertSame(compositeNode, result);
        // After processing the first token, pointer should point to the second token.
        assertEquals(1, getPointer(parser), "Pointer should advance to the second token");
        // Verify that the current token is now the SIMPLE_KEYWORD.
        assertEquals(Token.SIMPLE_KEYWORD, parser.getCurentToken().getType());
    }
}