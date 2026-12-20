package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.Transform;
import ch.qos.logback.core.util.CachingDateFormatter;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.*;

import static org.junit.Assert.*;

public class ViewStatusMessagesServletBaseTest {

    /* --------------------------------------------------------------
     * Helper concrete implementations of the library interfaces
     * -------------------------------------------------------------- */

    /** Minimal {@link Status} implementation used in the tests. */
    static class DummyStatus implements Status {
        private final int level;
        private final Object origin;
        private final String message;
        private final Throwable throwable;
        private final long timestamp;

        DummyStatus(int level, Object origin, String message) {
            this(level, origin, message, null, System.currentTimeMillis());
        }

        DummyStatus(int level, Object origin, String message, Throwable throwable, long timestamp) {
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

        // -----------------------------------------------------------------
        // The remaining methods are not needed for the current tests.
        // Provide simple, harmless implementations.
        // -----------------------------------------------------------------
        @Override public int INFO() { return INFO; }
        @Override public int WARN() { return WARN; }
        @Override public int ERROR() { return ERROR; }

        @Override public Long getDate() { return null; }

        @Override public boolean hasChildren() { return false; }

        @Override public void add(Status child) { /* no‑op */ }

        @Override public boolean remove(Status child) { return false; }

        @Override public Iterator<Status> iterator() { return Collections.emptyIterator(); }
    }

    /** Minimal {@link StatusManager} implementation used in the tests. */
    static class DummyStatusManager implements StatusManager {
        private final List<Status> list = new ArrayList<>();
        private boolean cleared = false;

        @Override public void add(Status status) { list.add(status); }

        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(list); }

        @Override public int getCount() { return list.size(); }

        @Override public boolean add(StatusListener listener) { return false; }

        @Override public void remove(StatusListener listener) { }

        @Override public void clear() {
            list.clear();
            cleared = true;
        }

        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }

        public boolean isCleared() { return cleared; }
    }

    /** Concrete servlet used for the tests – supplies the abstract hooks. */
    static class TestServlet extends ViewStatusMessagesServletBase {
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

    /* --------------------------------------------------------------
     *  Tests for the protected / package‑private helper methods
     * -------------------------------------------------------------- */

    @Test
    public void testStatusLevelAsString() throws Exception {
        TestServlet servlet = new TestServlet(null, "");

        // Use reflection because the method has package visibility
        java.lang.reflect.Method m = ViewStatusMessagesServletBase.class
                .getDeclaredMethod("statusLevelAsString", Status.class);
        m.setAccessible(true);

        DummyStatus info = new DummyStatus(Status.INFO, null, "info");
        DummyStatus warn = new DummyStatus(Status.WARN, null, "warn");
        DummyStatus error = new DummyStatus(Status.ERROR, null, "error");

        assertEquals("INFO", m.invoke(servlet, info));
        assertEquals("<span class=\"warn\">WARN</span>", m.invoke(servlet, warn));
        assertEquals("<span class=\"error\">ERROR</span>", m.invoke(servlet, error));
    }

    @Test
    public void testAbbreviatedOrigin() throws Exception {
        TestServlet servlet = new TestServlet(null, "");

        java.lang.reflect.Method m = ViewStatusMessagesServletBase.class
                .getDeclaredMethod("abbreviatedOrigin", Status.class);
        m.setAccessible(true);

        // Origin is a String instance – class name is java.lang.String
        DummyStatus withOrigin = new DummyStatus(Status.INFO, "origin", "msg");
        assertEquals("String", m.invoke(servlet, withOrigin));

        // Origin is null → method should return null
        DummyStatus nullOrigin = new DummyStatus(Status.INFO, null, "msg");
        assertNull(m.invoke(servlet, nullOrigin));

        // Origin class without a dot (synthetic class) – still returns full name
        class SimpleClass {}
        DummyStatus simple = new DummyStatus(Status.INFO, new SimpleClass(), "msg");
        assertEquals("SimpleClass", m.invoke(servlet, simple));
    }

    @Test
    public void testPrintHeader() throws Exception {
        TestServlet servlet = new TestServlet(null, "");

        java.lang.reflect.Method m = ViewStatusMessagesServletBase.class
                .getDeclaredMethod("printHeader", StringBuilder.class);
        m.setAccessible(true);

        StringBuilder sb = new StringBuilder();
        m.invoke(servlet, sb);
        String result = sb.toString();

        assertTrue(result.contains("<tr class=\"header\">"));
        assertTrue(result.contains("<th>Date </th>"));
        assertTrue(result.contains("<th>Level</th>"));
        assertTrue(result.contains("<th>Origin</th>"));
        assertTrue(result.contains("<th>Message</th>"));
    }

    @Test
    public void testPrintListAndPrintStatus_evenOddRows() throws Exception {
        DummyStatusManager manager = new DummyStatusManager();
        // Two statuses – first will be odd, second even
        manager.add(new DummyStatus(Status.INFO, new StringBuilder(), "first"));
        manager.add(new DummyStatus(Status.WARN, new Integer(5), "second"));

        TestServlet servlet = new TestServlet(manager, "");

        java.lang.reflect.Method printListMethod = ViewStatusMessagesServletBase.class
                .getDeclaredMethod("printList", StringBuilder.class, StatusManager.class);
        printListMethod.setAccessible(true);

        StringBuilder buf = new StringBuilder();
        printListMethod.invoke(servlet, buf, manager);
        String html = buf.toString();

        // Header must be present
        assertTrue(html.contains("<tr class=\"header\">"));

        // Verify odd/even CSS classes
        assertTrue(html.contains("<tr class=\"odd\">"));
        assertTrue(html.contains("<tr class=\"even\">"));

        // Verify level rendering
        assertTrue(html.contains("<td class=\"level\">INFO</td>"));
        assertTrue(html.contains("<td class=\"level\"><span class=\"warn\">WARN</span></td>"));
    }

    @Test
    public void testPrintThrowableIsEscaped() throws Exception {
        DummyStatusManager manager = new DummyStatusManager();
        RuntimeException ex = new RuntimeException("boom <test>");
        manager.add(new DummyStatus(Status.ERROR, this, "exception test", ex, System.currentTimeMillis()));

        TestServlet servlet = new TestServlet(manager, "");

        java.lang.reflect.Method printListMethod = ViewStatusMessagesServletBase.class
                .getDeclaredMethod("printList", StringBuilder.class, StatusManager.class);
        printListMethod.setAccessible(true);

        StringBuilder buf = new StringBuilder();
        printListMethod.invoke(servlet, buf, manager);
        String html = buf.toString();

        // The stack trace should be escaped – '<' becomes &lt; etc.
        String escaped = Transform.escapeTags(ex.toString());
        assertTrue(html.contains(escaped));
        // The surrounding <pre> tag must be present
        assertTrue(html.contains("<pre>"));
        assertTrue(html.contains("</pre>"));
    }

    /* --------------------------------------------------------------
     *  Tests for the public service() method
     * -------------------------------------------------------------- */

    @Test
    public void testServiceGeneratesHtmlWithoutClear() throws Exception {
        // Prepare request/response mocks
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        HttpServletResponse response = Mockito.mock(HttpServletResponse.class);

        Mockito.when(request.getContextPath()).thenReturn("/myapp");
        Mockito.when(request.getParameter("submit")).thenReturn(null);

        // Fill manager with two dummy statuses
        DummyStatusManager manager = new DummyStatusManager();
        manager.add(new DummyStatus(Status.INFO, ViewStatusMessagesServletBaseTest.class, "msg1"));
        manager.add(new DummyStatus(Status.ERROR, ViewStatusMessagesServletBaseTest.class, "msg2"));

        // Capture servlet output
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        Mockito.when(response.getWriter()).thenReturn(pw);

        TestServlet servlet = new TestServlet(manager, "<h1>Page Title</h1>");
        servlet.service(request, response);

        pw.flush();
        String output = sw.toString();

        // Basic structure checks
        assertTrue(output.contains("<html>"));
        assertTrue(output.contains("<head>"));
        assertTrue(output.contains("<body>"));
        assertTrue(output.contains("<h1>Page Title</h1>"));
        assertTrue(output.contains("<form method=\"POST\">"));
        assertTrue(output.contains("name=\"submit\""));
        assertTrue(output.contains("value=\"Clear\""));

        // CSS must be present (look for a known rule)
        assertTrue(output.contains(".warn  { font-weight: bold; color: #FF6600;}"));

        // Table and rows
        assertTrue(output.contains("<table>"));
        assertTrue(output.contains("msg1"));
        assertTrue(output.contains("msg2"));

        // Verify that count was reset (odd/even alternation)
        // The first row should be odd, second even
        assertTrue(output.indexOf("class=\"odd\"") < output.indexOf("class=\"even\""));
    }

    @Test
    public void testServiceClearParameterTriggersClear() throws Exception {
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        HttpServletResponse response = Mockito.mock(HttpServletResponse.class);

        Mockito.when(request.getContextPath()).thenReturn("/app");
        Mockito.when(request.getParameter("submit")).thenReturn("Clear"); // case‑insensitive match

        DummyStatusManager manager = new DummyStatusManager();
        manager.add(new DummyStatus(Status.INFO, this, "pre‑clear"));

        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        Mockito.when(response.getWriter()).thenReturn(pw);

        TestServlet servlet = new TestServlet(manager, "<h2>Clear Test</h2>");
        servlet.service(request, response);
        pw.flush();

        // After service the manager must have been cleared and contain exactly one entry
        // (the InfoStatus added by the servlet). Our DummyStatusManager does not know
        // about InfoStatus, but we can assert that clear() was invoked.
        assertTrue("clear() should have been called", manager.isCleared());
        // The original entry must have been removed
        assertEquals(0, manager.getCopyOfStatusList().size());
    }
}
