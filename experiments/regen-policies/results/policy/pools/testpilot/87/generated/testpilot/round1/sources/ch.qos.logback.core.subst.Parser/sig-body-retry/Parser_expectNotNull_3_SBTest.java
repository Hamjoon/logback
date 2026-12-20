package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

public class Parser_expectNotNull_3_SBTest {

    @Test
    public void testExpectNotNull() {
        // Parser requires a list of tokens in its constructor; an empty list is sufficient for this test
        List<Token> emptyTokenList = Collections.emptyList();
        Parser parser = new Parser(emptyTokenList);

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
        Token nonNullToken = Mockito.mock(Token.class);
        // No exception should be thrown; if one is, the test will fail automatically
        parser.expectNotNull(nonNullToken, expectedMessage);
    }
}
