package ch.qos.logback.core.status;

import ch.qos.logback.core.status.ViewStatusMessagesServletBase;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.PrintWriter;
import java.io.StringWriter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Tests the {@code printCSS(String, PrintWriter)} method of
 * {@link ViewStatusMessagesServletBase}. The test verifies that the method
 * writes a non‑empty CSS block that is syntactically recognizable (i.e. it
 * contains a <style> start tag, a closing </style> tag and at least one CSS
 * rule delimiter).
 */
public class ViewStatusMessagesServletBase_printCSS_2_STest {

    @Test
    public void testPrintCSS() {
        // Arrange
        final String localRef = "some/local/ref";
        StringWriter stringWriter = new StringWriter();
        PrintWriter printWriter = new PrintWriter(stringWriter);

        // Create a concrete instance of the (normally abstract) base class.
        ViewStatusMessagesServletBase servlet = new ViewStatusMessagesServletBase() {
            @Override
            protected StatusManager getStatusManager() {
                // The CSS printing does not depend on the status manager,
                // so a null implementation is sufficient for the test.
                return null;
            }

            @Override
            protected String getPageTitle(HttpServletRequest request,
                                          HttpServletResponse response) {
                // The page title is irrelevant for this test.
                return "";
            }
        };

        // Act
        servlet.printCSS(localRef, printWriter);
        printWriter.flush();
        String output = stringWriter.toString();

        // Assert – the output must contain a well‑formed CSS block.
        assertThat("CSS output should contain a <style> start tag",
                output, Matchers.containsString("<style"));
        assertThat("CSS output should contain a </style> end tag",
                output, Matchers.containsString("</style>"));
        assertThat("CSS output should contain at least one CSS rule delimiter '{'",
                output, Matchers.containsString("{"));
        assertThat("CSS output should contain at least one CSS rule delimiter '}'",
                output, Matchers.containsString("}"));
        // The method should not produce an empty string.
        assertFalse("CSS output should not be empty", output.trim().isEmpty());
    }
}
