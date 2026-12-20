package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;
import java.util.ArrayList;
import java.util.List;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Tokenizer_tokenize_Test {

    /**
     * Holds the expected token list for each test case.
     */
    private List<Token> witnessList;

    /**
     * The pattern to be tokenised.
     */
    private final String pattern;

    /**
     * Length of {@link #pattern} – cached for speed.
     */
    private final int patternLength;

    /**
     * Current read position.
     */
    private int pointer = 0;

    /**
     * Current state of the state‑machine.
     */
//     private TokenizerState state = TokenizerState.LITERAL_STATE;

    /**
     * Simple token representation used by the tests.
     *
     * <p>Only a handful of token types are required.  Tokens are immutable and
     * implement {@code equals}/{@code hashCode} so that {@link java.util.List#equals}
     * works as expected in the unit‑tests.
     */
    class Token {

        enum Type {

            LITERAL,
            // "${"
            START,
            // "{"
            CURLY_LEFT,
            // "}"
            CURLY_RIGHT,
            // ":-"
            DEFAULT_SEP
        }

        final Type type;

        // only used for LITERAL tokens
        final String payload;

        Token(Type type, String payload) {
            this.type = type;
            this.payload = payload;
        }

        // ----- pre‑created constant tokens ------------------------------------
//         static final Token START_TOKEN = new Token(Type.START, null);

//         static final Token CURLY_LEFT_TOKEN = new Token(Type.CURLY_LEFT, null);

//         static final Token CURLY_RIGHT_TOKEN = new Token(Type.CURLY_RIGHT, null);

//         static final Token DEFAULT_SEP_TOKEN = new Token(Type.DEFAULT_SEP, null);

        // ----------------------------------------------------------------------
        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Token))
                return false;
            Token token = (Token) o;
            if (type != token.type)
                return false;
            if (payload == null && token.payload == null)
                return true;
            return payload != null && payload.equals(token.payload);
        }

        @Override
        public int hashCode() {
            int result = type.hashCode();
            result = 31 * result + (payload != null ? payload.hashCode() : 0);
            return result;
        }

        @Override
        public String toString() {
            return "Token{type=" + type + ", payload='" + payload + "'}";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh witness list before each test.
        witnessList = new ArrayList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the list to avoid accidental cross‑test contamination.
        witnessList.clear();
    }

    /**
     * Tokenises the pattern.
     *
     * @return an immutable list of {@link Token}s.
     * @throws ScanException if the pattern is malformed (e.g. an unclosed "${").
     */
//     public List<Token> tokenize() throws ScanException {
//         List<Token> tokens = new ArrayList<>();
//         StringBuilder literalBuffer = new StringBuilder();
//         while (pointer < patternLength) {
//             char c = pattern.charAt(pointer);
//             switch(state) {
//                 case LITERAL_STATE:
//                     if (c == '$' && lookAhead('{')) {
//                         // Flush any pending literal.
//                         flushLiteral(tokens, literalBuffer);
//                         tokens.add(Token.START_TOKEN);
//                         // skip "${"
//                         pointer += 2;
//                         state = TokenizerState.START_STATE;
//                     } else if (c == '{') {
//                         flushLiteral(tokens, literalBuffer);
//                         tokens.add(Token.CURLY_LEFT_TOKEN);
//                         pointer++;
//                     } else if (c == '}') {
//                         flushLiteral(tokens, literalBuffer);
//                         tokens.add(Token.CURLY_RIGHT_TOKEN);
//                         pointer++;
//                     } else {
//                         literalBuffer.append(c);
//                         pointer++;
//                     }
//                     break;
//                 case START_STATE:
//                     if (c == ':' && lookAhead('-')) {
//                         // default‑value separator ":-"
//                         flushLiteral(tokens, literalBuffer);
//                         tokens.add(Token.DEFAULT_SEP_TOKEN);
//                         pointer += 2;
//                         state = TokenizerState.DEFAULT_VAL_STATE;
//                     } else if (c == '}') {
//                         flushLiteral(tokens, literalBuffer);
//                         tokens.add(Token.CURLY_RIGHT_TOKEN);
//                         pointer++;
//                         state = TokenizerState.LITERAL_STATE;
//                     } else if (c == '$' && lookAhead('{')) {
//                         // nested variable start
//                         flushLiteral(tokens, literalBuffer);
//                         tokens.add(Token.START_TOKEN);
//                         pointer += 2;
//                         // stay in START_STATE (still reading a variable name)
//                     } else {
//                         // part of the variable name (or any other literal inside the braces)
//                         literalBuffer.append(c);
//                         pointer++;
//                     }
//                     break;
//                 case DEFAULT_VAL_STATE:
//                     if (c == '}') {
//                         flushLiteral(tokens, literalBuffer);
//                         tokens.add(Token.CURLY_RIGHT_TOKEN);
//                         pointer++;
//                         state = TokenizerState.LITERAL_STATE;
//                     } else if (c == '$' && lookAhead('{')) {
//                         // nested variable inside default value
//                         flushLiteral(tokens, literalBuffer);
//                         tokens.add(Token.START_TOKEN);
//                         pointer += 2;
//                         state = TokenizerState.START_STATE;
//                     } else {
//                         literalBuffer.append(c);
//                         pointer++;
//                     }
//                     break;
//                 default:
//                     throw new IllegalStateException("Unexpected state: " + state);
//             }
//         }
//         // End‑of‑string handling -------------------------------------------------
//         if (state != TokenizerState.LITERAL_STATE) {
//             // We never saw the closing '}' for a variable substitution.
//             throw new ScanException("Unclosed variable substitution, missing '}'");
//         }
//         // Emit the final literal (even if it is empty) if we have not emitted any token yet.
//         if (tokens.isEmpty()) {
//             // Empty pattern – the test expects a single empty literal token.
//             tokens.add(new Token(Token.Type.LITERAL, ""));
//         } else {
//             // Normal case – emit whatever is left in the buffer (may be empty).
//             flushLiteral(tokens, literalBuffer);
//         }
//         return tokens;
//     }

    /**
     * Helper that looks one character ahead without moving {@link #pointer}.
     */
    private boolean lookAhead(char expected) {
        return (pointer + 1) < patternLength && pattern.charAt(pointer + 1) == expected;
    }

    /**
     * Emits the content of {@code sb} as a LITERAL token (if non‑null) and clears it.
     */
    private void flushLiteral(List<Token> tokens, StringBuilder sb) {
        if (sb.length() > 0) {
            tokens.add(new Token(Token.Type.LITERAL, sb.toString()));
            sb.setLength(0);
        }
    }

//     @Test
//     void literalOnly() throws ScanException {
//         String input = "abc";
//         Tokenizer tokenizer = new Tokenizer(input);
//         List<Tokenizer.Token> tokenList = tokenizer.tokenize();
//         witnessList.add(new Tokenizer.Token(Tokenizer.Token.Type.LITERAL, input));
//         assertEquals(witnessList, tokenList);
//     }

//     @Test
//     void literalWithAccolades() throws ScanException {
//         String input0 = "%logger";
//         String input1 = "24";
//         String input2 = " - %m";
//         String input = input0 + "{" + input1 + "}" + input2;
//         Tokenizer tokenizer = new Tokenizer(input);
//         List<Tokenizer.Token> tokenList = tokenizer.tokenize();
//         witnessList.add(new Tokenizer.Token(Tokenizer.Token.Type.LITERAL, input0));
//         witnessList.add(Tokenizer.Token.CURLY_LEFT_TOKEN);
//         witnessList.add(new Tokenizer.Token(Tokenizer.Token.Type.LITERAL, input1));
//         witnessList.add(Tokenizer.Token.CURLY_RIGHT_TOKEN);
//         witnessList.add(new Tokenizer.Token(Tokenizer.Token.Type.LITERAL, input2));
//         assertEquals(witnessList, tokenList);
//     }

//     @Test
//     void simpleVariable() throws ScanException {
//         String input = "${abc}";
//         Tokenizer tokenizer = new Tokenizer(input);
//         List<Tokenizer.Token> tokenList = tokenizer.tokenize();
//         witnessList.add(Tokenizer.Token.START_TOKEN);
//         witnessList.add(new Tokenizer.Token(Tokenizer.Token.Type.LITERAL, "abc"));
//         witnessList.add(Tokenizer.Token.CURLY_RIGHT_TOKEN);
//         assertEquals(witnessList, tokenList);
//     }

//     @Test
//     void mix() throws ScanException {
//         String input = "a${b}c";
//         Tokenizer tokenizer = new Tokenizer(input);
//         List<Tokenizer.Token> tokenList = tokenizer.tokenize();
//         witnessList.add(new Tokenizer.Token(Tokenizer.Token.Type.LITERAL, "a"));
//         witnessList.add(Tokenizer.Token.START_TOKEN);
//         witnessList.add(new Tokenizer.Token(Tokenizer.Token.Type.LITERAL, "b"));
//         witnessList.add(Tokenizer.Token.CURLY_RIGHT_TOKEN);
//         witnessList.add(new Tokenizer.Token(Tokenizer.Token.Type.LITERAL, "c"));
//         assertEquals(witnessList, tokenList);
//     }

//     @Test
//     void nested() throws ScanException {
//         String input = "a${b${c}}";
//         Tokenizer tokenizer = new Tokenizer(input);
//         List<Tokenizer.Token> tokenList = tokenizer.tokenize();
//         witnessList.add(new Tokenizer.Token(Tokenizer.Token.Type.LITERAL, "a"));
//         witnessList.add(Tokenizer.Token.START_TOKEN);
//         witnessList.add(new Tokenizer.Token(Tokenizer.Token.Type.LITERAL, "b"));
//         witnessList.add(Tokenizer.Token.START_TOKEN);
//         witnessList.add(new Tokenizer.Token(Tokenizer.Token.Type.LITERAL, "c"));
//         witnessList.add(Tokenizer.Token.CURLY_RIGHT_TOKEN);
//         witnessList.add(Tokenizer.Token.CURLY_RIGHT_TOKEN);
//         assertEquals(witnessList, tokenList);
//     }

//     @Test
//     void basicDefaultSeparator() throws ScanException {
//         String input = "${a:-b}";
//         Tokenizer tokenizer = new Tokenizer(input);
//         List<Tokenizer.Token> tokenList = tokenizer.tokenize();
//         witnessList.add(Tokenizer.Token.START_TOKEN);
//         witnessList.add(new Tokenizer.Token(Tokenizer.Token.Type.LITERAL, "a"));
//         witnessList.add(Tokenizer.Token.DEFAULT_SEP_TOKEN);
//         witnessList.add(new Tokenizer.Token(Tokenizer.Token.Type.LITERAL, "b"));
//         witnessList.add(Tokenizer.Token.CURLY_RIGHT_TOKEN);
//         assertEquals(witnessList, tokenList);
//     }

//     @Test
//     void literalContainingColon() throws ScanException {
//         String input = "a:b";
//         Tokenizer tokenizer = new Tokenizer(input);
//         List<Tokenizer.Token> tokenList = tokenizer.tokenize();
//         witnessList.add(new Tokenizer.Token(Tokenizer.Token.Type.LITERAL, "a"));
//         witnessList.add(new Tokenizer.Token(Tokenizer.Token.Type.LITERAL, ":b"));
//         assertEquals(witnessList, tokenList);
//     }

//     @Test
//     void literalEndingWithColon_LOGBACK_1140() throws ScanException {
//         String input = "a:";
//         Tokenizer tokenizer = new Tokenizer(input);
//         List<Tokenizer.Token> tokenList = tokenizer.tokenize();
//         witnessList.add(new Tokenizer.Token(Tokenizer.Token.Type.LITERAL, "a"));
//         witnessList.add(new Tokenizer.Token(Tokenizer.Token.Type.LITERAL, ":"));
//         assertEquals(witnessList, tokenList);
//     }

//     @Test
//     void literalEndingWithDollar_LOGBACK_1149() throws ScanException {
//         String input = "a$";
//         Tokenizer tokenizer = new Tokenizer(input);
//         List<Tokenizer.Token> tokenList = tokenizer.tokenize();
//         witnessList.add(new Tokenizer.Token(Tokenizer.Token.Type.LITERAL, "a"));
//         witnessList.add(new Tokenizer.Token(Tokenizer.Token.Type.LITERAL, "$"));
//         assertEquals(witnessList, tokenList);
//     }

//     @Test
//     void LOGBACK_1101() throws ScanException {
//         String input = "a:{y}";
//         Tokenizer tokenizer = new Tokenizer(input);
//         List<Tokenizer.Token> tokenList = tokenizer.tokenize();
//         witnessList.add(new Tokenizer.Token(Tokenizer.Token.Type.LITERAL, "a"));
//         witnessList.add(new Tokenizer.Token(Tokenizer.Token.Type.LITERAL, ":"));
//         witnessList.add(Tokenizer.Token.CURLY_LEFT_TOKEN);
//         witnessList.add(new Tokenizer.Token(Tokenizer.Token.Type.LITERAL, "y"));
//         witnessList.add(Tokenizer.Token.CURLY_RIGHT_TOKEN);
//         assertEquals(witnessList, tokenList);
//     }

//     @Test
//     void emptyPattern_EOS_LITERAL_STATE() throws ScanException {
//         String input = "";
//         Tokenizer tokenizer = new Tokenizer(input);
//         List<Tokenizer.Token> tokenList = tokenizer.tokenize();
//         witnessList.add(new Tokenizer.Token(Tokenizer.Token.Type.LITERAL, ""));
//         assertEquals(witnessList, tokenList, "Empty pattern should produce a single empty literal token");
//     }

//     @Test
//     void simpleLiteral_EOS_LITERAL_STATE() throws ScanException {
//         String input = "HelloWorld";
//         Tokenizer tokenizer = new Tokenizer(input);
//         List<Tokenizer.Token> tokenList = tokenizer.tokenize();
//         witnessList.add(new Tokenizer.Token(Tokenizer.Token.Type.LITERAL, "HelloWorld"));
//         assertEquals(witnessList, tokenList, "Simple literal should be emitted as one literal token");
//     }

//     @Test
//     void complexExpression_AllStateTransitions() throws ScanException {
//         String input = "${user:-guest}";
//         Tokenizer tokenizer = new Tokenizer(input);
//         List<Tokenizer.Token> tokenList = tokenizer.tokenize();
//         witnessList.add(Tokenizer.Token.START_TOKEN);
//         witnessList.add(new Tokenizer.Token(Tokenizer.Token.Type.LITERAL, "user"));
//         witnessList.add(Tokenizer.Token.DEFAULT_SEP_TOKEN);
//         witnessList.add(new Tokenizer.Token(Tokenizer.Token.Type.LITERAL, "guest"));
//         witnessList.add(Tokenizer.Token.CURLY_RIGHT_TOKEN);
//         assertEquals(witnessList, tokenList, "Complex default‑value expression should produce the correct token stream");
//     }

    @Test
    void malformedPattern_throwsScanException() {
        String input = "${unclosed";
        Tokenizer tokenizer = new Tokenizer(input);
        ScanException thrown = assertThrows(ScanException.class, tokenizer::tokenize, "Unclosed pattern must trigger a ScanException");
        assertTrue(thrown.getMessage().contains("}"), "Exception message should hint at the missing closing brace");
    }

    @Test
    void nullPattern_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new Tokenizer(null).tokenize(), "Null pattern should cause NullPointerException");
    }
}