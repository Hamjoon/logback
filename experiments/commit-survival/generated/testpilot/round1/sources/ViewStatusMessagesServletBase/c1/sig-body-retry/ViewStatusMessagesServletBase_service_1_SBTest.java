package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.Transform;
import ch.qos.logback.core.util.CachingDateFormatter;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;

/**
 * Tests the protected {@code service(HttpServletRequest, HttpServletResponse)} method of
 * {@link ViewStatusMessagesServletBase}.  A concrete anonymous subclass is used to supply the
 * abstract hooks required by the base class.
 */
public class ViewStatusMessagesServletBase_service_1_SBTest {

    @Test
    public void testService() throws ServletException, IOException {
        // ------------------------------------------------------------
        // Mocks for request, response and the status manager
        // ------------------------------------------------------------
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        HttpServletResponse response = Mockito.mock(HttpServletResponse.class);
        StatusManager statusManager = Mockito.mock(StatusManager.class);

        // request behaviour
        Mockito.when(request.getContextPath()).thenReturn("/app");
        // simulate the user clicking the "Clear" button
        Mockito.when(request.getParameter(ViewStatusMessagesServletBase.SUBMIT)).thenReturn("Clear");

        // capture the servlet output
        StringWriter stringWriter = new StringWriter();
        PrintWriter printWriter = new PrintWriter(stringWriter);
        Mockito.when(response.getWriter()).thenReturn(printWriter);

        // ------------------------------------------------------------
        // Concrete servlet implementation for the test
        // ------------------------------------------------------------
        ViewStatusMessagesServletBase servlet = new ViewStatusMessagesServletBase() {
            @Override
            protected StatusManager getStatusManager(HttpServletRequest req, HttpServletResponse resp) {
                return statusManager;
            }

            @Override
            protected String getPageTitle(HttpServletRequest req, HttpServletResponse resp) {
                return "<title>Test Page</title>";
            }

            @Override
            protected void printCSS(String contextPath, PrintWriter output) {
                // No CSS needed for the test – keep it simple.
                output.append("/* test css */");
            }

            @Override
            protected void printList(StringBuilder buf, StatusManager sm) {
                // Simulate a single status entry.
                buf.append("<tr><td>Test status message</td></tr>");
            }
        };

        // ------------------------------------------------------------
        // Invoke the method under test
        // ------------------------------------------------------------
        servlet.service(request, response);
        printWriter.flush(); // ensure all data is written to the StringWriter

        // ------------------------------------------------------------
        // Verify interactions with the mocked StatusManager
        // ------------------------------------------------------------
        Mockito.verify(statusManager).clear();
        Mockito.verify(statusManager).add(Mockito.argThat(
                status -> status instanceof InfoStatus &&
                          ((InfoStatus) status).getMessage().contains("Cleared all status messages")
        ));

        // ------------------------------------------------------------
        // Verify response handling
        // ------------------------------------------------------------
        Mockito.verify(response).setContentType("text/html");

        String output = stringWriter.toString();

        // Basic HTML structure checks
        assertThat(output, Matchers.containsString("<html>"));
        assertThat(output, Matchers.containsString("<head>"));
        assertThat(output, Matchers.containsString("<body>"));
        assertThat(output, Matchers.containsString("<title>Test Page</title>"));

        // Form and submit button
        assertThat(output, Matchers.containsString("<form method=\"POST\">"));
        assertThat(output, Matchers.containsString("name=\"" + ViewStatusMessagesServletBase.SUBMIT + "\""));
        assertThat(output, Matchers.containsString("value=\"" + ViewStatusMessagesServletBase.CLEAR + "\""));

        // Table content produced by printList
        assertThat(output, Matchers.containsString("<tr><td>Test status message</td></tr>"));

        // Ensure the HTML is closed properly
        assertThat(output, Matchers.endsWith("</html>\r\n"));
    }
}
