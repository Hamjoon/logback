package ch.qos.logback.core.pattern.parser;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.ScanException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class Parser_C_Test {

    /**
     * Token that represents the default (bare) composite keyword.
     */
    private static final String BARE = Token.BARE_COMPOSITE_KEYWORD_TOKEN.getValue().toString();

    /**
     * Helper that creates a Mockito mock of {@link Token} with the supplied
     * {@code type} and {@code value}.
     */
//     private Token token(int type, Object value) {
//         Token t = mock(Token.class);
//         when(t.getType()).thenReturn(type);
//         when(t.getValue()).thenReturn(value);
//         return t;
//     }

    /**
     * Verify that {@code C()} correctly handles a {@code SIMPLE_KEYWORD}
     * token. The pattern {@code "%xyz"} yields a {@code PERCENT} token followed
     * by a {@code SIMPLE_KEYWORD} token with value {@code "xyz"}.
     */
    @Test
    void testCWithSimpleKeyword() throws ScanException {
        // Arrange: a parser whose token pointer will be positioned on the
        // SIMPLE_KEYWORD token.
        Parser<Object> parser = new Parser<>("%xyz");
        // The first token is PERCENT; advance to the SIMPLE_KEYWORD token.
        parser.advanceTokenPointer();
        // Act: invoke the method under test.
        FormattingNode result = parser.C();
        // Assert: the result must be a SimpleKeywordNode with the correct value.
        assertTrue(result instanceof SimpleKeywordNode, "C() should return a SimpleKeywordNode for SIMPLE_KEYWORD tokens");
        SimpleKeywordNode skNode = (SimpleKeywordNode) result;
        assertEquals("xyz", skNode.getValue(), "The SimpleKeywordNode should contain the keyword \"xyz\"");
        // No options were supplied in the pattern, so the options list must be empty.
        assertTrue(skNode.getOptions().isEmpty(), "Options list should be empty when none are provided");
    }

    /**
     * Verify that {@code C()} correctly handles a {@code COMPOSITE_KEYWORD}
     * token. The pattern {@code "%(%child)"} yields a {@code PERCENT} token,
     * then a {@code COMPOSITE_KEYWORD} token (the '('), followed by the child
     * keyword {@code "child"} and a closing {@code RIGHT_PARENTHESIS}.
     */
    @Test
    void testCWithCompositeKeyword() throws ScanException {
        // Arrange: parser for a composite keyword pattern.
        Parser<Object> parser = new Parser<>("%(%child)");
        // Skip the initial PERCENT token so that the current token is the
        // COMPOSITE_KEYWORD token.
        parser.advanceTokenPointer();
        // Act: invoke C()
        FormattingNode result = parser.C();
        // Assert: result must be a CompositeNode with the expected child.
        assertTrue(result instanceof CompositeNode, "C() should return a CompositeNode for COMPOSITE_KEYWORD tokens");
        CompositeNode composite = (CompositeNode) result;
        // The composite node is created with the "bare" keyword – we verify that
        // its string representation contains that keyword.
        assertTrue(composite.toString().contains(BARE), "CompositeNode should be created with the bare composite keyword");
        // Its child must be a SimpleKeywordNode with value "child".
        Node child = composite.getChildNode();
        assertNotNull(child, "CompositeNode must have a child node");
        assertTrue(child instanceof SimpleKeywordNode, "Child of the composite should be a SimpleKeywordNode");
        SimpleKeywordNode childSk = (SimpleKeywordNode) child;
        assertEquals("child", childSk.getValue(), "Child SimpleKeywordNode should contain the keyword \"child\"");
    }

    /**
     * Verify that an unexpected token type causes {@code C()} to throw an
     * {@link IllegalStateException}. The pattern {@code "hello"} starts with a
     * {@code LITERAL} token, which is not a valid entry point for {@code C()}.
     */
    @Test
    void testCWithInvalidTokenThrows() throws ScanException {
        Parser<Object> parser = new Parser<>("hello");
        // The first token is a LITERAL; we do not advance the pointer.
        IllegalStateException ise = assertThrows(IllegalStateException.class, parser::C, "C() should throw IllegalStateException for tokens other than SIMPLE or COMPOSITE");
        assertTrue(ise.getMessage().contains("Unexpected token"), "Exception message should indicate an unexpected token");
    }

    /**
     * Simple‑keyword branch: {@code C()} should call {@code SINGLE()} and return
     * its result.
     */
//     @Test
//     void simpleKeywordBranch_callsSingleAndReturnsItsResult() throws Exception {
//         // ----- Arrange -------------------------------------------------------
//         Parser<Object> realParser = new Parser<>("");
//         Parser<Object> parser = spy(realParser);
//         Token simple = token(Token.SIMPLE_KEYWORD, "myKeyword");
//         doReturn(simple).when(parser).getCurrentToken();
//         FormattingNode expected = mock(FormattingNode.class);
//         doReturn(expected).when(parser).SINGLE();
//         // ----- Act -----------------------------------------------------------
//         FormattingNode result = parser.C();
//         // ----- Assert --------------------------------------------------------
//         // SINGLE() must be invoked
//         verify(parser).SINGLE();
//         assertSame(expected, result, "C() should return the FormattingNode produced by SINGLE()");
//     }

    /**
     * Composite‑keyword branch: {@code C()} must advance the token pointer and
     * invoke {@code COMPOSITE(keyword)}.
     */
//     @Test
//     void compositeKeywordBranch_advancesPointerAndCallsComposite() throws Exception {
//         // ----- Arrange -------------------------------------------------------
//         Parser<Object> realParser = new Parser<>("");
//         Parser<Object> parser = spy(realParser);
//         Token composite = token(Token.COMPOSITE_KEYWORD, "replace");
//         doReturn(composite).when(parser).getCurrentToken();
//         FormattingNode expected = mock(FormattingNode.class);
//         doReturn(expected).when(parser).COMPOSITE("replace");
//         // ----- Act -----------------------------------------------------------
//         FormattingNode result = parser.C();
//         // ----- Assert --------------------------------------------------------
//         // pointer must move forward
//         verify(parser).advanceTokenPointer();
//         // COMPOSITE must be called with the token value
//         verify(parser).COMPOSITE("replace");
//         assertSame(expected, result, "C() should return the FormattingNode produced by COMPOSITE()");
//     }

    /**
     * Unexpected‑token branch: any token that is neither SIMPLE nor COMPOSITE
     * should cause {@code C()} to throw {@link IllegalStateException}.
     */
//     @Test
//     void unexpectedTokenBranch_throwsIllegalStateException() throws Exception {
//         // ----- Arrange -------------------------------------------------------
//         Parser<Object> realParser = new Parser<>("");
//         Parser<Object> parser = spy(realParser);
//         // Use a token type that is not SIMPLE_KEYWORD or COMPOSITE_KEYWORD.
//         Token unexpected = token(9999, "(");
//         doReturn(unexpected).when(parser).getCurrentToken();
//         // ----- Act & Assert --------------------------------------------------
//         IllegalStateException ise = assertThrows(IllegalStateException.class, parser::C, "C() should throw IllegalStateException for unexpected token types");
//         assertTrue(ise.getMessage().contains("Unexpected token"), "Exception message must contain \"Unexpected token\"");
//     }

    /**
     * Null‑token branch: when {@code getCurentToken()} returns {@code null},
     * {@code expectNotNull} throws a {@link ScanException} which must be
     * propagated.
     */
//     @Test
//     void nullTokenBranch_propagatesScanExceptionFromExpectNotNull() throws Exception {
//         // ----- Arrange -------------------------------------------------------
//         Parser<Object> realParser = new Parser<>("");
//         Parser<Object> parser = spy(realParser);
//         doReturn(null).when(parser).getCurrentToken();
//         // ----- Act & Assert --------------------------------------------------
//         ScanException ex = assertThrows(ScanException.class, parser::C, "C() must propagate ScanException when the current token is null");
//         assertNotNull(ex);
//     }

    /**
     * Composite‑branch exception propagation: if {@code COMPOSITE()} throws a
     * {@link ScanException}, {@code C()} must not catch it.
     */
//     @Test
//     void compositeThrowsScanException_propagatesException() throws Exception {
//         // ----- Arrange -------------------------------------------------------
//         Parser<Object> realParser = new Parser<>("");
//         Parser<Object> parser = spy(realParser);
//         Token composite = token(Token.COMPOSITE_KEYWORD, "replace");
//         doReturn(composite).when(parser).getCurrentToken();
//         ScanException scanEx = new ScanException("error inside COMPOSITE");
//         doThrow(scanEx).when(parser).COMPOSITE("replace");
//         // ----- Act & Assert --------------------------------------------------
//         ScanException thrown = assertThrows(ScanException.class, parser::C, "C() must propagate ScanException thrown by COMPOSITE()");
//         assertSame(scanEx, thrown, "The same ScanException instance should be propagated");
//     }
}