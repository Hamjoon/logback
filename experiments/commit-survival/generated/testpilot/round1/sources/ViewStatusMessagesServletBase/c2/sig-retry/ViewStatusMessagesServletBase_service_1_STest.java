package ch.qos.logback.core.status;

import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusManager;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;

import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code service(HttpServletRequest, HttpServletResponse)} method of
 * {@link ViewStatusMessagesServletBase}. The test creates a concrete subclass that
 * supplies a {@link StatusManager} containing a single {@link InfoStatus}
 * message. It then invokes {@code service} with mocked request/response objects
 * and verifies that the generated HTML contains the expected message and that
 * the response content type is set to an HTML type.
 */
public class ViewStatusMessagesServletBase_service_1_STest {

    /** Minimal concrete servlet used for the test. */
    private static class TestServlet extends ViewStatusMessagesServletBase {
        private final StatusManager statusManager;

        TestServlet(StatusManager statusManager) {
            this.statusManager = statusManager;
        }

        @Override
        protected StatusManager getStatusManager() {
            return statusManager;
        }

        // ViewStatusMessagesServletBase requires a page title implementation.
        @Override
        protected String getPageTitle(HttpServletRequest request, HttpServletResponse response) {
            return "Test Page";
        }
    }

    @Test
    public void testService() throws ServletException, IOException {
        // ----- arrange -------------------------------------------------------
        // a status manager with a single informational message
        StatusManager statusManager = new StatusManager();
        statusManager.add(new InfoStatus("hello world", this));

        // servlet under test
        TestServlet servlet = new TestServlet(statusManager);

        // mock request/response
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        HttpServletResponse response = Mockito.mock(HttpServletResponse.class);

        // capture the servlet output
        StringWriter stringWriter = new StringWriter();
        PrintWriter printWriter = new PrintWriter(stringWriter);
        Mockito.when(response.getWriter()).thenReturn(printWriter);

        // ----- act -----------------------------------------------------------
        servlet.service(request, response);
        // make sure everything is flushed into the StringWriter
        printWriter.flush();

        // ----- assert --------------------------------------------------------
        String output = stringWriter.toString();

        // the generated page must contain the status message we added
        assertThat(output, Matchers.containsString("hello world"));

        // the servlet should set an HTML content type (charset may vary)
        Mockito.verify(response).setContentType(Matchers.matchesPattern("text/html.*"));
    }
}
