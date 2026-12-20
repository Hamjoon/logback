package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
// import ch.qos.logback.core.subst.Node.Type;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class Parser_getNextToken_Test {

    private Parser<Object> parser;

    @BeforeEach
    void setupBeforeEach() throws ScanException {
        // Initialise the parser with a dummy pattern – the actual token list will be
        // injected in the tests that need a specific configuration.
        parser = new Parser<>("dummy");
    }

    @AfterEach
    void teardownAfterEach() {
        parser = null;
    }

    /**
     * Helper that injects a {@code tokenList} and resets the {@code pointer} to {@code 0}.
     */
    private void injectTokenList(List<Token> tokenList) throws Exception {
        // tokenList field is package‑private final; reflection circumvents the final modifier.
        Field tokenListField = Parser.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);
        tokenListField.set(parser, tokenList);
        // Reset the pointer so that getNextToken() starts from the beginning of the list.
        Field pointerField = Parser.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        pointerField.setInt(parser, 0);
    }

    @Test
    void getNextToken_returnsTokensInOrder_andThenNull() throws ScanException {
        // The pattern "a%bc" yields two deterministic tokens:
        // 1) LITERAL "a"
        // 2) SIMPLE_KEYWORD "bc"
        Parser<Object> p = new Parser<>("a%bc");
        // first token – literal "a"
        Token t1 = p.getNextToken();
        assertNotNull(t1, "First token should not be null");
        assertEquals("a", t1.getValue().toString(), "First token value");
        // second token – simple keyword "bc"
        Token t2 = p.getNextToken();
        assertNotNull(t2, "Second token should not be null");
        assertEquals("bc", t2.getValue().toString(), "Second token value");
        // no more tokens – should return null
        Token t3 = p.getNextToken();
        assertNull(t3, "After the last token getNextToken() must return null");
        // subsequent calls must continue to return null
        Token t4 = p.getNextToken();
        assertNull(t4, "Subsequent calls after exhaustion must still return null");
    }

    @Test
    void getNextToken_onEmptyTokenListReturnsNullImmediately() throws ScanException {
        // Create a parser with a single‑token pattern.
        Parser<Object> p = new Parser<>("x");
        // Consume the only token.
        assertNotNull(p.getNextToken(), "The sole token should be present");
        // Now the internal token list is exhausted – the next call must return null.
        assertNull(p.getNextToken(), "Parser should return null after the sole token is consumed");
    }

    /* -------------------------------------------------------------
     *  Test group: getNextToken_EmptyTokenList
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("getNextToken() returns null when tokenList is empty")
    void getNextToken_EmptyTokenList_returnsNull() throws Exception {
        // GIVEN an empty token list
        injectTokenList(Collections.emptyList());
        // WHEN the method is invoked
        Token token = parser.getNextToken();
        // THEN it must return null
        assertNull(token, "Expected null because there are no tokens to consume");
    }

    /* -------------------------------------------------------------
     *  Test group: getNextToken_NullTokenList
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("getNextToken() throws NullPointerException when tokenList is null")
    void getNextToken_NullTokenList_throwsNPE() throws Exception {
        // GIVEN a null token list
        injectTokenList(null);
        // WHEN the method is invoked
        // THEN a NullPointerException is expected
        assertThrows(NullPointerException.class, () -> parser.getNextToken(),
                "Expected NullPointerException because tokenList is null");
    }

    /* -------------------------------------------------------------
     *  Helper test demonstrating how to obtain an empty token list
     *  without relying on the parser's internal tokenisation logic.
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Manual exhaustion of a single‑token list results in null thereafter")
    void getNextToken_manualExhaustion_returnsNull() throws ScanException {
        // Create a parser whose token list contains a single literal token.
        Parser<Object> p = new Parser<>("x");
        // Consume the only token.
        assertNotNull(p.getNextToken(), "The sole token should be present");
        // Now the list is exhausted – further calls must return null.
        assertNull(p.getNextToken(), "Parser should return null after the sole token is consumed");
    }
}