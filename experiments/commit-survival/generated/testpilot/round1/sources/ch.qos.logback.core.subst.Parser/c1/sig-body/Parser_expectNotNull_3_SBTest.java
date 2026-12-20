package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Parser;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class Parser_expectNotNull_3_SBTest {

    @Test
    public void testExpectNotNull() {
        // ----- non‑null token: should pass without exception -----
        Parser.Token nonNullToken = Mockito.mock(Parser.Token.class);
        // No exception expected
        new Parser().expectNotNull(nonNullToken, "any");

        // ----- null token: should throw IllegalArgumentException with the correct message -----
        try {
            new Parser().expectNotNull(null, "myToken");
            fail("Expected IllegalArgumentException to be thrown when token is null");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.equalTo("All tokens consumed but was expecting \"myToken\""));
        }
    }
}
