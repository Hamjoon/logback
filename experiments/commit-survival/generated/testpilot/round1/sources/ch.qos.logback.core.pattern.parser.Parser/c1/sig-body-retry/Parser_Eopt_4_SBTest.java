package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class Parser_Eopt_4_SBTest {

    /**
     * A thin concrete subclass of {@link Parser} that lets us control the
     * behaviour of {@code getCurentToken()} and {@code E()} without having to
     * rely on the real tokenisation logic.
     */
    private static class TestParser extends Parser {

        private final Token tokenToReturn;
        private final Node nodeToReturn;

        TestParser(String pattern, Token tokenToReturn, Node nodeToReturn) {
            super(pattern);
            this.tokenToReturn = tokenToReturn;
            this.nodeToReturn = nodeToReturn;
        }

        @Override
        Token getCurentToken() {
            // Return the token we want the test to see.
            return tokenToReturn;
        }

        @Override
        Node E() throws ScanException {
            // Return the node we want the test to receive.
            return nodeToReturn;
        }
    }

    /**
     * Simple concrete {@link Parser.Node} implementation used only for testing.
     */
    private static class DummyNode extends Parser.Node {
        // No additional behaviour required for the test.
    }

    @Test
    public void testEopt() throws ScanException {
        // ------------------------------------------------------------
        // 1. When the current token is null, Eopt() must return null.
        // ------------------------------------------------------------
        Parser parserWhenTokenIsNull = new TestParser("", null, null);
        assertNull("Eopt() should return null when there is no current token",
                parserWhenTokenIsNull.Eopt());

        // ------------------------------------------------------------
        // 2. When a token is present, Eopt() must delegate to E()
        //    and return whatever E() returns.
        // ------------------------------------------------------------
        Token dummyToken = Mockito.mock(Token.class);
        DummyNode dummyNode = new DummyNode();

        Parser parserWhenTokenIsPresent = new TestParser("", dummyToken, dummyNode);
        assertSame("Eopt() should return the node produced by E() when a token exists",
                dummyNode, parserWhenTokenIsPresent.Eopt());
    }
}
