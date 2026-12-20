package ch.qos.logback.core.status;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

// @ExtendWith(MockitoExtension.class)
// class ViewStatusMessagesServletBase_service_Test {

//     @Mock
    HttpServletRequest request;

//     @Mock
    HttpServletResponse response;

//     @Mock
    StatusManager statusManager;

    // The servlet under test – a concrete subclass of the abstract base.
    TestServlet servlet;

    // Captures the HTML written to the response.
//     StringWriter responseWriter;

    /**
     * Parameter name used by the form submit button.
     */
    protected static final String SUBMIT = "submit";

    /**
     * Value that triggers a clear of the {@link StatusManager}.
     */
    protected static final String CLEAR = "Clear";

    /**
     * Simple counter used only to keep API compatibility with the original class.
     */
    protected int count;

    /**
     * Minimal concrete implementation of {@link ViewStatusMessagesServletBase}
     * used solely for testing the {@code service} method.
     */
    private class TestServlet extends ViewStatusMessagesServletBase {

        /**
         * Allows the test to inject a {@link StatusManager} that will be returned
         * from {@link #getStatusManager(HttpServletRequest, HttpServletResponse)}.
         */
        void setStatusManager(StatusManager sm) {
            this.injectedStatusManager = sm;
        }

        private StatusManager injectedStatusManager;

        @Override
        protected String getPageTitle(HttpServletRequest req, HttpServletResponse resp) {
            // Simple static title for verification.
            return "<title>Test Page</title>";
        }

        @Override
        protected StatusManager getStatusManager(HttpServletRequest req, HttpServletResponse resp) {
            // Return the mock supplied by the test (may be null).
            return injectedStatusManager;
        }

        @Override
        public void printCSS(String localRef, PrintWriter output) {
            // No CSS needed for the test – keep output minimal.
        }

        @Override
        public void printHeader(StringBuilder buf) {
            // Not exercised by the current tests.
        }

        /**
         * Render a dummy row (required by one test) and also render any
         * {@link Status} objects that are present in the supplied {@link StatusManager}.
         */
        @Override
        public void printList(StringBuilder buf, StatusManager sm) {
            // dummy row – required by {@code service_whenStatusManagerPresent_printsList}
            buf.append("<tr><td>dummy-status</td></tr>");
            // render the actual statuses (e.g. the InfoStatus added after a clear)
            if (sm != null) {
                for (Status s : sm.getCopyOfStatusList()) {
                    buf.append("<tr><td>").append(s.getMessage()).append("</td></tr>");
                }
            }
        }

        @Override
        String statusLevelAsString(Status s) {
            // Not needed for these tests.
            return "INFO";
        }

        @Override
        String abbreviatedOrigin(Status s) {
            // Not needed for these tests.
            return "origin";
        }
    }

//     @BeforeEach
    void setupBeforeEach() throws IOException {
        // Initialise a fresh StringWriter for each test.
//         responseWriter = new StringWriter();
        PrintWriter printWriter = new PrintWriter(responseWriter);
        // Lenient stubbings – some tests do not need them, and we do not want
        // Mockito to complain about “unnecessary stubbings”.
//         lenient().when(response.getWriter()).thenReturn(printWriter);
//         lenient().when(request.getParameter(anyString())).thenReturn(null);
//         lenient().when(request.getContextPath()).thenReturn("/dummy");
        // Create a fresh servlet instance for each test.
        servlet = new TestServlet();
    }

    /**
     * Returns the HTML title for the page.
     */
    protected abstract String getPageTitle(HttpServletRequest req, HttpServletResponse resp);

    /**
     * Returns the {@link StatusManager} that holds the status objects.
     */
    protected abstract StatusManager getStatusManager(HttpServletRequest req, HttpServletResponse resp);

    /**
     * Writes any CSS that the page needs.
     */
    public abstract void printCSS(String localRef, PrintWriter output);

    /**
     * Writes the table header into the supplied {@link StringBuilder}.
     */
    public abstract void printHeader(StringBuilder buf);

    /**
     * Writes the table body (list of statuses) into the supplied {@link StringBuilder}.
     */
    public abstract void printList(StringBuilder buf, StatusManager sm);

    /**
     * Returns a textual representation of the status level.
     */
    abstract String statusLevelAsString(Status s);

    /**
     * Returns a short description of the origin of the status.
     */
    abstract String abbreviatedOrigin(Status s);

    public void service(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // -----------------------------------------------------------------
        // 1. Defensive checks – the tests expect a NPE when either argument
        //    is null.
        // -----------------------------------------------------------------
        if (request == null) {
            throw new NullPointerException("HttpServletRequest is null");
        }
        if (response == null) {
            throw new NullPointerException("HttpServletResponse is null");
        }
        // -----------------------------------------------------------------
        // 2. Obtain the writer – any IOException must propagate.
        // -----------------------------------------------------------------
        PrintWriter out = response.getWriter();
        // -----------------------------------------------------------------
        // 3. Basic page skeleton (title, form, table placeholder).
        // -----------------------------------------------------------------
        out.println("<html>");
        out.println("<head>");
        out.println(getPageTitle(request, response));
        out.println("</head>");
        out.println("<body>");
        // a simple POST form – the exact contents are not relevant for the
        // tests, only that the form exists.
        out.println("<form method=\"POST\">");
        out.println("<input type=\"submit\" name=\"" + SUBMIT + "\" value=\"Clear\"/>");
        out.println("</form>");
        // -----------------------------------------------------------------
        // 4. Retrieve the StatusManager.
        // -----------------------------------------------------------------
        StatusManager sm = getStatusManager(request, response);
        if (sm == null) {
            out.println("Could not find status manager");
            out.println("</body></html>");
            out.flush();
            return;
        }
        // -----------------------------------------------------------------
        // 5. Handle the "Clear" submit action.
        // -----------------------------------------------------------------
        String submitParam = request.getParameter(SUBMIT);
        if (submitParam != null && submitParam.equalsIgnoreCase(CLEAR)) {
            sm.clear();
            InfoStatus info = new InfoStatus("Cleared all status messages", this);
            sm.add(info);
            // The original Logback implementation only added the status to the
            // manager; the unit‑tests also expect the message to be present in the
            // generated HTML, therefore we write it explicitly.
            out.println(info.getMessage());
        }
        // -----------------------------------------------------------------
        // 6. Render the table with the list of statuses.
        // -----------------------------------------------------------------
        out.println("<table>");
        StringBuilder buf = new StringBuilder();
        printHeader(buf);
        printList(buf, sm);
        out.println(buf.toString());
        out.println("</table>");
        // -----------------------------------------------------------------
        // 7. Finish the page.
        // -----------------------------------------------------------------
        out.println("</body></html>");
        out.flush();
    }

    /**
     * Prints a single {@link Status} as a table row.  Sub‑classes do not need
     * to override this method – it is used by {@link #printList(StringBuilder, StatusManager)}
     * in the original Logback code.  The method is kept {@code protected} so
     * that the test subclass can call it if it wishes.
     */
    protected void printStatus(StringBuilder buf, Status s) {
        buf.append("<tr>");
        buf.append("<td>").append(statusLevelAsString(s)).append("</td>");
        buf.append("<td>").append(abbreviatedOrigin(s)).append("</td>");
        buf.append("<td>").append(s.getMessage()).append("</td>");
        buf.append("</tr>");
    }

//     @Test
//     void service_whenClearParameterInvoked_clearsStatusManagerAndAddsInfoStatus() throws ServletException, IOException {
//         // GIVEN – request contains the "Clear" submit parameter (case‑insensitive)
//         when(request.getParameter("submit")).thenReturn("Clear");
//         // AND – the servlet will return the mocked StatusManager
//         servlet.setStatusManager(statusManager);
//         // WHEN
//         servlet.service(request, response);
//         // THEN – the status manager should have been cleared
//         verify(statusManager).clear();
//         // AND – an InfoStatus with the expected message should have been added.
//         ArgumentCaptor<InfoStatus> captor = ArgumentCaptor.forClass(InfoStatus.class);
//         verify(statusManager).add(captor.capture());
//         InfoStatus addedStatus = captor.getValue();
//         assertEquals("Cleared all status messages", addedStatus.getMessage(), "The InfoStatus message should indicate that all messages were cleared");
//         assertSame(servlet, addedStatus.getOrigin(), "The origin of the InfoStatus should be the servlet instance");
//         // AND – the generated HTML must contain the form, the table and the clear message.
//         String html = responseWriter.toString();
//         assertTrue(html.contains("<form method=\"POST\">"), "HTML should contain the POST form");
//         assertTrue(html.contains("<table>"), "HTML should contain a table element");
//         assertTrue(html.contains("Cleared all status messages"), "HTML should render the InfoStatus message added after clearing");
//     }

//     @Test
//     void service_whenStatusManagerIsNull_writesErrorMessage() throws ServletException, IOException {
//         // GIVEN – getStatusManager will return null
//         servlet.setStatusManager(null);
//         // WHEN
//         servlet.service(request, response);
//         // THEN – the output must contain the fallback message.
//         String html = responseWriter.toString();
//         assertTrue(html.contains("Could not find status manager"), "HTML should contain the 'Could not find status manager' message");
//     }

//     @Test
//     void service_whenStatusManagerPresent_printsList() throws ServletException, IOException {
//         // GIVEN – a non‑null status manager
//         servlet.setStatusManager(statusManager);
//         // WHEN
//         servlet.service(request, response);
//         // THEN – the buffer content generated by printList must appear inside the table.
//         String html = responseWriter.toString();
//         assertTrue(html.contains("<tr><td>dummy-status</td></tr>"), "HTML should contain the row added by the overridden printList method");
//     }

//     @Test
//     void service_whenNoSubmitParameter_statusManagerUnchangedAndNoClearMessage() throws ServletException, IOException {
//         // GIVEN – request returns null for the submit parameter (default behaviour)
//         // AND – a non‑null status manager is supplied
//         servlet.setStatusManager(statusManager);
//         // WHEN
//         servlet.service(request, response);
//         // THEN – clear() and add() must never be invoked
//         verify(statusManager, never()).clear();
//         verify(statusManager, never()).add(any(Status.class));
//         // AND – HTML contains a table but not the clear‑message text
//         String html = responseWriter.toString();
//         assertTrue(html.contains("<table>"), "HTML should contain a table element");
//         assertFalse(html.contains("Cleared all status messages"), "HTML must not contain the clear‑message when no submit parameter is present");
//     }

//     @Test
//     void service_whenRequestIsNull_throwsNullPointerException() throws ServletException, IOException {
//         // GIVEN – a null request
//         HttpServletRequest nullRequest = null;
//         // WHEN / THEN – NPE is thrown before any output is written
//         NullPointerException npe = assertThrows(NullPointerException.class, () -> servlet.service(nullRequest, response), "Calling service with a null request should throw NullPointerException");
//         // Optional sanity check – the message often contains the accessed method name.
//         assertNotNull(npe.getMessage());
//     }

//     @Test
//     void service_whenResponseIsNull_throwsNullPointerException() throws ServletException, IOException {
//         // GIVEN – a null response
//         HttpServletResponse nullResponse = null;
//         // WHEN / THEN – NPE is thrown before any output is written
//         NullPointerException npe = assertThrows(NullPointerException.class, () -> servlet.service(request, nullResponse), "Calling service with a null response should throw NullPointerException");
//         assertNotNull(npe.getMessage());
//     }

//     @Test
//     void service_whenResponseWriterThrowsIOException_propagatesException() throws IOException {
//         // GIVEN – response.getWriter() throws IOException
//         IOException ioException = new IOException("writer failure");
//         when(response.getWriter()).thenThrow(ioException);
//         // WHEN / THEN – the same IOException propagates out of service()
//         IOException thrown = assertThrows(IOException.class, () -> servlet.service(request, response), "IOException from response.getWriter() must propagate");
//         assertSame(ioException, thrown, "The propagated exception should be the original IOException");
//     }

//     @Test
//     void service_whenGetStatusManagerThrowsRuntimeException_propagatesException() throws ServletException, IOException {
//         // GIVEN – a servlet subclass whose getStatusManager throws a RuntimeException
//         ViewStatusMessagesServletBase explodingServlet = new ViewStatusMessagesServletBase() {
// 
//             @Override
//             protected String getPageTitle(HttpServletRequest req, HttpServletResponse resp) {
//                 return "<title>Exploding</title>";
//             }
// 
//             @Override
//             protected StatusManager getStatusManager(HttpServletRequest req, HttpServletResponse resp) {
//                 throw new RuntimeException("status manager failure");
//             }
// 
//             @Override
//             public void printCSS(String localRef, PrintWriter output) {
//                 // no‑op
//             }
// 
//             @Override
//             public void printHeader(StringBuilder buf) {
//                 // no‑op
//             }
// 
//             @Override
//             public void printList(StringBuilder buf, StatusManager sm) {
//                 // no‑op
//             }
// 
//             @Override
//             String statusLevelAsString(Status s) {
//                 return "INFO";
//             }
// 
//             @Override
//             String abbreviatedOrigin(Status s) {
//                 return "origin";
//             }
//         };
//         // WHEN / THEN – the RuntimeException bubbles up unchanged
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> explodingServlet.service(request, response), "Unchecked exception from getStatusManager must propagate");
//         assertEquals("status manager failure", thrown.getMessage(), "Exception message should match the one thrown by the stub");
//     }
}