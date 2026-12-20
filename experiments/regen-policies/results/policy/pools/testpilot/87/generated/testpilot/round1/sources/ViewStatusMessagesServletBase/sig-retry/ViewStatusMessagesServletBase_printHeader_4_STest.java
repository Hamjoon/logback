package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.ViewStatusMessagesServletBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Tests for {@link ViewStatusMessagesServletBase#printHeader(StringBuilder)}.
 */
public class ViewStatusMessagesServletBase_printHeader_4_STest {

    @Test
    public void testPrintHeader() {
        // Create a minimal concrete instance of the abstract servlet.
        ViewStatusMessagesServletBase servlet = new ViewStatusMessagesServletBase() {
            @Override
            protected StatusManager getStatusManager() {
                // The header does not depend on the status manager, so a null is fine.
                return null;
            }

            @Override
            protected String getPageTitle(HttpServletRequest request, HttpServletResponse response) {
                // Provide a simple title for the test.
                return "Test Title";
            }
        };

        StringBuilder buf = new StringBuilder();
        servlet.printHeader(buf);
        String result = buf.toString();

        // Basic sanity checks – the header must contain the expected HTML fragments.
        assertThat(result, Matchers.containsString("<!DOCTYPE html"));
        assertThat(result, Matchers.containsString("<html"));
        assertThat(result, Matchers.containsString("<head"));
        assertThat(result, Matchers.containsString("<title"));
        assertThat(result, Matchers.containsString("</title>"));
        assertThat(result, Matchers.containsString("<body"));
        // Verify that the implementation uses the standard line separator.
        assertThat(result, Matchers.containsString(CoreConstants.LINE_SEPARATOR));
        // Ensure no unresolved placeholders remain in the generated header.
        assertFalse("Header should not contain unresolved placeholders", result.contains("${"));
    }
}
