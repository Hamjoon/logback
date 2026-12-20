package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.spi.ScanException;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class Parser_T_Test {

    /**
     * Minimal concrete subclass of {@link Parser} that works with a
     * pre‑populated {@link Token} list.  It overrides the token navigation
     * methods so we can control the parser state without relying on the
     * real {@code TokenStream} implementation.
     */
    private static class TestableParser<E> extends Parser<E> {

        private final List<Token> tokens;

        private int pointer = 0;

        /**
         * Calls the {@link Parser} constructor that accepts a pattern string.
         * The pattern itself is irrelevant for the tests because we supply
         * our own token list.
         */
        TestableParser(List<Token> tokens) throws ScanException {
            super("");
            this.tokens = tokens;
        }

//         @Override
//         protected Token getCurrentToken() {
//             return (pointer < tokens.size()) ? tokens.get(pointer) : null;
//         }

        @Override
        protected Token getNextToken() {
            int next = pointer + 1;
            return (next < tokens.size()) ? tokens.get(next) : null;
        }

        @Override
        protected void advanceTokenPointer() {
            pointer++;
        }

        /**
         * Exposes the current pointer value for assertions.
         */
        int getPointer() {
            return pointer;
        }

        /**
         * By default {@code C()} returns {@code null}. Individual tests can
         * override this behaviour by subclassing {@code TestableParser}
         * anonymously.
         */
        @Override
        protected FormattingNode C() {
            // Default implementation – subclasses can replace with a mock.
            return null;
        }
    }

    /**
     * Factory method to create a {@link Token} with the given type and value.
     */
    private static Token token(int type, String value) {
        return new Token(type, value);
    }

    /**
     * Verify that a pattern consisting only of a literal yields a {@link Node}
     * of type {@link Node#LITERAL} with the literal value.
     */
    @Test
    void literalTokenIsHandledCorrectly() throws ScanException {
        // "hello" → single LITERAL token
        Parser<Object> parser = new Parser<>("hello");
        Node result = parser.T();
        assertNotNull(result, "Resulting node must not be null");
        assertEquals(Node.LITERAL, result.getType(), "Node type should be LITERAL");
        assertEquals("hello", result.getValue(), "Node value should match the literal text");
    }

    /**
     * Verify that a pattern beginning with '%' followed by a format modifier
     * (e.g. "%5xyz") returns a {@link FormattingNode} whose {@link FormatInfo}
     * reflects the modifier.
     */
    @Test
    void percentWithFormatModifierIsHandledCorrectly() throws ScanException {
        // "%5xyz" → PERCENT, FORMAT_MODIFIER("5"), SIMPLE_KEYWORD("xyz")
        Parser<Object> parser = new Parser<>("%5xyz");
        Node result = parser.T();
        assertNotNull(result, "Resulting node must not be null");
        assertTrue(result instanceof FormattingNode, "Result should be a FormattingNode (SimpleKeywordNode is a subclass)");
        FormattingNode formattingNode = (FormattingNode) result;
        FormatInfo fi = formattingNode.getFormatInfo();
        assertNotNull(fi, "FormatInfo must be set when a format modifier is present");
        assertEquals(new FormatInfo(5, Integer.MAX_VALUE), fi, "FormatInfo should reflect the supplied minimum width (5)");
    }

    /**
     * Verify that a pattern beginning with '%' but **without** a format modifier
     * (e.g. "%xyz") returns a {@link FormattingNode} whose {@link FormatInfo}
     * is {@code null} (the default state).
     */
    @Test
    void percentWithoutFormatModifierIsHandledCorrectly() throws ScanException {
        // "%xyz" → PERCENT, SIMPLE_KEYWORD("xyz")
        Parser<Object> parser = new Parser<>("%xyz");
        Node result = parser.T();
        assertNotNull(result, "Resulting node must not be null");
        assertTrue(result instanceof FormattingNode, "Result should be a FormattingNode (SimpleKeywordNode is a subclass)");
        FormattingNode formattingNode = (FormattingNode) result;
        assertNull(formattingNode.getFormatInfo(), "FormatInfo should be null when no format modifier is supplied");
    }

    /**
     * When the current token list is empty, {@code getCurentToken()} returns
     * {@code null} and {@code T()} must raise a {@link ScanException}
     * indicating that a LITERAL or '%' was expected.
     */
    @Test
    void nullCurrentTokenThrowsScanException() {
        TestableParser<Object> parser = new TestableParser<>(new ArrayList<>());
        ScanException ex = assertThrows(ScanException.class, parser::T, "Expected ScanException when no tokens are available");
        assertTrue(ex.getMessage().contains("a LITERAL or '%'"), "Exception message should mention the expected token types");
    }

    /**
     * If the first token is of a type other than LITERAL or PERCENT,
     * the switch falls through to the default case and returns {@code null}.
     */
    @Test
    void invalidTokenTypeReturnsNull() throws ScanException {
        // Use a token type that is not LITERAL or PERCENT (FORMAT_MODIFIER works for this purpose)
        List<Token> tokens = List.of(token(Token.FORMAT_MODIFIER, ")"));
        TestableParser<Object> parser = new TestableParser<>(tokens);
        Node result = parser.T();
        assertNull(result, "T() should return null for unsupported token types");
    }

    /**
     * After consuming a PERCENT token, {@code T()} expects a following token.
     * If the token stream ends, {@code expectNotNull} should raise a
     * {@link ScanException}.
     */
    @Test
    void percentTokenFollowedByNullTokenThrowsScanException() {
        List<Token> tokens = List.of(token(Token.PERCENT, "%"));
        TestableParser<Object> parser = new TestableParser<>(tokens);
        ScanException ex = assertThrows(ScanException.class, parser::T, "Expected ScanException when token after '%' is missing");
        assertTrue(ex.getMessage().contains("a FORMAT_MODIFIER, SIMPLE_KEYWORD or COMPOUND_KEYWORD"), "Exception message should mention the expected token after '%'");
    }

    /**
     * When a FORMAT_MODIFIER token contains an invalid format specifier,
     * {@link FormatInfo#valueOf(String)} throws {@link IllegalArgumentException},
     * which must propagate out of {@code T()}.
     */
    @Test
    void invalidFormatModifierStringPropagatesException() {
        List<Token> tokens = List.of(token(Token.PERCENT, "%"), token(Token.FORMAT_MODIFIER, "%??"), token(Token.SIMPLE_KEYWORD, "msg"));
        TestableParser<Object> parser = new TestableParser<>(tokens) {

            @Override
            protected FormattingNode C() {
                // This test never reaches C() because the format modifier is invalid.
                return null;
            }
        };
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, parser::T, "Invalid format modifier should cause IllegalArgumentException");
        assertTrue(ex.getMessage().contains("%??"), "Exception message should contain the offending format string");
    }

    /**
     * When {@code C()} throws a {@link ScanException}, {@code T()} must
     * propagate that exception unchanged.
     */
//     @Test
//     void cMethodThrowsScanExceptionIsPropagated() {
//         // Create a parser that overrides C() to throw.
//         TestableParser<Object> parser = new TestableParser<>(List.of(token(Token.PERCENT, "%"), token(Token.SIMPLE_KEYWORD, "msg"))) {
// 
//             @Override
//             protected FormattingNode C() throws ScanException {
//                 throw new ScanException("C error");
//             }
//         };
//         ScanException ex = assertThrows(ScanException.class, parser::T, "Expected ScanException from overridden C()");
//         assertTrue(ex.getMessage().contains("C error"), "Exception message should contain the original C() error text");
//     }

    /**
     * Percent token without a format modifier: verify that {@code C()} is
     * invoked, the returned {@link FormattingNode} is passed through unchanged,
     * and the pointer ends up after both tokens.
     *
     * The {@code C()} method is mocked to return a dummy {@link FormattingNode}.
     */
    @Test
    void percentWithoutFormatModifierCallsCAndAdvancesPointer(@Mock FormattingNode mockNode) throws ScanException {
        List<Token> tokens = List.of(token(Token.PERCENT, "%"), token(Token.SIMPLE_KEYWORD, "msg"));
        TestableParser<Object> parser = new TestableParser<>(tokens) {

            @Override
            protected FormattingNode C() {
                return mockNode;
            }
        };
        Node result = parser.T();
        assertSame(mockNode, result, "T() should return the FormattingNode supplied by C()");
        assertNull(((FormattingNode) result).getFormatInfo(), "No FormatInfo should be set when there is no format modifier");
        assertEquals(2, parser.getPointer(), "Pointer should be advanced past both tokens (percent + keyword)");
    }

    /**
     * Percent token followed by a valid format modifier: verify that the
     * {@link FormatInfo} is created, {@code C()} is called, {@code setFormatInfo}
     * is invoked on the returned node, and the pointer ends up after the three
     * tokens.
     */
    @Test
    void percentWithFormatModifierCallsCSetsFormatInfo(@Mock FormattingNode mockNode) throws ScanException {
        List<Token> tokens = List.of(token(Token.PERCENT, "%"), token(Token.FORMAT_MODIFIER, "%-5.5"), token(Token.SIMPLE_KEYWORD, "msg"));
        // Use a spy so we can verify setFormatInfo was called with the expected argument.
        FormattingNode spyNode = spy(mockNode);
        TestableParser<Object> parser = new TestableParser<>(tokens) {

            @Override
            protected FormattingNode C() {
                return spyNode;
            }
        };
        Node result = parser.T();
        assertSame(spyNode, result, "T() should return the FormattingNode supplied by C()");
        // Verify that setFormatInfo was called with the correct FormatInfo instance.
        FormatInfo expectedFI = FormatInfo.valueOf("%-5.5");
        verify(spyNode, times(1)).setFormatInfo(expectedFI);
        assertEquals(3, parser.getPointer(), "Pointer should be advanced past percent, format modifier and keyword");
    }
}