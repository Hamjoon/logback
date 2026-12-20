package ch.qos.logback.core.pattern.parser;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class Parser_C_Test extends Exception {

    /**
     * Token that represents the default (bare) composite keyword.
     */
    private static final String BARE = Token.BARE_COMPOSITE_KEYWORD_TOKEN.getValue().toString();

    /**
     * Token representation used by the parser.
     */
    class Token {

        // token types
        public static final int PERCENT = 1;

        public static final int SIMPLE_KEYWORD = 2;

        public static final int COMPOSITE_KEYWORD = 3;

        public static final int RIGHT_PARENTHESIS = 4;

        public static final int LITERAL = 5;

        private final int type;

        private final Object value;

        public Token(int type, Object value) {
            this.type = type;
            this.value = value;
        }

        public int getType() {
            return type;
        }

        public Object getValue() {
            return value;
        }

        @Override
        public String toString() {
            return "Token[type=" + type + ", value=" + value + "]";
        }

        /**
         * The special token representing the default (bare) composite keyword.
         */
//         public static final Token BARE_COMPOSITE_KEYWORD_TOKEN = new Token(COMPOSITE_KEYWORD, "bare");
    }

    /**
     * Minimal node hierarchy required for the tests.
     */
    interface Node {
    }

    /**
     * All formatting nodes are also {@link Node}s.
     */
    interface FormattingNode extends Node {
    }

    /**
     * Represents a simple keyword (e.g. %xyz).
     */
    class SimpleKeywordNode implements FormattingNode {

        private final String value;

        // never null – empty list when no options
        private final List<String> options;

        public SimpleKeywordNode(String value) {
            this.value = Objects.requireNonNull(value);
            this.options = new ArrayList<>();
        }

        public String getValue() {
            return value;
        }

        public List<String> getOptions() {
            // Return an immutable view to protect internal state.
            return Collections.unmodifiableList(options);
        }

        @Override
        public String toString() {
            return "SimpleKeywordNode[value=" + value + ", options=" + options + "]";
        }
    }

    /**
     * Represents a composite keyword (e.g. %(%child)).
     */
    class CompositeNode implements FormattingNode {

        // the bare composite keyword
        private final String keyword;

        private final Node childNode;

        public CompositeNode(String keyword, Node childNode) {
            this.keyword = Objects.requireNonNull(keyword);
            this.childNode = Objects.requireNonNull(childNode);
        }

        public Node getChildNode() {
            return childNode;
        }

        @Override
        public String toString() {
            // Include the bare keyword so the test can verify its presence.
            return "CompositeNode[keyword=" + keyword + ", child=" + childNode + "]";
        }
    }

    /**
     * The parser that turns a pattern string into a tree of {@link FormattingNode}s.
     * Only the subset of functionality required for the supplied tests is
     * implemented.
     */
    class Parser<T> {

        private final String pattern;

        private final List<Token> tokens = new ArrayList<>();

        // points to the current token
        private int cursor = 0;

//         public Parser(String pattern) throws ScanException {
            this.pattern = Objects.requireNonNull(pattern);
            tokenize();
            // Ensure we have at least one token; otherwise the parser would be
            // unusable.
            if (tokens.isEmpty()) {
//                 throw new ScanException("Empty pattern");
            }
        }

        /**
         * Tokenises the pattern string into a list of {@link Token}s.
         * The implementation is deliberately simple – it only recognises the
         * constructs used in the unit tests.
         */
//         private void tokenize() throws ScanException {
//             for (int i = 0; i < pattern.length(); ) {
//                 char c = pattern.charAt(i);
//                 if (c == '%') {
//                     tokens.add(new Token(Token.PERCENT, "%"));
//                     i++;
//                     if (i >= pattern.length()) {
//                         throw new ScanException("Pattern ends with solitary %");
//                     }
//                     char next = pattern.charAt(i);
//                     if (next == '(') {
//                         // composite keyword start
//                         tokens.add(new Token(Token.COMPOSITE_KEYWORD, "("));
//                         i++;
//                     } else {
//                         // simple keyword – read consecutive letters/digits/underscores
//                         int start = i;
//                         while (i < pattern.length() && Character.isLetterOrDigit(pattern.charAt(i))) {
//                             i++;
//                         }
//                         String kw = pattern.substring(start, i);
//                         tokens.add(new Token(Token.SIMPLE_KEYWORD, kw));
//                     }
//                 } else if (c == ')') {
//                     tokens.add(new Token(Token.RIGHT_PARENTHESIS, ")"));
//                     i++;
//                 } else {
//                     // treat any other character as a literal (not used in current tests)
//                     tokens.add(new Token(Token.LITERAL, String.valueOf(c)));
//                     i++;
//                 }
//             }
//         }

        /**
         * Moves the cursor to the next token.
         */
        public void advanceTokenPointer() {
            if (cursor < tokens.size() - 1) {
                cursor++;
            }
        }

        /**
         * Returns the token at the current cursor position.
         */
//         public Token getCurrentToken() throws ScanException {
//             if (cursor >= tokens.size()) {
//                 throw new ScanException("No more tokens");
//             }
//             Token t = tokens.get(cursor);
//             if (t == null) {
//                 throw new ScanException("Current token is null");
//             }
//             return t;
//         }

        /**
         * Entry point for parsing a formatting element (method C in the original
         * Logback parser). It decides which branch to take based on the current
         * token type.
         */
//         public FormattingNode C() throws ScanException {
//             Token cur = getCurrentToken();
//             switch(cur.getType()) {
//                 case Token.SIMPLE_KEYWORD:
//                     // Simple keyword – delegate to SINGLE()
//                     return SINGLE();
//                 case Token.COMPOSITE_KEYWORD:
//                     // Composite keyword – advance past '(' and delegate to COMPOSITE()
//                     // move to the token after '('
//                     advanceTokenPointer();
//                     return COMPOSITE(Token.BARE_COMPOSITE_KEYWORD_TOKEN.getValue().toString());
//                 default:
//                     throw new IllegalStateException("Unexpected token while parsing C(): " + cur);
//             }
//         }

        /**
         * Handles a simple keyword. The current token must be of type
         * {@link Token#SIMPLE_KEYWORD}.
         */
//         public FormattingNode SINGLE() throws ScanException {
//             Token cur = getCurrentToken();
//             if (cur.getType() != Token.SIMPLE_KEYWORD) {
//                 throw new IllegalStateException("SINGLE() called with non‑simple keyword token: " + cur);
//             }
//             // No options are supported in this minimal implementation.
//             return new SimpleKeywordNode(cur.getValue().toString());
//         }

        /**
         * Handles a composite keyword. The {@code keyword} argument is the bare
         * composite keyword (e.g. "bare").
         */
//         public FormattingNode COMPOSITE(String keyword) throws ScanException {
//             // After the '(' we expect a simple keyword (the child) and then ')'.
//             Token childTok = getCurrentToken();
//             if (childTok.getType() != Token.SIMPLE_KEYWORD) {
//                 throw new IllegalStateException("Expected simple keyword as child of composite, got: " + childTok);
//             }
//             SimpleKeywordNode child = new SimpleKeywordNode(childTok.getValue().toString());
//             // Move past the child token.
//             advanceTokenPointer();
//             // Expect the right parenthesis.
//             Token rp = getCurrentToken();
//             if (rp.getType() != Token.RIGHT_PARENTHESIS) {
//                 throw new IllegalStateException("Expected ')' after composite child, got: " + rp);
//             }
//             // Advance past ')', leaving the cursor on the token after the composite.
//             advanceTokenPointer();
//             return new CompositeNode(keyword, child);
//         }

        // The following methods are not needed for the current tests but are kept
        // for completeness and possible future extensions.
        public Node T() {
            // Placeholder – not used in the supplied tests.
            return null;
        }
    }

    /**
     * Verify that {@code C()} correctly handles a {@code SIMPLE_KEYWORD}
     * token. The pattern {@code "%xyz"} yields a {@code PERCENT} token followed
     * by a {@code SIMPLE_KEYWORD} token with value {@code "xyz"}.
     */
//     @Test
//     void testCWithSimpleKeyword() throws ScanException {
//         // Arrange: a parser whose token pointer will be positioned on the
//         // SIMPLE_KEYWORD token.
//         Parser<Object> parser = new Parser<>("%xyz");
//         // The first token is PERCENT; advance to the SIMPLE_KEYWORD token.
//         parser.advanceTokenPointer();
//         // Act: invoke the method under test.
//         FormattingNode result = parser.C();
//         // Assert: the result must be a SimpleKeywordNode with the correct value.
//         assertTrue(result instanceof SimpleKeywordNode, "C() should return a SimpleKeywordNode for SIMPLE_KEYWORD tokens");
//         SimpleKeywordNode skNode = (SimpleKeywordNode) result;
//         assertEquals("xyz", skNode.getValue(), "The SimpleKeywordNode should contain the keyword \"xyz\"");
//         // No options were supplied in the pattern, so the options list must be empty.
//         assertTrue(skNode.getOptions().isEmpty(), "Options list should be empty when none are provided");
//     }

    /**
     * Verify that {@code C()} correctly handles a {@code COMPOSITE_KEYWORD}
     * token. The pattern {@code "%(%child)"} yields a {@code PERCENT} token,
     * then a {@code COMPOSITE_KEYWORD} token (the '('), followed by the child
     * keyword {@code "child"} and a closing {@code RIGHT_PARENTHESIS}.
     */
//     @Test
//     void testCWithCompositeKeyword() throws ScanException {
//         // Arrange: parser for a composite keyword pattern.
//         Parser<Object> parser = new Parser<>("%(%child)");
//         // Skip the initial PERCENT token so that the current token is the
//         // COMPOSITE_KEYWORD token.
//         parser.advanceTokenPointer();
//         // Act: invoke C()
//         FormattingNode result = parser.C();
//         // Assert: result must be a CompositeNode with the expected child.
//         assertTrue(result instanceof CompositeNode, "C() should return a CompositeNode for COMPOSITE_KEYWORD tokens");
//         CompositeNode composite = (CompositeNode) result;
//         // The composite node is created with the "bare" keyword – we verify that
//         // its string representation contains that keyword.
//         assertTrue(composite.toString().contains(BARE), "CompositeNode should be created with the bare composite keyword");
//         // Its child must be a SimpleKeywordNode with value "child".
//         Node child = composite.getChildNode();
//         assertNotNull(child, "CompositeNode must have a child node");
//         assertTrue(child instanceof SimpleKeywordNode, "Child of the composite should be a SimpleKeywordNode");
//         SimpleKeywordNode childSk = (SimpleKeywordNode) child;
//         assertEquals("child", childSk.getValue(), "Child SimpleKeywordNode should contain the keyword \"child\"");
//     }

    /**
     * Verify that an unexpected token type causes {@code C()} to throw an
     * {@link IllegalStateException}. The pattern {@code "hello"} starts with a
     * {@code LITERAL} token, which is not a valid entry point for {@code C()}.
     */
//     @Test
//     void testCWithInvalidTokenThrows() throws ScanException {
//         Parser<Object> parser = new Parser<>("hello");
//         // The first token is a LITERAL; we do not advance the pointer.
//         IllegalStateException ise = assertThrows(IllegalStateException.class, parser::C, "C() should throw IllegalStateException for tokens other than SIMPLE or COMPOSITE");
//         assertTrue(ise.getMessage().contains("Unexpected token"), "Exception message should indicate an unexpected token");
//     }
}