package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.pattern.parser.Token;
import ch.qos.logback.core.pattern.parser.Parser.FormattingNode;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code C()} method of {@link Parser}.
 *
 * The test covers both possible token types:
 * <ul>
 *   <li>SIMPLE_KEYWORD – should invoke {@code SINGLE()}</li>
 *   <li>COMPOSITE_KEYWORD – should invoke {@code advanceTokenPointer()} and {@code COMPOSITE(String)}</li>
 * </ul>
 */
public class Parser_C_6_SBTest {

    @Test
    public void testC() throws ScanException {
        // ---------- SIMPLE_KEYWORD branch ----------
        Token simpleToken = Mockito.mock(Token.class);
        Mockito.when(simpleToken.getType()).thenReturn(Token.SIMPLE_KEYWORD);
        Mockito.when(simpleToken.getValue()).thenReturn("simple");

        Parser simpleParser = new Parser("") {
            @Override
            protected Token getCurentToken() {
                return simpleToken;
            }

            @Override
            protected FormattingNode SINGLE() {
                // Return a distinct dummy node so we can recognise it.
                return new FormattingNode() {};
            }

            @Override
            protected FormattingNode COMPOSITE(String s) {
                fail("COMPOSITE should not be called for SIMPLE_KEYWORD");
                return null;
            }

            @Override
            protected void advanceTokenPointer() {
                fail("advanceTokenPointer should not be called for SIMPLE_KEYWORD");
            }
        };

        FormattingNode simpleResult = simpleParser.C();
        assertNotNull("Result of SIMPLE_KEYWORD branch must not be null", simpleResult);
        // The dummy node is an anonymous class; we just verify its type.
        assertTrue("Result must be a FormattingNode", simpleResult instanceof FormattingNode);

        // ---------- COMPOSITE_KEYWORD branch ----------
        Token compositeToken = Mockito.mock(Token.class);
        Mockito.when(compositeToken.getType()).thenReturn(Token.COMPOSITE_KEYWORD);
        Mockito.when(compositeToken.getValue()).thenReturn("comp");

        final boolean[] advanced = {false};

        Parser compositeParser = new Parser("") {
            @Override
            protected Token getCurentToken() {
                return compositeToken;
            }

            @Override
            protected void advanceTokenPointer() {
                advanced[0] = true;
            }

            @Override
            protected FormattingNode SINGLE() {
                fail("SINGLE should not be called for COMPOSITE_KEYWORD");
                return null;
            }

            @Override
            protected FormattingNode COMPOSITE(String s) {
                // Verify that the argument passed is the token's string value.
                assertEquals("Argument to COMPOSITE must match token value", "comp", s);
                return new FormattingNode() {};
            }
        };

        FormattingNode compositeResult = compositeParser.C();
        assertTrue("advanceTokenPointer must have been called for COMPOSITE_KEYWORD", advanced[0]);
        assertNotNull("Result of COMPOSITE_KEYWORD branch must not be null", compositeResult);
        assertTrue("Result must be a FormattingNode", compositeResult instanceof FormattingNode);
    }
}
