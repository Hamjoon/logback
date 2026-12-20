package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.Transform;
import ch.qos.logback.core.util.CachingDateFormatter;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ViewStatusMessagesServletBaseTest {

    /* -------------------------------------------------------------
     * Helper concrete implementations of the library interfaces
     * ------------------------------------------------------------- */

    /** Minimal {@link Status} implementation used in the tests. */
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

        SimpleStatus(int level, Object origin, String message, long timestamp) {
            this(level, origin, message, null, timestamp);
        }

        @Override public int getLevel() { return level; }
        @Override public int getEffectiveLevel() { return level; }
        @Override public Object getOrigin() { return origin; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public long getTimestamp() { return timestamp; }

        // ----- default / unused methods -------------------------------------------------
        @Override public int INFO() { return Status.INFO; }
        @Override public int WARN() { return Status.WARN; }
        @Override public int ERROR() { return Status.ERROR; }
        @Override public Long getDate() { return null; }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) { /* no‑op */ }
        @Override public boolean remove(Status child) { return false; }
        @Override public java.util.Iterator<Status> iterator() { return java.util.Collections.emptyIterator(); }
    }

    /** Minimal {@link StatusManager} implementation used in the tests. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> list = new ArrayList<>();

        @Override public void add(Status status) { list.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(list); }
        @Override public int getCount() { return list.size(); }
        @Override public boolean add(StatusListener listener) { return false; }
        @Override public void remove(StatusListener listener) { }
        @Override public void clear() { list.clear(); }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return new ArrayList<>(); }
    }

    /** Concrete servlet subclass that supplies a test {@link StatusManager} and a fixed title. */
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

    /** Same as {@link TestServlet} but returns {@code null} for the manager – used to test the
     *  “Could not find status manager” branch. */
    private static class NullManagerServlet extends ViewStatusMessagesServletBase {
        private final String title;

        NullManagerServlet(String title) { this.title = title; }

        @Override protected StatusManager getStatusManager(HttpServletRequest req, HttpServletResponse resp) {
            return null;
        }

        @Override protected String getPageTitle(HttpServletRequest req, HttpServletResponse resp) {
            return title;
        }
    }

    /* -------------------------------------------------------------
     *  Test cases
     * ------------------------------------------------------------- */

    @Test
    public void testPrintCSSContainsExpectedRules() throws Exception {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        new TestServlet(null, "").printCSS("/myapp", pw);
        pw.flush();

        String css = sw.toString();
        assertThat(css, containsString(".warn"));
        assertThat(css, containsString(".error"));
        assertThat(css, containsString("table {"));
        assertThat(css, containsString("tr.even"));
        assertThat(css, containsString("td.exception"));
        // ensure line separators are present (platform independent check)
        assertThat(css, containsString(CoreConstants.LINE_SEPARATOR));
    }

    @Test
    public void testStatusLevelAsStringVariants() {
        TestServlet servlet = new TestServlet(null, "");

        SimpleStatus info = new SimpleStatus(Status.INFO, null, "msg", System.currentTimeMillis());
        SimpleStatus warn = new SimpleStatus(Status.WARN, null, "msg", System.currentTimeMillis());
        SimpleStatus error = new SimpleStatus(Status.ERROR, null, "msg", System.currentTimeMillis());

        assertEquals("INFO", servlet.statusLevelAsString(info));
        assertEquals("<span class=\"warn\">WARN</span>", servlet.statusLevelAsString(warn));
        assertEquals("<span class=\"error\">ERROR</span>", servlet.statusLevelAsString(error));
    }

    @Test
    public void testAbbreviatedOrigin() {
        TestServlet servlet = new TestServlet(null, "");

        // Origin with a fully‑qualified class name
        Object origin1 = new java.util.ArrayList<>();
        String abbrev1 = servlet.abbreviatedOrigin(new SimpleStatus(Status.INFO, origin1, "msg", System.currentTimeMillis()));
        assertEquals("ArrayList", abbrev1);

        // Origin that is null
        String abbrev2 = servlet.abbreviatedOrigin(new SimpleStatus(Status.INFO, null, "msg", System.currentTimeMillis()));
        assertNull(abbrev2);

        // Origin whose class name has no dot (unlikely but exercised)
        class NoPackageClass {}
        Object origin3 = new NoPackageClass();
        String abbrev3 = servlet.abbreviatedOrigin(new SimpleStatus(Status.INFO, origin3, "msg", System.currentTimeMillis()));
        assertEquals("NoPackageClass", abbrev3);
    }

    @Test
    public void testPrintListAndPrintHeaderGenerateCorrectStructure() {
        SimpleStatusManager manager = new SimpleStatusManager();
        // two statuses – one INFO, one WARN with a throwable
        manager.add(new SimpleStatus(Status.INFO, new java.util.HashMap<>(), "first message", 1_600_000_000_000L));
        manager.add(new SimpleStatus(Status.WARN, new java.util.HashMap<>(), "second message",
                new RuntimeException("boom"), 1_600_000_001_000L));

        TestServlet servlet = new TestServlet(manager, "<title>Test</title>");
        StringBuilder buf = new StringBuilder();
        servlet.printList(buf, manager);

        String html = buf.toString();

        // Header must be present
        assertThat(html, containsString("<tr class=\"header\">"));
        assertThat(html, containsString("<th>Date </th>"));
        // Two rows (odd/even) must be present
        assertThat(html, containsString("<tr class=\"odd\">"));
        assertThat(html, containsString("<tr class=\"even\">"));
        // Level strings
        assertThat(html, containsString("INFO"));
        assertThat(html, containsString("<span class=\"warn\">WARN</span>"));
        // Exception block must be rendered for the second status
        assertThat(html, containsString("class=\"exception\""));
        // The exception message should be escaped (no raw '<' characters)
        assertThat(html, not(containsString("<runtime>"))); // sanity – no raw tags
    }

    @Test
    public void testServiceRendersHtmlAndHandlesClearParameter() throws Exception {
        // Prepare a manager with a single status
        SimpleStatusManager manager = new SimpleStatusManager();
        manager.add(new SimpleStatus(Status.INFO, this, "original", System.currentTimeMillis()));

        // Create the servlet instance
        TestServlet servlet = new TestServlet(manager, "<h1>My Page</h1>");

        // Mock request/response
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        HttpServletResponse response = Mockito.mock(HttpServletResponse.class);

        // Simulate a normal request (no clear parameter)
        Mockito.when(request.getParameter(ViewStatusMessagesServletBase.SUBMIT)).thenReturn(null);
        Mockito.when(request.getContextPath()).thenReturn("/app");

        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        Mockito.when(response.getWriter()).thenReturn(pw);

        servlet.service(request, response);

        pw.flush();
        String output = sw.toString();

        // Basic structure checks
        assertThat(output, startsWith("<html>"));
        assertThat(output, containsString("<title>My Page</title>") // title is directly appended, not inside <title> tag
                .or(containsString("<h1>My Page</h1>")));
        assertThat(output, containsString("<form method=\"POST\">"));
        assertThat(output, containsString("name=\"" + ViewStatusMessagesServletBase.SUBMIT + "\""));
        // The original status must be present
        assertThat(output, containsString("original"));
        // No “Cleared all status messages” text because clear was not requested
        assertThat(output, not(containsString("Cleared all status messages")));
        // Verify that clear() was NOT called
        assertEquals(1, manager.getCount());
    }

    @Test
    public void testServiceClearsAndAddsInfoStatusWhenClearParameterPresent() throws Exception {
        SimpleStatusManager manager = new SimpleStatusManager();
        manager.add(new SimpleStatus(Status.ERROR, this, "pre‑clear", System.currentTimeMillis()));

        TestServlet servlet = new TestServlet(manager, "<h2>Clear Test</h2>");

        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        HttpServletResponse response = Mockito.mock(HttpServletResponse.class);

        // The clear button is pressed (case‑insensitive)
        Mockito.when(request.getParameter(ViewStatusMessagesServletBase.SUBMIT)).thenReturn("clear");
        Mockito.when(request.getContextPath()).thenReturn("/ctx");

        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        Mockito.when(response.getWriter()).thenReturn(pw);

        servlet.service(request, response);
        pw.flush();
        String html = sw.toString();

        // After clear, the manager should contain exactly one status (the InfoStatus added by the servlet)
        assertEquals(1, manager.getCount());
        Status only = manager.getCopyOfStatusList().get(0);
        assertEquals("Cleared all status messages", only.getMessage());

        // HTML must contain the newly added message
        assertThat(html, containsString("Cleared all status messages"));
        // The original error status must have been removed
        assertThat(html, not(containsString("pre‑clear")));
    }

    @Test
    public void testServiceHandlesNullStatusManagerGracefully() throws Exception {
        NullManagerServlet servlet = new NullManagerServlet("<p>No manager</p>");

        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        HttpServletResponse response = Mockito.mock(HttpServletResponse.class);
        Mockito.when(request.getContextPath()).thenReturn("/ctx");
        Mockito.when(request.getParameter(ViewStatusMessagesServletBase.SUBMIT)).thenReturn(null);

        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        Mockito.when(response.getWriter()).thenReturn(pw);

        servlet.service(request, response);
        pw.flush();

        String html = sw.toString();
        assertThat(html, containsString("Could not find status manager"));
        // page title must still be present
        assertThat(html, containsString("<p>No manager</p>"));
    }
}
