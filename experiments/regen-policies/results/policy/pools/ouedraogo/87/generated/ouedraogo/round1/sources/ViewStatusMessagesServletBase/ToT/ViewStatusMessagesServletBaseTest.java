package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.Transform;
import ch.qos.logback.core.util.CachingDateFormatter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Iterator;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ViewStatusMessagesServletBaseTest {

    /* -------------------------------------------------------
     * Helper concrete implementations of the library interfaces
     * ------------------------------------------------------- */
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

        // The remaining methods are not needed for the tests; provide simple defaults.
        @Override public boolean hasChildren() { return false; }

        @Override public void add(Status child) { /* no‑op */ }

        @Override public boolean remove(Status child) { return false; }

        @Override public Iterator<Status> iterator() { return Collections.emptyIterator(); }

        @Override public Long getDate() { return null; }
    }

    /** Minimal {@link StatusManager} implementation used by the tests. */
    static class SimpleStatusManager implements StatusManager {
        private final List<Status> list = new ArrayList<>();

        @Override public void add(Status status) { list.add(status); }

        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(list); }

        @Override public int getCount() { return list.size(); }

        @Override public boolean add(StatusListener listener) { return false; }

        @Override public void remove(StatusListener listener) { }

        @Override public void clear() { list.clear(); }

        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /** Concrete servlet used to expose the abstract base class. */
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
    }

    /** Variant that returns a null manager – used to test the “null manager” branch. */
    static class NullManagerServlet extends ViewStatusMessagesServletBase {
        @Override protected StatusManager getStatusManager(HttpServletRequest req, HttpServletResponse resp) {
            return null;
        }

        @Override protected String getPageTitle(HttpServletRequest req, HttpServletResponse resp) {
            return "<h1>Null Manager</h1>";
        }
    }

    /* -------------------------------------------------------
     * 1. printCSS()
     * ------------------------------------------------------- */
    @Test
    public void testPrintCSS_containsAllExpectedRules() throws Exception {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        new TestServlet(null, null).printCSS("/myapp", pw);
        pw.flush();

        String css = sw.toString();

        // basic sanity checks – each rule we expect must appear exactly once
        assertThat(css, containsString(".warn  { font-weight: bold; color: #FF6600;}"));
        assertThat(css, containsString(".error { font-weight: bold; color: #CC0000;}"));
        assertThat(css, containsString("table { margin-left: 2em; margin-right: 2em; border-left: 2px solid #AAA; }"));
        assertThat(css, containsString("tr.even { background: #FFFFFF; }"));
        assertThat(css, containsString("tr.odd  { background: #EAEAEA; }"));
        assertThat(css, containsString("td.date { text-align: right; font-family: courier, monospace; font-size: smaller; }"));
        assertThat(css, containsString("td.level { text-align: right; }"));
        assertThat(css, containsString("tr.header { background: #596ED5; color: #FFF; font-weight: bold; font-size: larger; }"));
        assertThat(css, containsString("td.exception { background: #A2AEE8; white-space: pre; font-family: courier, monospace;}"));
        // ensure the STYLE tags are present
        assertThat(css, startsWith("  <STYLE TYPE=\"text/css\">"));
        assertThat(css, endsWith("  </STYLE>\r\n"));
    }

    /* -------------------------------------------------------
     * 2. statusLevelAsString()
     * ------------------------------------------------------- */
    @Test
    public void testStatusLevelAsString_mapsAllLevelsCorrectly() {
        TestServlet servlet = new TestServlet(null, null);

        // INFO
        SimpleStatus info = new SimpleStatus(Status.INFO, null, "info", null, System.currentTimeMillis());
        assertEquals("INFO", invokeStatusLevelAsString(servlet, info));

        // WARN
        SimpleStatus warn = new SimpleStatus(Status.WARN, null, "warn", null, System.currentTimeMillis());
        assertEquals("<span class=\"warn\">WARN</span>", invokeStatusLevelAsString(servlet, warn));

        // ERROR
        SimpleStatus error = new SimpleStatus(Status.ERROR, null, "error", null, System.currentTimeMillis());
        assertEquals("<span class=\"error\">ERROR</span>", invokeStatusLevelAsString(servlet, error));
    }

    /** Helper to call the package‑private method via reflection. */
    private String invokeStatusLevelAsString(ViewStatusMessagesServletBase servlet, Status status) {
        try {
            java.lang.reflect.Method m = ViewStatusMessagesServletBase.class
                    .getDeclaredMethod("statusLevelAsString", Status.class);
            m.setAccessible(true);
            return (String) m.invoke(servlet, status);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* -------------------------------------------------------
     * 3. abbreviatedOrigin()
     * ------------------------------------------------------- */
    @Test
    public void testAbbreviatedOrigin_handlesNullAndPackages() throws Exception {
        TestServlet servlet = new TestServlet(null, null);

        // null origin → null
        SimpleStatus sNull = new SimpleStatus(Status.INFO, null, "msg", null, System.currentTimeMillis());
        assertNull(invokeAbbreviatedOrigin(servlet, sNull));

        // origin with package
        Object originWithPkg = new java.util.ArrayList<>();
        SimpleStatus sPkg = new SimpleStatus(Status.INFO, originWithPkg, "msg", null, System.currentTimeMillis());
        assertEquals("ArrayList", invokeAbbreviatedOrigin(servlet, sPkg));

        // origin without package (inner class defined in default package)
        class NoPkg {}
        Object originNoPkg = new NoPkg();
        SimpleStatus sNoPkg = new SimpleStatus(Status.INFO, originNoPkg, "msg", null, System.currentTimeMillis());
        assertEquals("NoPkg", invokeAbbreviatedOrigin(servlet, sNoPkg));
    }

    private String invokeAbbreviatedOrigin(ViewStatusMessagesServletBase servlet, Status status) throws Exception {
        java.lang.reflect.Method m = ViewStatusMessagesServletBase.class
                .getDeclaredMethod("abbreviatedOrigin", Status.class);
        m.setAccessible(true);
        return (String) m.invoke(servlet, status);
    }

    /* -------------------------------------------------------
     * 4. printHeader()
     * ------------------------------------------------------- */
    @Test
    public void testPrintHeader_generatesCorrectHeaderRow() throws Exception {
        StringBuilder sb = new StringBuilder();
        new TestServlet(null, null).printHeader(sb);
        String header = sb.toString();

        assertThat(header, containsString("<tr class=\"header\">"));
        assertThat(header, containsString("<th>Date </th>"));
        assertThat(header, containsString("<th>Level</th>"));
        assertThat(header, containsString("<th>Origin</th>"));
        assertThat(header, containsString("<th>Message</th>"));
        assertThat(header, endsWith("</tr>\r\n"));
    }

    /* -------------------------------------------------------
     * 5. printList (including printStatus & printThrowable)
     * ------------------------------------------------------- */
    @Test
    public void testPrintList_rendersRowsAndThrowableCorrectly() throws Exception {
        SimpleStatusManager manager = new SimpleStatusManager();

        // first status – INFO, no throwable
        SimpleStatus s1 = new SimpleStatus(Status.INFO, new java.util.Date(), "first", null,
                System.currentTimeMillis() - 1000);
        // second status – ERROR, with throwable
        Exception ex = new IllegalArgumentException("bad argument");
        SimpleStatus s2 = new SimpleStatus(Status.ERROR, new java.util.HashMap<>(), "second", ex,
                System.currentTimeMillis());

        manager.add(s1);
        manager.add(s2);

        StringBuilder buf = new StringBuilder();
        new TestServlet(manager, null).printList(buf, manager);
        String html = buf.toString();

        // Ensure outer table tags are present
        assertThat(html, startsWith("<table>\r\n"));
        assertThat(html, containsString("</table>\r\n"));

        // Header must be present (printHeader is called inside printList)
        assertThat(html, containsString("<tr class=\"header\">"));

        // Two status rows + one throwable row = 4 <tr> elements (header + 2 rows + throwable)
        int trCount = html.split("<tr").length - 1; // naive count of opening <tr
        assertEquals(4, trCount);

        // Verify odd/even class alternation (first data row is odd because count starts at 0 then ++)
        assertThat(html, containsString("<tr class=\"odd\">"));
        assertThat(html, containsString("<tr class=\"even\">"));

        // Verify that the INFO level is rendered as plain text
        assertThat(html, containsString("<td class=\"level\">INFO</td>"));

        // Verify that the ERROR level is rendered with span.error
        assertThat(html, containsString("<td class=\"level\"><span class=\"error\">ERROR</span></td>"));

        // Verify that the throwable stack trace is escaped ( '<' becomes '&lt;' etc.)
        String escapedStack = Transform.escapeTags(getStackTraceString(ex));
        assertThat(html, containsString(escapedStack));
    }

    /** Helper to obtain a stack‑trace string for comparison. */
    private String getStackTraceString(Throwable t) {
        java.io.StringWriter sw = new java.io.StringWriter();
        java.io.PrintWriter pw = new java.io.PrintWriter(sw);
        t.printStackTrace(pw);
        return sw.toString();
    }

    /* -------------------------------------------------------
     * 6. service() – normal flow (no clear)
     * ------------------------------------------------------- */
    @Test
    public void testService_writesHtmlIncludingTitleAndStatusTable() throws Exception {
        SimpleStatusManager manager = new SimpleStatusManager();
        manager.add(new SimpleStatus(Status.WARN, new java.util.HashMap<>(),
                "warn message", null, System.currentTimeMillis()));

        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        HttpServletResponse response = Mockito.mock(HttpServletResponse.class);

        Mockito.when(request.getContextPath()).thenReturn("/myapp");
        Mockito.when(request.getParameter("submit")).thenReturn(null); // not a clear request

        StringWriter responseWriter = new StringWriter();
        PrintWriter pw = new PrintWriter(responseWriter);
        Mockito.when(response.getWriter()).thenReturn(pw);

        TestServlet servlet = new TestServlet(manager, "<h1>My Title</h1>");
        servlet.service(request, response);

        pw.flush();
        String out = responseWriter.toString();

        // Basic structure checks
        assertThat(out, startsWith("<html>\r\n"));
        assertThat(out, containsString("<head>\r\n"));
        assertThat(out, containsString("<body>\r\n"));
        assertThat(out, containsString("<h1>My Title</h1>"));
        assertThat(out, containsString("<form method=\"POST\">"));
        assertThat(out, containsString("<input type=\"submit\" name=\"submit\" value=\"Clear\">"));
        // status row should be present
        assertThat(out, containsString("warn message"));
    }

    /* -------------------------------------------------------
     * 7. service() – clear request triggers manager.clear()
     * ------------------------------------------------------- */
    @Test
    public void testService_clearParameterTriggersClearAndAddsInfoStatus() throws Exception {
        SimpleStatusManager manager = new SimpleStatusManager();
        // pre‑populate with a status so we can verify that clear really empties it
        manager.add(new SimpleStatus(Status.INFO, null, "old", null, System.currentTimeMillis()));

        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        HttpServletResponse response = Mockito.mock(HttpServletResponse.class);
        Mockito.when(request.getContextPath()).thenReturn("");
        Mockito.when(request.getParameter("submit")).thenReturn("Clear"); // case‑insensitive match

        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        Mockito.when(response.getWriter()).thenReturn(pw);

        TestServlet servlet = new TestServlet(manager, "<title/>");
        servlet.service(request, response);
        pw.flush();

        // After clear, the manager should contain exactly one status (the InfoStatus added by the servlet)
        assertEquals(1, manager.getCount());
        Status added = manager.getCopyOfStatusList().get(0);
        assertEquals("Cleared all status messages", added.getMessage());

        // The generated HTML must contain the message we just added
        String html = sw.toString();
        assertThat(html, containsString("Cleared all status messages"));
    }

    /* -------------------------------------------------------
     * 8. service() – null manager branch
     * ------------------------------------------------------- */
    @Test
    public void testService_nullStatusManagerShowsErrorMessage() throws Exception {
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        HttpServletResponse response = Mockito.mock(HttpServletResponse.class);
        Mockito.when(request.getContextPath()).thenReturn("");
        Mockito.when(request.getParameter("submit")).thenReturn(null);

        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        Mockito.when(response.getWriter()).thenReturn(pw);

        NullManagerServlet servlet = new NullManagerServlet();
        servlet.service(request, response);
        pw.flush();

        String out = sw.toString();
        assertThat(out, containsString("Could not find status manager"));
    }
}
