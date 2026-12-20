package ch.qos.logback.core.pattern.parser;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Arrays;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.spi.ScanException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class Parser_COMPOSITE_Test {

    /**
     * The keyword used by the parser for a bare composite (i.e. “%(…)”).
     */
    private static final String BARE = Token.BARE_COMPOSITE_KEYWORD_TOKEN.getValue().toString();

    /* --------------------------------------------------- *
     *  Successful parsing tests                           *
     * --------------------------------------------------- */
    @Nested
    @DisplayName("COMPOSITE method - successful parsing")
    class SuccessfulParsing {

        @Test
        @DisplayName("without options")
        void compositeWithoutOptions() throws Exception {
            // Arrange
            Parser<Object> parser = createParserSpy();
            // Mock the child node returned by E()
            Node mockChild = mock(Node.class);
            doReturn(mockChild).when(parser).E();
            // Token representing the closing ')'
            Token rightParen = mock(Token.class);
            when(rightParen.getType()).thenReturn(Token.RIGHT_PARENTHESIS);
            when(rightParen.toString()).thenReturn("RIGHT_PARENTHESIS");
            doReturn(rightParen).when(parser).getNextToken();
            // No OPTION token follows the right parenthesis
            doReturn(null).when(parser).getCurentToken();
            // Act
            FormattingNode result = parser.COMPOSITE("someKeyword");
            // Assert
            assertTrue(result instanceof CompositeNode, "Result must be a CompositeNode");
            CompositeNode composite = (CompositeNode) result;
            assertEquals("someKeyword", getKeyword(composite), "Keyword should match the argument");
            assertEquals(mockChild, composite.getChildNode(), "Child node should be the one returned by E()");
            assertTrue(composite.getOptions() == null || composite.getOptions().isEmpty(), "Options list must be null or empty when no OPTION token is present");
            // No call to advanceTokenPointer() because there is no OPTION token
            verify(parser, never()).advanceTokenPointer();
        }

        @Test
        @DisplayName("with options")
        void compositeWithOptions() throws Exception {
            // Arrange
            Parser<Object> parser = createParserSpy();
            Node mockChild = mock(Node.class);
            doReturn(mockChild).when(parser).E();
            Token rightParen = mock(Token.class);
            when(rightParen.getType()).thenReturn(Token.RIGHT_PARENTHESIS);
            when(rightParen.toString()).thenReturn("RIGHT_PARENTHESIS");
            doReturn(rightParen).when(parser).getNextToken();
            // OPTION token that follows the right parenthesis
            Token optionToken = mock(Token.class);
            when(optionToken.getType()).thenReturn(Token.OPTION);
            List<String> optionList = Arrays.asList("foo", "bar");
            when(optionToken.getOptionsList()).thenReturn(optionList);
            when(optionToken.toString()).thenReturn("OPTION");
            doReturn(optionToken).when(parser).getCurentToken();
            // Act
            FormattingNode result = parser.COMPOSITE(Parser.REPLACE_CONVERTER_WORD);
            // Assert
            assertTrue(result instanceof CompositeNode, "Result must be a CompositeNode");
            CompositeNode composite = (CompositeNode) result;
            assertEquals(Parser.REPLACE_CONVERTER_WORD, getKeyword(composite), "Keyword must be the supplied one");
            assertEquals(mockChild, composite.getChildNode(), "Child node must be the one returned by E()");
            assertEquals(optionList, composite.getOptions(), "Options list must match the OPTION token");
            // advanceTokenPointer() must be called exactly once for the OPTION token
            verify(parser, times(1)).advanceTokenPointer();
        }
    }

    /* --------------------------------------------------- *
     *  Error handling tests                               *
     * --------------------------------------------------- */
    @Nested
    @DisplayName("COMPOSITE method - error handling")
    class ErrorHandling {

        @Test
        @DisplayName("missing right parenthesis (null token)")
        void missingRightParenthesisNullToken() throws Exception {
            // Arrange
            Parser<Object> parser = createParserSpy();
            // E() succeeds
            Node mockChild = mock(Node.class);
            doReturn(mockChild).when(parser).E();
            // getNextToken() returns null → missing ')'
            doReturn(null).when(parser).getNextToken();
            // Act & Assert
            ScanException ex = assertThrows(ScanException.class, () -> parser.COMPOSITE("anyKeyword"), "Expected ScanException because the closing parenthesis is missing");
            assertTrue(ex.getMessage().startsWith("Expecting RIGHT_PARENTHESIS token but got null"), "Exception message should indicate a null token");
        }

        @Test
        @DisplayName("missing right parenthesis (wrong token type)")
        void missingRightParenthesisWrongToken() throws Exception {
            // Arrange
            Parser<Object> parser = createParserSpy();
            Node mockChild = mock(Node.class);
            doReturn(mockChild).when(parser).E();
            // Token with a wrong type (use OPTION as a stand‑in for a non‑RIGHT_PARENTHESIS type)
            Token wrongToken = mock(Token.class);
            when(wrongToken.getType()).thenReturn(Token.OPTION);
            when(wrongToken.toString()).thenReturn("OPTION");
            doReturn(wrongToken).when(parser).getNextToken();
            // Act & Assert
            ScanException ex = assertThrows(ScanException.class, () -> parser.COMPOSITE("replace"), "Expected ScanException because token type is not RIGHT_PARENTHESIS");
            assertTrue(ex.getMessage().contains("Expecting RIGHT_PARENTHESIS token but got OPTION"), "Exception message should contain the unexpected token description");
        }

        @Test
        @DisplayName("child node parsing error propagates")
        void childNodeParsingErrorPropagates() throws Exception {
            // Arrange
            Parser<Object> parser = createParserSpy();
            // Simulate E() throwing a ScanException
            ScanException inner = new ScanException("inner error");
            doThrow(inner).when(parser).E();
            // Act & Assert
            ScanException ex = assertThrows(ScanException.class, () -> parser.COMPOSITE("someKeyword"), "COMPOSITE should propagate the ScanException thrown by E()");
            assertSame(inner, ex, "The thrown exception must be the same as the one from E()");
        }
    }

    /**
     * Helper that creates a {@link Parser} spy with a dummy pattern (the pattern
     * itself is irrelevant because we stub all methods that would otherwise read
     * it).
     */
    private Parser<Object> createParserSpy() throws Exception {
        // Use a non‑empty pattern to satisfy the Parser constructor.
        Parser<Object> parser = new Parser<>("dummy");
        return spy(parser);
    }

    /**
     * Helper that extracts the {@code keyword} field from a {@link CompositeNode}
     * using reflection. This avoids a direct dependency on a public getter that
     * may not exist in the library version under test.
     */
    private static String getKeyword(CompositeNode node) {
        // 1. try public getter getConverterWord()
        try {
            Method m = CompositeNode.class.getMethod("getConverterWord");
            return (String) m.invoke(node);
        } catch (NoSuchMethodException ignored) {
        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke getConverterWord()", e);
        }
        // 2. try public getter getKeyword()
        try {
            Method m = CompositeNode.class.getMethod("getKeyword");
            return (String) m.invoke(node);
        } catch (NoSuchMethodException ignored) {
        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke getKeyword()", e);
        }
        // 3. try field named 'converterWord'
        try {
            Field f = CompositeNode.class.getDeclaredField("converterWord");
            f.setAccessible(true);
            return (String) f.get(node);
        } catch (NoSuchFieldException ignored) {
        } catch (Exception e) {
            throw new RuntimeException("Failed to access field converterWord", e);
        }
        // 4. try field named 'keyword' (older versions)
        try {
            Field f = CompositeNode.class.getDeclaredField("keyword");
            f.setAccessible(true);
            return (String) f.get(node);
        } catch (NoSuchFieldException ignored) {
        } catch (Exception e) {
            throw new RuntimeException("Failed to access field keyword", e);
        }
        throw new RuntimeException("Unable to access keyword of CompositeNode");
    }

    /**
     * Verify that a simple composite without any options is parsed correctly.
     * The pattern “hello%(%child)” yields a literal node followed by a composite
     * node whose child is a {@link SimpleKeywordNode} “child”.
     */
    @Test
    void simpleCompositeIsParsed() throws Exception {
        Parser<Object> parser = new Parser<>("hello%(%child)");
        Node result = parser.parse();
        // Build the expected node tree
        Node expected = new Node(Node.LITERAL, "hello");
        CompositeNode composite = new CompositeNode(BARE);
        composite.setChildNode(new SimpleKeywordNode("child"));
        expected.next = composite;
        assertEquals(expected, result, "The parsed tree does not match the expected composite structure");
    }

    /**
     * Verify that a composite with an explicit keyword and options is parsed
     * correctly. The pattern “%replace(%msg){'foo','bar'}” should produce a
     * {@link CompositeNode} whose keyword is “replace”, whose child is a simple
     * keyword node “msg”, and whose options list contains the two strings
     * “'foo'” and “'bar'”.
     */
    @Test
    void compositeWithOptionsIsParsed() throws Exception {
        Parser<Object> parser = new Parser<>("%replace(%msg){'foo','bar'}");
        Node result = parser.parse();
        // Expected structure:
        // CompositeNode (keyword = "replace")
        //   options = ["'foo'","'bar'"]
        //   child   = SimpleKeywordNode("msg")
        CompositeNode expectedComposite = new CompositeNode(Parser.REPLACE_CONVERTER_WORD);
        List<String> options = new ArrayList<>();
        options.add("'foo'");
        options.add("'bar'");
        expectedComposite.setOptions(options);
        expectedComposite.setChildNode(new SimpleKeywordNode("msg"));
        assertTrue(result instanceof CompositeNode, "Root node should be a CompositeNode");
        CompositeNode actual = (CompositeNode) result;
        assertEquals(getKeyword(expectedComposite), getKeyword(actual), "Keyword mismatch");
        assertEquals(expectedComposite.getOptions(), actual.getOptions(), "Options list mismatch");
        assertEquals(expectedComposite.getChildNode(), actual.getChildNode(), "Child node mismatch");
    }

    /**
     * Verify that a missing right parenthesis after a composite causes a
     * {@link ScanException} with the expected message.
     */
    @Test
    void missingRightParenthesisThrowsException() throws Exception {
        Parser<Object> parser = new Parser<>("%(%child");
        ScanException thrown = assertThrows(ScanException.class, parser::parse, "Expected a ScanException due to missing right parenthesis");
        assertEquals("Expecting RIGHT_PARENTHESIS token but got null", thrown.getMessage(), "Exception message does not match expected");
    }
}
