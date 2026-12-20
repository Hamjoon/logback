package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.Map;
import java.util.function.Supplier;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Parser_T_Test {

    /**
     * Shared parser instance used for the “null‑branch” test.
     */
    private Parser<Object> parserForNullBranch;

    @BeforeEach
    void setupBeforeEach() {
        // parser used for the “null‑branch” test (pattern starts with '(' which yields LEFT_PARENTHESIS)
        parserForNullBranch = new Parser<>("(");
    }

    /**
     * Helper to create a {@link Token} mock with the given type and value.
     */
//     private Token token(int type, Object value) {
//         Token t = mock(Token.class);
//         when(t.getType()).thenReturn(type);
//         when(t.getValue()).thenReturn(value);
//         return t;
//     }

    /**
     * A dummy {@link FormattingNode} that does nothing special.
     */
    private FormattingNode dummyFormattingNode() {
        FormattingNode fn = mock(FormattingNode.class);
        // getFormatInfo() returns null by default – suitable for most tests.
        when(fn.getFormatInfo()).thenReturn(null);
        return fn;
    }

    /**
     * Verify that a literal token is handled correctly.
     */
    @Test
    void whenLiteral_thenReturnsLiteralNode() throws ScanException {
        Parser<Object> p = new Parser<>("hello");
        // Position the parser at the first token (the literal)
        Node result = p.T();
        assertNotNull(result, "Result must not be null for a literal token");
        assertEquals(Node.LITERAL, result.getType(), "Node type should be LITERAL");
        assertEquals("hello", result.getValue(), "Literal value must match the pattern");
    }

    /**
     * Verify that a percent token without a format modifier returns a FormattingNode.
     */
    @Test
    void whenPercentWithoutFormatModifier_thenReturnsFormattingNode() throws ScanException {
        Parser<Object> p = new Parser<>("%msg");
        // Advance to the percent token (first token)
        Node result = p.T();
        assertNotNull(result, "Result must not be null for a percent token");
        // The concrete class returned by C() is a subclass of FormattingNode.
        assertTrue(result instanceof FormattingNode, "Result should be an instance of FormattingNode when a percent token is parsed");
        // No format info should be set (defaults to null or default values inside FormattingNode)
        FormattingNode fn = (FormattingNode) result;
        assertNull(fn.getFormatInfo(), "FormatInfo should be null when no format modifier is present");
    }

    /**
     * Verify that a percent token with a format modifier returns a FormattingNode whose
     * FormatInfo reflects the modifier.
     */
    @Test
    void whenPercentWithFormatModifier_thenFormattingNodeHasFormatInfo() throws ScanException {
        // "%5msg" – the format modifier is "5"
        Parser<Object> p = new Parser<>("%5msg");
        Node result = p.T();
        assertNotNull(result, "Result must not be null for a percent token with format modifier");
        assertTrue(result instanceof FormattingNode, "Result should be a FormattingNode when a percent token is parsed");
        FormattingNode fn = (FormattingNode) result;
        assertNotNull(fn.getFormatInfo(), "FormatInfo must be set when a format modifier is present");
        // The exact API of FormatInfo may differ between Logback versions.
        // To keep the test version‑agnostic we check the string representation
        // which contains the minimum length.
        String fmtInfoStr = fn.getFormatInfo().toString();
        assertTrue(fmtInfoStr.contains("5"), "FormatInfo string should contain the parsed minimum length \"5\"");
    }

    /**
     * Verify that a token type other than LITERAL or PERCENT makes {@code T()} return {@code null}.
     * The pattern "(" yields a LEFT_PARENTHESIS token, which triggers the default branch.
     */
    @Test
    void whenOtherToken_thenReturnsNull() throws ScanException {
        // parserForNullBranch was created in @BeforeEach with pattern "("
        Node result = parserForNullBranch.T();
        assertNull(result, "T() should return null for token types other than LITERAL or PERCENT");
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void whenInitialTokenIsNull_thenExpectScanException() throws Exception {
//         // Spy a real parser but stub getCurrentToken() to return null.
//         Parser<Object> parser = spy(new Parser<>(""));
//         doReturn(null).when(parser).getCurrentToken();
//         ScanException ex = assertThrows(ScanException.class, parser::T, "expectNotNull should throw ScanException when the first token is null");
//         assertTrue(ex.getMessage().contains("a LITERAL or '%'"), "Exception message should mention the expected token description");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void whenTokenAfterPercentIsNull_thenExpectScanException() throws Exception {
//         Parser<Object> parser = spy(new Parser<>(""));
//         // First call -> '%' token, second call -> null.
//         Token percent = token(Token.PERCENT, "%");
//         doReturn(percent, (Token) null).when(parser).getCurrentToken();
//         // advanceTokenPointer() is called after reading the first token; we stub it to do nothing.
//         doNothing().when(parser).advanceTokenPointer();
//         ScanException ex = assertThrows(ScanException.class, parser::T, "Second expectNotNull should raise ScanException when token after '%' is null");
//         assertTrue(ex.getMessage().contains("a FORMAT_MODIFIER, SIMPLE_KEYWORD or COMPOUND_KEYWORD"), "Exception message should mention the expected token after '%'");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void whenFormatModifierIsInvalid_thenExceptionPropagates() throws Exception {
//         Parser<Object> parser = spy(new Parser<>(""));
//         Token percent = token(Token.PERCENT, "%");
//         // not a valid format string
//         Token badFmt = token(Token.FORMAT_MODIFIER, "xyz");
//         // Provide a third token so that the method does not hit the null‑check after the format modifier.
//         Token dummy = token(Token.LITERAL, "dummy");
//         doReturn(percent, badFmt, dummy).when(parser).getCurrentToken();
//         doNothing().when(parser).advanceTokenPointer();
//         // C() will not be reached because FormatInfo.valueOf throws, but we stub it anyway.
//         when(parser.C()).thenReturn(dummyFormattingNode());
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, parser::T, "FormatInfo.valueOf should throw IllegalArgumentException for an invalid format string");
//         assertTrue(ex.getMessage().contains("xyz"), "Exception message should contain the offending format string");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void whenCThrowsScanException_thenPropagated() throws Exception {
//         Parser<Object> parser = spy(new Parser<>(""));
//         Token percent = token(Token.PERCENT, "%");
//         // any non‑FORMAT_MODIFIER token
//         Token keyword = token(Token.LITERAL, "msg");
//         doReturn(percent, keyword).when(parser).getCurrentToken();
//         doNothing().when(parser).advanceTokenPointer();
//         ScanException cause = new ScanException("C() failure");
//         when(parser.C()).thenThrow(cause);
//         ScanException ex = assertThrows(ScanException.class, parser::T, "Exception from C() should be propagated");
//         assertSame(cause, ex, "The thrown ScanException must be the same instance from C()");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void whenCReturnsNull_thenNPEOnSetFormatInfo() throws Exception {
//         Parser<Object> parser = spy(new Parser<>(""));
//         Token percent = token(Token.PERCENT, "%");
//         // valid format modifier
//         Token fmt = token(Token.FORMAT_MODIFIER, "-5");
//         Token dummy = token(Token.LITERAL, "msg");
//         doReturn(percent, fmt, dummy).when(parser).getCurrentToken();
//         doNothing().when(parser).advanceTokenPointer();
//         // C() returns null, which will cause a NPE when T() tries to call setFormatInfo on it.
//         when(parser.C()).thenReturn(null);
//         NullPointerException ex = assertThrows(NullPointerException.class, parser::T, "Calling setFormatInfo on a null FormattingNode should raise NPE");
//         // No specific message is required; the stack trace confirms the source.
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void whenLiteralTokenWithSpy_thenReturnsLiteralNode() throws Exception {
        Parser<Object> parser = spy(new Parser<>("abc"));
        // Let the real tokenisation happen; we only spy to keep the test style consistent.
        Node result = parser.T();
        assertNotNull(result);
        assertEquals(Node.LITERAL, result.getType());
        assertEquals("abc", result.getValue());
    }
}