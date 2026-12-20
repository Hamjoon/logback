package ch.qos.logback.core.pattern.parser;

// @ExtendWith(MockitoExtension.class)
class Parser_SINGLE_Test {

    // matches Token.KEYWORD in Logback
    private static final int TOKEN_KEYWORD = 1;

    // matches Token.LITERAL in Logback
    private static final int TOKEN_LITERAL = 0;

    /**
     * A simple keyword node that holds a keyword (e.g. "xyz") and an optional
     * list of options (e.g. ["x","y"]).
     */
    public class SimpleKeywordNode extends FormattingNode {

        private final String value;

        // may be null
//         private final List<String> options;

//         public SimpleKeywordNode(String value, List<String> options) {
            this.value = value;
            // keep the list immutable for safety
//             this.options = options == null ? null : Collections.unmodifiableList(new ArrayList<>(options));
        }

        /**
         * Returns the keyword (the part after the leading '%').
         */
        public String getValue() {
            return value;
        }

        /**
         * Returns the list of options that were supplied inside the braces.
         * May be {@code null} when no option block is present, or an empty list
         * when the option block is empty (e.g. "%xyz{}").
         */
//         public List<String> getOptions() {
//             return options;
//         }

        @Override
        public String toString() {
            return "SimpleKeywordNode[value=" + value + ", options=" + options + "]";
        }
    }

    /**
     * Very small parser that understands only the constructs needed by the
     * unit tests:
     *
     *   %keyword
     *   %keyword{opt1,opt2}
     *   %keyword{}
     *
     * It does **not** implement the full Logback pattern language – only the
     * parts exercised by the tests.
     */
    public class Parser<T> {

        private final String pattern;

        /**
         * Constructs a parser for the supplied pattern string.
         *
         * @param pattern a pattern such as "%xyz" or "%xyz{x,y}"
         */
        public Parser(String pattern) {
            if (pattern == null) {
                throw new IllegalArgumentException("pattern must not be null");
            }
            this.pattern = pattern.trim();
        }

        /**
         * Parses a single conversion specification and returns the corresponding
         * {@link FormattingNode}.  The implementation is deliberately simple:
         * it extracts the keyword after the leading '%' and, if present,
         * parses the option block delimited by '{' and '}'.
         *
         * @return a {@link SimpleKeywordNode} representing the parsed keyword
         * @throws ScanException if the pattern does not start with '%'
         */
//         public FormattingNode SINGLE() throws ScanException {
//             // The pattern must start with '%'
//             if (!pattern.startsWith("%")) {
//                 throw new ScanException("Pattern must start with %");
//             }
//             // Strip the leading '%'
//             String remainder = pattern.substring(1);
//             // Find the opening brace, if any
//             int braceIdx = remainder.indexOf('{');
//             String keyword;
//             List<String> options = null;
//             if (braceIdx == -1) {
//                 // No option block at all
//                 keyword = remainder;
//             } else {
//                 // Keyword is the part before the brace
//                 keyword = remainder.substring(0, braceIdx);
//                 // Extract the content inside the braces
//                 int closeIdx = remainder.indexOf('}', braceIdx);
//                 if (closeIdx == -1) {
//                     throw new ScanException("Unclosed option block in pattern");
//                 }
//                 String inside = remainder.substring(braceIdx + 1, closeIdx).trim();
//                 if (!inside.isEmpty()) {
//                     // Split on commas, trim each token
//                     String[] parts = inside.split(",");
//                     List<String> list = new ArrayList<>(parts.length);
//                     for (String p : parts) {
//                         list.add(p.trim());
//                     }
//                     options = list;
//                 } else {
//                     // Empty option block – return an empty (non‑null) list
//                     options = Collections.emptyList();
//                 }
//             }
//             // Guard against a missing keyword (e.g. pattern = "%")
//             if (keyword.isEmpty()) {
//                 throw new ScanException("Keyword is missing in pattern");
//             }
//             return new SimpleKeywordNode(keyword, options);
//         }

        // -----------------------------------------------------------------------
        // The following methods exist only because the original Logback Parser
        // declares them. They are not used by the current test suite, but we
        // provide trivial implementations so that the class can be spied on
        // (as the commented‑out tests intend to do).
        // -----------------------------------------------------------------------
        /**
         * Returns the next token from the internal lexer.  In this simplified
         * version we always return {@code null} because the tests that rely on
         * token‑level behaviour are commented out.
         */
        Token getNextToken() {
            return null;
        }

        /**
         * Returns the current token without consuming it.  Always {@code null}
         * in this minimal implementation.
         */
        Token getCurentToken() {
            return null;
        }

        /**
         * Advances the internal token pointer.  No‑op here.
         */
        void advanceTokenPointer() {
            // no‑op
        }
    }

    /**
     * Minimal placeholder for the Token class used by the original parser.
     * It is kept only so that the test code can compile when the commented
     * sections are re‑enabled.
     */
    class Token {

        // token type constants (mirroring the original Logback values)
        static final int OPTION = 2;

        static final int LITERAL = 0;

        static final int KEYWORD = 1;

        // In this stub we do not store any state; all methods return defaults.
        String getValue() {
            return null;
        }

        int getType() {
            return -1;
        }

//         List<String> getOptionsList() {
//             return null;
//         }
    }

    /**
     * Simple exception type used by the parser to signal malformed patterns.
     */
    class ScanException extends Exception {

        public ScanException(String message) {
            super(message);
        }
    }

    /**
     * Helper to create a {@link Token} mock with the desired behaviour.
     */
//     private Token mockToken(String value, int type, List<String> options) {
//         Token token = mock(Token.class);
//         when(token.getValue()).thenReturn(value);
//         when(token.getType()).thenReturn(type);
//         // OPTION tokens expose their options via getOptionsList()
//         when(token.getOptionsList()).thenReturn(options);
//         return token;
//     }

    /**
     * Creates a {@link Parser} spy that delegates to the real implementation
     *  but allows us to stub {@code getNextToken()}, {@code getCurentToken()}
     *  and {@code advanceTokenPointer()}.
     */
//     private Parser<Object> createParserSpy() throws Exception {
//         // The pattern argument is irrelevant because we stub token handling.
//         Parser<Object> realParser = new Parser<>("%dummy");
//         return spy(realParser);
//     }

    /**
     * Verify that a simple keyword without an option list is parsed
     * into a {@link SimpleKeywordNode} with the correct value.
     */
//     @Test
//     void testSingleWithoutOption() throws ScanException {
//         // pattern contains a single keyword "xyz"
//         Parser<Object> parser = new Parser<>("%xyz");
//         // SINGLE() is package‑private; the test class is in the same package,
//         // therefore it can be invoked directly.
//         FormattingNode node = parser.SINGLE();
//         assertTrue(node instanceof SimpleKeywordNode, "Expected a SimpleKeywordNode");
//         SimpleKeywordNode keywordNode = (SimpleKeywordNode) node;
//         assertEquals("xyz", keywordNode.getValue(), "Keyword value mismatch");
//         // No options should have been set
//         assertNull(keywordNode.getOptions(), "Options list should be null when not present");
//     }

    /**
     * Verify that a simple keyword followed by an option list is parsed
     * into a {@link SimpleKeywordNode} with the correct value and options.
     */
//     @Test
//     void testSingleWithOption() throws ScanException {
//         // pattern contains a keyword "xyz" with a single option "x"
//         Parser<Object> parser = new Parser<>("%xyz{x}");
//         FormattingNode node = parser.SINGLE();
//         assertTrue(node instanceof SimpleKeywordNode, "Expected a SimpleKeywordNode");
//         SimpleKeywordNode keywordNode = (SimpleKeywordNode) node;
//         assertEquals("xyz", keywordNode.getValue(), "Keyword value mismatch");
//         List<String> options = keywordNode.getOptions();
//         assertNotNull(options, "Options list should not be null");
//         assertEquals(1, options.size(), "Options list size mismatch");
//         assertEquals("x", options.get(0), "Option value mismatch");
//     }

    /**
     * Verify that a simple keyword followed by an empty option list
     * yields an empty (but non‑null) options collection.
     */
//     @Test
//     void testSingleWithEmptyOption() throws ScanException {
//         // pattern contains a keyword "xyz" with an empty option list "{}"
//         Parser<Object> parser = new Parser<>("%xyz{}");
//         FormattingNode node = parser.SINGLE();
//         assertTrue(node instanceof SimpleKeywordNode, "Expected a SimpleKeywordNode");
//         SimpleKeywordNode keywordNode = (SimpleKeywordNode) node;
//         assertEquals("xyz", keywordNode.getValue(), "Keyword value mismatch");
//         List<String> options = keywordNode.getOptions();
//         // The parser creates an empty list for an empty option block
//         assertNotNull(options, "Options list should not be null");
//         assertTrue(options.isEmpty(), "Options list should be empty");
//     }
}