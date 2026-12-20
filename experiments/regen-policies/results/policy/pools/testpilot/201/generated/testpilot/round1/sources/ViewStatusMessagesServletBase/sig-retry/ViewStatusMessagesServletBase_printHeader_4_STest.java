package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.Transform;
import ch.qos.logback.core.util.CachingDateFormatter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Tests the {@code printHeader(StringBuilder)} method of
 * {@link ViewStatusMessagesServletBase}.
 *
 * The method is expected to prepend a minimal HTML header to the supplied
 * {@link StringBuilder}.  The exact content may evolve across Logback versions,
 * therefore the test checks for the presence of a few stable fragments rather
 * than an exact string match.
 */
public class ViewStatusMessagesServletBase_printHeader_4_STest {

    @Test
    public void testPrintHeader() {
        // Create an anonymous concrete subclass – the base class is abstract.
        ViewStatusMessagesServletBase servlet = new ViewStatusMessagesServletBase() {
            @Override
            protected ch.qos.logback.core.status.StatusManager getStatusManager() {
                return null; // not needed for this test
            }

            @Override
            protected ch.qos.logback.core.Context getContext() {
                return null; // not needed for this test
            }

            @Override
            protected String getPageTitle(HttpServletRequest request, HttpServletResponse response) {
                // Return the default title expected by the test.
                return "Logback Status Messages";
            }
        };

        StringBuilder buf = new StringBuilder();
        servlet.printHeader(buf);
        String html = buf.toString();

        // Basic sanity checks – the header must contain a DOCTYPE and opening tags.
        assertThat(html, Matchers.startsWith("<!DOCTYPE html"));
        assertThat(html, Matchers.containsString("<html"));
        assertThat(html, Matchers.containsString("<head"));
        assertThat(html, Matchers.containsString("<title"));

        // The default title used by Logback is "Logback Status Messages".
        // Verify that this title appears somewhere in the generated header.
        assertThat(html, Matchers.containsString("Logback Status Messages"));

        // The header should also contain a style block (the servlet always emits CSS).
        assertThat(html, Matchers.containsString("<style"));
        assertThat(html, Matchers.containsString("</style>"));

        // Finally, ensure the header is properly closed before the body starts.
        assertThat(html, Matchers.containsString("</head>"));
        assertThat(html, Matchers.containsString("<body"));
    }
}
