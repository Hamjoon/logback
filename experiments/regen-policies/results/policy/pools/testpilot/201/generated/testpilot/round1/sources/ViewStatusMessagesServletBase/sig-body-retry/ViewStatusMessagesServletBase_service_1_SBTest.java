package ch.qos.logback.core.status;

import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ViewStatusMessagesServletBase_service_1_SBTest {

    /**
     * Very small {@link StatusManager} implementation that is sufficient for the
     * behaviour exercised by {@link ViewStatusMessagesServletBase#service}.
     */
    private static class SimpleStatusManager implements StatusManager {

        private final List<Status> list = new ArrayList<>();

        @Override
        public void add(Status status) {
            list.add(status);
        }

        @Override
        public void add(Status status, Throwable t) {
            list.add(status);
        }

        @Override
        public void add(Status status, String msg) {
            list.add(status);
        }

        @Override
        public void add(Status status, String msg, Throwable t) {
            list.add(status);
        }

        @Override
        public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(list);
        }

        @Override
        public void clear() {
            list.clear();
        }

        // The remaining methods are not used by the test – provide harmless defaults.
        @Override
        public void setLevel(ch.qos.logback.core.status.StatusManager.Level level) {
            // no‑op
        }

        @Override
        public ch.qos.logback.core.status.StatusManager.Level getLevel() {
            return ch.qos.logback.core.status.StatusManager.Level.ALL;
        }
    }

    /**
     * Concrete servlet used for the test. It supplies a {@link SimpleStatusManager}
     * and implements the abstract {@code getPageTitle} method.
     */
    private static class TestServlet extends ViewStatusMessagesServletBase {

        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override
        protected StatusManager getStatusManager(HttpServletRequest req, HttpServletResponse resp) {
            return statusManager;
        }

        // required abstract method – the title is irrelevant for the test
        @Override
        protected String getPageTitle(HttpServletRequest req, HttpServletResponse resp) {
            return "Test Page";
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
        Mockito.when(req.getParameter(ViewStatusMessagesServletBase.SUBMIT))
               .thenReturn(ViewStatusMessagesServletBase.CLEAR);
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
        assertThat(html,
                containsString("<input type=\"submit\" name=\"" + ViewStatusMessagesServletBase.SUBMIT
                        + "\" value=\"" + ViewStatusMessagesServletBase.CLEAR + "\">"));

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
