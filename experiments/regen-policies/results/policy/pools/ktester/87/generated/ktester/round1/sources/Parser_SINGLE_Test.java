package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.*;
import org.junit.jupiter.api.function.Executable;
import ch.qos.logback.core.spi.ScanException;

class Parser_SINGLE_Test {

    /**
     * Helper {@link Parser} implementation that works with a predefined token list.
     * It also records whether {@code advanceTokenPointer()} was invoked.
     */
    private static class TestableParser extends Parser<Object> {

        private final List<Token> tokens;

        private int index = 0;

        private boolean advanceCalled = false;

        private ScanException nextTokenException = null;

        private RuntimeException advanceException = null;

        private RuntimeException curentTokenException = null;

        /**
         * The {@link Parser} class does not provide a no‑arg constructor. We invoke
         * the {@code String} constructor with an empty pattern because the token
         * stream will be supplied by this subclass.
         */
        TestableParser(List<Token> tokens) throws ScanException {
            super("");
            this.tokens = tokens;
        }

        /**
         * Returns the token at the current index and moves the pointer forward.
         */
        @Override
        Token getNextToken() {
            if (nextTokenException != null) {
                // mimic the original contract – callers expect ScanException
                // but the overridden method cannot declare it, so we wrap it.
                throw new RuntimeException(nextTokenException);
            }
            if (index >= tokens.size()) {
                return null;
            }
            return tokens.get(index++);
        }

        /**
         * Returns the token at the current index without moving the pointer.
         */
        @Override
        Token getCurentToken() {
            if (curentTokenException != null) {
                throw curentTokenException;
            }
            if (index >= tokens.size()) {
                return null;
            }
            return tokens.get(index);
        }

        /**
         * Records that the method was called and optionally throws an exception.
         */
        @Override
        void advanceTokenPointer() {
            advanceCalled = true;
            if (advanceException != null) {
                throw advanceException;
            }
            index++;
        }

        /**
         * Query whether {@code advanceTokenPointer()} was invoked.
         */
        boolean wasAdvanceCalled() {
            return advanceCalled;
        }

        /**
         * Inject an exception that will be thrown from {@code advanceTokenPointer()}.
         */
        void setAdvanceException(RuntimeException e) {
            this.advanceException = e;
        }

        /**
         * Inject an exception that will be thrown from {@code getNextToken()}.
         */
        void setNextTokenException(ScanException e) {
            this.nextTokenException = e;
        }

        /**
         * Inject an exception that will be thrown from {@code getCurentToken()}.
         */
        void setCurentTokenException(RuntimeException e) {
            this.curentTokenException = e;
        }
    }

    /**
     * Simple verification that {@link Parser#SINGLE()} correctly creates a
     * {@link SimpleKeywordNode} when the next token is a simple keyword and that
     * it correctly attaches options when an {@link Token#OPTION} token follows.
     */
    @Test
    void singleKeywordWithoutOption() throws ScanException {
        Parser<Object> parser = new Parser<>("%xyz");
        FormattingNode node = parser.SINGLE();
        assertTrue(node instanceof SimpleKeywordNode, "Returned node should be a SimpleKeywordNode");
        SimpleKeywordNode skNode = (SimpleKeywordNode) node;
        assertEquals("xyz", skNode.getValue(), "Keyword value must match the token text");
        assertNull(skNode.getOptions(), "Options list should be null when no OPTION token follows");
    }

    @Test
    void singleKeywordWithOption() throws ScanException {
        Parser<Object> parser = new Parser<>("%xyz{x}");
        FormattingNode node = parser.SINGLE();
        assertTrue(node instanceof SimpleKeywordNode, "Returned node should be a SimpleKeywordNode");
        SimpleKeywordNode skNode = (SimpleKeywordNode) node;
        assertEquals("xyz", skNode.getValue(), "Keyword value must match the token text");
        List<String> options = skNode.getOptions();
        assertNotNull(options, "Options list must not be null when an OPTION token is present");
        assertEquals(1, options.size(), "There should be exactly one option");
        assertEquals("x", options.get(0), "Option value must match the token content");
        assertNull(parser.getCurentToken(), "Parser should have consumed all tokens");
    }

    @Test
    void singleKeywordWithMultipleOptions() throws ScanException {
        Parser<Object> parser = new Parser<>("%xyz{a,b,c}");
        FormattingNode node = parser.SINGLE();
        assertTrue(node instanceof SimpleKeywordNode, "Returned node should be a SimpleKeywordNode");
        SimpleKeywordNode skNode = (SimpleKeywordNode) node;
        assertEquals("xyz", skNode.getValue(), "Keyword value must match the token text");
        List<String> options = skNode.getOptions();
        assertNotNull(options, "Options list must not be null when an OPTION token is present");
        assertEquals(3, options.size(), "Three options are expected");
        List<String> expected = Arrays.asList("a", "b", "c");
        assertEquals(expected, options, "Option values must be parsed correctly");
    }

//     @Test
//     void singleKeywordWhenNoKeywordToken() {
//         Parser<Object> parser = new Parser<>("");
//         ScanException thrown = assertThrows(ScanException.class, parser::SINGLE, "Calling SINGLE() with no tokens must throw ScanException");
//         assertTrue(thrown.getMessage().contains("null"), "Exception message should indicate a missing token");
//     }

    /* ---------------------------------------------------------------------- */
    @Test
    @DisplayName("SINGLE – keyword token only, no option token")
    void single_NoOptionToken() throws ScanException {
        Token kw = mock(Token.class);
        when(kw.getValue()).thenReturn("keyword1");
        TestableParser parser = new TestableParser(Collections.singletonList(kw));
        FormattingNode node = parser.SINGLE();
        assertTrue(node instanceof SimpleKeywordNode, "Node must be SimpleKeywordNode");
        SimpleKeywordNode sk = (SimpleKeywordNode) node;
        assertEquals("keyword1", sk.getValue(), "Keyword value mismatch");
        assertNull(sk.getOptions(), "Options should be null when no OPTION token follows");
        assertFalse(parser.wasAdvanceCalled(), "advanceTokenPointer must NOT be called");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    @DisplayName("SINGLE – next token is not OPTION")
    void single_CurrentTokenNotOption() throws ScanException {
        Token kw = mock(Token.class);
        when(kw.getValue()).thenReturn("keyword2");
        Token nonOption = mock(Token.class);
        when(nonOption.getType()).thenReturn(Token.LITERAL);
        TestableParser parser = new TestableParser(Arrays.asList(kw, nonOption));
        FormattingNode node = parser.SINGLE();
        assertTrue(node instanceof SimpleKeywordNode);
        SimpleKeywordNode sk = (SimpleKeywordNode) node;
        assertEquals("keyword2", sk.getValue());
        assertNull(sk.getOptions());
        assertFalse(parser.wasAdvanceCalled(), "advanceTokenPointer must NOT be called");
        assertEquals(nonOption, parser.getCurentToken(), "Parser should not have consumed the non‑OPTION token");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    @DisplayName("SINGLE – OPTION token with two options")
    void single_CurrentTokenOption() throws ScanException {
        Token kw = mock(Token.class);
        when(kw.getValue()).thenReturn("keyword3");
        Token opt = mock(Token.class);
        when(opt.getType()).thenReturn(Token.OPTION);
        when(opt.getOptionsList()).thenReturn(Arrays.asList("optA", "optB"));
        TestableParser parser = new TestableParser(Arrays.asList(kw, opt));
        FormattingNode node = parser.SINGLE();
        assertTrue(node instanceof SimpleKeywordNode);
        SimpleKeywordNode sk = (SimpleKeywordNode) node;
        assertEquals("keyword3", sk.getValue());
        assertEquals(Arrays.asList("optA", "optB"), sk.getOptions(), "Options list must be transferred unchanged");
        assertTrue(parser.wasAdvanceCalled(), "advanceTokenPointer must be called");
        assertNull(parser.getCurentToken(), "No token should remain after advancing");
    }

    /* ---------------------------------------------------------------------- */
//     @Test
//     @DisplayName("SINGLE – empty token list throws ScanException")
//     void single_EmptyTokenList() {
//         TestableParser parser = new TestableParser(Collections.emptyList());
//         ScanException thrown = assertThrows(ScanException.class, parser::SINGLE, "Calling SINGLE() with no tokens must throw ScanException");
//         assertTrue(thrown.getMessage().contains("null") || thrown.getMessage().isEmpty(), "Exception message should indicate a missing token");
//     }

    /* ---------------------------------------------------------------------- */
    @Test
    @DisplayName("SINGLE – OPTION token with empty options list")
    void single_OptionTokenWithEmptyOptions() throws ScanException {
        Token kw = mock(Token.class);
        when(kw.getValue()).thenReturn("kwEmptyOpts");
        Token opt = mock(Token.class);
        when(opt.getType()).thenReturn(Token.OPTION);
        when(opt.getOptionsList()).thenReturn(Collections.emptyList());
        TestableParser parser = new TestableParser(Arrays.asList(kw, opt));
        FormattingNode node = parser.SINGLE();
        assertTrue(node instanceof SimpleKeywordNode);
        SimpleKeywordNode sk = (SimpleKeywordNode) node;
        assertEquals("kwEmptyOpts", sk.getValue());
        assertEquals(Collections.emptyList(), sk.getOptions(), "Options list should be empty (not null)");
        assertTrue(parser.wasAdvanceCalled(), "advanceTokenPointer must be called");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    @DisplayName("SINGLE – OPTION token with null options")
    void single_OptionTokenWithNullOptions() throws ScanException {
        Token kw = mock(Token.class);
        when(kw.getValue()).thenReturn("kwNullOpts");
        Token opt = mock(Token.class);
        when(opt.getType()).thenReturn(Token.OPTION);
        when(opt.getOptionsList()).thenReturn(null);
        TestableParser parser = new TestableParser(Arrays.asList(kw, opt));
        FormattingNode node = parser.SINGLE();
        assertTrue(node instanceof SimpleKeywordNode);
        SimpleKeywordNode sk = (SimpleKeywordNode) node;
        assertEquals("kwNullOpts", sk.getValue());
        assertNull(sk.getOptions(), "Options should be null when token returns null");
        assertTrue(parser.wasAdvanceCalled(), "advanceTokenPointer must be called");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    @DisplayName("SINGLE – keyword token with empty value")
    void single_KeywordTokenWithEmptyValue() throws ScanException {
        Token kw = mock(Token.class);
        when(kw.getValue()).thenReturn("");
        TestableParser parser = new TestableParser(Collections.singletonList(kw));
        FormattingNode node = parser.SINGLE();
        assertTrue(node instanceof SimpleKeywordNode);
        SimpleKeywordNode sk = (SimpleKeywordNode) node;
        assertEquals("", sk.getValue(), "Keyword value should be the empty string");
        assertNull(sk.getOptions());
        assertFalse(parser.wasAdvanceCalled());
    }

    /* ---------------------------------------------------------------------- */
    @Test
    @DisplayName("SINGLE – option followed by another keyword")
    void single_MultipleTokensAfterOption() throws ScanException {
        Token kw1 = mock(Token.class);
        when(kw1.getValue()).thenReturn("firstKw");
        Token opt = mock(Token.class);
        when(opt.getType()).thenReturn(Token.OPTION);
        when(opt.getOptionsList()).thenReturn(Collections.singletonList("optX"));
        Token kw2 = mock(Token.class);
        when(kw2.getValue()).thenReturn("secondKw");
        TestableParser parser = new TestableParser(Arrays.asList(kw1, opt, kw2));
        FormattingNode node = parser.SINGLE();
        assertTrue(node instanceof SimpleKeywordNode);
        SimpleKeywordNode sk = (SimpleKeywordNode) node;
        assertEquals("firstKw", sk.getValue());
        assertEquals(Collections.singletonList("optX"), sk.getOptions());
        assertTrue(parser.wasAdvanceCalled(), "advanceTokenPointer must be called");
        Token current = parser.getCurentToken();
        assertEquals(kw2, current, "Parser should now point to the token after the OPTION");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    @DisplayName("SINGLE – OPTION token with special‑character options")
    void single_OptionTokenWithSpecialChars() throws ScanException {
        Token kw = mock(Token.class);
        when(kw.getValue()).thenReturn("kwSpecial");
        List<String> specialOpts = Arrays.asList("sp ace", "comma,sep", "unicode-µ");
        Token opt = mock(Token.class);
        when(opt.getType()).thenReturn(Token.OPTION);
        when(opt.getOptionsList()).thenReturn(specialOpts);
        TestableParser parser = new TestableParser(Arrays.asList(kw, opt));
        FormattingNode node = parser.SINGLE();
        assertTrue(node instanceof SimpleKeywordNode);
        SimpleKeywordNode sk = (SimpleKeywordNode) node;
        assertEquals("kwSpecial", sk.getValue());
        assertEquals(specialOpts, sk.getOptions(), "Option strings with spaces, commas and Unicode must be preserved");
        assertTrue(parser.wasAdvanceCalled());
    }

    /* ---------------------------------------------------------------------- */
    @Test
    @DisplayName("SINGLE – keyword token with whitespace in its value")
    void single_KeywordTokenWithWhitespace() throws ScanException {
        Token kw = mock(Token.class);
        when(kw.getValue()).thenReturn("kw with space");
        TestableParser parser = new TestableParser(Collections.singletonList(kw));
        FormattingNode node = parser.SINGLE();
        assertTrue(node instanceof SimpleKeywordNode);
        SimpleKeywordNode sk = (SimpleKeywordNode) node;
        assertEquals("kw with space", sk.getValue(), "Keyword value must retain internal whitespace");
        assertNull(sk.getOptions());
        assertFalse(parser.wasAdvanceCalled());
    }

    /* ---------------------------------------------------------------------- */
//     @Test
//     @DisplayName("SINGLE – getNextToken throws ScanException")
//     void single_GetNextTokenThrowsScanException() {
//         TestableParser parser = new TestableParser(Collections.emptyList());
//         parser.setNextTokenException(new ScanException("forced"));
//         ScanException thrown = assertThrows(ScanException.class, parser::SINGLE, "Exception from getNextToken must propagate");
//         assertEquals("forced", thrown.getMessage());
//     }

    /* ---------------------------------------------------------------------- */
//     @Test
//     @DisplayName("SINGLE – token.getValue() throws RuntimeException")
//     void single_TokenValueThrowsException() {
//         Token badToken = mock(Token.class);
//         when(badToken.getValue()).thenThrow(new RuntimeException("value error"));
//         TestableParser parser = new TestableParser(Collections.singletonList(badToken));
//         RuntimeException thrown = assertThrows(RuntimeException.class, parser::SINGLE, "RuntimeException from token.getValue() must propagate");
//         assertEquals("value error", thrown.getMessage());
//     }

    /* ---------------------------------------------------------------------- */
//     @Test
//     @DisplayName("SINGLE – option token.getOptionsList() throws RuntimeException")
//     void single_OptionTokenGetOptionsListThrowsException() {
//         Token kw = mock(Token.class);
//         when(kw.getValue()).thenReturn("kw");
//         Token opt = mock(Token.class);
//         when(opt.getType()).thenReturn(Token.OPTION);
//         when(opt.getOptionsList()).thenThrow(new RuntimeException("options error"));
//         TestableParser parser = new TestableParser(Arrays.asList(kw, opt));
//         RuntimeException thrown = assertThrows(RuntimeException.class, parser::SINGLE, "RuntimeException from getOptionsList() must propagate");
//         assertEquals("options error", thrown.getMessage());
//     }

    /* ---------------------------------------------------------------------- */
//     @Test
//     @DisplayName("SINGLE – advanceTokenPointer throws IndexOutOfBoundsException")
//     void single_AdvanceTokenPointerThrowsException() {
//         Token kw = mock(Token.class);
//         when(kw.getValue()).thenReturn("kw");
//         Token opt = mock(Token.class);
//         when(opt.getType()).thenReturn(Token.OPTION);
//         when(opt.getOptionsList()).thenReturn(Collections.singletonList("opt"));
//         TestableParser parser = new TestableParser(Arrays.asList(kw, opt));
//         parser.setAdvanceException(new IndexOutOfBoundsException("pointer overflow"));
//         IndexOutOfBoundsException thrown = assertThrows(IndexOutOfBoundsException.class, parser::SINGLE, "Exception from advanceTokenPointer must propagate");
//         assertEquals("pointer overflow", thrown.getMessage());
//     }
}