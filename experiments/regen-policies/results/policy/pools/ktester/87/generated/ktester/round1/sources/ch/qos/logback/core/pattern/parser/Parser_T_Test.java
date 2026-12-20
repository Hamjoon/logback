package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.pattern.FormatInfo;

@ExtendWith(MockitoExtension.class)
class Parser_T_Test {

    /**
     * Minimal concrete parser used for the tests that need a real instance.
     */
    private static class TestParser extends Parser<Object> {

        TestParser() {
            // pattern string is irrelevant – we replace the token list later
            super("");
        }

        @Override
        FormattingNode C() throws ScanException {
            return null;
        }

        @Override
        FormattingNode COMPOSITE(String keyword) throws ScanException {
            return null;
        }

        @Override
        Node E() throws ScanException {
            return null;
        }

        @Override
        Node Eopt() throws ScanException {
            return null;
        }

        @Override
        FormattingNode SINGLE() throws ScanException {
            return null;
        }
    }

    /**
     * Inject a token list and a pointer value into a {@link Parser} instance.
     */
    private static void injectState(Parser<?> parser, List<Token> tokens, int pointer) throws Exception {
        Field tokenListField = Parser.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);
        tokenListField.set(parser, tokens);
        Field pointerField = Parser.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        pointerField.setInt(parser, pointer);
    }

    /**
     * Factory for a mocked {@link FormattingNode}.
     */
    private static FormattingNode mockFormattingNode() {
        FormattingNode fmt = mock(FormattingNode.class);
        // the node hierarchy is not exercised here – we only need the object.
        return fmt;
    }

    /**
     * Data for the “Literal token handling” group.
     */
    private static Stream<Arguments> literalTokenProvider() {
        Token literal = mock(Token.class);
        when(literal.getType()).thenReturn(Token.LITERAL);
        when(literal.getValue()).thenReturn("hello");
        return Stream.of(Arguments.of(List.of(literal), 0, "hello"));
    }

    /**
     * Data for the “Percent token with format modifier” group.
     */
    private static Stream<Arguments> percentWithFormatProvider() {
        Token percent = mock(Token.class);
        when(percent.getType()).thenReturn(Token.PERCENT);
        when(percent.getValue()).thenReturn("%");
        Token fmtMod = mock(Token.class);
        when(fmtMod.getType()).thenReturn(Token.FORMAT_MODIFIER);
        when(fmtMod.getValue()).thenReturn("-5.10");
        Token keyword = mock(Token.class);
        when(keyword.getType()).thenReturn(Token.LITERAL);
        when(keyword.getValue()).thenReturn("msg");
        return Stream.of(Arguments.of(List.of(percent, fmtMod, keyword), 0, new FormatInfo(-5, 10)));
    }

    /**
     * Data for the “Percent token without format modifier” group.
     */
    private static Stream<Arguments> percentWithoutFormatProvider() {
        Token percent = mock(Token.class);
        when(percent.getType()).thenReturn(Token.PERCENT);
        when(percent.getValue()).thenReturn("%");
        Token keyword = mock(Token.class);
        when(keyword.getType()).thenReturn(Token.SIMPLE_KEYWORD);
        when(keyword.getValue()).thenReturn("msg");
        return Stream.of(Arguments.of(List.of(percent, keyword), 0, null));
    }

    /**
     * Data for the “Unsupported token type” group.
     */
    private static Stream<Arguments> unsupportedTokenProvider() {
        Token leftParen = mock(Token.class);
        // Use a token type that is not LITERAL nor PERCENT.
        when(leftParen.getType()).thenReturn(Token.SIMPLE_KEYWORD);
        when(leftParen.getValue()).thenReturn("(");
        return Stream.of(Arguments.of(List.of(leftParen), 0));
    }

    /**
     * Data for the “Pointer advancement after LITERAL token” group.
     */
    private static Stream<Arguments> pointerAfterLiteralProvider() {
        Token literal = mock(Token.class);
        when(literal.getType()).thenReturn(Token.LITERAL);
        when(literal.getValue()).thenReturn("hello");
        Token percent = mock(Token.class);
        when(percent.getType()).thenReturn(Token.PERCENT);
        when(percent.getValue()).thenReturn("%");
        Token keyword = mock(Token.class);
        when(keyword.getType()).thenReturn(Token.SIMPLE_KEYWORD);
        when(keyword.getValue()).thenReturn("msg");
        return Stream.of(Arguments.of(List.of(literal, percent, keyword), 0, 1));
    }

    /**
     * When the current token is a {@code LITERAL}, {@code T()} must return a
     * {@link Node} of type {@link Node#LITERAL} whose value equals the literal
     * text.
     */
//     @Test
//     void t_returnsLiteralNode_whenCurrentTokenIsLiteral() throws Exception {
//         TestParser realParser = new TestParser();
//         injectState(realParser, tokens, pointer);
//         Node result = realParser.T();
//         assertNotNull(result, "Result must not be null");
//         assertEquals(Node.LITERAL, result.getType(), "Node type must be LITERAL");
//         assertEquals(expectedValue, result.getValue(), "Literal value must match the token");
//         // Verify that the pointer has been advanced by one.
//         Field pointerField = Parser.class.getDeclaredField("pointer");
//         pointerField.setAccessible(true);
//         int newPointer = pointerField.getInt(realParser);
//         assertEquals(pointer + 1, newPointer, "Pointer should advance after processing a LITERAL");
//     }

    /**
     * When the current token is a {@code PERCENT} followed by a simple keyword,
     * {@code T()} must delegate to {@code C()} and return a {@link FormattingNode}
     * that wraps a {@link SimpleKeywordNode}.
     */
    @Test
    void t_returnsFormattingNode_forPercentSimpleKeyword() throws Exception {
        // Use the minimal TestParser and spy it so we can stub C()
        TestParser realParser = new TestParser();
        FormattingNode fmtNode = mockFormattingNode();
        // Ensure no formatInfo is set
        doNothing().when(fmtNode).setFormatInfo(any());
        Parser<Object> parser = Mockito.spy(realParser);
        when(parser.C()).thenReturn(fmtNode);
        // Prepare a token list that represents "%msg"
        Token percent = mock(Token.class);
        when(percent.getType()).thenReturn(Token.PERCENT);
        when(percent.getValue()).thenReturn("%");
        Token keyword = mock(Token.class);
        when(keyword.getType()).thenReturn(Token.SIMPLE_KEYWORD);
        when(keyword.getValue()).thenReturn("msg");
        injectState(parser, List.of(percent, keyword), 0);
        Node result = parser.T();
        assertNotNull(result, "Result should be not null");
        assertTrue(result instanceof FormattingNode, "Result should be an instance of FormattingNode");
        // Verify that no formatInfo was attached
        verify(fmtNode, never()).setFormatInfo(any());
        // The returned node should be exactly the mock we supplied.
        assertSame(fmtNode, result, "Returned FormattingNode should be the one from C()");
    }

    /**
     * When the current token is a {@code PERCENT} followed by a format modifier,
     * {@code T()} must apply the {@link FormatInfo} to the {@link FormattingNode}
     * returned by {@code C()}.
     */
    @Test
    void t_returnsFormattingNode_withFormatInfo() throws Exception {
        // Use the minimal TestParser and spy it so we can stub C()
        TestParser realParser = new TestParser();
        FormattingNode fmtNode = mockFormattingNode();
        Parser<Object> parser = Mockito.spy(realParser);
        when(parser.C()).thenReturn(fmtNode);
        // Prepare a token list that represents "%5msg"
        Token percent = mock(Token.class);
        when(percent.getType()).thenReturn(Token.PERCENT);
        when(percent.getValue()).thenReturn("%");
        Token fmtMod = mock(Token.class);
        when(fmtMod.getType()).thenReturn(Token.FORMAT_MODIFIER);
        when(fmtMod.getValue()).thenReturn("5");
        Token keyword = mock(Token.class);
        when(keyword.getType()).thenReturn(Token.SIMPLE_KEYWORD);
        when(keyword.getValue()).thenReturn("msg");
        injectState(parser, List.of(percent, fmtMod, keyword), 0);
        Node result = parser.T();
        assertNotNull(result, "Result should be not null");
        assertTrue(result instanceof FormattingNode, "Result should be an instance of FormattingNode");
        // Verify that a FormatInfo object was attached via setFormatInfo
        verify(fmtNode, times(1)).setFormatInfo(any(FormatInfo.class));
    }

    /**
     * When the current token is neither {@code LITERAL} nor {@code PERCENT},
     * {@code T()} falls through to the {@code default} case and returns {@code null}.
     */
    @Test
    void t_returnsNull_forUnsupportedToken() throws Exception {
        // Use a token type that is not LITERAL nor PERCENT.
        Token unsupported = mock(Token.class);
        when(unsupported.getType()).thenReturn(Token.SIMPLE_KEYWORD);
        when(unsupported.getValue()).thenReturn("(");
        Parser<Object> parser = new Parser<>("");
        injectState(parser, List.of(unsupported), 0);
        Node result = parser.T();
        assertNull(result, "Result should be null for unsupported token types");
    }

    /**
     * Verify that {@code T()} throws a {@link ScanException} when the current token
     * is {@code null}. This situation occurs when the token list is exhausted.
     */
    @Test
    void t_throwsScanException_whenCurrentTokenIsNull() throws Exception {
        // An empty pattern results in an empty token list; the first call to T()
        // will receive a null token.
        Parser<Object> parser = new Parser<>("");
        ScanException thrown = assertThrows(ScanException.class, parser::T, "Expected ScanException when token is null");
        assertTrue(thrown.getMessage().contains("a LITERAL or '%'"), "Exception message should mention the expected token types");
    }

    @ParameterizedTest(name = "[{index}] percent without format")
    @MethodSource("percentWithoutFormatProvider")
    void t_returnsFormattingNode_withoutFormatInfo(List<Token> tokens, int pointer, FormatInfo expectedInfo) throws Exception {
        TestParser realParser = new TestParser();
        injectState(realParser, tokens, pointer);
        FormattingNode fmtNode = mockFormattingNode();
        // Ensure that setFormatInfo is NOT called.
        doNothing().when(fmtNode).setFormatInfo(any());
        Parser<Object> parser = Mockito.spy(realParser);
        when(parser.C()).thenReturn(fmtNode);
        Node result = parser.T();
        assertNotNull(result, "Result must not be null");
        assertTrue(result instanceof FormattingNode, "Result must be a FormattingNode");
        FormattingNode returned = (FormattingNode) result;
        // No format info should be attached.
        verify(returned, never()).setFormatInfo(any());
        // The returned node should be exactly the mock we supplied.
        assertSame(fmtNode, returned, "Returned FormattingNode should be the one from C()");
    }

    @ParameterizedTest(name = "[{index}] pointer after literal")
    @MethodSource("pointerAfterLiteralProvider")
    void t_advancesPointer_afterLiteral(List<Token> tokens, int startPointer, int expectedPointer) throws Exception {
        TestParser parser = new TestParser();
        injectState(parser, tokens, startPointer);
        // process the literal
        parser.T();
        Field pointerField = Parser.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        int actualPointer = pointerField.getInt(parser);
        assertEquals(expectedPointer, actualPointer, "Pointer must be advanced to the token after the processed LITERAL");
    }

    @Test
    void t_throwsScanException_whenPercentTokenIsLast() throws Exception {
        Token percent = mock(Token.class);
        when(percent.getType()).thenReturn(Token.PERCENT);
        when(percent.getValue()).thenReturn("%");
        TestParser parser = new TestParser();
        injectState(parser, List.of(percent), 0);
        ScanException ex = assertThrows(ScanException.class, parser::T, "Expected ScanException because token after '%' is missing");
        assertTrue(ex.getMessage().contains("a FORMAT_MODIFIER, SIMPLE_KEYWORD or COMPOUND_KEYWORD"), "Exception message should mention the expected token after '%'");
    }

    @Test
    void t_propagatesIllegalArgumentException_forInvalidFormatModifier() throws Exception {
        Token percent = mock(Token.class);
        when(percent.getType()).thenReturn(Token.PERCENT);
        when(percent.getValue()).thenReturn("%");
        Token badFmt = mock(Token.class);
        when(badFmt.getType()).thenReturn(Token.FORMAT_MODIFIER);
        when(badFmt.getValue()).thenReturn("bad-format");
        TestParser parser = new TestParser();
        injectState(parser, List.of(percent, badFmt), 0);
        // No need to stub C(); the exception should be thrown before C() is called.
        assertThrows(IllegalArgumentException.class, parser::T, "Invalid format modifier should cause IllegalArgumentException");
    }

    @Test
    void t_propagatesScanException_fromCMethod() throws Exception {
        Token percent = mock(Token.class);
        when(percent.getType()).thenReturn(Token.PERCENT);
        when(percent.getValue()).thenReturn("%");
        Token keyword = mock(Token.class);
        when(keyword.getType()).thenReturn(Token.SIMPLE_KEYWORD);
        when(keyword.getValue()).thenReturn("msg");
        TestParser realParser = new TestParser();
        injectState(realParser, List.of(percent, keyword), 0);
        Parser<Object> parser = Mockito.spy(realParser);
        when(parser.C()).thenThrow(new ScanException("C method failed"));
        ScanException ex = assertThrows(ScanException.class, parser::T, "T() must propagate ScanException thrown by C()");
        assertEquals("C method failed", ex.getMessage());
    }
}