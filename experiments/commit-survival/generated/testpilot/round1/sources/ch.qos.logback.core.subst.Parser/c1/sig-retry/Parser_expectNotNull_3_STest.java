package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.fail;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests for {@link Parser#expectNotNull(Parser.Token, String)}.
 */
public class Parser_expectNotNull_3_STest {

    @Test
    public void testExpectNotNull() {
        // The Parser constructor expects a List<Token>.  An empty list is sufficient for this test.
        List<Parser.Token> tokenList = new ArrayList<>();
        Parser parser = new Parser(tokenList);

        // --------------------------------------------------------------------
        // 1) When the token is non‑null the method must simply return without
        //    throwing an exception.
        // --------------------------------------------------------------------
        // Token is package‑private, but the test resides in the same package,
        // so we can instantiate it directly.
        Parser.Token nonNullToken = new Parser.Token(0, "dummy", 0, 0);
        // No exception expected – if one is thrown the test will fail.
        parser.expectNotNull(nonNullToken, "any description");

        // --------------------------------------------------------------------
        // 2) When the token is null the method must throw a ScanException whose
        //    message contains the supplied description string.
        // --------------------------------------------------------------------
        String expectedDescription = "my expected token";
        try {
            parser.expectNotNull(null, expectedDescription);
            fail("Expected ScanException to be thrown when token is null");
        } catch (ScanException e) {
            // Verify that the exception message mentions the description we passed.
            assertThat(e.getMessage(), containsString(expectedDescription));
            // Also verify that the message contains the standard line separator constant.
            assertThat(e.getMessage(), containsString(CoreConstants.LINE_SEPARATOR));
        }
    }
}
