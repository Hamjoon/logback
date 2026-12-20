package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.Transform;
import ch.qos.logback.core.util.CachingDateFormatter;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.Test;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;

public class ViewStatusMessagesServletBaseTest {

    /* --------------------------------------------------------------
     * Helper concrete implementations of the library interfaces
     * -------------------------------------------------------------- */

    /** Minimal {@link Status} implementation used by the tests. */
    static class SimpleStatus implements Status {
        private final int level;
        private final Object origin;
        private final String message;
        private final Throwable throwable;
        private final long timestamp;

        SimpleStatus(int level, Object origin, String message, Throwable throwable, long timestamp) {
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

        // The remaining methods are not needed for the current tests.
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) { }
        @Override public boolean remove(Status child) { return false; }
        @Override public Iterator<Status> iterator() { return Collections.emptyIterator(); }
    }

    /** Minimal {@link StatusManager} implementation used by the tests. */
    static class SimpleStatusManager implements StatusManager {
        private final List<Status> list = new ArrayList<>();
        boolean cleared = false;

        @Override public void add(Status status) { list.add(status); }

        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(list); }

        @Override public int getCount() { return list.size(); }

        @Override public boolean add(StatusListener listener) { return false; }

        @Override public void remove(StatusListener listener) { }

        @Override public void clear() {
            cleared = true;
            list.clear();
        }

        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /** Very small stub of {@link HttpServletRequest} used by the tests. */
    static class StubHttpServletRequest implements HttpServletRequest {
        private final String method;
        private final String contextPath;
        private final String submitParam;

        StubHttpServletRequest(String method, String contextPath, String submitParam) {
            this.method = method;
            this.contextPath = contextPath;
            this.submitParam = submitParam;
        }

        @Override public String getMethod() { return method; }

        @Override public String getParameter(String name) {
            if (ViewStatusMessagesServletBase.SUBMIT.equals(name)) {
                return submitParam;
            }
            return null;
        }

        @Override public String getContextPath() { return contextPath; }

        // All other methods are not needed for the tests – they return default values.
        @Override public Object getAttribute(String name) { return null; }
        @Override public String getAuthType() { return null; }
        @Override public String getPathInfo() { return null; }
        @Override public String getPathTranslated() { return null; }
        @Override public String getQueryString() { return null; }
        @Override public String getRemoteUser() { return null; }
        @Override public java.security.Principal getUserPrincipal() { return null; }
        @Override public boolean isUserInRole(String role) { return false; }
        @Override public java.util.Enumeration<String> getAttributeNames() { return null; }
        @Override public String getCharacterEncoding() { return null; }
        @Override public void setCharacterEncoding(String env) throws java.io.UnsupportedEncodingException { }
        @Override public int getContentLength() { return 0; }
        @Override public long getContentLengthLong() { return 0L; }
        @Override public String getContentType() { return null; }
        @Override public javax.servlet.ServletInputStream getInputStream() throws IOException { return null; }
        @Override public String getParameterNames() { return null; }
        @Override public java.util.Enumeration<String> getParameterNamesEnum() { return null; }
        @Override public String[] getParameterValues(String name) { return null; }
        @Override public java.util.Map<String, String[]> getParameterMap() { return null; }
        @Override public String getProtocol() { return null; }
        @Override public String getScheme() { return null; }
        @Override public String getServerName() { return null; }
        @Override public int getServerPort() { return 0; }
        @Override public java.io.BufferedReader getReader() throws IOException { return null; }
        @Override public String getRemoteAddr() { return null; }
        @Override public String getRemoteHost() { return null; }
        @Override public void setAttribute(String name, Object o) { }
        @Override public void removeAttribute(String name) { }
        @Override public java.util.Locale getLocale() { return null; }
        @Override public java.util.Enumeration<java.util.Locale> getLocales() { return null; }
        @Override public boolean isSecure() { return false; }
        @Override public javax.servlet.RequestDispatcher getRequestDispatcher(String path) { return null; }
        @Override public String getRealPath(String path) { return null; }
        @Override public int getRemotePort() { return 0; }
        @Override public String getLocalName() { return null; }
        @Override public String getLocalAddr() { return null; }
        @Override public int getLocalPort() { return 0; }
        @Override public javax.servlet.ServletContext getServletContext() { return null; }
        @Override public javax.servlet.AsyncContext startAsync() throws IllegalStateException { return null; }
        @Override public javax.servlet.AsyncContext startAsync(javax.servlet.ServletRequest servletRequest, javax.servlet.ServletResponse servletResponse) throws IllegalStateException { return null; }
        @Override public boolean isAsyncStarted() { return false; }
        @Override public boolean isAsyncSupported() { return false; }
        @Override public javax.servlet.AsyncContext getAsyncContext() { return null; }
        @Override public javax.servlet.DispatcherType getDispatcherType() { return null; }
        @Override public String getServletPath() { return null; }
        @Override public String getRequestURI() { return null; }
        @Override public StringBuffer getRequestURL() { return null; }
        @Override public String getRequestedSessionId() { return null; }
        @Override public javax.servlet.http.HttpSession getSession(boolean create) { return null; }
        @Override public javax.servlet.http.HttpSession getSession() { return null; }
        @Override public boolean isRequestedSessionIdValid() { return false; }
        @Override public boolean isRequestedSessionIdFromCookie() { return false; }
        @Override public boolean isRequestedSessionIdFromURL() { return false; }
        @Override public boolean isRequestedSessionIdFromUrl() { return false; }
        @Override public boolean authenticate(HttpServletResponse response) throws IOException, ServletException { return false; }
        @Override public void login(String username, String password) throws ServletException { }
        @Override public void logout() throws ServletException { }
        @Override public java.util.Collection<javax.servlet.Part> getParts() throws IOException, ServletException { return null; }
        @Override public javax.servlet.Part getPart(String name) throws IOException, ServletException { return null; }
        @Override public <T extends javax.servlet.http.HttpUpgradeHandler> T upgrade(Class<T> httpUpgradeHandlerClass) throws IOException, ServletException { return null; }
    }

    /** Very small stub of {@link HttpServletResponse} used by the tests. */
    static class StubHttpServletResponse implements HttpServletResponse {
        private final StringWriter stringWriter = new StringWriter();
        private String contentType;

        PrintWriter getPrintWriter() { return new PrintWriter(stringWriter); }

        String getOutput() { return stringWriter.toString(); }

        @Override public void setContentType(String type) { this.contentType = type; }

        @Override public String getContentType() { return contentType; }

        @Override public PrintWriter getWriter() { return getPrintWriter(); }

        // All other methods are not needed for the tests – they are empty/no‑op.
        @Override public void addCookie(javax.servlet.http.Cookie cookie) { }
        @Override public boolean containsHeader(String name) { return false; }
        @Override public String encodeURL(String url) { return null; }
        @Override public String encodeRedirectURL(String url) { return null; }
        @Override public String encodeUrl(String url) { return null; }
        @Override public String encodeRedirectUrl(String url) { return null; }
        @Override public void sendError(int sc, String msg) throws IOException { }
        @Override public void sendError(int sc) throws IOException { }
        @Override public void sendRedirect(String location) throws IOException { }
        @Override public void setDateHeader(String name, long date) { }
        @Override public void addDateHeader(String name, long date) { }
        @Override public void setHeader(String name, String value) { }
        @Override public void addHeader(String name, String value) { }
        @Override public void setIntHeader(String name, int value) { }
        @Override public void addIntHeader(String name, int value) { }
        @Override public void setStatus(int sc) { }
        @Override public void setStatus(int sc, String sm) { }
        @Override public int getStatus() { return 0; }
        @Override public String getHeader(String name) { return null; }
        @Override public java.util.Collection<String> getHeaders(String name) { return null; }
        @Override public java.util.Collection<String> getHeaderNames() { return null; }
        @Override public void setCharacterEncoding(String charset) { }
        @Override public String getCharacterEncoding() { return null; }
        @Override public javax.servlet.ServletOutputStream getOutputStream() throws IOException { return null; }
        @Override public void setContentLength(int len) { }
        @Override public void setContentLengthLong(long len) { }
        @Override public void setBufferSize(int size) { }
        @Override public int getBufferSize() { return 0; }
        @Override public void flushBuffer() throws IOException { }
        @Override public void resetBuffer() { }
        @Override public boolean isCommitted() { return false; }
        @Override public void reset() { }
        @Override public void setLocale(java.util.Locale loc) { }
        @Override public java.util.Locale getLocale() { return null; }
    }

    /** Concrete subclass of the abstract servlet used for testing. */
    static class TestServlet extends ViewStatusMessagesServletBase {
        private final SimpleStatusManager manager;
        private final String pageTitle;

        TestServlet(SimpleStatusManager manager, String pageTitle) {
            this.manager = manager;
            this.pageTitle = pageTitle;
        }

        @Override protected StatusManager getStatusManager(HttpServletRequest req, HttpServletResponse resp) {
            return manager;
        }

        @Override protected String getPageTitle(HttpServletRequest req, HttpServletResponse resp) {
            return pageTitle;
        }

        // Expose protected helpers for direct testing
        String callStatusLevelAsString(Status s) { return statusLevelAsString(s); }
        String callAbbreviatedOrigin(Status s) { return abbreviatedOrigin(s); }
        String callPrintHeader() {
            StringBuilder sb = new StringBuilder();
            printHeader(sb);
            return sb.toString();
        }
        void callPrintList(StringBuilder sb, StatusManager sm) { printList(sb, sm); }
    }

    /* --------------------------------------------------------------
     * 1. Test printCSS – verify that all expected CSS lines appear
     * -------------------------------------------------------------- */
    @Test
    public void testPrintCSS() {
        SimpleStatusManager dummyMgr = new SimpleStatusManager();
        TestServlet servlet = new TestServlet(dummyMgr, "");

        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        servlet.printCSS("/app", pw);
        pw.flush();
        String out = sw.toString();

        // Check a few representative lines and the presence of platform line separators
        assertTrue(out.contains("<STYLE TYPE=\"text/css\">"));
        assertTrue(out.contains(".warn  { font-weight: bold; color: #FF6600;}"));
        assertTrue(out.contains(".error { font-weight: bold; color: #CC0000;}"));
        assertTrue(out.contains("tr.header { background: #596ED5; color: #FFF;"));
        assertTrue(out.contains("td.exception { background: #A2AEE8;"));
        assertTrue(out.contains(CoreConstants.LINE_SEPARATOR));
    }

    /* --------------------------------------------------------------
     * 2. Test statusLevelAsString for all defined levels and an unknown level
     * -------------------------------------------------------------- */
    @Test
    public void testStatusLevelAsString() {
        SimpleStatusManager dummyMgr = new SimpleStatusManager();
        TestServlet servlet = new TestServlet(dummyMgr, "");

        Status info = new SimpleStatus(Status.INFO, null, "msg", null, System.currentTimeMillis());
        Status warn = new SimpleStatus(Status.WARN, null, "msg", null, System.currentTimeMillis());
        Status error = new SimpleStatus(Status.ERROR, null, "msg", null, System.currentTimeMillis());
        Status unknown = new SimpleStatus(999, null, "msg", null, System.currentTimeMillis());

        assertEquals("INFO", servlet.callStatusLevelAsString(info));
        assertEquals("<span class=\"warn\">WARN</span>", servlet.callStatusLevelAsString(warn));
        assertEquals("<span class=\"error\">ERROR</span>", servlet.callStatusLevelAsString(error));
        assertNull(servlet.callStatusLevelAsString(unknown));
    }

    /* --------------------------------------------------------------
     * 3. Test abbreviatedOrigin – null origin, fully‑qualified name and simple name
     * -------------------------------------------------------------- */
    @Test
    public void testAbbreviatedOrigin() {
        SimpleStatusManager dummyMgr = new SimpleStatusManager();
        TestServlet servlet = new TestServlet(dummyMgr, "");

        // Null origin
        Status nullOrigin = new SimpleStatus(Status.INFO, null, "msg", null, System.currentTimeMillis());
        assertNull(servlet.callAbbreviatedOrigin(nullOrigin));

        // Fully qualified class name
        Object originObj = new java.util.ArrayList<>();
        Status fqOrigin = new SimpleStatus(Status.INFO, originObj, "msg", null, System.currentTimeMillis());
        String abbrev = servlet.callAbbreviatedOrigin(fqOrigin);
        assertEquals("ArrayList", abbrev);

        // Class without package (anonymous inner class)
        Object localObj = new Object() {
            @Override public String toString() { return "local"; }
        };
        Status simpleOrigin = new SimpleStatus(Status.INFO, localObj, "msg", null, System.currentTimeMillis());
        String simple = servlet.callAbbreviatedOrigin(simpleOrigin);
        // The class name will be something like ViewStatusMessagesServletBaseTest$1
        assertTrue(simple.startsWith("ViewStatusMessagesServletBaseTest$"));
    }

    /* --------------------------------------------------------------
     * 4. Test printHeader – ensure the header markup is produced exactly once
     * -------------------------------------------------------------- */
    @Test
    public void testPrintHeader() {
        SimpleStatusManager dummyMgr = new SimpleStatusManager();
        TestServlet servlet = new TestServlet(dummyMgr, "");

        String header = servlet.callPrintHeader();
        assertTrue(header.contains("<tr class=\"header\">"));
        assertTrue(header.contains("<th>Date </th>"));
        assertTrue(header.contains("<th>Level</th>"));
        assertTrue(header.contains("<th>Origin</th>"));
        assertTrue(header.contains("<th>Message</th>"));
    }

    /* --------------------------------------------------------------
     * 5. Test printList together with printStatus (including even/odd rows)
     * -------------------------------------------------------------- */
    @Test
    public void testPrintListAndPrintStatus() {
        SimpleStatusManager mgr = new SimpleStatusManager();

        long now = System.currentTimeMillis();
        Status s1 = new SimpleStatus(Status.INFO, new java.util.HashMap<>(), "first", null, now);
        Status s2 = new SimpleStatus(Status.WARN, new java.util.HashMap<>(), "second", null, now + 1);
        mgr.add(s1);
        mgr.add(s2);

        TestServlet servlet = new TestServlet(mgr, "");

        StringBuilder sb = new StringBuilder();
        servlet.callPrintList(sb, mgr);
        String out = sb.toString();

        // The output should contain two <tr> entries with classes odd/even
        assertTrue(out.contains("<tr class=\"odd\">"));
        assertTrue(out.contains("<tr class=\"even\">"));

        // Verify that level strings are correct
        assertTrue(out.contains(">INFO<"));
        assertTrue(out.contains("<span class=\"warn\">WARN</span>"));

        // Verify that the message text appears
        assertTrue(out.contains(">first<"));
        assertTrue(out.contains(">second<"));

        // Verify that date column is formatted according to the formatter pattern
        CachingDateFormatter sdf = new CachingDateFormatter("yyyy-MM-dd HH:mm:ss");
        String expectedDate = sdf.format(now);
        assertTrue(out.contains("<td class=\"date\">" + expectedDate + "</td>"));
    }

    /* --------------------------------------------------------------
     * 6. Test printThrowable – ensure stack‑trace is escaped correctly
     * -------------------------------------------------------------- */
    @Test
    public void testPrintThrowableEscaping() {
        SimpleStatusManager mgr = new SimpleStatusManager();
        Exception ex = new IllegalArgumentException("bad <value>");
        Status s = new SimpleStatus(Status.ERROR, this, "boom", ex, System.currentTimeMillis());
        mgr.add(s);

        TestServlet servlet = new TestServlet(mgr, "");

        StringBuilder sb = new StringBuilder();
        // Directly invoke the private printStatus via the public wrapper callPrintList
        servlet.callPrintList(sb, mgr);
        String out = sb.toString();

        // The exception block should be present
        assertTrue(out.contains("class=\"exception\""));

        // The raw '<' character in the message must be escaped as &lt;
        String escaped = Transform.escapeTags(ex.toString());
        assertTrue(out.contains(escaped));
    }

    /* --------------------------------------------------------------
     * 7. Test service() for a GET request – page structure and status rows
     * -------------------------------------------------------------- */
    @Test
    public void testServiceGET() throws ServletException, IOException {
        SimpleStatusManager mgr = new SimpleStatusManager();
        Status s = new SimpleStatus(Status.INFO, this, "hello", null, System.currentTimeMillis());
        mgr.add(s);

        TestServlet servlet = new TestServlet(mgr, "<h1>MyTitle</h1>");

        StubHttpServletRequest req = new StubHttpServletRequest("GET", "/myapp", null);
        StubHttpServletResponse resp = new StubHttpServletResponse();

        servlet.service(req, resp);

        String output = resp.getOutput();
        assertTrue(output.contains("<html>"));
        assertTrue(output.contains("<head>"));
        assertTrue(output.contains("<body>"));
        assertTrue(output.contains("<h1>MyTitle</h1>"));
        assertTrue(output.contains("<form method=\"POST\">"));
        assertTrue(output.contains("name=\"submit\""));
        assertTrue(output.contains("value=\"Clear\""));
        // The added status should appear inside the table
        assertTrue(output.contains(">hello<"));
        // No "Cleared all status messages" text should be present
        assertFalse(output.contains("Cleared all status messages"));
    }

    /* --------------------------------------------------------------
     * 8. Test service() for a POST request with the Clear action – manager is cleared
     * -------------------------------------------------------------- */
    @Test
    public void testServicePOSTClear() throws ServletException, IOException {
        SimpleStatusManager mgr = new SimpleStatusManager();
        // populate with a dummy status that should be removed
        mgr.add(new SimpleStatus(Status.INFO, this, "old", null, System.currentTimeMillis()));

        TestServlet servlet = new TestServlet(mgr, "");

        StubHttpServletRequest req = new StubHttpServletRequest("POST", "/myapp", ViewStatusMessagesServletBase.CLEAR);
        StubHttpServletResponse resp = new StubHttpServletResponse();

        servlet.service(req, resp);

        // After processing the POST Clear, the manager must have been cleared
        assertTrue(mgr.cleared);
        // The servlet added a new Info status announcing the clear operation
        List<Status> remaining = mgr.getCopyOfStatusList();
        assertEquals(1, remaining.size());
        assertTrue(remaining.get(0).getMessage().contains("Cleared all status messages"));
    }
}
