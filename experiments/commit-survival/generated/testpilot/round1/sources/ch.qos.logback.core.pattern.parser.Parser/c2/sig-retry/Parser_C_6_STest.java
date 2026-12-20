package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for the {@code C()} method of {@link Parser}.
 * The test verifies that an unknown conversion word results in a {@link ScanException}
 * with an appropriate message.
 */
public class Parser_C_6_STest {

    @Test
    public void testC_unknownConversionThrows() throws ScanException {
        // The pattern contains an unknown conversion word "unknown".
        Parser parser = new Parser("%unknown");
        try {
            // Directly invoke the package‑private method C().
            parser.C();
            fail("Expected ScanException to be thrown for an unknown conversion word");
        } catch (ScanException e) {
            // Verify that the exception message mentions the unrecognized conversion.
            assertThat(e.getMessage(), Matchers.containsString("Unrecognized conversion word"));
        }
    }
}
