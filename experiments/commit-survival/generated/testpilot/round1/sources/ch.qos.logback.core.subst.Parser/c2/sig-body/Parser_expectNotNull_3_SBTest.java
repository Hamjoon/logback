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
        // Arrange: a non‑null token (using a mock is sufficient)
        Parser.Token nonNullToken = Mockito.mock(Parser.Token.class);
        Parser parser = new Parser();

        // Act & Assert: calling expectNotNull with a non‑null token must NOT throw
        try {
            parser.expectNotNull(nonNullToken, "anyToken");
        } catch (Exception e) {
            fail("Unexpected exception for a non‑null token: " + e);
        }

        // Act & Assert: calling expectNotNull with a null token must throw IllegalArgumentException
        try {
            parser.expectNotNull(null, "myExpectedToken");
            fail("Expected IllegalArgumentException was not thrown");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.equalTo("All tokens consumed but was expecting \"myExpectedToken\""));
        }
    }
}
