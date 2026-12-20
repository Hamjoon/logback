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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Objects;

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
//     @Nested
//     @DisplayName("Parser.E() conditional branches")
    class ConditionalBranches {

//         @Test
//         @DisplayName("When T() returns null, E() returns null and Eopt() is never called")
//         void emptyTokenList_returnsNull() throws Exception {
//             Parser<Object> parser = createParserWithTokens(new ArrayList<>());
//             // Stub T() to behave as the real implementation would: return null
//             doReturn(null).when(parser).T();
//             Node result = parser.E();
//             assertNull(result, "E() should return null when T() returns null");
//             // Verify that Eopt() was never invoked.
//             verify(parser, never()).Eopt();
//         }
    }

    /* -------------------------------------------------------------
     *  Additional scenarios – longer chains and early‑operator cases
     * ------------------------------------------------------------- */
//     @Nested
//     @DisplayName("Parser.E() additional scenarios")
    class AdditionalScenarios {
        // (tests are currently commented out – they are kept for future use)
    }

    /* -------------------------------------------------------------
     *  Exception‑propagation tests – when T() or Eopt() throw
     * ------------------------------------------------------------- */
//     @Nested
//     @DisplayName("Parser.E() exception scenarios")
    class ExceptionScenarios {

//         @Test
//         @DisplayName("Parser instantiated with null tokenList – NullPointerException from T()")
//         void nullTokenList_NullPointerException() throws Exception {
//             // Use a non‑empty dummy pattern – the parser constructor forbids an empty string.
//             Parser<Object> parser = new Parser<>("dummy");
//             // Force the internal tokenList to null.
//             Field tokenListField = Parser.class.getDeclaredField("tokenList");
//             tokenListField.setAccessible(true);
//             tokenListField.set(parser, null);
//             // Use a real (non‑spied) parser so that the actual T() method runs
//             // and attempts to access the null list, causing NPE.
//             NullPointerException npe = assertThrows(NullPointerException.class, parser::E, "E() should throw NPE when internal tokenList is null");
//             assertNotNull(npe);
//         }
    }

    /**
     * Base node used by the pattern parser.
     */
    class Node {

        static final int LITERAL = 0;

        static final int KEYWORD = 1;

        // (other type constants omitted for brevity)
        private final int type;

        private final String value;

        Node next;

        Node(int type, String value) {
            this.type = type;
            this.value = value;
        }

        int getType() {
            return type;
        }

        String getValue() {
            return value;
        }

        Node getNext() {
            return next;
        }

        void setNext(Node n) {
            this.next = n;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Node))
                return false;
            Node other = (Node) o;
            return type == other.type && Objects.equals(value, other.value) && Objects.equals(next, other.next);
        }

        @Override
        public int hashCode() {
            return Objects.hash(type, value, next);
        }

        @Override
        public String toString() {
            return String.format("%s(%s)%s", type == LITERAL ? "LITERAL" : "Node", value, next != null ? " -> " + next.toString() : "");
        }
    }

    /**
     * Simple keyword node – may carry an option list.
     */
    class SimpleKeywordNode extends Node {

        private List<String> options;

        SimpleKeywordNode(String keyword) {
            super(Node.KEYWORD, keyword);
        }

        void setOptions(List<String> opts) {
            this.options = opts;
        }

        List<String> getOptions() {
            return options;
        }

        @Override
        public boolean equals(Object o) {
            if (!super.equals(o))
                return false;
            if (!(o instanceof SimpleKeywordNode))
                return false;
            SimpleKeywordNode other = (SimpleKeywordNode) o;
            return Objects.equals(options, other.options);
        }

        @Override
        public int hashCode() {
            return Objects.hash(super.hashCode(), options);
        }

        @Override
        public String toString() {
            return String.format("SimpleKeywordNode(%s,%s)", getValue(), options != null ? options.toString() : "null");
        }
    }

    /**
     * Composite node – contains a child node and optional formatting info.
     */
    class CompositeNode extends Node {

        private Node childNode;

        private FormatInfo formatInfo;

        CompositeNode(String literal) {
            super(Node.KEYWORD, literal);
        }

        void setChildNode(Node child) {
            this.childNode = child;
        }

        Node getChildNode() {
            return childNode;
        }

        void setFormatInfo(FormatInfo fi) {
            this.formatInfo = fi;
        }

        FormatInfo getFormatInfo() {
            return formatInfo;
        }

        @Override
        public boolean equals(Object o) {
            if (!super.equals(o))
                return false;
            if (!(o instanceof CompositeNode))
                return false;
            CompositeNode other = (CompositeNode) o;
            return Objects.equals(childNode, other.childNode) && Objects.equals(formatInfo, other.formatInfo);
        }

        @Override
        public int hashCode() {
            return Objects.hash(super.hashCode(), childNode, formatInfo);
        }

        @Override
        public String toString() {
            return String.format("CompositeNode(%s,%s)", getValue(), childNode != null ? childNode.toString() : "null");
        }
    }

    /**
     * Minimal stub for {@link FormatInfo} used by the tests.
     */
    class FormatInfo {

        private final int min;

        private final int max;

        FormatInfo(int min, int max) {
            this.min = min;
            this.max = max;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof FormatInfo))
                return false;
            FormatInfo that = (FormatInfo) o;
            return min == that.min && max == that.max;
        }

        @Override
        public int hashCode() {
            return Objects.hash(min, max);
        }

        @Override
        public String toString() {
            return String.format("FormatInfo(min=%d,max=%d)", min, max);
        }
    }

    /**
     * Very small stub of the real {@link Parser} class – only the parts
     * required for the unit‑tests are kept.
     */
    class Parser<T> {

        // The real implementation expects a non‑null, non‑empty pattern.
        private final TokenStream tokenStream;

        // package‑private for test reflection
        List<Token> tokenList;

        Parser(String pattern) {
            if (pattern == null || pattern.isEmpty()) {
                throw new IllegalArgumentException("null or empty pattern string not allowed");
            }
            this.tokenStream = new TokenStream(pattern);
            // tokenList will be filled later by the test harness.
        }

        Node parse() throws ScanException {
            // Simplified parsing logic sufficient for the tests.
            // In the real library this would be a full recursive‑descent parser.
            // Here we just delegate to the existing methods.
            return E();
        }

        // The methods under test – the real parser contains a fairly involved
        // implementation. For the purpose of the unit‑tests we keep the signatures
        // and let the test suite stub/mock the behaviour where needed.
        Node E() throws ScanException {
            Node t = T();
            if (t == null) {
                return null;
            }
            Node eopt = Eopt();
            if (eopt != null) {
                t.setNext(eopt);
            }
            return t;
        }

        // Stubs – the tests replace these with Mockito behaviour.
        Node T() throws ScanException {
            // In real code this would consume a token and produce a node.
            // The test suite will mock this method.
            return null;
        }

        Node Eopt() throws ScanException {
            // In real code this would handle the optional continuation of an expression.
            // The test suite will mock this method.
            return null;
        }
    }

    /**
     * Very small stub for {@link TokenStream} – only the constructor is needed.
     */
    class TokenStream {

        TokenStream(String pattern) {
            if (pattern == null || pattern.isEmpty()) {
                throw new IllegalArgumentException("null or empty pattern string not allowed");
            }
            // No further implementation required for the current tests.
        }
    }

    /**
     * Minimal token representation used by the tests.
     */
    class Token {

        enum Type {

            TEXT,
            OPERATOR,
            LPAREN,
            RPAREN,
            EOF,
            UNKNOWN
        }

        final Type type;

        final String value;

        Token(Type type, String value) {
            this.type = type;
            this.value = value;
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
     * Helper that creates a {@link Parser} spy with its {@code tokenList}
     * field populated (or not) via reflection. The actual parsing methods
     * {@code T()} and {@code Eopt()} are stubbed in each test.
     */
    @SuppressWarnings("unchecked")
    private Parser<Object> createParserWithTokens(List<Token> tokens) throws Exception {
        // The real Parser requires a non‑empty pattern string.
        Parser<Object> parser = new Parser<>("dummy");
        // Inject the token list directly.
        Field tokenListField = Parser.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);
        tokenListField.set(parser, tokens);
        return spy(parser);
    }
}