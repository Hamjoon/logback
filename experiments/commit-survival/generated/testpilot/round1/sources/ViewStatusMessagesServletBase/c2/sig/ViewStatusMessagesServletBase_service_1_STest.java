package ch.qos.logback.core.status;

import ch.qos.logback.core.status.ViewStatusMessagesServletBase;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.SimpleStatusManager;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;

/**
 * Tests the {@code service(HttpServletRequest, HttpServletResponse)} method of
 * {@link ViewStatusMessagesServletBase}. The test creates a concrete subclass that
 * supplies a {@link SimpleStatusManager} containing a single {@link InfoStatus}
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
    }

    @Test
    public void testService() throws ServletException, IOException {
        // ----- arrange -------------------------------------------------------
        // a status manager with a single informational message
        SimpleStatusManager statusManager = new SimpleStatusManager();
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
