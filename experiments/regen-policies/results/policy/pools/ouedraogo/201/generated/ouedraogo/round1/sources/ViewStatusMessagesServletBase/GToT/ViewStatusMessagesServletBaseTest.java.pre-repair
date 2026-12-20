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

public class ViewStatusMessagesServletBaseTest {

    /*** --------------------------------------------------------------------
     *  Helper concrete implementations used throughout the tests
     *  ----------------------------------------------------------------- */
    /** Minimal {@link Status} implementation that lets us control every
     *  property needed for the tests. */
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

        // ---- Unused methods for the purpose of these tests -----------------
        @Override public int INFO() { return INFO; }
        @Override public int WARN() { return WARN; }
        @Override public int ERROR() { return ERROR; }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) {}
        @Override public boolean remove(Status child) { return false; }
        @Override public java.util.Iterator<Status> iterator() { return Collections.emptyIterator(); }
        @Override public Long getDate() { return timestamp; }
    }

    /** Minimal {@link StatusManager} implementation that records calls
     *  made by the servlet. */
    private static class TestStatusManager implements StatusManager {
        final List<Status> stored = new ArrayList<>();
        boolean clearCalled = false;

        @Override public void add(Status status) { stored.add(status); }

        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(stored); }

        @Override public int getCount() { return stored.size(); }

        @Override public boolean add(StatusListener listener) { return false; }

        @Override public void remove(StatusListener listener) {}

        @Override public void clear() { clearCalled = true; stored.clear(); }

        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /** Concrete servlet used for testing – supplies a fixed page title
     *  and a configurable {@link StatusManager}. */
    private static class TestServlet extends ViewStatusMessagesServletBase {
        private final StatusManager manager;
        private final String title;

        TestServlet(StatusManager manager, String title) {
            this.manager = manager;
            this.title = title;
        }

        @Override
        protected StatusManager getStatusManager(HttpServletRequest req, HttpServletResponse resp) {
            return manager;
        }

        @Override
        protected String getPageTitle(HttpServletRequest req, HttpServletResponse resp) {
            return title;
        }
    }

    private TestStatusManager statusManager;
    private TestServlet servlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private StringWriter responseWriter;

    @Before
    public void setUp() throws IOException {
        statusManager = new TestStatusManager();
        servlet = new TestServlet(statusManager, "<h1>Test Page</h1>");
        request = Mockito.mock(HttpServletRequest.class);
        response = Mockito.mock(HttpServletResponse.class);
        responseWriter = new StringWriter();
        Mockito.when(response.getWriter()).thenReturn(new PrintWriter(responseWriter));
    }

    /*** --------------------------------------------------------------------
     *  1.  Public method signatures extracted from ViewStatusMessagesServletBase
     *  ----------------------------------------------------------------- */
    // protected void service(HttpServletRequest, HttpServletResponse) throws ServletException, IOException
    // public void printCSS(String, PrintWriter)
    // public void printList(StringBuilder, StatusManager)
    // public void printHeader(StringBuilder)
    // (package‑private) String statusLevelAsString(Status)
    // (package‑private) String abbreviatedOrigin(Status)

    /*** --------------------------------------------------------------------
     *  2.  Basic functionality tests
     *  ----------------------------------------------------------------- */

    @Test
    public void testPrintCSS_containsExpectedRules() throws Exception {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        servlet.printCSS("/app", pw);
        pw.flush();
        String out = sw.toString();

        assertThat(out, containsString(".warn  { font-weight: bold; color: #FF6600;}"));
        assertThat(out, containsString(".error { font-weight: bold; color: #CC0000;}"));
        assertThat(out, containsString("table { margin-left: 2em;"));
        assertThat(out, containsString("tr.even { background: #FFFFFF; }"));
        assertThat(out, containsString("td.exception { background: #A2AEE8;"));
    }

    @Test
    public void testPrintHeader_generatesCorrectHeaderRow() {
        StringBuilder sb = new StringBuilder();
        servlet.printHeader(sb);
        String out = sb.toString();

        assertThat(out, containsString("<tr class=\"header\">"));
        assertThat(out, containsString("<th>Date </th>"));
        assertThat(out, containsString("<th>Level</th>"));
        assertThat(out, containsString("<th>Origin</th>"));
        assertThat(out, containsString("<th>Message</th>"));
    }

    @Test
    public void testStatusLevelAsString_knownLevels() throws Exception {
        // INFO
        TestStatus info = new TestStatus(Status.INFO, null, "msg", null, System.currentTimeMillis());
        assertEquals("INFO", invokeStatusLevelAsString(info));

        // WARN
        TestStatus warn = new TestStatus(Status.WARN, null, "msg", null, System.currentTimeMillis());
        assertEquals("<span class=\"warn\">WARN</span>", invokeStatusLevelAsString(warn));

        // ERROR
        TestStatus error = new TestStatus(Status.ERROR, null, "msg", null, System.currentTimeMillis());
        assertEquals("<span class=\"error\">ERROR</span>", invokeStatusLevelAsString(error));
    }

    @Test
    public void testStatusLevelAsString_unknownLevel_returnsNull() throws Exception {
        // Use a level that is not INFO/WARN/ERROR
        TestStatus unknown = new TestStatus(999, null, "msg", null, System.currentTimeMillis());
        assertNull(invokeStatusLevelAsString(unknown));
    }

    @Test
    public void testAbbreviatedOrigin_nullOrigin_returnsNull() throws Exception {
        TestStatus s = new TestStatus(Status.INFO, null, "msg", null, System.currentTimeMillis());
        assertNull(invokeAbbreviatedOrigin(s));
    }

    @Test
    public void testAbbreviatedOrigin_withPackage_returnsSimpleClassName() throws Exception {
        TestStatus s = new TestStatus(Status.INFO, new java.util.ArrayList<>(), "msg", null, System.currentTimeMillis());
        // ArrayList's fully qualified name is java.util.ArrayList → simple name "ArrayList"
        assertEquals("ArrayList", invokeAbbreviatedOrigin(s));
    }

    @Test
    public void testAbbreviatedOrigin_withoutPackage_returnsFullName() throws Exception {
        // An inner static class has no '.' in its name (it contains '$')
        TestStatus s = new TestStatus(Status.INFO, new NoPackageClass(), "msg", null, System.currentTimeMillis());
        String expected = NoPackageClass.class.getName(); // contains '$' but no dot
        assertEquals(expected, invokeAbbreviatedOrigin(s));
    }

    @Test
    public void testPrintList_outputsTableAndRows_evenOddToggle() {
        // two statuses → one odd, one even row
        TestStatus s1 = new TestStatus(Status.INFO, new java.util.Date(), "first", null, System.currentTimeMillis());
        TestStatus s2 = new TestStatus(Status.WARN, new java.util.Date(), "second", null, System.currentTimeMillis());
        statusManager.add(s1);
        statusManager.add(s2);

        StringBuilder buf = new StringBuilder();
        servlet.printList(buf, statusManager);
        String out = buf.toString();

        // Outer <table> added by printList (note: printList itself adds a table)
        assertThat(out, containsString("<table>"));
        // header row
        assertThat(out, containsString("<tr class=\"header\">"));
        // first row should be odd
        assertThat(out, containsString("<tr class=\"odd\">"));
        // second row should be even
        assertThat(out, containsString("<tr class=\"even\">"));
    }

    @Test
    public void testPrintList_withThrowable_includesEscapedStackTrace() {
        Exception ex = new RuntimeException("<bad> & \"quotes\"");
        TestStatus s = new TestStatus(Status.ERROR, this, "exception occurred", ex, System.currentTimeMillis());
        statusManager.add(s);

        StringBuilder buf = new StringBuilder();
        servlet.printList(buf, statusManager);
        String out = buf.toString();

        // Verify that the stack trace is present and HTML‑escaped
        assertThat(out, containsString("<td class=\"exception\"><pre>"));
        assertThat(out, containsString(Transform.escapeTags(getStackTraceString(ex))));
    }

    /*** --------------------------------------------------------------------
     *  3.  Service method edge‑case tests
     *  ----------------------------------------------------------------- */

    @Test
    public void testService_GET_showsPageAndForm_withoutClearing() throws Exception {
        Mockito.when(request.getMethod()).thenReturn("GET");
        Mockito.when(request.getContextPath()).thenReturn("/myapp");
        Mockito.when(request.getParameter(ViewStatusMessagesServletBase.SUBMIT)).thenReturn(null);

        servlet.service(request, response);

        String html = responseWriter.toString();
        assertThat(html, containsString("<h1>Test Page</h1>"));
        assertThat(html, containsString("<form method=\"POST\">"));
        assertThat(html, containsString("name=\"submit\""));
        assertFalse(statusManager.clearCalled);
        assertEquals(0, statusManager.getCount()); // nothing added by servlet itself
    }

    @Test
    public void testService_POST_withClear_clearsManager_andAddsInfoStatus() throws Exception {
        Mockito.when(request.getMethod()).thenReturn("POST");
        Mockito.when(request.getContextPath()).thenReturn("/myapp");
        Mockito.when(request.getParameter(ViewStatusMessagesServletBase.SUBMIT)).thenReturn("Clear");

        // pre‑populate manager to verify that clear really empties it
        statusManager.add(new TestStatus(Status.INFO, this, "old", null, System.currentTimeMillis()));

        servlet.service(request, response);

        assertTrue(statusManager.clearCalled);
        // After clear, servlet adds a single InfoStatus (the concrete class is not
        // part of the test suite, we just verify that exactly one status is present)
        assertEquals(1, statusManager.getCount());
        Status added = statusManager.getCopyOfStatusList().get(0);
        assertEquals(Status.INFO, added.getEffectiveLevel());
        assertEquals("Cleared all status messages", added.getMessage());
    }

    @Test
    public void testService_whenStatusManagerIsNull_showsErrorMessage() throws Exception {
        // Create a servlet that returns null from getStatusManager
        TestServlet nullMgrServlet = new TestServlet(null, "<h1>NullMgr</h1>");
        Mockito.when(request.getMethod()).thenReturn("GET");
        Mockito.when(request.getContextPath()).thenReturn("/app");
        nullMgrServlet.service(request, response);

        String html = responseWriter.toString();
        assertThat(html, containsString("Could not find status manager"));
    }

    /*** --------------------------------------------------------------------
     *  4.  Utility methods used by the tests
     *  ----------------------------------------------------------------- */

    /** Invoke the package‑private {@code statusLevelAsString} via reflection. */
    private String invokeStatusLevelAsString(Status s) throws Exception {
        java.lang.reflect.Method m = ViewStatusMessagesServletBase.class
                .getDeclaredMethod("statusLevelAsString", Status.class);
        m.setAccessible(true);
        return (String) m.invoke(servlet, s);
    }

    /** Invoke the package‑private {@code abbreviatedOrigin} via reflection. */
    private String invokeAbbreviatedOrigin(Status s) throws Exception {
        java.lang.reflect.Method m = ViewStatusMessagesServletBase.class
                .getDeclaredMethod("abbreviatedOrigin", Status.class);
        m.setAccessible(true);
        return (String) m.invoke(servlet, s);
    }

    /** Helper to get a stack‑trace as a String (used for comparison). */
    private String getStackTraceString(Throwable t) {
        StringWriter sw = new StringWriter();
        t.printStackTrace(new PrintWriter(sw));
        return sw.toString();
    }

    /** Simple class without a package (its name contains a '$' but no dot). */
    private static class NoPackageClass {}
}
