package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_expectNotNull_12_SBTest {

    @Test
    public void testExpectNotNull() {
        // Create a parser with a simple pattern – this will initialise the internal token list.
        Parser parser = new Parser("%msg");

        // --------------------------------------------------------------------
        // 1) Non‑null token – the method should simply return without throwing.
        // --------------------------------------------------------------------
        // The first call to nextToken() yields a real Token instance.
        Parser.Token token = parser.nextToken();
        // No exception expected here.
        parser.expectNotNull(token, "anyToken");

        // --------------------------------------------------------------------
        // 2) Null token – the method must throw IllegalStateException with the
        //    correct message.
        // --------------------------------------------------------------------
        try {
            parser.expectNotNull(null, "expectedToken");
            fail("IllegalStateException expected when token is null");
        } catch (IllegalStateException ise) {
            assertEquals(
                "All tokens consumed but was expecting expectedToken",
                ise.getMessage()
            );
        }
    }
}
