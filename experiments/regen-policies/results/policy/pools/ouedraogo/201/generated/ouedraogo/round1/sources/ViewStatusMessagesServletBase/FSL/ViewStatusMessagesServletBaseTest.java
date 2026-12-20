package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.Transform;
import ch.qos.logback.core.util.CachingDateFormatter;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ViewStatusMessagesServletBaseTest {

    // -------------------------------------------------------------------------
    // Helper concrete implementations of library interfaces
    // -------------------------------------------------------------------------

    /** Minimal {@link Status} implementation for testing purposes. */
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
        // They are implemented with simple no‑op behaviour.
        // -----------------------------------------------------------------
        @Override public boolean hasChildren() { return false; }

        @Override public void add(Status child) { /* no‑op */ }

        @Override public boolean remove(Status child) { return false; }

        @Override public Iterator<Status> iterator() { return Collections.emptyIterator(); }

        @Override public Long getDate() { return null; }
    }

    /** Minimal {@link StatusManager} implementation that records interactions. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> list = new ArrayList<>();
        private boolean cleared = false;

        @Override public void add(Status status) { list.add(status); }

        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(list); }

        @Override public int getCount() { return list.size(); }

        @Override public boolean add(StatusListener listener) { return false; }

        @Override public void remove(StatusListener listener) { /* no‑op */ }

        @Override public void clear() {
            cleared = true;
            list.clear();
        }

        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }

        /** Test‑only accessor. */
        boolean isCleared() { return cleared; }
    }

    // -------------------------------------------------------------------------
    // Concrete servlet used for the tests (abstract methods are supplied)
    // -------------------------------------------------------------------------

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

    // -------------------------------------------------------------------------
    // Re‑usable fixtures
    // -------------------------------------------------------------------------

    private StringWriter responseWriter;
    private PrintWriter printWriter;
    private HttpServletResponse response;
    private HttpServletRequest request;

    @Before
    public void setUp() throws Exception {
        responseWriter = new StringWriter();
        printWriter = new PrintWriter(responseWriter);
        response = Mockito.mock(HttpServletResponse.class);
        request = Mockito.mock(HttpServletRequest.class);
        Mockito.when(response.getWriter()).thenReturn(printWriter);
    }

    @After
    public void tearDown() throws Exception {
        printWriter.close();
    }

    // -------------------------------------------------------------------------
    // Tests for the private helper methods (exercised via the public API)
    // -------------------------------------------------------------------------

    @Test
    public void testStatusLevelAsString() {
        ViewStatusMessagesServletBase servlet = new TestServlet(null, "");
        SimpleStatus info = new SimpleStatus(Status.INFO, null, "info");
        SimpleStatus warn = new SimpleStatus(Status.WARN, null, "warn");
        SimpleStatus error = new SimpleStatus(Status.ERROR, null, "error");

        assertEquals("INFO", servlet.statusLevelAsString(info));
        assertEquals("<span class=\"warn\">WARN</span>", servlet.statusLevelAsString(warn));
        assertEquals("<span class=\"error\">ERROR</span>", servlet.statusLevelAsString(error));
    }

    @Test
    public void testAbbreviatedOrigin() {
        ViewStatusMessagesServletBase servlet = new TestServlet(null, "");

        // origin = null
        SimpleStatus s1 = new SimpleStatus(Status.INFO, null, "msg");
        assertNull(servlet.abbreviatedOrigin(s1));

        // Fully qualified class name
        class SomeInner {}
        SimpleStatus s2 = new SimpleStatus(Status.INFO, new SomeInner(), "msg");
        assertEquals("SomeInner", servlet.abbreviatedOrigin(s2));

        // Class without a package (unlikely but exercised)
        Object noPackage = new Object() {
            @Override public String toString() { return "noPkg"; }
        };
        SimpleStatus s3 = new SimpleStatus(Status.INFO, noPackage, "msg") {
            @Override public Object getOrigin() { return noPackage; }
            @Override public String getMessage() { return "msg"; }
        };
        // The class name of the anonymous object contains a '$', still contains a dot.
        String expected = noPackage.getClass().getSimpleName();
        assertEquals(expected, servlet.abbreviatedOrigin(s3));
    }

    @Test
    public void testPrintCSS() throws IOException {
        ViewStatusMessagesServletBase servlet = new TestServlet(null, "");
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        servlet.printCSS("/myapp", pw);
        pw.flush();
        String css = sw.toString();

        // Verify a few distinctive lines are present
        assertThat(css, containsString(".warn  { font-weight: bold; color: #FF6600;}"));
        assertThat(css, containsString(".error { font-weight: bold; color: #CC0000;}"));
        assertThat(css, containsString("table { margin-left: 2em;"));
        assertThat(css, containsString("<STYLE TYPE=\"text/css\">"));
    }

    @Test
    public void testPrintHeader() {
        ViewStatusMessagesServletBase servlet = new TestServlet(null, "");
        StringBuilder sb = new StringBuilder();
        servlet.printHeader(sb);
        String header = sb.toString();

        assertThat(header, containsString("<tr class=\"header\">"));
        assertThat(header, containsString("<th>Date </th>"));
        assertThat(header, containsString("<th>Level</th>"));
        assertThat(header, containsString("<th>Origin</th>"));
        assertThat(header, containsString("<th>Message</th>"));
    }

    // -------------------------------------------------------------------------
    // Tests for printList (which indirectly tests printStatus and printThrowable)
    // -------------------------------------------------------------------------

    @Test
    public void testPrintListWithVariousStatuses() {
        SimpleStatusManager manager = new SimpleStatusManager();

        // 1. INFO status without throwable
        manager.add(new SimpleStatus(Status.INFO, new DummyOrigin("org.example.Foo"), "info message"));

        // 2. WARN status with throwable
        Exception ex = new IllegalArgumentException("bad argument");
        manager.add(new SimpleStatus(Status.WARN, new DummyOrigin("org.example.Bar"), "warn message", ex, System.currentTimeMillis()));

        // 3. ERROR status, origin is null
        manager.add(new SimpleStatus(Status.ERROR, null, "error message"));

        ViewStatusMessagesServletBase servlet = new TestServlet(manager, "<title>Test</title>");
        StringBuilder buf = new StringBuilder();
        servlet.printList(buf, manager);
        String html = buf.toString();

        // Verify the outer table tags
        assertThat(html, startsWith("<table>"));
        assertThat(html, endsWith("</table>\r\n"));

        // Header must be present
        assertThat(html, containsString("<tr class=\"header\">"));

        // Verify three rows (odd/even classes)
        assertThat(html, containsString("<tr class=\"odd\">"));
        assertThat(html, containsString("<tr class=\"even\">"));
        // The third row should be odd again
        assertThat(html, containsString("<tr class=\"odd\">"));

        // Verify level rendering
        assertThat(html, containsString("<td class=\"level\">INFO</td>"));
        assertThat(html, containsString("<td class=\"level\"><span class=\"warn\">WARN</span></td>"));
        assertThat(html, containsString("<td class=\"level\"><span class=\"error\">ERROR</span></td>"));

        // Verify origin abbreviation
        assertThat(html, containsString("<td>Foo</td>"));
        assertThat(html, containsString("<td>Bar</td>"));
        // For null origin we expect "null" (String.valueOf(null) is "null")
        assertThat(html, containsString("<td>null</td>"));

        // Verify messages appear
        assertThat(html, containsString("<td>info message</td>"));
        assertThat(html, containsString("<td>warn message</td>"));
        assertThat(html, containsString("<td>error message</td>"));

        // Verify that the throwable stack trace is escaped and wrapped in <pre>
        assertThat(html, containsString("<td colspan=\"4\" class=\"exception\"><pre>"));
        // The escaped stack trace should contain the exception class name
        assertThat(html, containsString(Transform.escapeTags(ex.toString())));
    }

    // -------------------------------------------------------------------------
    // Tests for the whole service method (GET and POST handling)
    // -------------------------------------------------------------------------

    @Test
    public void testServiceGetProducesHtmlWithoutClearing() throws ServletException, IOException {
        SimpleStatusManager manager = new SimpleStatusManager();
        manager.add(new SimpleStatus(Status.INFO, new DummyOrigin("MyClass"), "test GET"));

        Mockito.when(request.getMethod()).thenReturn("GET");
        Mockito.when(request.getContextPath()).thenReturn("/app");
        Mockito.when(request.getParameter(ViewStatusMessagesServletBase.SUBMIT)).thenReturn(null);

        TestServlet servlet = new TestServlet(manager, "<h1>Page Title</h1>");
        servlet.service(request, response);

        String output = responseWriter.toString();

        // Basic HTML skeleton
        assertThat(output, startsWith("<html>"));
        assertThat(output, containsString("<head>"));
        assertThat(output, containsString("<body>"));
        assertThat(output, endsWith("</html>\r\n"));

        // Title must be present
        assertThat(output, containsString("<h1>Page Title</h1>"));

        // Form must be present
        assertThat(output, containsString("<form method=\"POST\">"));
        assertThat(output, containsString("name=\"" + ViewStatusMessagesServletBase.SUBMIT + "\""));
        assertThat(output, containsString("value=\"" + ViewStatusMessagesServletBase.CLEAR + "\""));

        // Status table must contain our single status
        assertThat(output, containsString("test GET"));
        // No clear action => manager should not be cleared
        assertFalse(manager.isCleared());
    }

    @Test
    public void testServicePostClearAction() throws ServletException, IOException {
        SimpleStatusManager manager = new SimpleStatusManager();
        manager.add(new SimpleStatus(Status.WARN, new DummyOrigin("FooBar"), "pre‑clear"));

        Mockito.when(request.getMethod()).thenReturn("POST");
        Mockito.when(request.getContextPath()).thenReturn("/app");
        Mockito.when(request.getParameter(ViewStatusMessagesServletBase.SUBMIT)).thenReturn(ViewStatusMessagesServletBase.CLEAR);

        TestServlet servlet = new TestServlet(manager, "<h1>Clear Test</h1>");
        servlet.service(request, response);

        String output = responseWriter.toString();

        // After POST with clear, the manager must have been cleared and a new
        // InfoStatus (added by the servlet) must be present.
        assertTrue(manager.isCleared());
        assertEquals(1, manager.getCount()); // only the "Cleared all status messages" entry

        // Verify that the output still contains a table (now only the new InfoStatus)
        assertThat(output, containsString("<table>"));
        // The InfoStatus message used by the servlet is "Cleared all status messages"
        assertThat(output, containsString("Cleared all status messages"));
    }

    // -------------------------------------------------------------------------
    // Helper classes used in the tests
    // -------------------------------------------------------------------------

    /** Simple holder used as the origin object for statuses. */
    private static class DummyOrigin {
        private final String className;

        DummyOrigin(String className) {
            this.className = className;
        }

        @Override public String toString() { return className; }
    }
}
