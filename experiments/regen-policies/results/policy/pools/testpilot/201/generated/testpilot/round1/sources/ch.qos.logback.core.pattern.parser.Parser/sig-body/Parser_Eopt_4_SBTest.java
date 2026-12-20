package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_Eopt_4_SBTest {

    @Test
    public void testEopt() throws ScanException {
        // -------------------------------------------------
        // 1. Empty pattern – the token stream is empty, so
        //    getCurentToken() returns null and Eopt() must
        //    return null.
        // -------------------------------------------------
        Parser emptyParser = new Parser("");
        assertNull("Eopt() should return null when there is no token", emptyParser.Eopt());

        // -------------------------------------------------
        // 2. Non‑empty pattern – at least one token is present,
        //    therefore Eopt() should delegate to E() and return
        //    a non‑null Node instance.
        // -------------------------------------------------
        Parser parser = new Parser("%msg");
        Object node = parser.Eopt();
        assertNotNull("Eopt() should return a Node when a token is present", node);
        assertTrue("Returned object should be an instance of Parser.Node",
                node instanceof Parser.Node);
    }
}
