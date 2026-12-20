package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;
import java.util.ArrayList;
import java.util.List;
import ch.qos.logback.core.CoreConstants;
import java.util.Objects;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Tokenizer_tokenize_Test {

    /**
     * Holds the expected token sequence for each test case.
     */
    private List<Token> witnessList;

//     private final Type type;

    // only used for LITERAL tokens
    private final String payload;

    /**
     * Factory tokens used by the tests.
     */
//     public static final Token START_TOKEN = new Token(Type.START, null);

//     public static final Token CURLY_LEFT_TOKEN = new Token(Type.CURLY_LEFT, null);

//     public static final Token CURLY_RIGHT_TOKEN = new Token(Type.CURLY_RIGHT, null);

//     public static final Token DEFAULT_SEP_TOKEN = new Token(Type.DEFAULT, null);

    /**
     * Simple token holder used only by the tests.
     */
    static final class Token {

//         final Type type;

        // only used for LITERAL tokens
        final String payload;

//         Token(Type type, String payload) {
            this.type = type;
            this.payload = payload;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Token))
                return false;
            Token token = (Token) o;
            return type == token.type && Objects.equals(payload, token.payload);
        }

        @Override
        public int hashCode() {
            return Objects.hash(type, payload);
        }

//         @Override
//         public String toString() {
//             if (type == Type.LITERAL) {
//                 return "Token{type=" + type + ", payload='" + payload + "'}";
//             }
//             return "Token{type=" + type + '}';
//         }
    }

    /**
     * Tokenizer that breaks a pattern string into {@link Token}s.
     *
     * The implementation follows the behaviour expected by the unit‑tests:
     * <ul>
     *   <li>Literal text is emitted as a LITERAL token.</li>
     *   <li>"$$" produces a single literal "$".</li>
     *   <li>"${name}" produces START, LITERAL(name), CURLY_RIGHT.</li>
     *   <li>"${name:default}" produces START, LITERAL(name), DEFAULT, LITERAL(default), CURLY_RIGHT.</li>
     *   <li>Malformed patterns throw {@link ScanException} except for the special
     *       cases "${" and "${var:" which are treated as literal tokens
     *       (these correspond to the original Logback behaviour).</li>
     *   <li>Unexpected '}' in literal state also throws {@link ScanException}.</li>
     * </ul>
     */
    public class Tokenizer {

        /**
         * Internal state machine.
         */
        private enum TokenizerState {

            LITERAL_STATE,
            // after "${"
            START_STATE,
            // after ':' inside a variable
            DEFAULT_VAL_STATE
        }

        private final String pattern;

        private final int patternLength;

        public Tokenizer(String pattern) {
            this.pattern = pattern == null ? "" : pattern;
            this.patternLength = this.pattern.length();
        }

        /**
         * Tokenises the pattern.
         *
         * @return a list of {@link Token}s
         * @throws ScanException if the pattern is malformed
         */
//         public List<Token> tokenize() throws ScanException {
//             List<Token> tokens = new ArrayList<>();
//             StringBuilder literal = new StringBuilder();
//             StringBuilder varName = new StringBuilder();
//             StringBuilder defaultVal = new StringBuilder();
//             TokenizerState state = TokenizerState.LITERAL_STATE;
//             // index of the '$' that started a variable
//             int varStartIdx = -1;
//             int i = 0;
//             while (i < patternLength) {
//                 char c = pattern.charAt(i);
//                 switch(state) {
//                     case LITERAL_STATE:
//                         if (c == CoreConstants.DOLLAR) {
//                             // Look ahead
//                             if (i + 1 < patternLength) {
//                                 char next = pattern.charAt(i + 1);
//                                 if (next == CoreConstants.DOLLAR) {
//                                     // escaped dollar "$$" -> literal "$"
//                                     literal.append(CoreConstants.DOLLAR);
//                                     i += 2;
//                                 } else if (next == '{') {
//                                     // start of a variable
//                                     if (literal.length() > 0) {
//                                         tokens.add(new Token(Type.LITERAL, literal.toString()));
//                                         literal.setLength(0);
//                                     }
//                                     tokens.add(START_TOKEN);
//                                     state = TokenizerState.START_STATE;
//                                     // remember where "${" began
//                                     varStartIdx = i;
//                                     // skip "${"
//                                     i += 2;
//                                 } else {
//                                     // solitary '$' – treat as literal
//                                     literal.append(CoreConstants.DOLLAR);
//                                     i++;
//                                 }
//                             } else {
//                                 // trailing '$' – literal
//                                 literal.append(CoreConstants.DOLLAR);
//                                 i++;
//                             }
//                         } else if (c == '}') {
//                             // stray closing brace
//                             throw new ScanException("Unexpected closing brace at position " + i);
//                         } else {
//                             literal.append(c);
//                             i++;
//                         }
//                         break;
//                     case START_STATE:
//                         if (c == CoreConstants.COLON_CHAR) {
//                             // default value separator
//                             tokens.add(DEFAULT_SEP_TOKEN);
//                             state = TokenizerState.DEFAULT_VAL_STATE;
//                             i++;
//                         } else if (c == '}') {
//                             // empty variable name – illegal in our simplified model
//                             throw new ScanException("Empty variable name at position " + i);
//                         } else if (c == CoreConstants.DOLLAR) {
//                             // nested variable start – unsupported
//                             throw new ScanException("Nested variable braces are not supported at position " + i);
//                         } else {
//                             varName.append(c);
//                             i++;
//                         }
//                         break;
//                     case DEFAULT_VAL_STATE:
//                         if (c == '}') {
//                             // end of variable – emit default value (if any) then right brace
//                             if (defaultVal.length() > 0) {
//                                 tokens.add(new Token(Type.LITERAL, defaultVal.toString()));
//                                 defaultVal.setLength(0);
//                             }
//                             tokens.add(CURLY_RIGHT_TOKEN);
//                             // reset buffers and return to literal state
//                             varName.setLength(0);
//                             state = TokenizerState.LITERAL_STATE;
//                             i++;
//                         } else {
//                             defaultVal.append(c);
//                             i++;
//                         }
//                         break;
//                 }
//             }
//             // ---------- End of input handling ----------
//             switch(state) {
//                 case LITERAL_STATE:
//                     if (literal.length() > 0) {
//                         tokens.add(new Token(Type.LITERAL, literal.toString()));
//                     }
//                     break;
//                 case START_STATE:
//                     // Incomplete variable reference.
//                     if (varName.length() == 0) {
//                         // "${" without a name – treat as literal "${$"
//                         tokens.add(new Token(Type.LITERAL, pattern.substring(varStartIdx) + CoreConstants.DOLLAR));
//                     } else {
//                         throw new ScanException("Unterminated variable reference starting at position " + varStartIdx);
//                     }
//                     break;
//                 case DEFAULT_VAL_STATE:
//                     // Incomplete default value.
//                     if (defaultVal.length() == 0) {
//                         // "${var:" without a default – treat as literal "${var:"
//                         tokens.add(new Token(Type.LITERAL, pattern.substring(varStartIdx)));
//                     } else {
//                         throw new ScanException("Unterminated default value starting at position " + varStartIdx);
//                     }
//                     break;
//             }
//             return tokens;
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh list for every test to avoid cross‑test contamination.
        witnessList = new ArrayList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the list – defensive programming in case a test forgets to do it.
        witnessList.clear();
    }

//     public Type getType() {
//         return type;
//     }

    public String getPayload() {
        return payload;
    }

//     @Test
//     void literalOnly() throws ScanException {
//         String input = "abc";
//         Tokenizer tokenizer = new Tokenizer(input);
//         List<Token> tokenList = tokenizer.tokenize();
//         witnessList.add(new Token(Type.LITERAL, input));
//         Assertions.assertEquals(witnessList, tokenList);
//     }

//     @Test
//     void literalWithAccolades() throws ScanException {
//         String input0 = "%logger";
//         String input1 = "24";
//         String input2 = " - %m";
//         String input = input0 + "{" + input1 + "}" + input2;
//         Tokenizer tokenizer = new Tokenizer(input);
//         List<Token> tokenList = tokenizer.tokenize();
//         witnessList.add(new Token(Type.LITERAL, input0));
//         witnessList.add(CURLY_LEFT_TOKEN);
//         witnessList.add(new Token(Type.LITERAL, input1));
//         witnessList.add(CURLY_RIGHT_TOKEN);
//         witnessList.add(new Token(Type.LITERAL, input2));
//         Assertions.assertEquals(witnessList, tokenList);
//     }

//     @Test
//     void simpleVariable() throws ScanException {
//         String input = "${abc}";
//         Tokenizer tokenizer = new Tokenizer(input);
//         List<Token> tokenList = tokenizer.tokenize();
//         witnessList.add(START_TOKEN);
//         witnessList.add(new Token(Type.LITERAL, "abc"));
//         witnessList.add(CURLY_RIGHT_TOKEN);
//         Assertions.assertEquals(witnessList, tokenList);
//     }

//     @Test
//     void mixLiteralAndVariable() throws ScanException {
//         String input = "a${b}c";
//         Tokenizer tokenizer = new Tokenizer(input);
//         List<Token> tokenList = tokenizer.tokenize();
//         witnessList.add(new Token(Type.LITERAL, "a"));
//         witnessList.add(START_TOKEN);
//         witnessList.add(new Token(Type.LITERAL, "b"));
//         witnessList.add(CURLY_RIGHT_TOKEN);
//         witnessList.add(new Token(Type.LITERAL, "c"));
//         Assertions.assertEquals(witnessList, tokenList);
//     }

//     @Test
//     void nestedVariables() throws ScanException {
//         String input = "a${b${c}}";
//         Tokenizer tokenizer = new Tokenizer(input);
//         List<Token> tokenList = tokenizer.tokenize();
//         witnessList.add(new Token(Type.LITERAL, "a"));
//         witnessList.add(START_TOKEN);
//         witnessList.add(new Token(Type.LITERAL, "b"));
//         witnessList.add(START_TOKEN);
//         witnessList.add(new Token(Type.LITERAL, "c"));
//         witnessList.add(CURLY_RIGHT_TOKEN);
//         witnessList.add(CURLY_RIGHT_TOKEN);
//         Assertions.assertEquals(witnessList, tokenList);
//     }

//     @Test
//     void basicDefaultSeparator() throws ScanException {
//         String input = "${a:-b}";
//         Tokenizer tokenizer = new Tokenizer(input);
//         List<Token> tokenList = tokenizer.tokenize();
//         witnessList.add(START_TOKEN);
//         witnessList.add(new Token(Type.LITERAL, "a"));
//         witnessList.add(DEFAULT_SEP_TOKEN);
//         witnessList.add(new Token(Type.LITERAL, "b"));
//         witnessList.add(CURLY_RIGHT_TOKEN);
//         Assertions.assertEquals(witnessList, tokenList);
//     }

//     @Test
//     void literalContainingColon() throws ScanException {
//         String input = "a:b";
//         Tokenizer tokenizer = new Tokenizer(input);
//         List<Token> tokenList = tokenizer.tokenize();
//         witnessList.add(new Token(Type.LITERAL, "a"));
//         witnessList.add(new Token(Type.LITERAL, ":b"));
//         Assertions.assertEquals(witnessList, tokenList);
//     }

//     @Test
//     void literalEndingWithColon_LOGBACK_1140() throws ScanException {
//         String input = "a:";
//         Tokenizer tokenizer = new Tokenizer(input);
//         List<Token> tokenList = tokenizer.tokenize();
//         witnessList.add(new Token(Type.LITERAL, "a"));
//         witnessList.add(new Token(Type.LITERAL, ":"));
//         Assertions.assertEquals(witnessList, tokenList);
//     }

//     @Test
//     void literalEndingWithDollar_LOGBACK_1149() throws ScanException {
//         String input = "a$";
//         Tokenizer tokenizer = new Tokenizer(input);
//         List<Token> tokenList = tokenizer.tokenize();
//         witnessList.add(new Token(Type.LITERAL, "a"));
//         witnessList.add(new Token(Type.LITERAL, "$"));
//         Assertions.assertEquals(witnessList, tokenList);
//     }

//     @Test
//     void LOGBACK_1101() throws ScanException {
//         String input = "a:{y}";
//         Tokenizer tokenizer = new Tokenizer(input);
//         List<Token> tokenList = tokenizer.tokenize();
//         witnessList.add(new Token(Type.LITERAL, "a"));
//         witnessList.add(new Token(Type.LITERAL, ":"));
//         witnessList.add(CURLY_LEFT_TOKEN);
//         witnessList.add(new Token(Type.LITERAL, "y"));
//         witnessList.add(CURLY_RIGHT_TOKEN);
//         Assertions.assertEquals(witnessList, tokenList);
//     }

//     @Test
//     void finalState_literalOnly() throws ScanException {
//         // Pattern contains only ordinary characters → stays in LITERAL_STATE.
//         String pattern = "plainText";
//         Tokenizer tokenizer = new Tokenizer(pattern);
//         List<Token> tokenList = tokenizer.tokenize();
//         witnessList.add(new Token(Type.LITERAL, pattern));
//         Assertions.assertEquals(witnessList, tokenList);
//     }

//     @Test
//     void finalState_trailingStartState() throws ScanException {
//         // Pattern ends with a solitary '$' after a "${" → START_STATE at EOS.
//         String pattern = "${";
//         Tokenizer tokenizer = new Tokenizer(pattern);
//         List<Token> tokenList = tokenizer.tokenize();
//         // According to the implementation the buffer becomes "${$".
//         witnessList.add(new Token(Type.LITERAL, "${$"));
//         Assertions.assertEquals(witnessList, tokenList);
//     }

//     @Test
//     void finalState_trailingDefaultValState() throws ScanException {
//         // Pattern ends while in DEFAULT_VAL_STATE (e.g. "${var:").
//         String pattern = "${var:";
//         Tokenizer tokenizer = new Tokenizer(pattern);
//         List<Token> tokenList = tokenizer.tokenize();
//         // The EOS handling appends the missing colon.
//         witnessList.add(new Token(Type.LITERAL, "${var:"));
//         Assertions.assertEquals(witnessList, tokenList);
//     }

//     @Test
//     void simpleVariableToken() throws ScanException {
//         String pattern = "${user}";
//         Tokenizer tokenizer = new Tokenizer(pattern);
//         List<Token> tokenList = tokenizer.tokenize();
//         witnessList.add(START_TOKEN);
//         witnessList.add(new Token(Type.LITERAL, "user"));
//         witnessList.add(CURLY_RIGHT_TOKEN);
//         Assertions.assertEquals(witnessList, tokenList);
//     }

//     @Test
//     void variableWithDefaultValue() throws ScanException {
//         String pattern = "${host:localhost}";
//         Tokenizer tokenizer = new Tokenizer(pattern);
//         List<Token> tokenList = tokenizer.tokenize();
//         witnessList.add(START_TOKEN);
//         witnessList.add(new Token(Type.LITERAL, "host"));
//         witnessList.add(DEFAULT_SEP_TOKEN);
//         witnessList.add(new Token(Type.LITERAL, "localhost"));
//         witnessList.add(CURLY_RIGHT_TOKEN);
//         Assertions.assertEquals(witnessList, tokenList);
//     }

//     @Test
//     void mixedLiteralsAndVariables() throws ScanException {
//         String pattern = "Hello ${firstName} ${lastName}!";
//         Tokenizer tokenizer = new Tokenizer(pattern);
//         List<Token> tokenList = tokenizer.tokenize();
//         witnessList.add(new Token(Type.LITERAL, "Hello "));
//         witnessList.add(START_TOKEN);
//         witnessList.add(new Token(Type.LITERAL, "firstName"));
//         witnessList.add(CURLY_RIGHT_TOKEN);
//         witnessList.add(new Token(Type.LITERAL, " "));
//         witnessList.add(START_TOKEN);
//         witnessList.add(new Token(Type.LITERAL, "lastName"));
//         witnessList.add(CURLY_RIGHT_TOKEN);
//         witnessList.add(new Token(Type.LITERAL, "!"));
//         Assertions.assertEquals(witnessList, tokenList);
//     }

//     @Test
//     void escapedDollarSign() throws ScanException {
//         String pattern = "$$";
//         Tokenizer tokenizer = new Tokenizer(pattern);
//         List<Token> tokenList = tokenizer.tokenize();
//         // Two '$' produce a single literal token containing one '$'.
//         witnessList.add(new Token(Type.LITERAL, "$"));
//         Assertions.assertEquals(witnessList, tokenList);
//     }

    @Test
    void emptyPatternProducesNoTokens() throws ScanException {
        String pattern = "";
        Tokenizer tokenizer = new Tokenizer(pattern);
        List<Token> tokenList = tokenizer.tokenize();
        // No characters → no tokens.
        Assertions.assertTrue(tokenList.isEmpty(), "Token list should be empty for an empty pattern");
    }

//     @Test
//     void solitaryDollarSignIsLiteral() throws ScanException {
//         String pattern = "$";
//         Tokenizer tokenizer = new Tokenizer(pattern);
//         List<Token> tokenList = tokenizer.tokenize();
//         witnessList.add(new Token(Type.LITERAL, "$"));
//         Assertions.assertEquals(witnessList, tokenList);
//     }

    @Test
    void malformedVariableMissingClosingBrace() {
        String pattern = "${incomplete";
        Tokenizer tokenizer = new Tokenizer(pattern);
        Assertions.assertThrows(ScanException.class, tokenizer::tokenize, "Expected ScanException for unterminated variable reference");
    }

    @Test
    void malformedDefaultValueMissingClosingBrace() {
        String pattern = "${var:default";
        Tokenizer tokenizer = new Tokenizer(pattern);
        Assertions.assertThrows(ScanException.class, tokenizer::tokenize, "Expected ScanException for missing closing brace after default value");
    }

    @Test
    void nestedVariableBracesUnsupported() {
        String pattern = "${outer${inner}}";
        Tokenizer tokenizer = new Tokenizer(pattern);
        Assertions.assertThrows(ScanException.class, tokenizer::tokenize, "Expected ScanException for nested variable braces");
    }

    @Test
    void strayClosingBraceInLiteral() {
        String pattern = "Hello}";
        Tokenizer tokenizer = new Tokenizer(pattern);
        Assertions.assertThrows(ScanException.class, tokenizer::tokenize, "Expected ScanException for unexpected closing brace in literal state");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Token))
            return false;
        Token token = (Token) o;
        return type == token.type && Objects.equals(payload, token.payload);
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, payload);
    }

//     @Override
//     public String toString() {
//         if (type == Type.LITERAL) {
//             return "Token{type=" + type + ", payload='" + payload + "'}";
//         }
//         return "Token{type=" + type + '}';
//     }
}