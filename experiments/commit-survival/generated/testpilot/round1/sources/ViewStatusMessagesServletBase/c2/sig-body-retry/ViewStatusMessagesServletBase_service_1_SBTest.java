package ch.qos.logback.core.status;

import ch.qos.logback.core.status.ViewStatusMessagesServletBase;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.InfoStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;

/**
 * Test for {@link ViewStatusMessagesServletBase#service(HttpServletRequest, HttpServletResponse)}.
 * The test uses a concrete subclass that overrides the abstract/template methods
 * so that the generated HTML can be inspected and the interaction with a mocked
 * {@link StatusManager} can be verified.
 */
public class ViewStatusMessagesServletBase_service_1_SBTest {

    /**
     * A minimal concrete implementation of {@link ViewStatusMessagesServletBase}
     * that supplies deterministic output for the abstract/template methods.
     */
    private static class TestServlet extends ViewStatusMessagesServletBase {

        private final StatusManager statusManager;

        TestServlet(StatusManager statusManager) {
            this.statusManager = statusManager;
        }

        @Override
        protected StatusManager getStatusManager(HttpServletRequest req, HttpServletResponse resp) {
            return statusManager;
        }

        @Override
        public void printCSS(String contextPath, PrintWriter output) {
            output.append("<style>/* test css */</style>\n");
        }

        @Override
        protected String getPageTitle(HttpServletRequest req, HttpServletResponse resp) {
            return "<title>Test Page</title>\n";
        }

        @Override
        public void printList(StringBuilder buf, StatusManager sm) {
            // Produce a deterministic table row so the test can assert on it.
            buf.append("<tr><td>dummy status</td></tr>");
        }
    }

    @Test
    public void testService() throws ServletException, IOException {
        // ----- arrange -------------------------------------------------------
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        HttpServletResponse response = Mockito.mock(HttpServletResponse.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);

        // request behaviour
        Mockito.when(request.getContextPath()).thenReturn("/app");
        // any parameter name (the servlet uses the constant SUBMIT) returns "clear"
        Mockito.when(request.getParameter(Mockito.anyString())).thenReturn("clear");

        // capture the servlet output
        StringWriter stringWriter = new StringWriter();
        PrintWriter printWriter = new PrintWriter(stringWriter);
        Mockito.when(response.getWriter()).thenReturn(printWriter);

        // instantiate the concrete servlet
        TestServlet servlet = new TestServlet(mockStatusManager);

        // ----- act -----------------------------------------------------------
        servlet.service(request, response);
        // make sure everything is flushed
        printWriter.flush();

        // ----- assert ---------------------------------------------------------
        String output = stringWriter.toString();

        // basic HTML structure
        assertThat(output, containsString("<html>"));
        assertThat(output, containsString("<head>"));
        assertThat(output, containsString("<body>"));
        assertThat(output, containsString("<title>Test Page</title>"));

        // the form with the submit button must be present
        assertThat(output, containsString("<form method=\"POST\">"));
        assertThat(output, containsString("name=\"" + ViewStatusMessagesServletBase.SUBMIT + "\""));
        assertThat(output, containsString("value=\"" + ViewStatusMessagesServletBase.CLEAR + "\""));

        // our overridden printList should have contributed a table row
        assertThat(output, containsString("<tr><td>dummy status</td></tr>"));

        // verify that the servlet interacted with the status manager as expected
        Mockito.verify(mockStatusManager, Mockito.times(1)).clear();
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(Mockito.argThat(
                status -> status instanceof InfoStatus &&
                          ((InfoStatus) status).getMessage().contains("Cleared all status messages")
        ));
    }
}
