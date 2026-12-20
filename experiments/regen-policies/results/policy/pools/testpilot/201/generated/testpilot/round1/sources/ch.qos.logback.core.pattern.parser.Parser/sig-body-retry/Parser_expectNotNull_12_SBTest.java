package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_expectNotNull_12_SBTest {

    @Test
    public void testExpectNotNull() {
        // Initialise the parser – the constructor is public.
        Parser parser = new Parser("%msg");

        // --------------------------------------------------------------------
        // 1) Non‑null token – the method should simply return without throwing.
        // --------------------------------------------------------------------
        // Use any non‑null object; we do not need the internal Token class.
        parser.expectNotNull(new Object(), "anyToken");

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
