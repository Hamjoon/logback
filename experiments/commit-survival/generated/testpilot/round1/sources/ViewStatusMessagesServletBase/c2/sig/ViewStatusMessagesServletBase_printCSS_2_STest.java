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
 * CSS contains the expected structural elements (opening/closing {@code <style>}
 * tags) and that the supplied {@code localRef} argument is embedded in the
 * output (the method uses it to build relative URLs for resources).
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

        // Assert: basic structural checks
        assertThat("CSS output should contain an opening <style> tag",
                output, Matchers.containsString("<style"));
        assertThat("CSS output should contain a closing </style> tag",
                output, Matchers.containsString("</style>"));
        // The method prefixes resource URLs with the supplied localRef; verify its presence
        assertThat("CSS output should embed the supplied localRef",
                output, Matchers.containsString(localRef));
        // Verify that at least one typical CSS rule is present (e.g., font-family)
        assertThat("CSS output should contain a CSS rule (e.g., font-family)",
                output, Matchers.containsString("font-family"));
    }
}
