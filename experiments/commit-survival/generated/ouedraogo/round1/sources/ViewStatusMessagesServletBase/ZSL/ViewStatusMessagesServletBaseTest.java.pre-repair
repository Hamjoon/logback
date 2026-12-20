package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.Transform;
import ch.qos.logback.core.util.CachingDateFormatter;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ViewStatusMessagesServletBase}.
 * <p>
 * The tests use lightweight concrete implementations of {@link StatusManager}
 * and {@link Status} that are defined as private static classes inside the test.
 * No external mocking framework is used – only real objects created with the
 * public constructors of the library.
 */
public class ViewStatusMessagesServletBaseTest {

    /** Simple {@link Status} implementation used by the tests. */
    private static class SimpleStatus implements Status {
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

        SimpleStatus(int level, Object origin, String message) {
            this(level, origin, message, null, System.currentTimeMillis());
        }

        @Override public int getLevel() { return level; }
        @Override public int getEffectiveLevel() { return level; }
        @Override public Object getOrigin() { return origin; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public long getTimestamp() { return timestamp; }

        // -----------------------------------------------------------------
        // The remaining methods are not needed for the current tests.
        // They are implemented with minimal stub behaviour.
        // -----------------------------------------------------------------
        @Override public int INFO() { return INFO; }
        @Override public int WARN() { return WARN; }
        @Override public int ERROR() { return ERROR; }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) { /* no‑op */ }
        @Override public boolean remove(Status child) { return false; }
        @Override public java.util.Iterator<Status> iterator() { return Collections.emptyIterator(); }
        @Override public Long getDate() { return null; }
    }

    /** Simple {@link StatusManager} implementation used by the tests. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> list = new ArrayList<>();
        private boolean cleared = false;

        @Override public void add(Status status) { list.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(list); }
        @Override public int getCount() { return list.size(); }
        @Override public boolean add(StatusListener listener) { return false; }
        @Override public void remove(StatusListener listener) { }
        @Override public void clear() { list.clear(); cleared = true; }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }

        /** Helper to check whether {@code clear()} was invoked. */
        boolean isCleared() { return cleared; }
    }

    /** Minimal {@link HttpServletRequest} stub. */
    private static class StubRequest implements HttpServletRequest {
        private final java.util.Map<String, String> parameters = new java.util.HashMap<>();

        void setParameter(String name, String value) {
            parameters.put(name, value);
        }

        @Override public String getParameter(String name) {
            return parameters.get(name);
        }

        // -----------------------------------------------------------------
        // All other methods return default / null values – they are not used
        // by the servlet under test.
        // -----------------------------------------------------------------
        @Override public String getAuthType() { return null; }
        @Override public jakarta.servlet.http.Cookie[] getCookies() { return new jakarta.servlet.http.Cookie[0]; }
        @Override public long getDateHeader(String name) { return 0; }
        @Override public String getHeader(String name) { return null; }
        @Override public java.util.Enumeration<String> getHeaders(String name) { return null; }
        @Override public java.util.Enumeration<String> getHeaderNames() { return null; }
        @Override public int getIntHeader(String name) { return 0; }
        @Override public String getMethod() { return "GET"; }
        @Override public String getPathInfo() { return null; }
        @Override public String getPathTranslated() { return null; }
        @Override public String getContextPath() { return "/test"; }
        @Override public String getQueryString() { return null; }
        @Override public String getRemoteUser() { return null; }
        @Override public boolean isUserInRole(String role) { return false; }
        @Override public java.security.Principal getUserPrincipal() { return null; }
        @Override public String getRequestedSessionId() { return null; }
        @Override public String getRequestURI() { return null; }
        @Override public StringBuffer getRequestURL() { return null; }
        @Override public String getServletPath() { return null; }
        @Override public jakarta.servlet.http.HttpSession getSession(boolean create) { return null; }
        @Override public jakarta.servlet.http.HttpSession getSession() { return null; }
        @Override public String changeSessionId() { return null; }
        @Override public boolean isRequestedSessionIdValid() { return false; }
        @Override public boolean isRequestedSessionIdFromCookie() { return false; }
        @Override public boolean isRequestedSessionIdFromURL() { return false; }
        @Override public boolean isRequestedSessionIdFromUrl() { return false; }
        @Override public boolean authenticate(HttpServletResponse response) { return false; }
        @Override public void login(String username, String password) { }
        @Override public void logout() { }
        @Override public java.util.Collection<jakarta.servlet.Part> getParts() { return null; }
        @Override public jakarta.servlet.Part getPart(String name) { return null; }
        @Override public <T extends jakarta.servlet.http.HttpUpgradeHandler> T upgrade(Class<T> handlerClass) { return null; }
        @Override public Object getAttribute(String name) { return null; }
        @Override public java.util.Enumeration<String> getAttributeNames() { return null; }
        @Override public String getCharacterEncoding() { return null; }
        @Override public void setCharacterEncoding(String env) { }
        @Override public int getContentLength() { return 0; }
        @Override public long getContentLengthLong() { return 0L; }
        @Override public String getContentType() { return null; }
        @Override public jakarta.servlet.ServletInputStream getInputStream() { return null; }
        @Override public String getParameterNames() { return null; }
        @Override public java.util.Enumeration<String> getParameterNamesEnum() { return null; }
        @Override public String[] getParameterValues(String name) { return null; }
        @Override public java.util.Map<String, String[]> getParameterMap() { return null; }
        @Override public String getProtocol() { return null; }
        @Override public String getScheme() { return null; }
        @Override public String getServerName() { return null; }
        @Override public int getServerPort() { return 0; }
        @Override public java.io.BufferedReader getReader() { return null; }
        @Override public String getRemoteAddr() { return null; }
        @Override public String getRemoteHost() { return null; }
        @Override public void setAttribute(String name, Object o) { }
        @Override public void removeAttribute(String name) { }
        @Override public java.util.Locale getLocale() { return null; }
        @Override public java.util.Enumeration<java.util.Locale> getLocales() { return null; }
        @Override public boolean isSecure() { return false; }
        @Override public jakarta.servlet.RequestDispatcher getRequestDispatcher(String path) { return null; }
        @Override public String getRealPath(String path) { return null; }
        @Override public int getRemotePort() { return 0; }
        @Override public String getLocalName() { return null; }
        @Override public String getLocalAddr() { return null; }
        @Override public int getLocalPort() { return 0; }
        @Override public jakarta.servlet.ServletContext getServletContext() { return null; }
        @Override public jakarta.servlet.AsyncContext startAsync() { return null; }
        @Override public jakarta.servlet.AsyncContext startAsync(javax.servlet.ServletRequest servletRequest, javax.servlet.ServletResponse servletResponse) { return null; }
        @Override public boolean isAsyncStarted() { return false; }
        @Override public boolean isAsyncSupported() { return false; }
        @Override public jakarta.servlet.AsyncContext getAsyncContext() { return null; }
        @Override public jakarta.servlet.DispatcherType getDispatcherType() { return null; }
    }

    /** Minimal {@link HttpServletResponse} stub that captures the writer output. */
    private static class StubResponse implements HttpServletResponse {
        private final StringWriter stringWriter = new StringWriter();
        private String contentType;

        @Override public PrintWriter getWriter() {
            return new PrintWriter(stringWriter);
        }

        String getOutput() {
            return stringWriter.toString();
        }

        @Override public void setContentType(String type) {
            this.contentType = type;
        }

        String getContentType() {
            return contentType;
        }

        // -----------------------------------------------------------------
        // All other methods are no‑ops or return null / defaults.
        // -----------------------------------------------------------------
        @Override public void addCookie(jakarta.servlet.http.Cookie cookie) { }
        @Override public boolean containsHeader(String name) { return false; }
        @Override public String encodeURL(String url) { return null; }
        @Override public String encodeRedirectURL(String url) { return null; }
        @Override public String encodeUrl(String url) { return null; }
        @Override public String encodeRedirectUrl(String url) { return null; }
        @Override public void sendError(int sc, String msg) { }
        @Override public void sendError(int sc) { }
        @Override public void sendRedirect(String location) { }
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
        @Override public String getCharacterEncoding() { return null; }
        @Override public String getContentType() { return contentType; }
        @Override public jakarta.servlet.ServletOutputStream getOutputStream() { return null; }
        @Override public void setCharacterEncoding(String charset) { }
        @Override public void setContentLength(int len) { }
        @Override public void setContentLengthLong(long len) { }
        @Override public void setBufferSize(int size) { }
        @Override public int getBufferSize() { return 0; }
        @Override public void flushBuffer() { }
        @Override public void resetBuffer() { }
        @Override public boolean isCommitted() { return false; }
        @Override public void reset() { }
        @Override public void setLocale(java.util.Locale loc) { }
        @Override public java.util.Locale getLocale() { return null; }
    }

    /** Concrete servlet used for the tests – supplies a status manager and page title. */
    private static class TestServlet extends ViewStatusMessagesServletBase {
        private final SimpleStatusManager manager;
        private final String pageTitle;

        TestServlet(SimpleStatusManager manager, String pageTitle) {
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

    private SimpleStatusManager manager;
    private TestServlet servlet;

    @Before
    public void setUp() {
        manager = new SimpleStatusManager();
        servlet = new TestServlet(manager, "<h1>Test Page</h1>");
    }

    @Test
    public void testPrintCSSContainsExpectedRules() throws IOException {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        servlet.printCSS("/myapp", pw);
        pw.flush();
        String css = sw.toString();

        // Verify a few distinctive fragments
        assertTrue(css.contains(".warn  { font-weight: bold; color: #FF6600;}"));
        assertTrue(css.contains(".error { font-weight: bold; color: #CC0000;}"));
        assertTrue(css.contains("tr.header { background: #596ED5;"));
        assertTrue(css.contains("td.exception { background: #A2AEE8;"));
        // The context path should be used only for the <STYLE> tag – we do not
        // embed it directly, but the method receives it, so just ensure no NPE.
        assertFalse(css.isEmpty());
    }

    @Test
    public void testStatusLevelAsString() {
        // INFO level
        SimpleStatus info = new SimpleStatus(Status.INFO, null, "info");
        assertEquals("INFO", servlet.statusLevelAsString(info));

        // WARN level
        SimpleStatus warn = new SimpleStatus(Status.WARN, null, "warn");
        assertEquals("<span class=\"warn\">WARN</span>", servlet.statusLevelAsString(warn));

        // ERROR level
        SimpleStatus error = new SimpleStatus(Status.ERROR, null, "error");
        assertEquals("<span class=\"error\">ERROR</span>", servlet.statusLevelAsString(error));
    }

    @Test
    public void testAbbreviatedOrigin() {
        // origin == null
        SimpleStatus s1 = new SimpleStatus(Status.INFO, null, "msg");
        assertNull(servlet.abbreviatedOrigin(s1));

        // origin with package (java.util.ArrayList)
        SimpleStatus s2 = new SimpleStatus(Status.INFO, new java.util.ArrayList<>(), "msg");
        assertEquals("ArrayList", servlet.abbreviatedOrigin(s2));

        // origin from inner class (no dot in class name)
        class LocalClass {}
        SimpleStatus s3 = new SimpleStatus(Status.INFO, new LocalClass(), "msg");
        // The class name will be something like "ViewStatusMessagesServletBaseTest$1LocalClass"
        String expected = LocalClass.class.getSimpleName();
        assertEquals(expected, servlet.abbreviatedOrigin(s3));
    }

    @Test
    public void testPrintHeader() {
        StringBuilder buf = new StringBuilder();
        servlet.printHeader(buf);
        String html = buf.toString();

        assertTrue(html.contains("<tr class=\"header\">"));
        assertTrue(html.contains("<th>Date </th>"));
        assertTrue(html.contains("<th>Level</th>"));
        assertTrue(html.contains("<th>Origin</th>"));
        assertTrue(html.contains("<th>Message</th>"));
    }

    @Test
    public void testPrintListGeneratesRowsAndAlternatingClasses() {
        // two statuses: first INFO, second WARN
        manager.add(new SimpleStatus(Status.INFO, new String("Origin1"), "First message"));
        manager.add(new SimpleStatus(Status.WARN, new Integer(10), "Second message"));

        StringBuilder buf = new StringBuilder();
        servlet.printList(buf, manager);
        String html = buf.toString();

        // Should contain a nested <table> and two <tr> rows with appropriate classes
        assertTrue(html.contains("<table>"));
        assertTrue(html.contains("class=\"odd\"")); // first row => odd (count starts at 1)
        assertTrue(html.contains("class=\"even\"")); // second row => even
        assertTrue(html.contains("First message"));
        assertTrue(html.contains("Second message"));
        // Level strings
        assertTrue(html.contains(">INFO<"));
        assertTrue(html.contains("<span class=\"warn\">WARN</span>"));
    }

    @Test
    public void testServiceWithoutClearParameter() throws ServletException, IOException {
        // Populate manager with a single status
        manager.add(new SimpleStatus(Status.ERROR, new java.util.Date(), "Something went wrong"));

        StubRequest request = new StubRequest(); // no parameters
        StubResponse response = new StubResponse();

        servlet.service(request, response);

        String out = response.getOutput();

        // Basic HTML structure
        assertTrue(out.contains("<html>"));
        assertTrue(out.contains("<head>"));
        assertTrue(out.contains("<body>"));
        // Page title
        assertTrue(out.contains("<h1>Test Page</h1>"));
        // Form with Clear button
        assertTrue(out.contains("<form method=\"POST\">"));
        assertTrue(out.contains("name=\"submit\""));
        assertTrue(out.contains("value=\"Clear\""));
        // The status we added must be rendered
        assertTrue(out.contains("Something went wrong"));
        // The cleared‑message must NOT be present
        assertFalse(out.contains("Cleared all status messages"));
    }

    @Test
    public void testServiceWithClearParameter() throws ServletException, IOException {
        // Pre‑populate manager with a dummy status
        manager.add(new SimpleStatus(Status.INFO, this, "old status"));

        StubRequest request = new StubRequest();
        request.setParameter("submit", "Clear"); // triggers clear logic
        StubResponse response = new StubResponse();

        servlet.service(request, response);

        String out = response.getOutput();

        // After clear, the manager should have been cleared and contain the
        // "Cleared all status messages" info status.
        assertTrue(manager.isCleared());
        List<Status> remaining = manager.getCopyOfStatusList();
        assertEquals(1, remaining.size());
        assertEquals("Cleared all status messages", remaining.get(0).getMessage());

        // The generated HTML must contain the new message
        assertTrue(out.contains("Cleared all status messages"));
        // The old message must NOT be present
        assertFalse(out.contains("old status"));
    }

    @Test
    public void testPrintThrowableEscapesStackTrace() {
        Exception ex = new IllegalArgumentException("bad argument <test>");
        SimpleStatus status = new SimpleStatus(Status.ERROR, this, "error with throwable", ex, System.currentTimeMillis());

        StringBuilder buf = new StringBuilder();
        // Directly invoke the private method via reflection
        try {
            java.lang.reflect.Method m = ViewStatusMessagesServletBase.class
                    .getDeclaredMethod("printThrowable", StringBuilder.class, Throwable.class);
            m.setAccessible(true);
            m.invoke(servlet, buf, ex);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }

        String html = buf.toString();

        // The stack trace should be inside a <pre> element and escaped
        assertTrue(html.contains("<pre>"));
        // The '<' character in the message must be escaped to "&lt;"
        assertTrue(html.contains("&lt;test&gt;"));
        // No raw '<' should appear inside the pre block (apart from HTML tags)
        assertFalse(html.contains("<test>"));
    }

    @Test
    public void testPrintStatusHandlesEvenOddAndDateFormatting() {
        // Use a known timestamp to verify date formatting
        long fixedTs = 1609459200000L; // 2021‑01‑01 00:00:00 UTC
        SimpleStatus status = new SimpleStatus(Status.INFO, this, "fixed time", null, fixedTs);

        // Prepare a StringBuilder and manually set count to 1 (odd)
        servlet.count = 1;
        StringBuilder buf = new StringBuilder();

        // Invoke the private printStatus method via reflection
        try {
            java.lang.reflect.Method m = ViewStatusMessagesServletBase.class
                    .getDeclaredMethod("printStatus", StringBuilder.class, Status.class);
            m.setAccessible(true);
            m.invoke(servlet, buf, status);
        } catch (Exception e) {
            fail("Reflection error: " + e);
        }

        String html = buf.toString();

        // Verify odd class
        assertTrue(html.contains("class=\"odd\""));
        // Verify date format (yyyy‑MM‑dd HH:mm:ss)
        assertTrue(html.contains("2021-01-01 00:00:00"));
        // Verify level string
        assertTrue(html.contains(">INFO<"));
        // Verify origin abbreviation (class name of the test)
        assertTrue(html.contains(this.getClass().getSimpleName()));
        // Verify message
        assertTrue(html.contains("fixed time"));
    }
}
