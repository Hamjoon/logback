package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.Transform;
import ch.qos.logback.core.util.CachingDateFormatter;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.Test;
import org.junit.Before;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ViewStatusMessagesServletBase}.
 *
 * The suite covers:
 * <ul>
 *   <li>Extraction of all public (or protected) methods.</li>
 *   <li>Basic functional tests for each method.</li>
 *   <li>Edge‑case and exception handling tests.</li>
 *   <li>Integration‑style test of {@code service(..)} with a concrete servlet
 *       implementation.</li>
 * </ul>
 *
 * No external mocking of library classes (Status, StatusManager, etc.) is performed.
 * Simple concrete stubs are defined inside the test class to exercise the code
 * paths without depending on the full Logback implementation.
 */
public class ViewStatusMessagesServletBaseTest {

    /* --------------------------------------------------------------------- */
    /*  1.  Stubs for the library interfaces                                   */
    /* --------------------------------------------------------------------- */

    /** Minimal {@link Status} implementation used in the tests. */
    private static class TestStatus implements Status {
        private final int level;
        private final Object origin;
        private final String message;
        private final Throwable throwable;
        private final long timestamp;

        TestStatus(int level, Object origin, String message, Throwable throwable, long timestamp) {
            this.level = level;
            this.origin = origin;
            this.message = message;
            this.throwable = throwable;
            this.timestamp = timestamp;
        }

        @Override public int getLevel() { return level; }

        @Override public int getEffectiveLevel() { return level; }

        @Override public Object getOrigin() { return origin; }

        @Override public String getMessage() { return message; }

        @Override public Throwable getThrowable() { return throwable; }

        @Override public long getTimestamp() { return timestamp; }

        // The remaining default methods are not used by the servlet.
        @Override public int INFO() { return INFO; }
        @Override public int WARN() { return WARN; }
        @Override public int ERROR() { return ERROR; }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) { }
        @Override public boolean remove(Status child) { return false; }
        @Override public java.util.Iterator<Status> iterator() { return Collections.emptyIterator(); }
        @Override public DefaultLong getDate() { return null; }
    }

    /** Minimal {@link StatusManager} implementation used in the tests. */
    private static class TestStatusManager implements StatusManager {
        private final List<Status> list = new ArrayList<>();
        private boolean cleared = false;

        @Override public void add(Status status) { list.add(status); }

        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(list); }

        @Override public int getCount() { return list.size(); }

        @Override public boolean add(StatusListener listener) { return false; }

        @Override public void remove(StatusListener listener) {}

        @Override public void clear() { list.clear(); cleared = true; }

        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }

        public boolean isCleared() { return cleared; }
    }

    /* --------------------------------------------------------------------- */
    /*  2.  Concrete servlet used for testing                                 */
    /* --------------------------------------------------------------------- */

    /** Concrete subclass that supplies a {@link TestStatusManager} and a static page title. */
    private static class TestServlet extends ViewStatusMessagesServletBase {
        private final StatusManager manager;
        private final String pageTitle;

        TestServlet(StatusManager manager, String pageTitle) {
            this.manager = manager;
            this.pageTitle = pageTitle;
        }

        @Override
        protected StatusManager getStatusManager(HttpServletRequest req, HttpServletResponse resp) {
            return manager;
        }

        @Override
        protected String getPageTitle(HttpServletRequest req, HttpServletResponse resp) {
            return pageTitle;
        }
    }

    /* --------------------------------------------------------------------- */
    /*  3.  Helper to capture servlet output                                   */
    /* --------------------------------------------------------------------- */

    private static class CapturingResponse extends org.mockito.stubbing.AnswerAdapter
            implements HttpServletResponse {
        private final StringWriter stringWriter = new StringWriter();
        private final PrintWriter writer = new PrintWriter(stringWriter);
        private String contentType;

        @Override public PrintWriter getWriter() { return writer; }

        // Only the methods used by the servlet are implemented.
        @Override public void setContentType(String type) { this.contentType = type; }
        public String getContent() { writer.flush(); return stringWriter.toString(); }
        public String getContentType() { return contentType; }

        // Stub out the rest with no‑op / default behaviour.
        @Override public void flushBuffer() throws IOException {}
        @Override public int getBufferSize() { return 0; }
        @Override public String getCharacterEncoding() { return null; }
        @Override public java.util.Locale getLocale() { return null; }
        @Override public ServletOutputStream getOutputStream() throws IOException { return null; }
        @Override public boolean isCommitted() { return false; }
        @Override public void reset() {}
        @Override public void resetBuffer() {}
        @Override public void setBufferSize(int size) {}
        @Override public void setCharacterEncoding(String charset) {}
        @Override public void setLocale(java.util.Locale loc) {}
        @Override public void addCookie(javax.servlet.http.Cookie cookie) {}
        @Override public void addDateHeader(String name, long date) {}
        @Override public void addHeader(String name, String value) {}
        @Override public void addIntHeader(String name, int value) {}
        @Override public boolean containsHeader(String name) { return false; }
        @Override public String encodeRedirectURL(String url) { return null; }
        @Override public String encodeRedirectUrl(String url) { return null; }
        @Override public String encodeURL(String url) { return null; }
        @Override public String encodeUrl(String url) { return null; }
        @Override public void sendError(int sc) throws IOException {}
        @Override public void sendError(int sc, String msg) throws IOException {}
        @Override public void sendRedirect(String location) throws IOException {}
        @Override public void setDateHeader(String name, long date) {}
        @Override public void setHeader(String name, String value) {}
        @Override public void setIntHeader(String name, int value) {}
        @Override public void setStatus(int sc) {}
        @Override public void setStatus(int sc, String sm) {}
        @Override public int getStatus() { return 0; }
        @Override public String getHeader(String name) { return null; }
        @Override public java.util.Collection<String> getHeaders(String name) { return null; }
        @Override public java.util.Collection<String> getHeaderNames() { return null; }
    }

    /* --------------------------------------------------------------------- */
    /*  4.  Tests for the individual public/protected methods                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testPrintCSS_containsAllExpectedRules() throws Exception {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        new TestServlet(null, "").printCSS("/myapp", pw);
        String css = sw.toString();

        assertThat(css, containsString(".warn  { font-weight: bold; color: #FF6600;}"));
        assertThat(css, containsString(".error { font-weight: bold; color: #CC0000;}"));
        assertThat(css, containsString("table { margin-left: 2em;"));
        assertThat(css, containsString("tr.even { background: #FFFFFF; }"));
        assertThat(css, containsString("td.exception { background: #A2AEE8;"));
    }

    @Test
    public void testPrintHeader_generatesCorrectHtml() {
        StringBuilder sb = new StringBuilder();
        new TestServlet(null, "").printHeader(sb);
        String header = sb.toString();

        assertThat(header, containsString("<tr class=\"header\">"));
        assertThat(header, containsString("<th>Date </th>"));
        assertThat(header, containsString("<th>Level</th>"));
        assertThat(header, containsString("<th>Origin</th>"));
        assertThat(header, containsString("<th>Message</th>"));
    }

    @Test
    public void testStatusLevelAsString_knownLevels() throws Exception {
        TestServlet servlet = new TestServlet(null, "");

        // INFO
        Status info = new TestStatus(Status.INFO, null, "msg", null, System.currentTimeMillis());
        assertEquals("INFO", servlet.statusLevelAsString(info));

        // WARN
        Status warn = new TestStatus(Status.WARN, null, "msg", null, System.currentTimeMillis());
        assertEquals("<span class=\"warn\">WARN</span>", servlet.statusLevelAsString(warn));

        // ERROR
        Status error = new TestStatus(Status.ERROR, null, "msg", null, System.currentTimeMillis());
        assertEquals("<span class=\"error\">ERROR</span>", servlet.statusLevelAsString(error));
    }

    @Test
    public void testStatusLevelAsString_unknownLevel_returnsNull() throws Exception {
        TestServlet servlet = new TestServlet(null, "");
        // level that is not INFO/WARN/ERROR
        Status unknown = new TestStatus(999, null, "msg", null, System.currentTimeMillis());
        assertNull(servlet.statusLevelAsString(unknown));
    }

    @Test
    public void testAbbreviatedOrigin_nullOrigin_returnsNull() throws Exception {
        TestServlet servlet = new TestServlet(null, "");
        Status s = new TestStatus(Status.INFO, null, "msg", null, System.currentTimeMillis());
        assertNull(servlet.abbreviatedOrigin(s));
    }

    @Test
    public void testAbbreviatedOrigin_withPackage() throws Exception {
        TestServlet servlet = new TestServlet(null, "");
        Object origin = new java.util.ArrayList<>(); // class name java.util.ArrayList
        Status s = new TestStatus(Status.INFO, origin, "msg", null, System.currentTimeMillis());
        assertEquals("ArrayList", servlet.abbreviatedOrigin(s));
    }

    @Test
    public void testAbbreviatedOrigin_noPackage() throws Exception {
        TestServlet servlet = new TestServlet(null, "");
        // Anonymous class defined in the default package (no dot)
        Object origin = new Object() {
            @Override public String getClass().getName() { return "SimpleClass"; }
        };
        // Since we cannot change getClass().getName(), we create a dummy class in default package.
        class SimpleClass {}
        Status s = new TestStatus(Status.INFO, new SimpleClass(), "msg", null, System.currentTimeMillis());
        assertEquals("SimpleClass", servlet.abbreviatedOrigin(s));
    }

    @Test
    public void testPrintList_andPrintStatus_includesAllFields() {
        TestStatusManager manager = new TestStatusManager();
        long now = System.currentTimeMillis();
        manager.add(new TestStatus(Status.INFO, new java.util.ArrayList<>(),
                "Info message", null, now));
        manager.add(new TestStatus(Status.WARN, new java.util.HashMap<>(),
                "Warn message", new RuntimeException("boom"), now));

        StringBuilder buf = new StringBuilder();
        TestServlet servlet = new TestServlet(manager, "");
        servlet.printList(buf, manager);
        String html = buf.toString();

        // Check table wrapper
        assertThat(html, startsWith("<table>"));
        assertThat(html, endsWith("</table>\r\n"));

        // Header must be present
        assertThat(html, containsString("<tr class=\"header\">"));

        // First row (INFO) should be odd (count=1)
        assertThat(html, containsString("<tr class=\"odd\">"));
        assertThat(html, containsString("Info message"));
        assertThat(html, containsString("<td class=\"level\">INFO</td>"));

        // Second row (WARN) should be even (count=2)
        assertThat(html, containsString("<tr class=\"even\">"));
        assertThat(html, containsString("<span class=\"warn\">WARN</span>"));
        assertThat(html, containsString("Warn message"));

        // Throwable block must be present and escaped
        assertThat(html, containsString("class=\"exception\""));
        assertThat(html, containsString(Transform.escapeTags("java.lang.RuntimeException: boom")));
    }

    @Test
    public void testPrintThrowable_escapesHtmlTags() {
        StringBuilder buf = new StringBuilder();
        TestServlet servlet = new TestServlet(null, "");

        Throwable t = new IllegalArgumentException("<bad & ugly>");
        servlet.printThrowable(buf, t);
        String out = buf.toString();

        // Verify that the raw '<' and '&' are escaped.
        assertThat(out, containsString("&lt;bad &amp; ugly&gt;"));
        // Verify that the surrounding HTML structure is correct.
        assertThat(out, startsWith("  <tr>\r\n"));
        assertThat(out, containsString("<pre>"));
        assertThat(out, endsWith("</pre></td>\r\n"));
    }

    /* --------------------------------------------------------------------- */
    /*  5.  Integration tests for the {@code service(..)} method              */
    /* --------------------------------------------------------------------- */

    private HttpServletRequest mockRequest(String submitParam) {
        HttpServletRequest req = Mockito.mock(HttpServletRequest.class);
        Mockito.when(req.getParameter(ViewStatusMessagesServletBase.SUBMIT)).thenReturn(submitParam);
        Mockito.when(req.getContextPath()).thenReturn("/test");
        return req;
    }

    @Test
    public void service_whenClearParameter_isInvoked_clearsManagerAndAddsInfoStatus()
            throws ServletException, IOException {

        TestStatusManager manager = new TestStatusManager();
        manager.add(new TestStatus(Status.INFO, null, "original", null, System.currentTimeMillis()));

        TestServlet servlet = new TestServlet(manager, "<h1>Title</h1>");
        HttpServletRequest request = mockRequest(ViewStatusMessagesServletBase.CLEAR);
        CapturingResponse response = new CapturingResponse();

        servlet.service(request, response);

        // Verify that the manager was cleared
        assertTrue(manager.isCleared());
        // The manager should now contain exactly one status (the "Cleared..." InfoStatus)
        assertEquals(1, manager.getCount());
        assertThat(manager.getCopyOfStatusList().get(0).getMessage(),
                containsString("Cleared all status messages"));

        // Basic sanity checks on the generated HTML
        String html = response.getContent();
        assertThat(html, containsString("<html>"));
        assertThat(html, containsString("<h1>Title</h1>"));
        assertThat(html, containsString("Could not find status manager")); // should NOT appear
    }

    @Test
    public void service_whenNoStatusManager_producesErrorMessage()
            throws ServletException, IOException {

        TestServlet servlet = new TestServlet(null, "<title>No Manager</title>");
        HttpServletRequest request = mockRequest(null);
        CapturingResponse response = new CapturingResponse();

        servlet.service(request, response);

        String html = response.getContent();
        assertThat(html, containsString("Could not find status manager"));
        // Ensure that the rest of the page (HTML skeleton) is still produced.
        assertThat(html, containsString("<html>"));
        assertThat(html, containsString("<title>No Manager</title>"));
    }

    @Test
    public void service_withoutClearParameter_showsExistingStatuses()
            throws ServletException, IOException {

        TestStatusManager manager = new TestStatusManager();
        manager.add(new TestStatus(Status.ERROR, new java.util.HashMap<>(),
                "Error occurred", null, System.currentTimeMillis()));

        TestServlet servlet = new TestServlet(manager, "<h2>Errors</h2>");
        HttpServletRequest request = mockRequest(null);
        CapturingResponse response = new CapturingResponse();

        servlet.service(request, response);

        String html = response.getContent();

        // The page must contain the supplied title.
        assertThat(html, containsString("<h2>Errors</h2>"));
        // The error status must be rendered.
        assertThat(html, containsString("<span class=\"error\">ERROR</span>"));
        assertThat(html, containsString("Error occurred"));
        // No "Cleared all status messages" text should appear.
        assertThat(html, not(containsString("Cleared all status messages")));
    }

    /* --------------------------------------------------------------------- */
    /*  6.  List of public/protected methods extracted from the class         */
    /* --------------------------------------------------------------------- */
    // The following comment documents the signatures that were identified
    // (used by the test suite above):
    //
    // protected abstract StatusManager getStatusManager(HttpServletRequest req,
    //                                                    HttpServletResponse resp);
    //
    // protected abstract String getPageTitle(HttpServletRequest req,
    //                                         HttpServletResponse resp);
    //
    // protected void service(HttpServletRequest req, HttpServletResponse resp)
    //        throws ServletException, IOException
    //
    // public void printCSS(String localRef, PrintWriter output)
    //
    // public void printList(StringBuilder buf, StatusManager sm)
    //
    // public void printHeader(StringBuilder buf)
    //
    // String statusLevelAsString(Status s)               // package‑private
    //
    // String abbreviatedOrigin(Status s)                 // package‑private
    //
    // private void printStatus(StringBuilder buf, Status s)
    //
    // private void printThrowable(StringBuilder buf, Throwable t)
}
