package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.spi.ScanException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class Parser_parse_Test {

    /**
     * A reusable {@link Context} used by a few tests that need status checking.
     */
    private Context context;

    /**
     * Minimal replacement for {@code ch.qos.logback.core.pattern.parser.Token}
     * that matches the expectations of the test suite.
     *
     * The original Logback {@code Token} class returns an {@code enum Type}
     * from {@code getType()}.  In some older versions the method returned an
     * {@code int}, which caused Mockito to reject {@code null} returns.
     * Providing our own implementation that returns the enum type restores
     * compatibility with the tests while keeping the public API unchanged.
     */
    class Token {

        /**
         * Token types used by the parser.
         */
        public enum Type {

            TEXT,
            ESCAPE,
            LEFT_PAREN,
            RIGHT_PAREN,
            COMMA,
            IDENTIFIER,
            UNKNOWN
        }

        private final Type type;

        private final String value;

        public Token(Type type, String value) {
            this.type = type;
            this.value = value;
        }

        /**
         * Returns the token type – may be {@code null} in tests that deliberately
         *  provoke an error condition.
         */
        public Type getType() {
            return type;
        }

        /**
         * Returns the raw token text.
         */
        public String getValue() {
            return value;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh ContextBase – this mimics the behaviour of the real
        // Logback components that would normally provide a context.
        context = new ContextBase();
    }

    /**
     * Helper that creates a {@link Parser} instance and injects the supplied token list.
     */
    private Parser<Object> parserWithTokens(List<Token> tokens) throws Exception {
        // The public constructor of Parser expects a non‑empty pattern string.
        // Use a dummy non‑empty pattern – the actual token list will be overwritten.
        Parser<Object> parser = new Parser<>("dummy");
        parser.setContext(context);
        // Use reflection to set the (package‑private) final field 'tokenList' and reset the pointer.
        Field tokenListField = Parser.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);
        tokenListField.set(parser, tokens);
        Field pointerField = Parser.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        pointerField.setInt(parser, 0);
        return parser;
    }

    /**
     * Retrieves the value of {@code Parser.BARE_COMPOSITE_KEYWORD_TOKEN} using reflection.
     * This avoids a direct dependency on a package‑private field.
     */
    private static String retrieveBareCompositeKeyword() throws Exception {
        // The field name changed in newer Logback versions. Try both.
        String[] possibleNames = { "BARE_COMPOSITE_KEYWORD_TOKEN", "BARE_COMPOSITE_TOKEN" };
        for (String name : possibleNames) {
            try {
                Field field = Parser.class.getDeclaredField(name);
                field.setAccessible(true);
                Token token = (Token) field.get(null);
                return token.getValue().toString();
            } catch (NoSuchFieldException ignored) {
                // try the next name
            }
        }
        throw new NoSuchFieldException("Neither BARE_COMPOSITE_KEYWORD_TOKEN nor BARE_COMPOSITE_TOKEN found");
    }

    /* --------------------------------------------------------------
     *  Simple literal parsing
     * -------------------------------------------------------------- */
    @Test
    void parse_literalOnly_returnsLiteralNode() throws Exception {
        Parser<Object> parser = new Parser<>("hello");
        parser.setContext(context);
        Node result = parser.parse();
        Assertions.assertEquals(Node.LITERAL, result.getType());
        Assertions.assertEquals("hello", result.getValue());
        Assertions.assertNull(result.next);
    }

    /* --------------------------------------------------------------
     *  Simple keyword parsing (with and without option)
     * -------------------------------------------------------------- */
    @Test
    void parse_simpleKeyword_withoutOption() throws Exception {
        Parser<Object> parser = new Parser<>("hello%xyz");
        parser.setContext(context);
        Node result = parser.parse();
        // Expected structure: literal "hello" -> SimpleKeywordNode "xyz"
        Node expected = new Node(Node.LITERAL, "hello");
        expected.next = new SimpleKeywordNode("xyz");
        Assertions.assertEquals(expected, result);
    }

    @Test
    void parse_simpleKeyword_withOption() throws Exception {
        Parser<Object> parser = new Parser<>("hello%xyz{x}");
        parser.setContext(context);
        Node result = parser.parse();
        // Expected: literal "hello" -> SimpleKeywordNode "xyz" with option "x"
        Node expected = new Node(Node.LITERAL, "hello");
        SimpleKeywordNode kw = new SimpleKeywordNode("xyz");
        List<String> opts = new ArrayList<>();
        opts.add("x");
        kw.setOptions(opts);
        expected.next = kw;
        Assertions.assertEquals(expected, result);
    }

    /* --------------------------------------------------------------
     *  Composite parsing – basic, with formatting and with nested
     * -------------------------------------------------------------- */
    @Test
    void parse_basicComposite() throws Exception {
        Parser<Object> parser = new Parser<>("hello%(%child)");
        parser.setContext(context);
        Node result = parser.parse();
        // The parser creates a bare composite node whose converter name is the value of
        // Parser.BARE_COMPOSITE_KEYWORD_TOKEN.  That token is package‑private, so we obtain
        // its value via reflection.
        String bareCompositeName = retrieveBareCompositeKeyword();
        Node expected = new Node(Node.LITERAL, "hello");
        CompositeNode composite = new CompositeNode(bareCompositeName);
        composite.setChildNode(new SimpleKeywordNode("child"));
        expected.next = composite;
        Assertions.assertEquals(expected, result);
    }

    @Test
    void parse_compositeWithFormattingInfo() throws Exception {
        Parser<Object> parser = new Parser<>("hello%5(XYZ)");
        parser.setContext(context);
        Node result = parser.parse();
        String bareCompositeName = retrieveBareCompositeKeyword();
        Node expected = new Node(Node.LITERAL, "hello");
        CompositeNode composite = new CompositeNode(bareCompositeName);
        composite.setFormatInfo(new FormatInfo(5, Integer.MAX_VALUE));
        composite.setChildNode(new Node(Node.LITERAL, "XYZ"));
        expected.next = composite;
        Assertions.assertEquals(expected, result);
    }

    /* --------------------------------------------------------------
     *  Empty pattern – must raise ScanException
     * -------------------------------------------------------------- */
    @Test
    void parse_emptyPattern_throwsScanException() {
        Assertions.assertThrows(ScanException.class, () -> {
            Parser<Object> parser = new Parser<>("");
            parser.setContext(context);
            parser.parse();
        });
    }

    /* --------------------------------------------------------------
     *  Missing right parenthesis – verify exception message and status
     * -------------------------------------------------------------- */
    @Test
    void parse_missingRightParenthesis_reportsError() throws Exception {
        Parser<Object> parser = new Parser<>("hello%(abc");
        parser.setContext(context);
        ScanException thrown = Assertions.assertThrows(ScanException.class, parser::parse);
        Assertions.assertEquals("Expecting RIGHT_PARENTHESIS token but got null", thrown.getMessage());
        // Verify that the context received the expected status messages.
        // We inspect the status manager directly instead of using the removed StatusChecker.
        List<ch.qos.logback.core.status.Status> statusList = context.getStatusManager().getCopyOfStatusList();
        boolean containsRightParen = statusList.stream().anyMatch(s -> s.getMessage().contains("Expecting RIGHT_PARENTHESIS"));
        boolean containsReference = statusList.stream().anyMatch(s -> s.getMessage().contains(Parser.MISSING_RIGHT_PARENTHESIS));
        assertTrue(containsRightParen, "Expected status about missing right parenthesis");
        assertTrue(containsReference, "Expected status referencing MISSING_RIGHT_PARENTHESIS constant");
    }

    @Test
    @DisplayName("Empty token list → ScanException")
    void parse_emptyTokenList_error() throws Exception {
        Parser<Object> parser = parserWithTokens(Collections.emptyList());
        ScanException ex = assertThrows(ScanException.class, parser::parse);
        assertTrue(ex.getMessage().contains("Unexpected end of pattern"));
    }

    @Test
    @DisplayName("Null token list supplied to parser")
    void parse_nullTokenList_error() throws Exception {
        Parser<Object> parser = new Parser<>("dummy");
        parser.setContext(context);
        // Directly set the tokenList field to null via reflection.
        Field tokenListField = Parser.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);
        tokenListField.set(parser, null);
        // The parser should react with either NPE or ScanException.
        Exception ex = assertThrows(Exception.class, parser::parse);
        assertTrue(ex instanceof NullPointerException || ex instanceof ScanException);
    }

    @Test
    @DisplayName("Token with null type")
    void parse_tokenWithNullType_error() throws Exception {
        Token token = mock(Token.class);
        // Use doReturn to avoid the primitive‑return‑type check performed by when(...).thenReturn(...)
        doReturn(null).when(token).getType();
        when(token.getValue()).thenReturn("abc");
        Parser<Object> parser = parserWithTokens(Collections.singletonList(token));
        ScanException ex = assertThrows(ScanException.class, parser::parse);
        assertTrue(ex.getMessage().contains("null token type"));
    }
}
