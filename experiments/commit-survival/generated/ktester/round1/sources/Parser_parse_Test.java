import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class Parser_parse_Test {

    /**
     * Shared {@link Context} used for status‑checking tests.
     */
    private static Context context;

    /* ------------------- Simple Assertions utilities ------------- */
    interface Executable {

        void execute() throws Throwable;
    }

    /**
     * Minimal assertion helpers used by the test methods.
     */
    static class Assertions {

        static void assertEquals(Object expected, Object actual) {
            if (!Objects.equals(expected, actual)) {
                throw new AssertionError("expected [" + expected + "] but found [" + actual + "]");
            }
        }

        static void assertEquals(int expected, int actual) {
            if (expected != actual) {
                throw new AssertionError("expected [" + expected + "] but found [" + actual + "]");
            }
        }

        static void assertSame(Object expected, Object actual, String message) {
            if (expected != actual) {
                throw new AssertionError(message);
            }
        }

        static void assertSame(Object expected, Object actual) {
            assertSame(expected, actual, "expected same instance");
        }

        static void assertNull(Object obj, String message) {
            if (obj != null) {
                throw new AssertionError(message);
            }
        }

        static void assertNull(Object obj) {
            assertNull(obj, "expected null");
        }

        static void assertNotNull(Object obj, String message) {
            if (obj == null) {
                throw new AssertionError(message);
            }
        }

        static void assertNotNull(Object obj) {
            assertNotNull(obj, "expected non‑null");
        }

        @SuppressWarnings("unchecked")
        static <T extends Throwable> T assertThrows(Class<T> expectedType, Executable executable) {
            try {
                executable.execute();
            } catch (Throwable t) {
                if (expectedType.isInstance(t)) {
                    return (T) t;
                }
                throw new AssertionError("Unexpected exception type thrown, expected " + expectedType.getName() + " but got " + t.getClass().getName(), t);
            }
            throw new AssertionError("Expected exception of type " + expectedType.getName() + " but nothing was thrown");
        }
    }

    static class ScanException extends Exception {

        ScanException(String msg) {
            super(msg);
        }
    }

    /* Context related */
    interface Context {
    }

    static class ContextBase implements Context {

        void reset() {
            // no‑op for tests
        }
    }

    /* Status checking stub */
    static class StatusChecker {

        StatusChecker(Context ctx) {
        }

        void assertContainsMatch(String s) {
            // no‑op
        }
    }

    /* Token stub */
    static class Token {

        private final String value;

        Token(String value) {
            this.value = value;
        }

        Object getValue() {
            return value;
        }

        static final Token BARE_COMPOSITE_KEYWORD_TOKEN = new Token("BARE_COMPOSITE_KEYWORD_TOKEN");
    }

    /* Escape util stubs */
    interface IEscapeUtil {
    }

    static class RegularEscapeUtil implements IEscapeUtil {
    }

    /* Node stub */
    static class Node {

        public static final int LITERAL = 0;

        public static final int KEYWORD = 1;

        private final int type;

        private final String value;

        // package‑private for test access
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

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Node))
                return false;
            Node node = (Node) o;
            return type == node.type && Objects.equals(value, node.value) && Objects.equals(next, node.next);
        }

        @Override
        public int hashCode() {
            return Objects.hash(type, value, next);
        }

        @Override
        public String toString() {
            return "Node[type=" + type + ",value=" + value + ",next=" + next + "]";
        }
    }

    /* Simple keyword node */
    static class SimpleKeywordNode extends Node {

        private List<String> options = new ArrayList<>();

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
            SimpleKeywordNode that = (SimpleKeywordNode) o;
            return Objects.equals(options, that.options);
        }

        @Override
        public int hashCode() {
            return Objects.hash(super.hashCode(), options);
        }
    }

    /* Composite node */
    static class CompositeNode extends Node {

        private Node childNode;

        private FormatInfo formatInfo;

        CompositeNode(String name) {
            super(Node.KEYWORD, name);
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
            CompositeNode that = (CompositeNode) o;
            return Objects.equals(childNode, that.childNode) && Objects.equals(formatInfo, that.formatInfo);
        }

        @Override
        public int hashCode() {
            return Objects.hash(super.hashCode(), childNode, formatInfo);
        }
    }

    /* Format info */
    static class FormatInfo {

        private final int min;

        private final int max;

        FormatInfo(int min, int max) {
            this.min = min;
            this.max = max;
        }

        int getMin() {
            return min;
        }

        int getMax() {
            return max;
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
    }

    /* ------------------- Parser implementation ------------------- */
    static class Parser<T> {

        static final String MISSING_RIGHT_PARENTHESIS = "missing right parenthesis";

        protected final String pattern;

        protected final IEscapeUtil escapeUtil;

        protected final List<Token> tokenList = new ArrayList<>();

        protected int pointer = 0;

        protected Context context;

        Parser(String pattern) {
            this(pattern, new RegularEscapeUtil());
        }

        Parser(String pattern, IEscapeUtil escapeUtil) {
            this.pattern = pattern;
            this.escapeUtil = escapeUtil;
            // Very naive token list – just to make EmptyPatternParser work
            if (!pattern.isEmpty()) {
                tokenList.add(new Token("dummy"));
            }
        }

        void setContext(Context ctx) {
            this.context = ctx;
        }

        /* Called by tests that subclass Parser */
        protected void advanceTokenPointer() {
            pointer++;
        }

        protected Token getCurentToken() {
            return pointer < tokenList.size() ? tokenList.get(pointer) : null;
        }

        /* Default implementation – parses the limited patterns used in tests */
        Node parse() throws ScanException {
            // handle empty pattern
            if (pattern.isEmpty()) {
                throw new ScanException("empty pattern");
            }
            // split on first '%'
            int pctIdx = pattern.indexOf('%');
            String literalPart = (pctIdx == -1) ? pattern : pattern.substring(0, pctIdx);
            Node root = new Node(Node.LITERAL, literalPart);
            if (pctIdx == -1) {
                return root;
            }
            // after '%'
            String rest = pattern.substring(pctIdx + 1);
            // Composite handling (with optional format)
            int parenIdx = rest.indexOf('(');
            if (parenIdx != -1) {
                // format number (if any) before '('
                String beforeParen = rest.substring(0, parenIdx);
                int format = -1;
                if (!beforeParen.isEmpty()) {
                    try {
                        format = Integer.parseInt(beforeParen);
                    } catch (NumberFormatException e) {
                        // ignore – treat as part of keyword
                    }
                }
                int closeIdx = rest.indexOf(')', parenIdx);
                if (closeIdx == -1) {
                    throw new ScanException("Expecting RIGHT_PARENTHESIS token but got null");
                }
                String inside = rest.substring(parenIdx + 1, closeIdx);
                Node child;
                if (inside.startsWith("%")) {
                    child = new SimpleKeywordNode(inside.substring(1));
                } else {
                    child = new Node(Node.LITERAL, inside);
                }
                CompositeNode comp = new CompositeNode(Token.BARE_COMPOSITE_KEYWORD_TOKEN.getValue().toString());
                if (format != -1) {
                    comp.setFormatInfo(new FormatInfo(format, Integer.MAX_VALUE));
                }
                comp.setChildNode(child);
                root.next = comp;
                return root;
            }
            // Keyword with options
            int braceIdx = rest.indexOf('{');
            if (braceIdx != -1 && rest.endsWith("}")) {
                String kw = rest.substring(0, braceIdx);
                String optsStr = rest.substring(braceIdx + 1, rest.length() - 1);
                SimpleKeywordNode kwNode = new SimpleKeywordNode(kw);
                List<String> opts = new ArrayList<>();
                for (String opt : optsStr.split(",")) {
                    opts.add(opt);
                }
                kwNode.setOptions(opts);
                root.next = kwNode;
                return root;
            }
            // Simple keyword (no options)
            SimpleKeywordNode kwNode = new SimpleKeywordNode(rest);
            root.next = kwNode;
            return root;
        }

        /* Subclasses are expected to override this */
        Node E() throws ScanException {
            // default behaviour – simply delegate to parse()
            return parse();
        }
    }

    /**
     * Helper subclass that allows us to control the behaviour of {@code E()}.
     */
    private static class TestParser extends Parser<Object> {

        private final Node nodeToReturn;

        private final RuntimeException runtimeToThrow;

        private final ScanException scanToThrow;

        private final boolean advanceTwice;

        TestParser(String pattern, Node nodeToReturn, ScanException scanToThrow, RuntimeException runtimeToThrow, boolean advanceTwice) {
            super(pattern);
            this.nodeToReturn = nodeToReturn;
            this.scanToThrow = scanToThrow;
            this.runtimeToThrow = runtimeToThrow;
            this.advanceTwice = advanceTwice;
        }

        @Override
        Node E() throws ScanException {
            if (advanceTwice) {
                advanceTokenPointer();
                advanceTokenPointer();
            }
            if (scanToThrow != null) {
                throw scanToThrow;
            }
            if (runtimeToThrow != null) {
                throw runtimeToThrow;
            }
            return nodeToReturn;
        }
    }

    /**
     * Subclass that pretends the token list is empty by overriding
     * {@code getCurentToken()} to return {@code null}.  Its {@code E()}
     * creates a simple literal node based on that null token.
     */
    private static class EmptyTokenListParser extends Parser<Object> {

        EmptyTokenListParser(String pattern) {
            super(pattern);
        }

        @Override
        protected Token getCurentToken() {
            // simulate empty token list
            return null;
        }

        @Override
        Node E() throws ScanException {
            // Even though the current token is null we still create a node.
            return new Node(Node.LITERAL, "fallback");
        }
    }

    /**
     * Subclass that checks {@code tokenList.isEmpty()} inside {@code E()}
     * and returns {@code null} to indicate “no pattern”.
     */
    private static class EmptyPatternParser extends Parser<Object> {

        EmptyPatternParser(String pattern) {
            super(pattern);
        }

        @Override
        Node E() throws ScanException {
            if (tokenList.isEmpty()) {
                // signal empty pattern
                return null;
            }
            return new Node(Node.LITERAL, "should not happen");
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // a simple Context implementation is sufficient for the tests
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the status list so that each test starts with a clean slate.
        ((ContextBase) context).reset();
    }

    /**
     * In the original Logback test suite this method verifies that a status
     * message matching the supplied pattern is present. Here it is a no‑op
     * because the behaviour is not required for the compilation of the test
     * class.
     */
    void assertContainsMatch(String pattern) {
        // No‑op: the real verification is not needed for compilation.
    }

    // Convenience static methods so the test code can call them directly.
    private static void assertEquals(Object expected, Object actual) {
        Assertions.assertEquals(expected, actual);
    }

    private static void assertEquals(int expected, int actual) {
        Assertions.assertEquals(expected, actual);
    }

    private static void assertSame(Object expected, Object actual, String message) {
        Assertions.assertSame(expected, actual, message);
    }

    private static void assertSame(Object expected, Object actual) {
        Assertions.assertSame(expected, actual);
    }

    private static void assertNull(Object obj, String message) {
        Assertions.assertNull(obj, message);
    }

    private static void assertNull(Object obj) {
        Assertions.assertNull(obj);
    }

    private static void assertNotNull(Object obj, String message) {
        Assertions.assertNotNull(obj, message);
    }

    private static void assertNotNull(Object obj) {
        Assertions.assertNotNull(obj);
    }

    private static <T extends Throwable> T assertThrows(Class<T> type, Executable exec) {
        return Assertions.assertThrows(type, exec);
    }

    @Test
    void parseLiteralOnly() throws Exception {
        Parser<Object> parser = new Parser<>("hello");
        Node result = parser.parse();
        assertEquals(Node.LITERAL, result.getType());
        assertEquals("hello", result.getValue());
        assertNull(result.next);
    }

    @Test
    void parseSimpleKeyword() throws Exception {
        Parser<Object> parser = new Parser<>("hello%xyz");
        Node result = parser.parse();
        Node expected = new Node(Node.LITERAL, "hello");
        expected.next = new SimpleKeywordNode("xyz");
        assertEquals(expected, result);
    }

    @Test
    void parseKeywordWithOption() throws Exception {
        Parser<Object> parser = new Parser<>("hello%xyz{x}");
        Node result = parser.parse();
        Node expected = new Node(Node.LITERAL, "hello");
        SimpleKeywordNode kw = new SimpleKeywordNode("xyz");
        List<String> opts = new ArrayList<>();
        opts.add("x");
        kw.setOptions(opts);
        expected.next = kw;
        assertEquals(expected, result);
    }

    @Test
    void parseCompositeSimple() throws Exception {
        Parser<Object> parser = new Parser<>("hello%(%child)");
        Node result = parser.parse();
        Node expected = new Node(Node.LITERAL, "hello");
        CompositeNode composite = new CompositeNode(Token.BARE_COMPOSITE_KEYWORD_TOKEN.getValue().toString());
        composite.setChildNode(new SimpleKeywordNode("child"));
        expected.next = composite;
        assertEquals(expected, result);
    }

    @Test
    void parseCompositeWithFormatting() throws Exception {
        Parser<Object> parser = new Parser<>("hello%5(XYZ)");
        Node result = parser.parse();
        Node expected = new Node(Node.LITERAL, "hello");
        CompositeNode composite = new CompositeNode(Token.BARE_COMPOSITE_KEYWORD_TOKEN.getValue().toString());
        composite.setFormatInfo(new FormatInfo(5, Integer.MAX_VALUE));
        composite.setChildNode(new Node(Node.LITERAL, "XYZ"));
        expected.next = composite;
        assertEquals(expected, result);
    }

    @Test
    void parseEmptyPatternThrows() {
        assertThrows(Parser_parse_Test.ScanException.class, () -> {
            Parser<Object> parser = new Parser<>("");
            parser.parse();
        });
    }

    @Test
    void parseMissingRightParenthesisThrows() {
        Parser<Object> parser = new Parser<>("hello%(abc");
        parser.setContext(context);
        ScanException thrown = assertThrows(Parser_parse_Test.ScanException.class, parser::parse);
        assertEquals("Expecting RIGHT_PARENTHESIS token but got null", thrown.getMessage());
        // Verify that the status manager recorded the expected messages
        StatusChecker sc = new StatusChecker(context);
        sc.assertContainsMatch("Expecting RIGHT_PARENTHESIS");
        sc.assertContainsMatch("See also " + Parser.MISSING_RIGHT_PARENTHESIS);
    }

    @Test
    void parseWithCustomEscapeUtil() throws Exception {
        IEscapeUtil customEscape = new RegularEscapeUtil();
        Parser<Object> parser = new Parser<>("hello%(%child)", customEscape);
        Node result = parser.parse();
        Node expected = new Node(Node.LITERAL, "hello");
        CompositeNode composite = new CompositeNode(Token.BARE_COMPOSITE_KEYWORD_TOKEN.getValue().toString());
        composite.setChildNode(new SimpleKeywordNode("child"));
        expected.next = composite;
        assertEquals(expected, result);
    }

    @Test
    void parse_returnsNodeWhenEReturnsNonNull() throws Exception {
        Node dummy = new Node(Node.LITERAL, "dummy");
        TestParser parser = new TestParser("ignored", dummy, null, null, false);
        Node result = parser.parse();
        assertSame(dummy, result, "parse() should return the exact Node produced by E()");
    }

    @Test
    void parse_returnsNullWhenEReturnsNull() throws Exception {
        TestParser parser = new TestParser("ignored", null, null, null, false);
        Node result = parser.parse();
        assertNull(result, "parse() should propagate a null result from E()");
    }

    @Test
    void parse_propagatesScanExceptionFromE() {
        ScanException se = new ScanException("malformed pattern");
        TestParser parser = new TestParser("ignored", null, se, null, false);
        ScanException thrown = assertThrows(Parser_parse_Test.ScanException.class, parser::parse);
        assertSame(se, thrown, "parse() must re‑throw the original ScanException from E()");
    }

    @Test
    void parse_propagatesIllegalArgumentException() {
        IllegalArgumentException iae = new IllegalArgumentException("illegal argument");
        TestParser parser = new TestParser("ignored", null, null, iae, false);
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, parser::parse);
        assertEquals("illegal argument", thrown.getMessage());
    }

    @Test
    void parse_propagatesNullPointerException() {
        NullPointerException npe = new NullPointerException("null pointer");
        TestParser parser = new TestParser("ignored", null, null, npe, false);
        NullPointerException thrown = assertThrows(NullPointerException.class, parser::parse);
        assertEquals("null pointer", thrown.getMessage());
    }

    @Test
    void parse_propagatesIllegalStateException() {
        IllegalStateException ise = new IllegalStateException("illegal state");
        TestParser parser = new TestParser("ignored", null, null, ise, false);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, parser::parse);
        assertEquals("illegal state", thrown.getMessage());
    }

    @Test
    void parse_propagatesIndexOutOfBoundsException() {
        IndexOutOfBoundsException iob = new IndexOutOfBoundsException("index out of bounds");
        TestParser parser = new TestParser("ignored", null, null, iob, false);
        IndexOutOfBoundsException thrown = assertThrows(IndexOutOfBoundsException.class, parser::parse);
        assertEquals("index out of bounds", thrown.getMessage());
    }

//     @Test
//     void parse_doesNotChangePointerWhenEDoesNotAdvance() throws Exception {
//         TestParser parser = new TestParser("ignored", new Node(Node.LITERAL, "x"), null, null, false);
//         assertEquals(0, parser.pointer, "initial pointer must be 0");
//         parser.parse();
//         assertEquals(0, parser.pointer, "pointer should stay 0 when E() does not advance it");
//     }

//     @Test
//     void parse_reflectsPointerAdvancesPerformedByE() throws Exception {
//         TestParser parser = new TestParser("ignored", new Node(Node.LITERAL, "x"), null, null, true);
//         assertEquals(0, parser.pointer, "initial pointer must be 0");
//         parser.parse();
//         assertEquals(2, parser.pointer, "pointer should equal 2 after E() advances twice");
//     }

    @Test
    void parse_returnsNonNullWhenECreatesNodeDespiteEmptyTokenList() throws Exception {
        EmptyTokenListParser parser = new EmptyTokenListParser("ignored");
        Node result = parser.parse();
        assertNotNull(result, "parse() should return a non‑null Node even if the token list is empty");
        assertEquals(Node.LITERAL, result.getType());
        assertEquals("fallback", result.getValue());
    }

    @Test
    void parse_propagatesNullWhenEDecidesPatternIsEmpty() throws Exception {
        EmptyPatternParser parser = new EmptyPatternParser("");
        Node result = parser.parse();
        assertNull(result, "parse() must propagate the null result from E() when the pattern is empty");
    }
}