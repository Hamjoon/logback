package ch.qos.logback.core.pattern.parser;

import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ScanException;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.pattern.FormatInfo;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
// import ch.qos.logback.core.subst.Node.Type;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
// import ch.qos.logback.core.status.testUtil.StatusChecker;

@ExtendWith(MockitoExtension.class)
class Parser_E_Test {

    /**
     * Shared context used by a few tests that need status checking.
     */
    private ContextBase context;

    /* -------------------------------------------------------------
     *  Conditional‑branch tests for the three main paths inside E()
     * ------------------------------------------------------------- */
    @Nested
    @DisplayName("Parser.E() conditional branches")
    class ConditionalBranches {

        @Test
        @DisplayName("When T() returns null, E() returns null and Eopt() is never called")
        void emptyTokenList_returnsNull() throws Exception {
            Parser<Object> parser = createParserWithTokens(new ArrayList<>());
            // Stub T() to behave as the real implementation would: return null
            doReturn(null).when(parser).T();
            Node result = parser.E();
            assertNull(result, "E() should return null when T() returns null");
            // Verify that Eopt() was never invoked.
            verify(parser, never()).Eopt();
        }

//         @Test
//         @DisplayName("T() returns a node, Eopt() returns null – node is returned unchanged")
//         void tReturnsNode_eoptNull() throws Exception {
//             Parser<Object> parser = createParserWithTokens(List.of(new Token(Token.Type.TEXT, "literal")));
//             Node tNode = new Node(Node.LITERAL, "literal");
//             doReturn(tNode).when(parser).T();
//             doReturn(null).when(parser).Eopt();
//             Node result = parser.E();
//             assertSame(tNode, result, "E() should return the node produced by T()");
//             assertNull(result.getNext(), "Result node must not have a next link when Eopt() is null");
//             verify(parser, times(1)).Eopt();
//         }

//         @Test
//         @DisplayName("Both T() and Eopt() return non‑null – they are linked via setNext")
//         void tAndEoptBothNonNull() throws Exception {
//             Parser<Object> parser = createParserWithTokens(List.of(new Token(Token.Type.TEXT, "a"), new Token(Token.Type.OPERATOR, "+")));
//             Node tNode = new Node(Node.LITERAL, "a");
//             Node eoptNode = new Node(Node.LITERAL, "b");
//             doReturn(tNode).when(parser).T();
//             doReturn(eoptNode).when(parser).Eopt();
//             Node result = parser.E();
//             assertSame(tNode, result, "E() must return the node from T()");
//             assertSame(eoptNode, result.getNext(), "E() must link the node from T() to the node returned by Eopt()");
//         }
    }

    /* -------------------------------------------------------------
     *  Additional scenarios – longer chains and early‑operator cases
     * ------------------------------------------------------------- */
    @Nested
    @DisplayName("Parser.E() additional scenarios")
    class AdditionalScenarios {

//         @Test
//         @DisplayName("First token is an operator – T() returns null → E() returns null")
//         void firstTokenOperator() throws Exception {
//             Parser<Object> parser = createParserWithTokens(List.of(new Token(Token.Type.OPERATOR, "+")));
//             doReturn(null).when(parser).T();
//             Node result = parser.E();
//             assertNull(result, "E() should return null when the first token cannot start a term");
//             verify(parser, never()).Eopt();
//         }

//         @Test
//         @DisplayName("Three TEXT tokens separated by '+' produce a chain of three nodes")
//         void threeTextTokensChain() throws Exception {
//             Parser<Object> parser = createParserWithTokens(List.of(new Token(Token.Type.TEXT, "a"), new Token(Token.Type.OPERATOR, "+"), new Token(Token.Type.TEXT, "b"), new Token(Token.Type.OPERATOR, "+"), new Token(Token.Type.TEXT, "c")));
//             // First call to T()
//             Node n1 = new Node(Node.LITERAL, "a");
//             doReturn(n1).when(parser).T();
//             // Eopt() must return the rest of the chain (n2 -> n3)
//             Node n2 = new Node(Node.LITERAL, "b");
//             Node n3 = new Node(Node.LITERAL, "c");
//             n2.setNext(n3);
//             doReturn(n2).when(parser).Eopt();
//             Node result = parser.E();
//             assertSame(n1, result);
//             assertSame(n2, result.getNext());
//             assertSame(n3, result.getNext().getNext());
//         }

//         @Test
//         @DisplayName("Four TEXT tokens with three '+' operators produce a chain of four nodes")
//         void fourTextTokensChain() throws Exception {
//             Parser<Object> parser = createParserWithTokens(List.of(new Token(Token.Type.TEXT, "x"), new Token(Token.Type.OPERATOR, "+"), new Token(Token.Type.TEXT, "y"), new Token(Token.Type.OPERATOR, "+"), new Token(Token.Type.TEXT, "z"), new Token(Token.Type.OPERATOR, "+"), new Token(Token.Type.TEXT, "w")));
//             Node n1 = new Node(Node.LITERAL, "x");
//             doReturn(n1).when(parser).T();
//             // Build the subtree that Eopt() would return: n2 -> n3 -> n4
//             Node n2 = new Node(Node.LITERAL, "y");
//             Node n3 = new Node(Node.LITERAL, "z");
//             Node n4 = new Node(Node.LITERAL, "w");
//             n2.setNext(n3);
//             n3.setNext(n4);
//             doReturn(n2).when(parser).Eopt();
//             Node result = parser.E();
//             assertSame(n1, result);
//             assertSame(n2, result.getNext());
//             assertSame(n3, result.getNext().getNext());
//             assertSame(n4, result.getNext().getNext().getNext());
//         }
    }

    /* -------------------------------------------------------------
     *  Exception‑propagation tests – when T() or Eopt() throw
     * ------------------------------------------------------------- */
    @Nested
    @DisplayName("Parser.E() exception scenarios")
    class ExceptionScenarios {

//         @Test
//         @DisplayName("T() throws ScanException – E() propagates it")
//         void tThrowsScanException() throws Exception {
//             Parser<Object> parser = createParserWithTokens(List.of(new Token(Token.Type.LPAREN, "(")));
//             ScanException scanEx = new ScanException("missing right parenthesis");
//             doThrow(scanEx).when(parser).T();
//             ScanException thrown = assertThrows(ScanException.class, parser::E, "E() must let ScanException from T() bubble up");
//             assertSame(scanEx, thrown);
//         }

//         @Test
//         @DisplayName("T() throws ScanException for unknown token – propagation verified")
//         void tThrowsScanException_unknownToken() throws Exception {
//             Parser<Object> parser = createParserWithTokens(List.of(new Token(Token.Type.UNKNOWN, "?")));
//             ScanException scanEx = new ScanException("invalid token");
//             doThrow(scanEx).when(parser).T();
//             ScanException thrown = assertThrows(ScanException.class, parser::E);
//             assertSame(scanEx, thrown);
//         }

//         @Test
//         @DisplayName("Eopt() throws ScanException – E() propagates it")
//         void eoptThrowsScanException() throws Exception {
//             Parser<Object> parser = createParserWithTokens(List.of(new Token(Token.Type.TEXT, "a"), new Token(Token.Type.OPERATOR, "+"), new Token(Token.Type.EOF, "")));
//             Node tNode = new Node(Node.LITERAL, "a");
//             doReturn(tNode).when(parser).T();
//             ScanException scanEx = new ScanException("operator without right operand");
//             doThrow(scanEx).when(parser).Eopt();
//             ScanException thrown = assertThrows(ScanException.class, parser::E);
//             assertSame(scanEx, thrown);
//         }

//         @Test
//         @DisplayName("Eopt() throws ScanException for malformed expression after operator")
//         void eoptThrowsScanException_malformed() throws Exception {
//             Parser<Object> parser = createParserWithTokens(List.of(new Token(Token.Type.TEXT, "x"), new Token(Token.Type.OPERATOR, "/"), new Token(Token.Type.LPAREN, "(")));
//             Node tNode = new Node(Node.LITERAL, "x");
//             doReturn(tNode).when(parser).T();
//             ScanException scanEx = new ScanException("malformed expression after operator");
//             doThrow(scanEx).when(parser).Eopt();
//             ScanException thrown = assertThrows(ScanException.class, parser::E);
//             assertSame(scanEx, thrown);
//         }

        @Test
        @DisplayName("Parser instantiated with null tokenList – NullPointerException from T()")
        void nullTokenList_NullPointerException() throws Exception {
            // Create a parser instance with a dummy pattern.
            Parser<Object> parser = new Parser<>("");
            // Force the internal tokenList to null.
            Field tokenListField = Parser.class.getDeclaredField("tokenList");
            tokenListField.setAccessible(true);
            tokenListField.set(parser, null);
            // Use a real (non‑spied) parser so that the actual T() method runs
            // and attempts to access the null list, causing NPE.
            NullPointerException npe = assertThrows(NullPointerException.class, parser::E, "E() should throw NPE when internal tokenList is null");
            assertNotNull(npe);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
    }

    /**
     * Verify that a pattern consisting only of a literal string is parsed
     * into a single {@link Node} of type {@code LITERAL}.
     */
    @Test
    void literalOnly() throws Exception {
        Parser<Object> parser = new Parser<>("hello");
        Node result = parser.parse();
        assertEquals(Node.LITERAL, result.getType(), "Root node should be a literal");
        assertEquals("hello", result.getValue(), "Literal value should match the pattern");
        assertNull(result.getNext(), "There should be no following node");
    }

    /**
     * Verify parsing of a simple keyword (e.g. %xyz) without options.
     */
    @Test
    void simpleKeyword() throws Exception {
        Parser<Object> parser = new Parser<>("hello%xyz");
        Node result = parser.parse();
        // Expected structure: LITERAL("hello") -> SimpleKeywordNode("xyz")
        Node expected = new Node(Node.LITERAL, "hello");
        expected.next = new SimpleKeywordNode("xyz");
        assertEquals(expected, result, "Parsed tree does not match expected keyword structure");
    }

    /**
     * Verify parsing of a keyword with an option list (e.g. %xyz{x}).
     */
    @Test
    void keywordWithOption() throws Exception {
        Parser<Object> parser = new Parser<>("hello%xyz{x}");
        Node result = parser.parse();
        Node expected = new Node(Node.LITERAL, "hello");
        SimpleKeywordNode kw = new SimpleKeywordNode("xyz");
        List<String> opts = new ArrayList<>();
        opts.add("x");
        kw.setOptions(opts);
        expected.next = kw;
        assertEquals(expected, result, "Parsed tree does not match expected keyword-with-option structure");
    }

    /**
     * Verify parsing of a composite conversion without any formatting.
     * Pattern: %(%child)
     */
    @Test
    void simpleComposite() throws Exception {
        Parser<Object> parser = new Parser<>("hello%(%child)");
        Node result = parser.parse();
        Node expected = new Node(Node.LITERAL, "hello");
        // The bare composite keyword is represented by the literal "%"
        CompositeNode composite = new CompositeNode("%");
        Node child = new SimpleKeywordNode("child");
        composite.setChildNode(child);
        expected.next = composite;
        assertEquals(expected, result, "Composite conversion was not parsed as expected");
    }

    /**
     * Verify parsing of a composite conversion that includes formatting information.
     * Pattern: %5(XYZ)
     */
    @Test
    void compositeWithFormatting() throws Exception {
        Parser<Object> parser = new Parser<>("hello%5(XYZ)");
        Node result = parser.parse();
        Node expected = new Node(Node.LITERAL, "hello");
        CompositeNode composite = new CompositeNode("%");
        composite.setFormatInfo(new FormatInfo(5, Integer.MAX_VALUE));
        Node child = new Node(Node.LITERAL, "XYZ");
        composite.setChildNode(child);
        expected.next = composite;
        assertEquals(expected, result, "Composite with formatting was not parsed correctly");
    }

    /**
     * Verify that a missing right parenthesis results in a {@link ScanException}
     * with the expected message and that the appropriate status entry is recorded.
     */
//     @Test
//     void missingRightParenthesis() throws Exception {
//         Parser<Object> parser = new Parser<>("hello%(abc");
//         parser.setContext(context);
//         ScanException thrown = assertThrows(ScanException.class, parser::parse, "Parsing should fail due to missing right parenthesis");
//         assertEquals("Expecting RIGHT_PARENTHESIS token but got null", thrown.getMessage(), "Exception message differs from expectation");
//         // Verify that the status manager contains the helpful link.
//         StatusChecker sc = new StatusChecker(context);
//         sc.assertContainsMatch("Expecting RIGHT_PARENTHESIS");
//         sc.assertContainsMatch("See also " + Parser.MISSING_RIGHT_PARENTHESIS);
//     }

    /**
     * Helper that creates a {@link Parser} spy with its {@code tokenList}
     * field populated (or not) via reflection. The actual parsing methods
     * {@code T()} and {@code Eopt()} are stubbed in each test.
     */
    @SuppressWarnings("unchecked")
    private Parser<Object> createParserWithTokens(List<Token> tokens) throws Exception {
        // The real Parser has a constructor that accepts a pattern string.
        // We can safely pass an empty pattern because we will never let the
        // real parsing logic run – we stub the methods that would use the
        // pattern.
        Parser<Object> parser = new Parser<>("");
        // Inject the token list directly.
        Field tokenListField = Parser.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);
        tokenListField.set(parser, tokens);
        return spy(parser);
    }
}