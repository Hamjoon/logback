package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.pattern.parser.Token;
import ch.qos.logback.core.pattern.parser.ScanException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class Parser_C_6_SBTest {

    /**
     * Tests the {@code C()} method of {@link Parser}.
     *
     * <p>Two scenarios are exercised:
     * <ul>
     *   <li>When the current token is a {@code SIMPLE_KEYWORD}, {@code C()} must return the result of {@code SINGLE()}.</li>
     *   <li>When the current token is a {@code COMPOSITE_KEYWORD}, {@code C()} must advance the token pointer and return the result of {@code COMPOSITE(String)}.</li>
     * </ul>
     * The test uses a small concrete subclass of {@link Parser} that supplies a
     * controllable token stream and deterministic implementations of {@code SINGLE()}
     * and {@code COMPOSITE(String)}.
     */
    @Test
    public void testC() throws ScanException {
        // ---------- SIMPLE_KEYWORD case ----------
        Token simpleToken = Mockito.mock(Token.class);
        Mockito.when(simpleToken.getType()).thenReturn(Token.SIMPLE_KEYWORD);
        Mockito.when(simpleToken.getValue()).thenReturn("msg");

        TestParser simpleParser = new TestParser(new Token[]{simpleToken});
        Parser.Node simpleResult = simpleParser.C();

        // the parser should have returned the node supplied by SINGLE()
        assertSame(
                "C() should return the node from SINGLE() for SIMPLE_KEYWORD",
                simpleParser.singleNode,
                simpleResult);

        // ---------- COMPOSITE_KEYWORD case ----------
        Token compositeToken = Mockito.mock(Token.class);
        Mockito.when(compositeToken.getType()).thenReturn(Token.COMPOSITE_KEYWORD);
        Mockito.when(compositeToken.getValue()).thenReturn("replace");

        TestParser compositeParser = new TestParser(new Token[]{compositeToken});
        Parser.Node compositeResult = compositeParser.C();

        // the parser should have returned the node supplied by COMPOSITE()
        assertSame(
                "C() should return the node from COMPOSITE() for COMPOSITE_KEYWORD",
                compositeParser.compositeNode,
                compositeResult);

        // verify that the token pointer was advanced exactly once
        assertEquals(
                "advanceTokenPointer should have been called once for COMPOSITE_KEYWORD",
                1,
                compositeParser.pos);
    }

    /**
     * Minimal concrete subclass of {@link Parser} that allows us to inject a
     * predefined token array and to control the behaviour of {@code SINGLE()}
     * and {@code COMPOSITE(String)}.
     */
    private static class TestParser extends Parser {

        final Token[] tokens;
        int pos = 0;

        // nodes that will be returned by the overridden SINGLE() and COMPOSITE()
        final Parser.Node singleNode;
        final Parser.Node compositeNode;

        TestParser(Token[] tokens) {
            // The pattern string is irrelevant for this test – we pass an empty one.
            super("");
            this.tokens = tokens;
            this.singleNode = Mockito.mock(Parser.Node.class);
            this.compositeNode = Mockito.mock(Parser.Node.class);
        }

        @Override
        Token getCurrentToken() {
            return (pos < tokens.length) ? tokens[pos] : null;
        }

        @Override
        void advanceTokenPointer() {
            pos++;
        }

        @Override
        Parser.Node SINGLE() {
            return singleNode;
        }

        @Override
        Parser.Node COMPOSITE(String keyword) {
            // sanity‑check that the keyword received matches the token's value
            assertEquals(
                    "COMPOSITE should receive the token's value as argument",
                    tokens[0].getValue().toString(),
                    keyword);
            return compositeNode;
        }
    }
}
