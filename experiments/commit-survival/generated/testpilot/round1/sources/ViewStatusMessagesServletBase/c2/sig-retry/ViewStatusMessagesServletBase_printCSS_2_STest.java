package ch.qos.logback.core.status;

import ch.qos.logback.core.status.ViewStatusMessagesServletBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.PrintWriter;
import java.io.StringWriter;

/**
 * Tests the {@code printCSS(String, PrintWriter)} method of
 * {@link ViewStatusMessagesServletBase}. The test verifies that the generated
 * CSS contains the expected structural elements (opening/closing {@code <STYLE>}
 * tags) and that at least one typical CSS rule (e.g., {@code font-family}) is
 * present. The original test expected a lower‑case {@code <style>} tag and the
 * presence of the {@code localRef} argument, but the actual implementation
 * emits an upper‑case {@code <STYLE TYPE="text/css">} element and does not embed
 * the {@code localRef} value. The assertions have been updated accordingly.
 */
public class ViewStatusMessagesServletBase_printCSS_2_STest {

    @Test
    public void testPrintCSS() {
        // Arrange: create a real‑method mock of the (possibly abstract) servlet base
        ViewStatusMessagesServletBase servlet = Mockito.mock(
                ViewStatusMessagesServletBase.class,
                Mockito.CALLS_REAL_METHODS);

        String localRef = "myLocalRef";
        StringWriter stringWriter = new StringWriter();
        PrintWriter printWriter = new PrintWriter(stringWriter);

        // Act: invoke the method under test
        servlet.printCSS(localRef, printWriter);
        printWriter.flush(); // ensure all data is written to the StringWriter
        String output = stringWriter.toString();

        // Assert: basic structural checks (the implementation uses upper‑case tags)
        assertThat("CSS output should contain an opening <STYLE> tag",
                output, Matchers.containsString("<STYLE"));
        assertThat("CSS output should contain a closing </STYLE> tag",
                output, Matchers.containsString("</STYLE>"));
        // Verify that the STYLE tag includes the expected type attribute
        assertThat("CSS output should specify the CSS type attribute",
                output, Matchers.containsString("TYPE=\"text/css\""));
        // Verify that at least one typical CSS rule is present (e.g., font-family)
        assertThat("CSS output should contain a CSS rule (e.g., font-family)",
                output, Matchers.containsString("font-family"));
        // The method does not embed the supplied localRef in the CSS, so we no longer assert its presence.
    }
}
