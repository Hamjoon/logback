package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.spi.ScanException;

@ExtendWith(MockitoExtension.class)
class Parser_SINGLE_Test {

    // matches Token.KEYWORD in Logback
    private static final int TOKEN_KEYWORD = 1;

    // matches Token.LITERAL in Logback
    private static final int TOKEN_LITERAL = 0;

    /**
     * Helper to create a {@link Token} mock with the desired behaviour.
     */
    private Token mockToken(String value, int type, List<String> options) {
        Token token = mock(Token.class);
        when(token.getValue()).thenReturn(value);
        when(token.getType()).thenReturn(type);
        // OPTION tokens expose their options via getOptionsList()
        when(token.getOptionsList()).thenReturn(options);
        return token;
    }

    /**
     * Creates a {@link Parser} spy that delegates to the real implementation
     *  but allows us to stub {@code getNextToken()}, {@code getCurentToken()}
     *  and {@code advanceTokenPointer()}.
     */
    private Parser<Object> createParserSpy() throws Exception {
        // The pattern argument is irrelevant because we stub token handling.
        Parser<Object> realParser = new Parser<>("%dummy");
        return spy(realParser);
    }

    /**
     * Verify that a simple keyword without an option list is parsed
     * into a {@link SimpleKeywordNode} with the correct value.
     */
    @Test
    void testSingleWithoutOption() throws ScanException {
        // pattern contains a single keyword "xyz"
        Parser<Object> parser = new Parser<>("%xyz");
        // SINGLE() is package‑private; the test class is in the same package,
        // therefore it can be invoked directly.
        FormattingNode node = parser.SINGLE();
        assertTrue(node instanceof SimpleKeywordNode, "Expected a SimpleKeywordNode");
        SimpleKeywordNode keywordNode = (SimpleKeywordNode) node;
        assertEquals("xyz", keywordNode.getValue(), "Keyword value mismatch");
        // No options should have been set
        assertNull(keywordNode.getOptions(), "Options list should be null when not present");
    }

    /**
     * Verify that a simple keyword followed by an option list is parsed
     * into a {@link SimpleKeywordNode} with the correct value and options.
     */
    @Test
    void testSingleWithOption() throws ScanException {
        // pattern contains a keyword "xyz" with a single option "x"
        Parser<Object> parser = new Parser<>("%xyz{x}");
        FormattingNode node = parser.SINGLE();
        assertTrue(node instanceof SimpleKeywordNode, "Expected a SimpleKeywordNode");
        SimpleKeywordNode keywordNode = (SimpleKeywordNode) node;
        assertEquals("xyz", keywordNode.getValue(), "Keyword value mismatch");
        List<String> options = keywordNode.getOptions();
        assertNotNull(options, "Options list should not be null");
        assertEquals(1, options.size(), "Options list size mismatch");
        assertEquals("x", options.get(0), "Option value mismatch");
    }

    /**
     * Verify that a simple keyword followed by an empty option list
     * yields an empty (but non‑null) options collection.
     */
    @Test
    void testSingleWithEmptyOption() throws ScanException {
        // pattern contains a keyword "xyz" with an empty option list "{}"
        Parser<Object> parser = new Parser<>("%xyz{}");
        FormattingNode node = parser.SINGLE();
        assertTrue(node instanceof SimpleKeywordNode, "Expected a SimpleKeywordNode");
        SimpleKeywordNode keywordNode = (SimpleKeywordNode) node;
        assertEquals("xyz", keywordNode.getValue(), "Keyword value mismatch");
        List<String> options = keywordNode.getOptions();
        // The parser creates an empty list for an empty option block
        assertNotNull(options, "Options list should not be null");
        assertTrue(options.isEmpty(), "Options list should be empty");
    }

//     @Test
//     void testSingle_WithOptionToken() throws ScanException {
//         // Arrange ------------------------------------------------------------
//         Parser<Object> parser = createParserSpy();
//         Token keyword = mockToken("DATE", TOKEN_KEYWORD, null);
//         Token option = mockToken(null, Token.OPTION, Collections.singletonList("yyyy-MM-dd"));
//         // Stub the token‑fetching methods used by SINGLE()
//         when(parser.getNextToken()).thenReturn(keyword);
//         when(parser.getCurentToken()).thenReturn(option);
//         // We want to verify that advanceTokenPointer() is invoked exactly once.
//         doNothing().when(parser).advanceTokenPointer();
//         // Act ----------------------------------------------------------------
//         FormattingNode node = parser.SINGLE();
//         // Assert -------------------------------------------------------------
//         assertTrue(node instanceof SimpleKeywordNode, "SINGLE() should return a SimpleKeywordNode");
//         SimpleKeywordNode skn = (SimpleKeywordNode) node;
//         assertEquals("DATE", skn.getValue(), "Keyword value mismatch");
//         assertNotNull(skn.getOptions(), "Options list should not be null");
//         assertEquals(1, skn.getOptions().size(), "Options list size mismatch");
//         assertEquals("yyyy-MM-dd", skn.getOptions().get(0), "Option value mismatch");
//         // Verify pointer advance
//         verify(parser, times(1)).advanceTokenPointer();
//     }

//     @Test
//     void testSingle_NoOptionToken_Null() throws ScanException {
//         // Arrange ------------------------------------------------------------
//         Parser<Object> parser = createParserSpy();
//         Token keyword = mockToken("LEVEL", TOKEN_KEYWORD, null);
//         when(parser.getNextToken()).thenReturn(keyword);
//         when(parser.getCurentToken()).thenReturn(null);
//         // advanceTokenPointer() must NOT be called
//         doNothing().when(parser).advanceTokenPointer();
//         // Act ----------------------------------------------------------------
//         FormattingNode node = parser.SINGLE();
//         // Assert -------------------------------------------------------------
//         assertTrue(node instanceof SimpleKeywordNode, "Expected a SimpleKeywordNode");
//         SimpleKeywordNode skn = (SimpleKeywordNode) node;
//         assertEquals("LEVEL", skn.getValue(), "Keyword value mismatch");
//         assertNull(skn.getOptions(), "Options should be null when no option token");
//         verify(parser, never()).advanceTokenPointer();
//     }

//     @Test
//     void testSingle_NoOptionToken_NonOption() throws ScanException {
//         // Arrange ------------------------------------------------------------
//         Parser<Object> parser = createParserSpy();
//         Token keyword = mockToken("THREAD", TOKEN_KEYWORD, null);
//         // type not OPTION
//         Token literal = mockToken("foo", TOKEN_LITERAL, null);
//         when(parser.getNextToken()).thenReturn(keyword);
//         when(parser.getCurentToken()).thenReturn(literal);
//         doNothing().when(parser).advanceTokenPointer();
//         // Act ----------------------------------------------------------------
//         FormattingNode node = parser.SINGLE();
//         // Assert -------------------------------------------------------------
//         assertTrue(node instanceof SimpleKeywordNode, "Expected a SimpleKeywordNode");
//         SimpleKeywordNode skn = (SimpleKeywordNode) node;
//         assertEquals("THREAD", skn.getValue(), "Keyword value mismatch");
//         assertNull(skn.getOptions(), "Options should be null when next token is not OPTION");
//         verify(parser, never()).advanceTokenPointer();
//     }

//     @Test
//     void testSingle_EmptyTokenList_NullPointerException() {
//         // Arrange ------------------------------------------------------------
//         Parser<Object> parser = createParserSpy();
//         when(parser.getNextToken()).thenReturn(null);
//         // Act & Assert -------------------------------------------------------
//         assertThrows(NullPointerException.class, parser::SINGLE, "SINGLE() should throw NPE when the first token is null");
//     }

//     @Test
//     void testSingle_FirstTokenNullValue_NullPointerException() {
//         // Arrange ------------------------------------------------------------
//         Parser<Object> parser = createParserSpy();
//         Token badToken = mockToken(null, TOKEN_KEYWORD, null);
//         when(parser.getNextToken()).thenReturn(badToken);
//         // Act & Assert -------------------------------------------------------
//         assertThrows(NullPointerException.class, parser::SINGLE, "SINGLE() should throw NPE when the first token's value is null");
//     }
}