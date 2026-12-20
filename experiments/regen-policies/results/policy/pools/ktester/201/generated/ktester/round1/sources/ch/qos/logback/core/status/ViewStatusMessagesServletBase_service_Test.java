package ch.qos.logback.core.status;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.PrintWriter;
import java.io.StringWriter;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class ViewStatusMessagesServletBase_service_Test {

    /* --------------------------------------------------------------------- */
    @Mock
    HttpServletRequest request;

    @Mock
    HttpServletResponse response;

    // the collaborator used by the servlet
    @Mock
    StatusManager statusManager;

    // captures the servlet output
    StringWriter stringWriter;

    // writer returned by the mocked response
    PrintWriter writer;

    // concrete subclass used for testing
    TestServlet servlet;

    /**
     * Minimal concrete implementation of {@link ViewStatusMessagesServletBase}
     * that supplies the abstract methods and overrides the helper methods that
     * would otherwise depend on external resources.
     */
    private static class TestServlet extends ViewStatusMessagesServletBase {

        private final StatusManager injectedStatusManager;

        TestServlet(StatusManager sm) {
            this.injectedStatusManager = sm;
        }

        @Override
        protected String getPageTitle(HttpServletRequest req, HttpServletResponse resp) {
            // Simple static title – sufficient for the test
            return "<h1>Test Page</h1>";
        }

        @Override
        protected StatusManager getStatusManager(HttpServletRequest req, HttpServletResponse resp) {
            // Return the mock (or null) supplied by the test
            return injectedStatusManager;
        }

        /* The following methods are not part of the contract that the test
         * exercises, so we provide no‑op or very simple implementations. */
        @Override
        public void printCSS(String localRef, PrintWriter output) {
            // No CSS needed for the unit test
        }

        @Override
        public void printHeader(StringBuilder buf) {
            // No header needed for the unit test
        }

        @Override
        public void printList(StringBuilder buf, StatusManager sm) {
            // Produce a deterministic fragment so that the HTML can be verified
            buf.append("<tr><td>dummy status</td></tr>");
        }

        @Override
        String statusLevelAsString(Status s) {
            return "INFO";
        }

        @Override
        String abbreviatedOrigin(Status s) {
            return "origin";
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Prepare a writer that captures everything written by the servlet
        stringWriter = new StringWriter();
        writer = new PrintWriter(stringWriter);
        when(response.getWriter()).thenReturn(writer);
        // Reasonable defaults for the request – overridden per test where needed
        // Marked lenient because some tests (e.g., GET) never use the context path.
        lenient().when(request.getContextPath()).thenReturn("/app");
        // default – overridden per test
        when(request.getMethod()).thenReturn("GET");
        // default – overridden per test; lenient because GET tests never call getParameter()
        lenient().when(request.getParameter(anyString())).thenReturn(null);
        // Create the concrete servlet instance, injecting the mocked StatusManager
        servlet = new TestServlet(statusManager);
    }

    @Test
    void service_whenGetRequest_writesHtmlAndDoesNotTouchStatusManager() throws Exception {
        // GIVEN – a GET request (already configured in @BeforeEach)
        // WHEN
        servlet.service(request, response);
        // ensure all data is written to the StringWriter
        writer.flush();
        String output = stringWriter.toString();
        // THEN – basic HTML structure is present
        assertTrue(output.contains("<html>"));
        assertTrue(output.contains("<head>"));
        assertTrue(output.contains("<body>"));
        assertTrue(output.contains("<form method=\"POST\">"));
        assertTrue(output.contains("<table>"));
        // AND – no interaction with the status manager
        verifyNoInteractions(statusManager);
    }

    @Test
    void service_whenPostWithClear_clearsStatusManagerAndAddsInfoStatus() throws Exception {
        // GIVEN – a POST request that carries the clear command
        when(request.getMethod()).thenReturn("POST");
        // matches the constant CLEAR
        when(request.getParameter("submit")).thenReturn("Clear");
        // WHEN
        servlet.service(request, response);
        writer.flush();
        String output = stringWriter.toString();
        // THEN – the servlet should have asked the manager to clear its list
        verify(statusManager, times(1)).clear();
        // AND – it should have added a new InfoStatus with the expected message
        ArgumentCaptor<InfoStatus> captor = ArgumentCaptor.forClass(InfoStatus.class);
        verify(statusManager, times(1)).add(captor.capture());
        InfoStatus addedStatus = captor.getValue();
        assertEquals("Cleared all status messages", addedStatus.getMessage());
        // AND – the generated page still contains the table element
        assertTrue(output.contains("<table>"));
    }

    @Test
    void service_whenPostWithNonClear_doesNotTouchStatusManager_andRendersTable() throws Exception {
        // GIVEN – a POST request with a submit value that is NOT "Clear"
        when(request.getMethod()).thenReturn("POST");
        when(request.getParameter("submit")).thenReturn("Refresh");
        // WHEN
        servlet.service(request, response);
        writer.flush();
        String output = stringWriter.toString();
        // THEN – the status manager must not be cleared nor receive a new status
        verify(statusManager, never()).clear();
        verify(statusManager, never()).add(any(Status.class));
        // AND – the HTML still contains a table populated by the stubbed printList()
        assertTrue(output.contains("<table>"));
        assertTrue(output.contains("<tr><td>dummy status</td></tr>"));
    }

    @Test
    void service_whenStatusManagerIsNull_rendersErrorMessageWithoutException() throws Exception {
        // GIVEN – a servlet whose getStatusManager() returns null
        TestServlet servletWithNullSM = new TestServlet(null);
        // request defaults (GET) are fine; we only need a context path
        when(request.getContextPath()).thenReturn("/app");
        // WHEN
        servletWithNullSM.service(request, response);
        writer.flush();
        String output = stringWriter.toString();
        // THEN – the page contains the graceful‑degradation message
        assertTrue(output.contains("<table>"));
        assertTrue(output.contains("Could not find status manager"));
        // AND – no interaction with the (non‑existent) status manager mock
        verifyNoInteractions(statusManager);
    }
}
