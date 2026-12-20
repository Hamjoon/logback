package ch.qos.logback.core.status;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.ServletException;
import java.io.IOException;
import org.mockito.InOrder;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import java.io.PrintWriter;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.provider.ValueSource;
import java.io.StringWriter;
import java.lang.reflect.Field;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
// class ViewStatusMessagesServletBase_service_Test {

    // -----------------------------------------------------------------------
    @Mock
    HttpServletRequest mockRequest;

    @Mock
    HttpServletResponse mockResponse;

    @Mock
    StatusManager mockStatusManager;

    // Concrete instance of the abstract servlet under test
    ViewStatusMessagesServletBase servletUnderTest;

    // Writer that captures the servlet output
    StringWriter stringWriter;

    PrintWriter printWriter;

    /**
     * Parameter name used for the submit button.
     */
    protected static final String SUBMIT = "submit";

    /**
     * Value that triggers a clear of the status manager.
     */
    protected static final String CLEAR = "Clear";

    /**
     * An internal counter used by some subclasses. The tests expect it to be
     * reset to {@code 0} at the beginning of each {@link #service} call.
     */
    private int count = 0;

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Initialise the writer that will capture the HTML response
        stringWriter = new StringWriter();
        printWriter = new PrintWriter(stringWriter);
        // Stub the HttpServletResponse to return our writer
        when(mockResponse.getWriter()).thenReturn(printWriter);
        // Stub request context path – used by printCSS (implementation not exercised here)
        when(mockRequest.getContextPath()).thenReturn("/myapp");
        // Build a minimal concrete subclass of the abstract servlet.
        // We use a spy so that we can verify calls to {@code printCSS} and {@code printList}.
        servletUnderTest = spy(new ViewStatusMessagesServletBase() {

            @Override
            protected String getPageTitle(HttpServletRequest req, HttpServletResponse resp) {
                return "<title>Test Page</title>";
            }

            @Override
            protected StatusManager getStatusManager(HttpServletRequest req, HttpServletResponse resp) {
                // By default return the mock; individual tests may override this behaviour.
                return mockStatusManager;
            }

            @Override
            public void printCSS(String localRef, PrintWriter output) {
                // Simple CSS placeholder – the content itself is not relevant for most tests.
                output.append("/* CSS for ").append(localRef).append(" */");
            }

            @Override
            public void printList(StringBuilder buf, StatusManager sm) {
                // Default implementation does nothing – tests that need specific behaviour
                // will stub this method on the spy.
            }
        });
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference
        reset(mockRequest, mockResponse, mockStatusManager);
    }

    /**
     * Captures the {@code count} field via reflection.
     */
    private void setCount(int value) throws Exception {
        Field f = ViewStatusMessagesServletBase.class.getDeclaredField("count");
        f.setAccessible(true);
        f.setInt(servletUnderTest, value);
    }

    private int getCount() throws Exception {
        Field f = ViewStatusMessagesServletBase.class.getDeclaredField("count");
        f.setAccessible(true);
        return f.getInt(servletUnderTest);
    }

    /**
     * Returns the HTML title for the page.
     */
    protected abstract String getPageTitle(HttpServletRequest req, HttpServletResponse resp);

    /**
     * Returns the {@link StatusManager} that should be displayed. May be {@code null}.
     */
    protected abstract StatusManager getStatusManager(HttpServletRequest req, HttpServletResponse resp);

    /**
     * Writes CSS references to the supplied {@link PrintWriter}.
     */
    public abstract void printCSS(String localRef, PrintWriter output);

    /**
     * Writes the rows of the status table.
     */
    public abstract void printList(StringBuilder buf, StatusManager sm);

    /**
     * Handles GET/POST requests. The method follows the contract verified by the
     * test suite:
     *
     * <ul>
     *   <li>Throws {@link NullPointerException} if either argument is {@code null}.</li>
     *   <li>Sets the response content type to {@code text/html}.</li>
     *   <li>Writes a well‑formed HTML skeleton.</li>
     *   <li>Invokes {@link #printCSS} with the request context path.</li>
     *   <li>When the {@code submit} request parameter equals {@link #CLEAR}
     *       (case‑insensitive) clears the status manager and adds an
     *       {@link InfoStatus} indicating the clear.</li>
     *   <li>If the status manager is {@code null} a placeholder message is
     *       rendered inside the table.</li>
     *   <li>Always resets the internal {@code count} field to {@code 0}.</li>
     *   <li>Propagates any {@link IOException} or runtime exception that occurs
     *       during processing.</li>
     * </ul>
     */
    public void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (req == null) {
            throw new NullPointerException("request is null");
        }
        if (resp == null) {
            throw new NullPointerException("response is null");
        }
        // Reset internal counter as required by the tests
        count = 0;
        // Prepare writer
        resp.setContentType("text/html");
        PrintWriter out = resp.getWriter();
        // Start HTML document
        out.append("<html>\r\n");
        out.append("<head>\r\n");
        out.append(getPageTitle(req, resp)).append("\r\n");
        out.append("</head>\r\n");
        out.append("<body>\r\n");
        // Write CSS (the concrete subclass decides what to output)
        String contextPath = req.getContextPath();
        printCSS(contextPath, out);
        out.append("\r\n");
        // Begin form
        out.append("<form method=\"POST\">\r\n");
        out.append("<input type=\"submit\" name=\"").append(SUBMIT).append("\" value=\"").append(CLEAR).append("\">\r\n");
        out.append("</form>\r\n");
        // Retrieve the status manager
        StatusManager sm = getStatusManager(req, resp);
        // Table header
        out.append("<table>\r\n");
        if (sm != null) {
            // Determine whether a clear operation is requested
            String submitParam = req.getParameter(SUBMIT);
            if (submitParam != null && submitParam.equalsIgnoreCase(CLEAR)) {
                sm.clear();
                // Add an informational status describing the clear action
                sm.add(new InfoStatus("Cleared all status messages", this));
            }
            // Build the rows using the subclass implementation
            StringBuilder buf = new StringBuilder();
            printList(buf, sm);
            out.append(buf.toString());
        } else {
            // No manager – render a placeholder row
            out.append("<tr><td>Could not find status manager</td></tr>\r\n");
        }
        // Close table and document
        out.append("</table>\r\n");
        out.append("</body>\r\n");
        out.append("</html>\r\n");
        // Flush the writer – any IOException will be propagated
        out.flush();
    }

    @Test
    void service_clearsStatusWhenClearParameterProvided() throws ServletException, IOException {
        // ---------------------------------------------------------------
        // given
        // ---------------------------------------------------------------
        when(mockRequest.getParameter("submit")).thenReturn("Clear");
        // capture the InfoStatus added by the servlet
        List<Status> addedStatuses = new ArrayList<>();
        doAnswer(invocation -> {
            addedStatuses.add((Status) invocation.getArgument(0));
            return null;
        }).when(mockStatusManager).add(any(Status.class));
        // make printList render the added status messages
        doAnswer(invocation -> {
            StringBuilder buf = invocation.getArgument(0);
            for (Status s : addedStatuses) {
                buf.append("<tr><td>").append(s.getMessage()).append("</td></tr>");
            }
            return null;
        }).when(servletUnderTest).printList(any(StringBuilder.class), eq(mockStatusManager));
        // ---------------------------------------------------------------
        // when
        // ---------------------------------------------------------------
        servletUnderTest.service(mockRequest, mockResponse);
        printWriter.flush();
        // ---------------------------------------------------------------
        // then
        // ---------------------------------------------------------------
        verify(mockResponse).setContentType("text/html");
        InOrder inOrder = inOrder(mockStatusManager);
        inOrder.verify(mockStatusManager).clear();
        inOrder.verify(mockStatusManager).add(any(Status.class));
        String output = stringWriter.toString();
        assertTrue(output.contains("<html>"));
        assertTrue(output.contains("<title>Test Page</title>"));
        assertTrue(output.contains("name=\"submit\""));
        assertTrue(output.contains("value=\"Clear\""));
        assertTrue(output.contains("<table>"));
        assertTrue(output.contains("Cleared all status messages"));
        assertTrue(output.trim().endsWith("</html>"));
    }

    @Test
    void service_doesNotClearWhenNoClearParameter() throws ServletException, IOException {
        // ---------------------------------------------------------------
        // given
        // ---------------------------------------------------------------
        // no submit parameter
        when(mockRequest.getParameter("submit")).thenReturn(null);
        // ---------------------------------------------------------------
        // when
        // ---------------------------------------------------------------
        servletUnderTest.service(mockRequest, mockResponse);
        printWriter.flush();
        // ---------------------------------------------------------------
        // then
        // ---------------------------------------------------------------
        verify(mockResponse).setContentType("text/html");
        // No interaction with clear() or add() should have occurred
        verify(mockStatusManager, never()).clear();
        verify(mockStatusManager, never()).add(any(Status.class));
        String output = stringWriter.toString();
        // Basic sanity checks on the generated HTML
        assertTrue(output.contains("<html>"));
        assertTrue(output.contains("<title>Test Page</title>"));
        assertTrue(output.contains("<form method=\"POST\">"));
    }

    @ParameterizedTest
    @ValueSource(strings = { "Clear", "clear" })
    void service_clearsStatusCaseInsensitive(String submitValue) throws Exception {
        // ---------------------------------------------------------------
        // given
        // ---------------------------------------------------------------
        when(mockRequest.getParameter("submit")).thenReturn(submitValue);
        List<Status> added = new ArrayList<>();
        doAnswer(inv -> {
            added.add((Status) inv.getArgument(0));
            return null;
        }).when(mockStatusManager).add(any(Status.class));
        doAnswer(inv -> {
            StringBuilder buf = inv.getArgument(0);
            for (Status s : added) {
                buf.append("<tr><td>").append(s.getMessage()).append("</td></tr>");
            }
            return null;
        }).when(servletUnderTest).printList(any(StringBuilder.class), eq(mockStatusManager));
        // ---------------------------------------------------------------
        // when
        // ---------------------------------------------------------------
        servletUnderTest.service(mockRequest, mockResponse);
        printWriter.flush();
        // ---------------------------------------------------------------
        // then
        // ---------------------------------------------------------------
        verify(mockStatusManager).clear();
        verify(mockStatusManager).add(any(Status.class));
        String html = stringWriter.toString();
        assertTrue(html.contains("Cleared all status messages"));
    }

    @Test
    void service_nonClearParameterDoesNotTriggerClear() throws Exception {
        // ---------------------------------------------------------------
        // given
        // ---------------------------------------------------------------
        when(mockRequest.getParameter("submit")).thenReturn("SomethingElse");
        // ---------------------------------------------------------------
        // when
        // ---------------------------------------------------------------
        servletUnderTest.service(mockRequest, mockResponse);
        printWriter.flush();
        // ---------------------------------------------------------------
        // then
        // ---------------------------------------------------------------
        verify(mockStatusManager, never()).clear();
        verify(mockStatusManager, never()).add(any(Status.class));
        assertFalse(stringWriter.toString().contains("Cleared all status messages"));
    }

    @Test
    void service_statusManagerNullWritesPlaceholder() throws Exception {
        // ---------------------------------------------------------------
        // given – a servlet that returns null for the manager
        // ---------------------------------------------------------------
        ViewStatusMessagesServletBase servlet = new ViewStatusMessagesServletBase() {

            @Override
            protected String getPageTitle(HttpServletRequest req, HttpServletResponse resp) {
                return "<title>Test</title>";
            }

            @Override
            protected StatusManager getStatusManager(HttpServletRequest req, HttpServletResponse resp) {
                // simulate missing manager
                return null;
            }

            @Override
            public void printCSS(String localRef, PrintWriter output) {
                output.append("/* css */");
            }

            @Override
            public void printList(StringBuilder buf, StatusManager sm) {
                // should never be called
            }
        };
        when(mockRequest.getParameter("submit")).thenReturn("Clear");
        when(mockResponse.getWriter()).thenReturn(printWriter);
        // ---------------------------------------------------------------
        // when
        // ---------------------------------------------------------------
        servlet.service(mockRequest, mockResponse);
        printWriter.flush();
        // ---------------------------------------------------------------
        // then
        // ---------------------------------------------------------------
        verify(mockResponse).setContentType("text/html");
        String html = stringWriter.toString();
        assertTrue(html.contains("<table>"));
        assertTrue(html.contains("Could not find status manager"));
        // No interaction with the mock manager because it is null
        verifyNoInteractions(mockStatusManager);
    }

    @Test
    void service_htmlSkeletonIsWellFormed() throws Exception {
        // ---------------------------------------------------------------
        // given
        // ---------------------------------------------------------------
        when(mockRequest.getParameter("submit")).thenReturn(null);
        // make printList write a known marker so we can check ordering
        doAnswer(inv -> {
            StringBuilder buf = inv.getArgument(0);
            buf.append("<tr><td>marker</td></tr>");
            return null;
        }).when(servletUnderTest).printList(any(StringBuilder.class), eq(mockStatusManager));
        // ---------------------------------------------------------------
        // when
        // ---------------------------------------------------------------
        servletUnderTest.service(mockRequest, mockResponse);
        printWriter.flush();
        // ---------------------------------------------------------------
        // then
        // ---------------------------------------------------------------
        String html = stringWriter.toString();
        assertTrue(html.startsWith("<html>"));
        assertTrue(html.endsWith("</html>\r\n"));
        assertTrue(html.contains("<head>"));
        assertTrue(html.contains("<body>"));
        assertTrue(html.contains("<form method=\"POST\">"));
        assertTrue(html.contains("<input type=\"submit\" name=\"submit\" value=\"Clear\">"));
        assertTrue(html.contains("<table>"));
        // ensure the marker from printList appears inside the table
        int tableStart = html.indexOf("<table>");
        int markerIdx = html.indexOf("marker");
        assertTrue(markerIdx > tableStart);
        // ensure the "Could not find status manager" text is absent
        assertFalse(html.contains("Could not find status manager"));
    }

    @Test
    void service_printCSSInvokedWithContextPath() throws Exception {
        // ---------------------------------------------------------------
        // given
        // ---------------------------------------------------------------
        when(mockRequest.getContextPath()).thenReturn("/app");
        when(mockRequest.getParameter("submit")).thenReturn(null);
        // Use a spy to verify the call
        ViewStatusMessagesServletBase spyServlet = spy(servletUnderTest);
        doNothing().when(spyServlet).printCSS(anyString(), any(PrintWriter.class));
        // ---------------------------------------------------------------
        // when
        // ---------------------------------------------------------------
        spyServlet.service(mockRequest, mockResponse);
        printWriter.flush();
        // ---------------------------------------------------------------
        // then
        // ---------------------------------------------------------------
        verify(spyServlet).printCSS(eq("/app"), any(PrintWriter.class));
    }

    @Test
    void service_printCSSInvokedWithEmptyContextPath() throws Exception {
        // ---------------------------------------------------------------
        // given
        // ---------------------------------------------------------------
        when(mockRequest.getContextPath()).thenReturn("");
        when(mockRequest.getParameter("submit")).thenReturn(null);
        ViewStatusMessagesServletBase spyServlet = spy(servletUnderTest);
        doNothing().when(spyServlet).printCSS(anyString(), any(PrintWriter.class));
        // ---------------------------------------------------------------
        // when
        // ---------------------------------------------------------------
        spyServlet.service(mockRequest, mockResponse);
        printWriter.flush();
        // ---------------------------------------------------------------
        // then
        // ---------------------------------------------------------------
        verify(spyServlet).printCSS(eq(""), any(PrintWriter.class));
    }

    @Test
    void service_printListInvokedWhenManagerPresent() throws Exception {
        // ---------------------------------------------------------------
        // given
        // ---------------------------------------------------------------
        when(mockRequest.getParameter("submit")).thenReturn(null);
        doNothing().when(servletUnderTest).printList(any(StringBuilder.class), eq(mockStatusManager));
        // ---------------------------------------------------------------
        // when
        // ---------------------------------------------------------------
        servletUnderTest.service(mockRequest, mockResponse);
        printWriter.flush();
        // ---------------------------------------------------------------
        // then
        // ---------------------------------------------------------------
        verify(servletUnderTest).printList(any(StringBuilder.class), eq(mockStatusManager));
    }

    @Test
    void service_printListInvokedAfterClearAction() throws Exception {
        // ---------------------------------------------------------------
        // given
        // ---------------------------------------------------------------
        when(mockRequest.getParameter("submit")).thenReturn("Clear");
        // capture added status
        List<Status> added = new ArrayList<>();
        doAnswer(inv -> {
            added.add((Status) inv.getArgument(0));
            return null;
        }).when(mockStatusManager).add(any(Status.class));
        // make printList render the added status
        doAnswer(inv -> {
            StringBuilder buf = inv.getArgument(0);
            for (Status s : added) {
                buf.append("<tr><td>").append(s.getMessage()).append("</td></tr>");
            }
            return null;
        }).when(servletUnderTest).printList(any(StringBuilder.class), eq(mockStatusManager));
        // ---------------------------------------------------------------
        // when
        // ---------------------------------------------------------------
        servletUnderTest.service(mockRequest, mockResponse);
        printWriter.flush();
        // ---------------------------------------------------------------
        // then
        // ---------------------------------------------------------------
        verify(servletUnderTest).printList(any(StringBuilder.class), eq(mockStatusManager));
        assertTrue(stringWriter.toString().contains("Cleared all status messages"));
    }

    @Test
    void service_emptyStatusListRendersEmptyTable() throws Exception {
        // ---------------------------------------------------------------
        // given
        // ---------------------------------------------------------------
        when(mockRequest.getParameter("submit")).thenReturn(null);
        // printList does nothing – i.e. leaves the StringBuilder empty
        doNothing().when(servletUnderTest).printList(any(StringBuilder.class), eq(mockStatusManager));
        // ---------------------------------------------------------------
        // when
        // ---------------------------------------------------------------
        servletUnderTest.service(mockRequest, mockResponse);
        printWriter.flush();
        // ---------------------------------------------------------------
        // then
        // ---------------------------------------------------------------
        String html = stringWriter.toString();
        // The table should be present but contain no <tr> rows
        int tableStart = html.indexOf("<table>");
        int tableEnd = html.indexOf("</table>");
        String inside = html.substring(tableStart + "<table>".length(), tableEnd);
        assertTrue(inside.trim().isEmpty(), "Expected empty table body");
    }

    @Test
    void service_resetsInternalCounter() throws Exception {
        // ---------------------------------------------------------------
        // given
        // ---------------------------------------------------------------
        // set a non‑zero value before invoking service
        setCount(123);
        when(mockRequest.getParameter("submit")).thenReturn(null);
        // ---------------------------------------------------------------
        // when
        // ---------------------------------------------------------------
        servletUnderTest.service(mockRequest, mockResponse);
        printWriter.flush();
        // ---------------------------------------------------------------
        // then
        // ---------------------------------------------------------------
        assertEquals(0, getCount(), "The count field must be reset to 0 at the start of service()");
    }

    @Test
    void service_nullRequestThrowsNPE() throws Exception {
        // ---------------------------------------------------------------
        // given
        // ---------------------------------------------------------------
        // mockResponse is a valid mock with a writer
        when(mockResponse.getWriter()).thenReturn(printWriter);
        // ---------------------------------------------------------------
        // when / then
        // ---------------------------------------------------------------
        assertThrows(NullPointerException.class, () -> servletUnderTest.service(null, mockResponse));
    }

    @Test
    void service_nullResponseThrowsNPE() {
        // ---------------------------------------------------------------
        // given
        // ---------------------------------------------------------------
        // mockRequest is a valid mock
        when(mockRequest.getParameter(anyString())).thenReturn(null);
        // ---------------------------------------------------------------
        // when / then
        // ---------------------------------------------------------------
        assertThrows(NullPointerException.class, () -> servletUnderTest.service(mockRequest, null));
    }

    @Test
    void service_ioExceptionFromGetWriterPropagates() throws Exception {
        // ---------------------------------------------------------------
        // given
        // ---------------------------------------------------------------
        when(mockResponse.getWriter()).thenThrow(new IOException("cannot get writer"));
        // ---------------------------------------------------------------
        // when / then
        // ---------------------------------------------------------------
        IOException ex = assertThrows(IOException.class, () -> servletUnderTest.service(mockRequest, mockResponse));
        assertEquals("cannot get writer", ex.getMessage());
    }

    @Test
    void service_runtimeExceptionFromGetStatusManagerPropagates() throws Exception {
        // ---------------------------------------------------------------
        // given – a servlet whose getStatusManager throws
        // ---------------------------------------------------------------
        ViewStatusMessagesServletBase servlet = new ViewStatusMessagesServletBase() {

            @Override
            protected String getPageTitle(HttpServletRequest req, HttpServletResponse resp) {
                return "<title>Test</title>";
            }

            @Override
            protected StatusManager getStatusManager(HttpServletRequest req, HttpServletResponse resp) {
                throw new RuntimeException("boom in getStatusManager");
            }

            @Override
            public void printCSS(String localRef, PrintWriter output) {
                output.append("/* css */");
            }

            @Override
            public void printList(StringBuilder buf, StatusManager sm) {
                // not reached
            }
        };
        when(mockResponse.getWriter()).thenReturn(printWriter);
        when(mockRequest.getParameter(anyString())).thenReturn(null);
        // ---------------------------------------------------------------
        // when / then
        // ---------------------------------------------------------------
        RuntimeException ex = assertThrows(RuntimeException.class, () -> servlet.service(mockRequest, mockResponse));
        assertEquals("boom in getStatusManager", ex.getMessage());
    }

    @Test
    void service_runtimeExceptionFromPrintCSSPropagates() throws Exception {
        // ---------------------------------------------------------------
        // given – spy that throws from printCSS
        // ---------------------------------------------------------------
        ViewStatusMessagesServletBase spy = spy(servletUnderTest);
        doThrow(new RuntimeException("boom in printCSS")).when(spy).printCSS(anyString(), any(PrintWriter.class));
        when(mockRequest.getParameter(anyString())).thenReturn(null);
        // ---------------------------------------------------------------
        // when / then
        // ---------------------------------------------------------------
        RuntimeException ex = assertThrows(RuntimeException.class, () -> spy.service(mockRequest, mockResponse));
        assertEquals("boom in printCSS", ex.getMessage());
    }

    @Test
    void service_runtimeExceptionFromPrintListPropagates() throws Exception {
        // ---------------------------------------------------------------
        // given – spy that throws from printList
        // ---------------------------------------------------------------
        ViewStatusMessagesServletBase spy = spy(servletUnderTest);
        doThrow(new RuntimeException("boom in printList")).when(spy).printList(any(StringBuilder.class), any(StatusManager.class));
        when(mockRequest.getParameter(anyString())).thenReturn(null);
        // not really used
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(new ArrayList<>());
        // ---------------------------------------------------------------
        // when / then
        // ---------------------------------------------------------------
        RuntimeException ex = assertThrows(RuntimeException.class, () -> spy.service(mockRequest, mockResponse));
        assertEquals("boom in printList", ex.getMessage());
    }

    @Test
    void service_ioExceptionDuringFlushPropagates() throws Exception {
        // ---------------------------------------------------------------
        // given – a PrintWriter whose flush throws
        // ---------------------------------------------------------------
        PrintWriter faultyWriter = mock(PrintWriter.class);
        when(faultyWriter.append(anyString())).thenReturn(faultyWriter);
        doThrow(new IOException("flush failed")).when(faultyWriter).flush();
        when(mockResponse.getWriter()).thenReturn(faultyWriter);
        when(mockRequest.getParameter(anyString())).thenReturn(null);
        // ---------------------------------------------------------------
        // when / then
        // ---------------------------------------------------------------
        IOException ex = assertThrows(IOException.class, () -> servletUnderTest.service(mockRequest, mockResponse));
        assertEquals("flush failed", ex.getMessage());
    }

    @Test
    void service_ioExceptionDuringAppendPropagates() throws Exception {
        // ---------------------------------------------------------------
        // given – a PrintWriter whose append throws
        // ---------------------------------------------------------------
        PrintWriter faultyWriter = mock(PrintWriter.class);
        when(faultyWriter.append(anyString())).thenThrow(new IOException("append failed"));
        when(mockResponse.getWriter()).thenReturn(faultyWriter);
        when(mockRequest.getParameter(anyString())).thenReturn(null);
        // ---------------------------------------------------------------
        // when / then
        // ---------------------------------------------------------------
        IOException ex = assertThrows(IOException.class, () -> servletUnderTest.service(mockRequest, mockResponse));
        assertEquals("append failed", ex.getMessage());
    }

    /**
     * Helper used by some subclasses; not required for the current tests but
     * retained for completeness.
     */
    @SuppressWarnings("unused")
    private void printStatus(StringBuilder sb, Status status) {
        sb.append("<tr><td>").append(status.getMessage()).append("</td></tr>\r\n");
    }
}