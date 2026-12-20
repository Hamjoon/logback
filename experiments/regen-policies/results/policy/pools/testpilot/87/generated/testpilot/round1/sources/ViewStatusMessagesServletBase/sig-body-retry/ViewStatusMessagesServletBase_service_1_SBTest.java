package ch.qos.logback.core.status;

import ch.qos.logback.core.status.ViewStatusMessagesServletBase;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.InfoStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.io.StringWriter;

/**
 * Tests the protected {@code service(HttpServletRequest, HttpServletResponse)} method of
 * {@link ViewStatusMessagesServletBase}. The test uses a concrete subclass that supplies
 * minimal implementations of the abstract methods.
 */
public class ViewStatusMessagesServletBase_service_1_SBTest {

    @Test
    public void testService() throws Exception {
        // -------------------------------------------------
        // Arrange – mocks for request, response and manager
        // -------------------------------------------------
        HttpServletRequest req = Mockito.mock(HttpServletRequest.class);
        HttpServletResponse resp = Mockito.mock(HttpServletResponse.class);
        StatusManager mockManager = Mockito.mock(StatusManager.class);

        // request behaviour
        Mockito.when(req.getContextPath()).thenReturn("");
        // the servlet checks req.getParameter(SUBMIT); we force it to be the CLEAR command
        Mockito.when(req.getParameter(Mockito.anyString())).thenReturn("Clear");

        // capture the HTML written to the response
        StringWriter stringWriter = new StringWriter();
        PrintWriter printWriter = new PrintWriter(stringWriter);
        Mockito.when(resp.getWriter()).thenReturn(printWriter);

        // -------------------------------------------------
        // Act – invoke the service method
        // -------------------------------------------------
        TestServlet servlet = new TestServlet(mockManager);
        servlet.service(req, resp);

        // -------------------------------------------------
        // Assert – verify interactions and output
        // -------------------------------------------------
        // content type must be set
        Mockito.verify(resp).setContentType("text/html");

        // because the request parameter equals CLEAR, the manager must be cleared
        Mockito.verify(mockManager).clear();

        // and a new InfoStatus with the expected message must be added
        Mockito.verify(mockManager).add(Mockito.argThat(
                status -> status instanceof InfoStatus &&
                          ((InfoStatus) status).getMessage().contains("Cleared all status messages")
        ));

        // the generated HTML must contain the expected fragments
        String output = stringWriter.toString();
        assertThat(output, Matchers.containsString("<html>"));
        assertThat(output, Matchers.containsString("<head>"));
        assertThat(output, Matchers.containsString("/*css*/"));
        assertThat(output, Matchers.containsString("<h1>Test Page</h1>"));
        assertThat(output, Matchers.containsString("<form method=\"POST\">"));
        assertThat(output, Matchers.containsString("<table>"));
        assertThat(output, Matchers.containsString("<tr><td>msg</td></tr>"));
        assertThat(output, Matchers.containsString("</html>"));
    }

    /**
     * Minimal concrete implementation of {@link ViewStatusMessagesServletBase}
     * that supplies deterministic behaviour for the abstract methods.
     */
    private static class TestServlet extends ViewStatusMessagesServletBase {
        private final StatusManager manager;

        TestServlet(StatusManager manager) {
            this.manager = manager;
        }

        @Override
        protected StatusManager getStatusManager(HttpServletRequest req, HttpServletResponse resp) {
            return manager;
        }

        @Override
        protected String getPageTitle(HttpServletRequest req, HttpServletResponse resp) {
            return "<h1>Test Page</h1>";
        }

        @Override
        protected void printCSS(String contextPath, PrintWriter output) {
            output.append("/*css*/");
        }

        @Override
        protected void printList(StringBuilder buf, StatusManager sm) {
            // Produce a single dummy row so that the table is not empty
            buf.append("<tr><td>msg</td></tr>");
        }
    }
}
