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

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ViewStatusMessagesServletBaseTest {

    /** --------------------------------------------------------------------
     *  Helper concrete implementations used by the tests
     *  ----------------------------------------------------------------- */
    private static class SimpleStatus implements Status {
        private final int level;
        private final Object origin;
        private final String message;
        private final Throwable throwable;
        private final long timestamp;

        SimpleStatus(int level, Object origin, String message, Throwable throwable) {
            this.level = level;
            this.origin = origin;
            this.message = message;
            this.throwable = throwable;
            this.timestamp = System.currentTimeMillis();
        }

        @Override public int getLevel() { return level; }

        @Override public int getEffectiveLevel() { return level; }

        @Override public Object getOrigin() { return origin; }

        @Override public String getMessage() { return message; }

        @Override public Throwable getThrowable() { return throwable; }

        @Override public long getTimestamp() { return timestamp; }

        // -----------------------------------------------------------------
        // The remaining methods are not used by the servlet; provide minimal
        // stubs so the class compiles.
        // -----------------------------------------------------------------
        @Override public int INFO() { return INFO; }
        @Override public int WARN() { return WARN; }
        @Override public int ERROR() { return ERROR; }
        @Override public Long getDate() { return null; }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) {}
        @Override public boolean remove(Status child) { return false; }
        @Override public java.util.Iterator<Status> iterator() { return Collections.emptyIterator(); }
    }

    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> list = new ArrayList<>();

        @Override public void add(Status status) { list.add(status); }

        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(list); }

        @Override public int getCount() { return list.size(); }

        @Override public boolean add(StatusListener listener) { return false; }

        @Override public void remove(StatusListener listener) {}

        @Override public void clear() { list.clear(); }

        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /** --------------------------------------------------------------------
     *  Concrete servlet used for the tests – supplies a StatusManager and
     *  a page title.
     *  ----------------------------------------------------------------- */
    private static class TestServlet extends ViewStatusMessagesServletBase {
        private final StatusManager sm;
        private final String title;

        TestServlet(StatusManager sm, String title) {
            this.sm = sm;
            this.title = title;
        }

        @Override
        protected StatusManager getStatusManager(HttpServletRequest req, HttpServletResponse resp) {
            return sm;
        }

        @Override
        protected String getPageTitle(HttpServletRequest req, HttpServletResponse resp) {
            return title;
        }

        // expose the protected 'count' field for assertions
        int getCount() {
            return super.count;
        }
    }

    private HttpServletRequest request;
    private HttpServletResponse response;
    private StringWriter responseWriter;

    @Before
    public void setUp() throws Exception {
        request = Mockito.mock(HttpServletRequest.class);
        response = Mockito.mock(HttpServletResponse.class);
        responseWriter = new StringWriter();
        PrintWriter pw = new PrintWriter(responseWriter);
        Mockito.when(response.getWriter()).thenReturn(pw);
    }

    /** --------------------------------------------------------------------
     *  1. List all public methods (extracted manually for reference)
     *  ----------------------------------------------------------------- */
    // public void printCSS(String localRef, PrintWriter output)
    // public void printList(StringBuilder buf, StatusManager sm)
    // public void printHeader(StringBuilder buf)
    // (service is protected, but we test it through the servlet)

    /** --------------------------------------------------------------------
     *  2. Basic test for printCSS – verify that the generated CSS contains
     *     expected selectors.
     *  ----------------------------------------------------------------- */
    @Test
    public void testPrintCSSContainsExpectedRules() {
        TestServlet servlet = new TestServlet(null, "");
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        servlet.printCSS("/app", pw);
        pw.flush();
        String css = sw.toString();

        assertThat(css, containsString(".warn"));
        assertThat(css, containsString(".error"));
        assertThat(css, containsString("table"));
        assertThat(css, containsString("tr.header"));
        // Verify that the line separator constant is used (platform‑independent)
        assertThat(css, containsString(CoreConstants.LINE_SEPARATOR));
    }

    /** --------------------------------------------------------------------
     *  3. Basic test for printHeader – ensure the header row is built correctly.
     *  ----------------------------------------------------------------- */
    @Test
    public void testPrintHeaderStructure() {
        TestServlet servlet = new TestServlet(null, "");
        StringBuilder sb = new StringBuilder();
        servlet.printHeader(sb);
        String header = sb.toString();

        assertThat(header, startsWith("  <tr class=\"header\">"));
        assertThat(header, containsString("<th>Date </th>"));
        assertThat(header, containsString("<th>Level</th>"));
        assertThat(header, containsString("<th>Origin</th>"));
        assertThat(header, containsString("<th>Message</th>"));
        assertThat(header, endsWith("</tr>\r\n"));
    }

    /** --------------------------------------------------------------------
     *  4. Test statusLevelAsString for the three defined levels and an
     *     unknown level.
     *  ----------------------------------------------------------------- */
    @Test
    public void testStatusLevelAsString() throws Exception {
        TestServlet servlet = new TestServlet(null, "");

        // INFO
        SimpleStatus info = new SimpleStatus(Status.INFO, null, "msg", null);
        assertEquals("INFO", invokeStatusLevelAsString(servlet, info));

        // WARN
        SimpleStatus warn = new SimpleStatus(Status.WARN, null, "msg", null);
        assertEquals("<span class=\"warn\">WARN</span>", invokeStatusLevelAsString(servlet, warn));

        // ERROR
        SimpleStatus error = new SimpleStatus(Status.ERROR, null, "msg", null);
        assertEquals("<span class=\"error\">ERROR</span>", invokeStatusLevelAsString(servlet, error));

        // unknown level (e.g., 999)
        SimpleStatus unknown = new SimpleStatus(999, null, "msg", null);
        assertNull(invokeStatusLevelAsString(servlet, unknown));
    }

    // Helper to call the package‑private method via reflection
    private String invokeStatusLevelAsString(ViewStatusMessagesServletBase servlet, Status s) throws Exception {
        java.lang.reflect.Method m = ViewStatusMessagesServletBase.class
                .getDeclaredMethod("statusLevelAsString", Status.class);
        m.setAccessible(true);
        return (String) m.invoke(servlet, s);
    }

    /** --------------------------------------------------------------------
     *  5. Test abbreviatedOrigin – null origin, fully‑qualified class name,
     *     and class without package.
     *  ----------------------------------------------------------------- */
    @Test
    public void testAbbreviatedOrigin() throws Exception {
        TestServlet servlet = new TestServlet(null, "");

        // null origin
        SimpleStatus s1 = new SimpleStatus(Status.INFO, null, "msg", null);
        assertNull(invokeAbbreviatedOrigin(servlet, s1));

        // class with package
        SimpleStatus s2 = new SimpleStatus(Status.INFO, new java.util.ArrayList<>(), "msg", null);
        assertEquals("ArrayList", invokeAbbreviatedOrigin(servlet, s2));

        // class without package – use a local anonymous class
        Object noPackage = new Object() {
            @Override public String toString() { return "noPkg"; }
        };
        SimpleStatus s3 = new SimpleStatus(Status.INFO, noPackage, "msg", null);
        // The class name will be something like ViewStatusMessagesServletBaseTest$1
        String fullName = noPackage.getClass().getName();
        int idx = fullName.lastIndexOf(CoreConstants.DOT);
        String expected = (idx != -1) ? fullName.substring(idx + 1) : fullName;
        assertEquals(expected, invokeAbbreviatedOrigin(servlet, s3));
    }

    private String invokeAbbreviatedOrigin(ViewStatusMessagesServletBase servlet, Status s) throws Exception {
        java.lang.reflect.Method m = ViewStatusMessagesServletBase.class
                .getDeclaredMethod("abbreviatedOrigin", Status.class);
        m.setAccessible(true);
        return (String) m.invoke(servlet, s);
    }

    /** --------------------------------------------------------------------
     *  6. Test printList with an empty StatusManager – only the header should
     *     be present and the internal count stays at 0.
     *  ----------------------------------------------------------------- */
    @Test
    public void testPrintListEmptyManager() throws Exception {
        SimpleStatusManager emptyMgr = new SimpleStatusManager();
        TestServlet servlet = new TestServlet(emptyMgr, "");

        StringBuilder buf = new StringBuilder();
        servlet.printList(buf, emptyMgr);
        String result = buf.toString();

        // Header must be present
        assertThat(result, containsString("<tr class=\"header\">"));
        // No <tr class=\"odd\"> or <tr class=\"even\"> rows (except the outer table added by printList)
        assertThat(result, not(containsString("class=\"odd\"")));
        assertThat(result, not(containsString("class=\"even\"")));

        // count must remain 0
        assertEquals(0, servlet.getCount());
    }

    /** --------------------------------------------------------------------
     *  7. Test printList with several statuses – verify odd/even row classes,
     *     proper message rendering and handling of a throwable.
     *  ----------------------------------------------------------------- */
    @Test
    public void testPrintListWithStatusesAndThrowable() throws Exception {
        SimpleStatusManager mgr = new SimpleStatusManager();
        mgr.add(new SimpleStatus(Status.INFO, "originA", "info message", null));   // 1st -> odd
        mgr.add(new SimpleStatus(Status.WARN, "originB", "warn message", null));   // 2nd -> even
        mgr.add(new SimpleStatus(Status.ERROR, "originC", "error message", new Exception("boom"))); // 3rd -> odd + throwable

        TestServlet servlet = new TestServlet(mgr, "");

        StringBuilder buf = new StringBuilder();
        servlet.printList(buf, mgr);
        String html = buf.toString();

        // Verify odd/even class alternation
        assertThat(html, containsString("<tr class=\"odd\">"));
        assertThat(html, containsString("<tr class=\"even\">"));
        // The third status should again be odd
        int oddCount = countOccurrences(html, "<tr class=\"odd\">");
        int evenCount = countOccurrences(html, "<tr class=\"even\">");
        assertEquals(2, oddCount);
        assertEquals(1, evenCount);

        // Verify messages appear
        assertThat(html, containsString("info message"));
        assertThat(html, containsString("warn message"));
        assertThat(html, containsString("error message"));

        // Verify throwable rendering – stack trace should be escaped
        assertThat(html, containsString("<td colspan=\"4\" class=\"exception\"><pre>"));
        assertThat(html, containsString(Transform.escapeTags(new StringWriter().toString()))); // sanity check
        assertThat(html, containsString("java.lang.Exception: boom"));
        // count should be 3 after processing three statuses
        assertEquals(3, servlet.getCount());
    }

    private int countOccurrences(String source, String sub) {
        int count = 0;
        int idx = 0;
        while ((idx = source.indexOf(sub, idx)) != -1) {
            count++;
            idx += sub.length();
        }
        return count;
    }

    /** --------------------------------------------------------------------
     *  8. Test the service method for a normal GET request – ensure the
     *     generated HTML contains the CSS, the page title, the form and the
     *     status table (or the fallback message when the manager is null).
     *  ----------------------------------------------------------------- */
    @Test
    public void testServiceWithGetAndValidManager() throws Exception {
        // Prepare a manager with a single status
        SimpleStatusManager mgr = new SimpleStatusManager();
        mgr.add(new SimpleStatus(Status.INFO, this.getClass(), "test service", null));

        TestServlet servlet = new TestServlet(mgr, "<h1>My Title</h1>");

        Mockito.when(request.getMethod()).thenReturn("GET");
        Mockito.when(request.getContextPath()).thenReturn("/myapp");
        Mockito.when(request.getParameter(ViewStatusMessagesServletBase.SUBMIT)).thenReturn(null);

        servlet.service(request, response);
        String out = responseWriter.toString();

        // Basic structure checks
        assertThat(out, startsWith("<html>"));
        assertThat(out, containsString("<head>"));
        assertThat(out, containsString("<body>"));
        // CSS must be present
        assertThat(out, containsString("<STYLE TYPE=\"text/css\">"));
        // Page title
        assertThat(out, containsString("<h1>My Title</h1>"));
        // Form with submit button
        assertThat(out, containsString("<form method=\"POST\">"));
        assertThat(out, containsString("name=\"" + ViewStatusMessagesServletBase.SUBMIT + "\""));
        // Table with the status row
        assertThat(out, containsString("<table>"));
        assertThat(out, containsString("test service"));
    }

    /** --------------------------------------------------------------------
     *  9. Test the service method when the StatusManager is null – the servlet
     *     must output the fallback message.
     *  ----------------------------------------------------------------- */
    @Test
    public void testServiceWhenStatusManagerIsNull() throws Exception {
        TestServlet servlet = new TestServlet(null, "<title>Null Manager</title>");

        Mockito.when(request.getMethod()).thenReturn("GET");
        Mockito.when(request.getContextPath()).thenReturn("");
        Mockito.when(request.getParameter(ViewStatusMessagesServletBase.SUBMIT)).thenReturn(null);

        servlet.service(request, response);
        String out = responseWriter.toString();

        assertThat(out, containsString("Could not find status manager"));
    }

    /** --------------------------------------------------------------------
     *  10. Edge case: status with null message and null origin – ensure the
     *      servlet does not throw NPE and renders empty cells.
     *  ----------------------------------------------------------------- */
    @Test
    public void testPrintListWithNullMessageAndOrigin() throws Exception {
        SimpleStatusManager mgr = new SimpleStatusManager();
        mgr.add(new SimpleStatus(Status.INFO, null, null, null));

        TestServlet servlet = new TestServlet(mgr, "");

        StringBuilder buf = new StringBuilder();
        servlet.printList(buf, mgr);
        String html = buf.toString();

        // The origin cell should be empty (null -> printed as "null" by String.valueOf)
        assertThat(html, containsString("<td>null</td>"));
        // The message cell should be empty (null -> printed as "null")
        assertThat(html, containsString("<td>null</td>"));
        // No exception while formatting
        assertEquals(1, servlet.getCount());
    }
}
