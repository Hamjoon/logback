package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link DirectJson#writeString(String)}.
 * The test verifies that the method correctly surrounds the input with double quotes
 * and escapes characters that must be escaped in JSON strings.
 */
public class DirectJson_writeString_11_STest {

    @Test
    public void testWriteString() {
        // Simple string – no escaping required
        DirectJson djSimple = new DirectJson();
        djSimple.writeString("hello");
        assertThat(djSimple.toString(), Matchers.equalTo("\"hello\""));

        // String containing a double quote – must be escaped as \"
        DirectJson djQuote = new DirectJson();
        djQuote.writeString("He said \"yes\"");
        assertThat(djQuote.toString(), Matchers.equalTo("\"He said \\\"yes\\\"\""));

        // String containing backslash – must be escaped as \\
        DirectJson djBackslash = new DirectJson();
        djBackslash.writeString("C:\\temp\\file");
        assertThat(djBackslash.toString(), Matchers.equalTo("\"C:\\\\temp\\\\file\""));

        // String containing control characters (newline, tab, carriage return)
        DirectJson djControls = new DirectJson();
        djControls.writeString("Line1\nLine2\r\tEnd");
        assertThat(djControls.toString(),
                Matchers.equalTo("\"Line1\\nLine2\\r\\tEnd\""));

        // String containing a mix of characters that need escaping
        DirectJson djMixed = new DirectJson();
        djMixed.writeString("Quote:\" Backslash:\\ NewLine:\n Tab:\t");
        assertThat(djMixed.toString(),
                Matchers.equalTo("\"Quote:\\\" Backslash:\\\\ NewLine:\\n Tab:\\t\""));
    }
}
