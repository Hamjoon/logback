package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class Parser_Eopt_4_SBTest {

    @Test
    public void testEopt() throws ScanException {
        // -------------------------------------------------
        // 1. When the current token is null, Eopt() must return null
        // -------------------------------------------------
        Parser parserWithNullToken = Mockito.spy(new Parser(""));
        // Stub the protected method getCurentToken() to return null
        Mockito.doReturn(null).when(parserWithNullToken).getCurentToken();

        // Invoke the method under test
        Parser.Node resultWhenNull = parserWithNullToken.Eopt();

        // Verify the contract
        assertNull("Eopt() should return null when current token is null", resultWhenNull);

        // -------------------------------------------------
        // 2. When a token is present, Eopt() must delegate to E()
        // -------------------------------------------------
        Parser parserWithToken = Mockito.spy(new Parser("%msg"));
        // Create dummy token and node objects
        Parser.Token dummyToken = Mockito.mock(Parser.Token.class);
        Parser.Node dummyNode = Mockito.mock(Parser.Node.class);

        // Stub getCurentToken() to return a non‑null token
        Mockito.doReturn(dummyToken).when(parserWithToken).getCurentToken();
        // Stub E() to return a known node
        Mockito.doReturn(dummyNode).when(parserWithToken).E();

        // Invoke the method under test
        Parser.Node resultWhenNotNull = parserWithToken.Eopt();

        // Verify that the result is exactly the node returned by E()
        assertSame("Eopt() should return the node produced by E() when a token exists",
                dummyNode, resultWhenNotNull);
    }
}
