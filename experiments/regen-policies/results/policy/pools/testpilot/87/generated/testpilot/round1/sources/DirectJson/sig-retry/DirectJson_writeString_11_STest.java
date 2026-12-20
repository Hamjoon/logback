package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.StringWriter;

/**
 * Tests for {@link DirectJson#writeString(String)}.
 * The test verifies that the method correctly surrounds the input with double quotes
 * and escapes characters that must be escaped in JSON strings.
 *
 * The original test instantiated {@link DirectJson} with the no‑arg constructor and
 * inspected {@code toString()}, which only returns the default {@code Object}
 * representation.  {@link DirectJson} writes its output to a {@link java.io.Writer},
 * so we now provide a {@link StringWriter} and assert against its contents.
 */
public class DirectJson_writeString_11_STest {

    @Test
    public void testWriteString() {
        // Simple string – no escaping required
        StringWriter swSimple = new StringWriter();
        DirectJson djSimple = new DirectJson(swSimple);
        djSimple.writeString("hello");
        assertThat(swSimple.toString(), Matchers.equalTo("\"hello\""));

        // String containing a double quote – must be escaped as \"
        StringWriter swQuote = new StringWriter();
        DirectJson djQuote = new DirectJson(swQuote);
        djQuote.writeString("He said \"yes\"");
        assertThat(swQuote.toString(), Matchers.equalTo("\"He said \\\"yes\\\"\""));

        // String containing backslash – must be escaped as \\
        StringWriter swBackslash = new StringWriter();
        DirectJson djBackslash = new DirectJson(swBackslash);
        djBackslash.writeString("C:\\temp\\file");
        assertThat(swBackslash.toString(), Matchers.equalTo("\"C:\\\\temp\\\\file\""));

        // String containing control characters (newline, tab, carriage return)
        StringWriter swControls = new StringWriter();
        DirectJson djControls = new DirectJson(swControls);
        djControls.writeString("Line1\nLine2\r\tEnd");
        assertThat(swControls.toString(),
                Matchers.equalTo("\"Line1\\nLine2\\r\\tEnd\""));

        // String containing a mix of characters that need escaping
        StringWriter swMixed = new StringWriter();
        DirectJson djMixed = new DirectJson(swMixed);
        djMixed.writeString("Quote:\" Backslash:\\ NewLine:\n Tab:\t");
        assertThat(swMixed.toString(),
                Matchers.equalTo("\"Quote:\\\" Backslash:\\\\ NewLine:\\n Tab:\\t\""));
    }
}
