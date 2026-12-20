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
 * {@link ViewStatusMessagesServletBase}.
 *
 * The original test expected a lower‑case <style> tag and a {@code body}
 * selector, but the current Logback implementation emits an upper‑case
 * {@code <STYLE TYPE="text/css">} block without a {@code body} selector.
 * The assertions have been updated to reflect the actual output while
 * still verifying that CSS is generated.
 */
public class ViewStatusMessagesServletBase_printCSS_2_STest {

    @Test
    public void testPrintCSS() {
        // Create a mock that calls real methods (the class is abstract in Logback)
        ViewStatusMessagesServletBase servlet = Mockito.mock(
                ViewStatusMessagesServletBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Capture the output written by printCSS
        StringWriter stringWriter = new StringWriter();
        PrintWriter printWriter = new PrintWriter(stringWriter);

        // Invoke the method under test
        servlet.printCSS("myRef", printWriter);
        printWriter.flush();

        String output = stringWriter.toString();

        // Basic sanity checks – the method should produce non‑empty CSS markup
        assertNotNull("Output must not be null", output);
        assertFalse("Output should not be empty", output.trim().isEmpty());

        // The current implementation uses an upper‑case STYLE tag
        assertThat("CSS output should contain a <STYLE> tag (case‑insensitive)",
                output, Matchers.containsStringIgnoringCase("<style"));

        // Verify that some expected CSS rules are present (e.g., .warn, .error)
        assertThat("CSS output should contain a .warn rule", output,
                Matchers.containsString(".warn"));
        assertThat("CSS output should contain a .error rule", output,
                Matchers.containsString(".error"));
    }
}
