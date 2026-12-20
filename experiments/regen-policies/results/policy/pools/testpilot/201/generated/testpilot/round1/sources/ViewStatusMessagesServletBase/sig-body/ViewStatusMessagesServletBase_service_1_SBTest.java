package ch.qos.logback.core.status;

import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ViewStatusMessagesServletBase_service_1_SBTest {

    /**
     * A concrete servlet that returns a real {@link BasicStatusManager} so that we can
     * inspect the side‑effects of the {@code service} method (clearing and adding the
     * “Cleared all status messages” {@link InfoStatus}).
     */
    private static class TestServlet extends ViewStatusMessagesServletBase {
        private final BasicStatusManager statusManager = new BasicStatusManager();

        @Override
        protected StatusManager getStatusManager(HttpServletRequest req, HttpServletResponse resp) {
            return statusManager;
        }

        // expose the manager for assertions
        StatusManager getStatusManager() {
            return statusManager;
        }
    }

    @Test
    public void testService() throws ServletException, IOException {
        // ----- arrange ---------------------------------------------------------
        HttpServletRequest req = Mockito.mock(HttpServletRequest.class);
        HttpServletResponse resp = Mockito.mock(HttpServletResponse.class);

        // request is a POST with the clear button pressed
        Mockito.when(req.getMethod()).thenReturn("POST");
        Mockito.when(req.getParameter(ViewStatusMessagesServletBase.SUBMIT)).thenReturn(ViewStatusMessagesServletBase.CLEAR);
        Mockito.when(req.getContextPath()).thenReturn("");

        // capture the servlet output
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        Mockito.when(resp.getWriter()).thenReturn(pw);

        TestServlet servlet = new TestServlet();

        // ----- act -------------------------------------------------------------
        servlet.service(req, resp);

        // ----- assert ----------------------------------------------------------
        // 1. content type must be set to text/html
        Mockito.verify(resp).setContentType("text/html");

        // 2. the generated HTML must contain the form and the clear button
        String html = sw.toString();
        assertThat(html, containsString("<form method=\"POST\">"));
        assertThat(html, containsString("<input type=\"submit\" name=\"" + ViewStatusMessagesServletBase.SUBMIT + "\" value=\"" + ViewStatusMessagesServletBase.CLEAR + "\">"));

        // 3. after a POST with the clear command the status manager must contain
        //    exactly one InfoStatus with the expected message.
        StatusManager sm = servlet.getStatusManager();
        List<?> list = sm.getCopyOfStatusList();
        assertThat(list, hasSize(1));
        assertThat(list.get(0), instanceOf(InfoStatus.class));
        InfoStatus info = (InfoStatus) list.get(0);
        assertEquals("Cleared all status messages", info.getMessage());

        // 4. the HTML page must also contain that message (printList writes it into the table)
        assertThat(html, containsString("Cleared all status messages"));
    }
}
