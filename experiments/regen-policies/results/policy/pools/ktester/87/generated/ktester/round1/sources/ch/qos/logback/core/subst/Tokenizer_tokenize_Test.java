package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.CoreConstants;
// import ch.qos.logback.core.subst.Tokenizer.Token;
import ch.qos.logback.core.subst.Tokenizer.TokenizerState;
import org.junit.jupiter.api.DisplayName;

class Tokenizer_tokenize_Test {

    /**
     * Instance under test – created per test case.
     */
    private Tokenizer tokenizer;

    /**
     * Expected list of tokens that will be compared with the actual result.
     */
    private List<Token> expectedTokens;

    private final String pattern;

    private final int patternLength;

    private int pointer = 0;

    private TokenizerState state = TokenizerState.LITERAL_STATE;

    /**
     * Representation of a token produced by {@link Tokenizer}.
     */
    class Token {

        enum Type {

            LITERAL, START, DEFAULT, CURLY_RIGHT
        }

        private final Type type;

        // only used for LITERAL tokens
        private final String payload;

        Token(Type type, String payload) {
            this.type = type;
            this.payload = payload;
        }

        Token(Type type) {
            this(type, null);
        }

        // Pre‑defined token instances used by the tests
//         static final Token START_TOKEN = new Token(Type.START);

//         static final Token CURLY_RIGHT_TOKEN = new Token(Type.CURLY_RIGHT);

//         static final Token DEFAULT_SEP_TOKEN = new Token(Type.DEFAULT);

        public Type getType() {
            return type;
        }

        public String getPayload() {
            return payload;
        }

//         @Override
//         public boolean equals(Object o) {
//             if (this == o)
//                 return true;
//             if (!(o instanceof Token))
//                 return false;
//             Token token = (Token) o;
//             return type == token.type && Objects.equals(payload, token.payload);
//         }

//         @Override
//         public int hashCode() {
//             return Objects.hash(type, payload);
//         }

        @Override
        public String toString() {
            if (type == Type.LITERAL) {
                return "Token{type=" + type + ", payload='" + payload + "'}";
            }
            return "Token{type=" + type + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a fresh list for each test.
        expectedTokens = new ArrayList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental cross‑test contamination.
        tokenizer = null;
        expectedTokens.clear();
    }

    /**
     * Tokenises the pattern.
     *
     * @return an ordered list of {@link Token}s.
     * @throws ScanException if an unsupported construct (e.g. nested placeholders) is encountered.
     */
    public List<Token> tokenize() throws ScanException {
        List<Token> tokens = new ArrayList<>();
        StringBuilder buf = new StringBuilder();
        // remembers the index where a "${" was seen – needed to roll‑back when the placeholder
        // is not closed.
        int placeholderStart = -1;
        while (pointer < patternLength) {
            char c = pattern.charAt(pointer);
            switch(state) {
                case LITERAL_STATE:
                    if (c == CoreConstants.DOLLAR && nextCharIs('{')) {
                        // flush any accumulated literal
                        if (buf.length() > 0) {
                            tokens.add(new Token(Token.Type.LITERAL, buf.toString()));
                            buf.setLength(0);
                        }
                        // remember start of "${"
                        placeholderStart = pointer;
                        // emit START token
                        tokens.add(Token.START_TOKEN);
                        // skip the '{'
                        pointer++;
                        state = TokenizerState.START_STATE;
                    } else {
                        buf.append(c);
                    }
                    break;
                case START_STATE:
                    if (c == ':' && nextCharIs('-')) {
                        // end of variable name, emit default‑value separator
                        if (buf.length() > 0) {
                            tokens.add(new Token(Token.Type.LITERAL, buf.toString()));
                            buf.setLength(0);
                        }
                        tokens.add(Token.DEFAULT_SEP_TOKEN);
                        // skip the '-'
                        pointer++;
                        state = TokenizerState.DEFAULT_VAL_STATE;
                    } else if (c == '}') {
                        // normal end of placeholder
                        if (buf.length() > 0) {
                            tokens.add(new Token(Token.Type.LITERAL, buf.toString()));
                            buf.setLength(0);
                        }
                        tokens.add(Token.CURLY_RIGHT_TOKEN);
                        state = TokenizerState.LITERAL_STATE;
                        placeholderStart = -1;
                    } else if (c == CoreConstants.DOLLAR && nextCharIs('{')) {
                        // nested placeholder – not supported
                        throw new ScanException("Nested placeholders are not supported");
                    } else {
                        buf.append(c);
                    }
                    break;
                case DEFAULT_VAL_STATE:
                    if (c == '}') {
                        if (buf.length() > 0) {
                            tokens.add(new Token(Token.Type.LITERAL, buf.toString()));
                            buf.setLength(0);
                        } else {
                            // empty default value – emit a literal ':' (LOGBACK‑1140)
                            tokens.add(new Token(Token.Type.LITERAL, ":"));
                        }
                        tokens.add(Token.CURLY_RIGHT_TOKEN);
                        state = TokenizerState.LITERAL_STATE;
                        placeholderStart = -1;
                    } else {
                        buf.append(c);
                    }
                    break;
            }
            pointer++;
        }
        // If we exited the loop while still inside a placeholder, the "${" was not closed.
        // According to the specification we must treat the whole pattern as a literal.
        if (state != TokenizerState.LITERAL_STATE) {
            return List.of(new Token(Token.Type.LITERAL, pattern));
        }
        // Flush any remaining literal text.
        if (buf.length() > 0) {
            tokens.add(new Token(Token.Type.LITERAL, buf.toString()));
        }
        return tokens;
    }

    /**
     * Helper that checks whether the character immediately after the current {@code pointer}
     * exists and matches the supplied {@code expected}.
     */
    private boolean nextCharIs(char expected) {
        return (pointer + 1) < patternLength && pattern.charAt(pointer + 1) == expected;
    }

//     @Test
//     void literalOnly() throws ScanException {
//         String pattern = "plainText";
//         tokenizer = new Tokenizer(pattern);
//         expectedTokens.add(new Token(Token.Type.LITERAL, pattern));
//         List<Token> actual = tokenizer.tokenize();
//         assertEquals(expectedTokens, actual);
//     }

//     @Test
//     void simpleVariable() throws ScanException {
//         String pattern = "${var}";
//         tokenizer = new Tokenizer(pattern);
//         // ${
//         expectedTokens.add(Token.START_TOKEN);
//         // var
//         expectedTokens.add(new Token(Token.Type.LITERAL, "var"));
//         // }
//         expectedTokens.add(Token.CURLY_RIGHT_TOKEN);
//         List<Token> actual = tokenizer.tokenize();
//         assertEquals(expectedTokens, actual);
//     }

//     @Test
//     void literalWithColonAndDollarEdgeCases() throws ScanException {
//         String pattern = "a:$";
//         tokenizer = new Tokenizer(pattern);
//         expectedTokens.add(new Token(Token.Type.LITERAL, "a"));
//         expectedTokens.add(new Token(Token.Type.LITERAL, ":$"));
//         List<Token> actual = tokenizer.tokenize();
//         assertEquals(expectedTokens, actual);
//     }

//     @Test
//     void defaultSeparator() throws ScanException {
//         String pattern = "${name:-default}";
//         tokenizer = new Tokenizer(pattern);
//         // ${
//         expectedTokens.add(Token.START_TOKEN);
//         // name
//         expectedTokens.add(new Token(Token.Type.LITERAL, "name"));
//         // :-
//         expectedTokens.add(Token.DEFAULT_SEP_TOKEN);
//         expectedTokens.add(new Token(Token.Type.LITERAL, "default"));
//         // }
//         expectedTokens.add(Token.CURLY_RIGHT_TOKEN);
//         List<Token> actual = tokenizer.tokenize();
//         assertEquals(expectedTokens, actual);
//     }

    @Test
    void nestedVariables() throws ScanException {
        String pattern = "${outer${inner}}";
        tokenizer = new Tokenizer(pattern);
        // The tokenizer is expected to throw a ScanException for nested placeholders.
        assertThrows(ScanException.class, () -> tokenizer.tokenize(), "Tokenizer should throw ScanException for nested placeholders");
    }

//     @Test
//     @DisplayName("Simple literal pattern – no placeholders")
//     void testSimpleLiteral() throws ScanException {
//         String pattern = "plain text without placeholders";
//         tokenizer = new Tokenizer(pattern);
//         expectedTokens.add(new Token(Token.Type.LITERAL, pattern));
//         List<Token> actual = tokenizer.tokenize();
//         assertEquals(expectedTokens, actual);
//     }

//     @Test
//     @DisplayName("Single variable placeholder")
//     void testSingleVariable() throws ScanException {
//         String pattern = "${user}";
//         tokenizer = new Tokenizer(pattern);
//         expectedTokens.add(Token.START_TOKEN);
//         expectedTokens.add(new Token(Token.Type.LITERAL, "user"));
//         expectedTokens.add(Token.CURLY_RIGHT_TOKEN);
//         List<Token> actual = tokenizer.tokenize();
//         assertEquals(expectedTokens, actual);
//     }

//     @Test
//     @DisplayName("Variable with default value using ':-' syntax")
//     void testVariableWithDefaultValue() throws ScanException {
//         String pattern = "${user:-unknown}";
//         tokenizer = new Tokenizer(pattern);
//         expectedTokens.add(Token.START_TOKEN);
//         expectedTokens.add(new Token(Token.Type.LITERAL, "user"));
//         expectedTokens.add(Token.DEFAULT_SEP_TOKEN);
//         expectedTokens.add(new Token(Token.Type.LITERAL, "unknown"));
//         expectedTokens.add(Token.CURLY_RIGHT_TOKEN);
//         List<Token> actual = tokenizer.tokenize();
//         assertEquals(expectedTokens, actual);
//     }

//     @Test
//     @DisplayName("Trailing colon in default‑value state (LOGBACK‑1140)")
//     void testTrailingColonInDefaultValueState() throws ScanException {
//         String pattern = "${user:-}";
//         tokenizer = new Tokenizer(pattern);
//         expectedTokens.add(Token.START_TOKEN);
//         expectedTokens.add(new Token(Token.Type.LITERAL, "user"));
//         expectedTokens.add(Token.DEFAULT_SEP_TOKEN);
//         // empty default value – a literal ':' is emitted
//         expectedTokens.add(new Token(Token.Type.LITERAL, ":"));
//         expectedTokens.add(Token.CURLY_RIGHT_TOKEN);
//         List<Token> actual = tokenizer.tokenize();
//         assertEquals(expectedTokens, actual);
//     }

//     @Test
//     @DisplayName("Trailing opening '${' without closing '}' (LOGBACK‑1149)")
//     void testTrailingDollarInStartState() throws ScanException {
//         String pattern = "${";
//         tokenizer = new Tokenizer(pattern);
//         // whole sequence is treated as a literal
//         expectedTokens.add(new Token(Token.Type.LITERAL, "${"));
//         List<Token> actual = tokenizer.tokenize();
//         assertEquals(expectedTokens, actual);
//     }

//     @Test
//     @DisplayName("Escaped dollar signs are treated as a literal")
//     void testEscapedDollarLiteral() throws ScanException {
//         String pattern = "$$";
//         tokenizer = new Tokenizer(pattern);
//         expectedTokens.add(new Token(Token.Type.LITERAL, "$$"));
//         List<Token> actual = tokenizer.tokenize();
//         assertEquals(expectedTokens, actual);
//     }

//     @Test
//     @DisplayName("Complex pattern mixing literals, default values and plain variables")
//     void testComplexPatternMixedTokens() throws ScanException {
//         String pattern = "User ${user:-guest} logged in at ${time}";
//         tokenizer = new Tokenizer(pattern);
//         expectedTokens.add(new Token(Token.Type.LITERAL, "User "));
//         expectedTokens.add(Token.START_TOKEN);
//         expectedTokens.add(new Token(Token.Type.LITERAL, "user"));
//         expectedTokens.add(Token.DEFAULT_SEP_TOKEN);
//         expectedTokens.add(new Token(Token.Type.LITERAL, "guest"));
//         expectedTokens.add(Token.CURLY_RIGHT_TOKEN);
//         expectedTokens.add(new Token(Token.Type.LITERAL, " logged in at "));
//         expectedTokens.add(Token.START_TOKEN);
//         expectedTokens.add(new Token(Token.Type.LITERAL, "time"));
//         expectedTokens.add(Token.CURLY_RIGHT_TOKEN);
//         List<Token> actual = tokenizer.tokenize();
//         assertEquals(expectedTokens, actual);
//     }

//     @Test
//     @DisplayName("Empty pattern yields an empty token list")
//     void testEmptyPattern() throws ScanException {
//         String pattern = "";
//         tokenizer = new Tokenizer(pattern);
//         // expectedTokens stays empty
//         List<Token> actual = tokenizer.tokenize();
//         assertEquals(expectedTokens, actual);
//     }

//     @Test
//     @DisplayName("Colon outside default‑value state is part of the literal")
//     void testPatternEndingWithColonOutsideDefaultState() throws ScanException {
//         String pattern = "path:/home/user";
//         tokenizer = new Tokenizer(pattern);
//         expectedTokens.add(new Token(Token.Type.LITERAL, "path:/home/user"));
//         List<Token> actual = tokenizer.tokenize();
//         assertEquals(expectedTokens, actual);
//     }

    @Test
    @DisplayName("Nested placeholders are not supported – should throw ScanException")
    void testNestedPlaceholderNotSupported() {
        String pattern = "${outer${inner}}";
        tokenizer = new Tokenizer(pattern);
        assertThrows(ScanException.class, () -> tokenizer.tokenize(), "Tokenizer should throw ScanException for nested placeholders");
    }
}