package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Parser;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class Parser_expectNotNull_3_SBTest {

    @Test
    public void testExpectNotNull() {
        Parser parser = new Parser();

        // 1. Verify that a null token triggers the expected IllegalArgumentException
        String expectedMessage = "myExpectedToken";
        try {
            parser.expectNotNull(null, expectedMessage);
            fail("Expected IllegalArgumentException to be thrown when token is null");
        } catch (IllegalArgumentException e) {
            assertEquals(
                "All tokens consumed but was expecting \"" + expectedMessage + "\"",
                e.getMessage()
            );
        }

        // 2. Verify that a non‑null token does NOT throw an exception
        Parser.Token nonNullToken = Mockito.mock(Parser.Token.class);
        // No exception should be thrown; if one is, the test will fail automatically
        parser.expectNotNull(nonNullToken, expectedMessage);
    }
}
