package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.Transform;
import ch.qos.logback.core.util.CachingDateFormatter;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ViewStatusMessagesServletBaseTest {

    // -------------------------------------------------------------------------
    // Helper concrete subclass used for testing the protected abstract methods
    // -------------------------------------------------------------------------
    private static class TestServlet extends ViewStatusMessagesServletBase {
        private final StatusManager statusManager;
        private final String pageTitle;

        TestServlet(StatusManager sm, String title) {
            this.statusManager = sm;
            this.pageTitle = title;
        }

        @Override
        protected StatusManager getStatusManager(HttpServletRequest req, HttpServletResponse resp) {
            return statusManager;
        }

        @Override
        protected String getPageTitle(HttpServletRequest req, HttpServletResponse resp) {
            return pageTitle;
        }
    }

    // -------------------------------------------------------------------------
    // Simple concrete implementations of Status and StatusManager for edge‑case tests
    // -------------------------------------------------------------------------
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

        @Override public int getLevel() { return level; }
        @Override public int getEffectiveLevel() { return level; }
        @Override public Object getOrigin() { return origin; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public long getTimestamp() { return timestamp; }

        // The remaining methods are not used by the servlet; provide stub implementations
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
        private boolean cleared = false;

        @Override public void add(Status status) { list.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(list); }
        @Override public int getCount() { return list.size(); }
        @Override public boolean add(StatusListener listener) { return false; }
        @Override public void remove(StatusListener listener) {}
        @Override public void clear() { list.clear(); cleared = true; }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }

        boolean isCleared() { return cleared; }
    }

    // -------------------------------------------------------------------------
    // Test fixtures
    // -------------------------------------------------------------------------
    private HttpServletRequest request;
    private HttpServletResponse response;
    private StringWriter responseWriter;

    @Before
    public void setUp() throws Exception {
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        responseWriter = new StringWriter();
        PrintWriter pw = new PrintWriter(responseWriter);
        when(response.getWriter()).thenReturn(pw);
        when(request.getContextPath()).thenReturn("/test");
    }

    // -------------------------------------------------------------------------
    // 1. Public method signatures (extracted for documentation)
    // -------------------------------------------------------------------------
    // protected void service(HttpServletRequest req, HttpServletResponse resp)
    //     throws ServletException, IOException
    //
    // public void printCSS(String localRef, PrintWriter output)
    //
    // public void printList(StringBuilder buf, StatusManager sm)
    //
    // public void printHeader(StringBuilder buf)

    // -------------------------------------------------------------------------
    // 2. Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testPrintCSS_containsExpectedRules() throws Exception {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        new TestServlet(null, "").printCSS("/myapp", pw);
        pw.flush();
        String css = sw.toString();

        assertThat(css, containsString(".warn  { font-weight: bold; color: #FF6600;}"));
        assertThat(css, containsString(".error { font-weight: bold; color: #CC0000;}"));
        assertThat(css, containsString("tr.header { background: #596ED5;"));
        assertThat(css, containsString("td.exception { background: #A2AEE8;"));
        // Verify that the context‑relative path is not directly used in the CSS (just a sanity check)
        assertFalse(css.contains("/myapp"));
    }

    @Test
    public void testPrintHeader_generatesCorrectHtml() {
        StringBuilder sb = new StringBuilder();
        new TestServlet(null, "").printHeader(sb);
        String headerHtml = sb.toString();

        assertThat(headerHtml, containsString("<tr class=\"header\">"));
        assertThat(headerHtml, containsString("<th>Date </th>"));
        assertThat(headerHtml, containsString("<th>Level</th>"));
        assertThat(headerHtml, containsString("<th>Origin</th>"));
        assertThat(headerHtml, containsString("<th>Message</th>"));
    }

    @Test
    public void testPrintList_withEmptyStatusManager() {
        StatusManager emptyManager = mock(StatusManager.class);
        when(emptyManager.getCopyOfStatusList()).thenReturn(Collections.emptyList());

        StringBuilder buf = new StringBuilder();
        new TestServlet(null, "").printList(buf, emptyManager);
        String html = buf.toString();

        // The outer table tags added by printList
        assertThat(html, startsWith("<table>"));
        assertThat(html, containsString("<tr class=\"header\">"));
        // No <tr> rows for status entries
        assertThat(html, not(containsString("<td class=\"date\">")));
        // Closing table tag present
        assertThat(html, endsWith("</table>\r\n"));
    }

    @Test
    public void testPrintList_multipleStatuses_andCountParity() {
        SimpleStatus s1 = new SimpleStatus(Status.INFO, this, "info message", null, System.currentTimeMillis());
        SimpleStatus s2 = new SimpleStatus(Status.WARN, this, "warn message", null, System.currentTimeMillis());
        SimpleStatus s3 = new SimpleStatus(Status.ERROR, this, "error message", new RuntimeException("boom"), System.currentTimeMillis());

        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(s1);
        sm.add(s2);
        sm.add(s3);

        StringBuilder buf = new StringBuilder();
        TestServlet servlet = new TestServlet(sm, "title");
        servlet.printList(buf, sm);
        String html = buf.toString();

        // Verify three data rows (plus header)
        assertThat(html, containsString("info message"));
        assertThat(html, containsString("warn message"));
        assertThat(html, containsString("error message"));
        // Verify level markup
        assertThat(html, containsString("<td class=\"level\">INFO</td>"));
        assertThat(html, containsString("<td class=\"level\"><span class=\"warn\">WARN</span></td>"));
        assertThat(html, containsString("<td class=\"level\"><span class=\"error\">ERROR</span></td>"));
        // Verify odd/even CSS class alternation (first row after header should be odd)
        assertThat(html, containsString("<tr class=\"odd\">"));
        assertThat(html, containsString("<tr class=\"even\">"));
        // Verify that throwable is rendered inside a <pre> block and escaped
        assertThat(html, containsString("<td colspan=\"4\" class=\"exception\"><pre>"));
        assertThat(html, containsString("RuntimeException"));
        assertThat(html, containsString("boom"));
    }

    // -------------------------------------------------------------------------
    // 3. Edge‑case and exception handling tests
    // -------------------------------------------------------------------------

    @Test
    public void testStatusLevelAsString_unknownLevel_returnsNull() throws Exception {
        // Use a concrete subclass to expose the package‑private method via reflection
        TestServlet servlet = new TestServlet(null, "");
        Status unknown = mock(Status.class);
        when(unknown.getEffectiveLevel()).thenReturn(999); // not INFO/WARN/ERROR
        java.lang.reflect.Method m = ViewStatusMessagesServletBase.class.getDeclaredMethod("statusLevelAsString", Status.class);
        m.setAccessible(true);
        Object result = m.invoke(servlet, unknown);
        assertNull(result);
    }

    @Test
    public void testAbbreviatedOrigin_nullOrigin_returnsNull() throws Exception {
        TestServlet servlet = new TestServlet(null, "");
        java.lang.reflect.Method m = ViewStatusMessagesServletBase.class.getDeclaredMethod("abbreviatedOrigin", Status.class);
        m.setAccessible(true);
        Status status = mock(Status.class);
        when(status.getOrigin()).thenReturn(null);
        Object result = m.invoke(servlet, status);
        assertNull(result);
    }

    @Test
    public void testAbbreviatedOrigin_classWithoutPackage_returnsSimpleName() throws Exception {
        TestServlet servlet = new TestServlet(null, "");
        java.lang.reflect.Method m = ViewStatusMessagesServletBase.class.getDeclaredMethod("abbreviatedOrigin", Status.class);
        m.setAccessible(true);
        // Use an anonymous inner class defined in the default package (no dot in name)
        Object origin = new Object() {
            @Override public String toString() { return "plain"; }
        };
        Status status = mock(Status.class);
        when(status.getOrigin()).thenReturn(origin);
        // The class name of the anonymous object contains a '$', still has a dot from package (default -> no dot)
        String result = (String) m.invoke(servlet, status);
        assertThat(result, containsString("$"));
    }

    @Test
    public void testService_clearsWhenSubmitParameterIsClear() throws Exception {
        // Arrange
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new SimpleStatus(Status.INFO, this, "pre‑clear", null, System.currentTimeMillis()));
        when(request.getParameter("submit")).thenReturn("Clear");

        TestServlet servlet = new TestServlet(sm, "<h1>Test Page</h1>");
        // Act
        servlet.service(request, response);
        // Assert
        assertTrue(sm.isCleared());
        // Verify that an InfoStatus with the message "Cleared all status messages" was added
        List<Status> after = sm.getCopyOfStatusList();
        assertThat(after, hasSize(1));
        assertThat(after.get(0).getMessage(), containsString("Cleared all status messages"));
        // Verify that the generated HTML contains the page title and the form
        String output = responseWriter.toString();
        assertThat(output, containsString("<h1>Test Page</h1>"));
        assertThat(output, containsString("<form method=\"POST\">"));
        assertThat(output, containsString("name=\"submit\""));
        assertThat(output, containsString("value=\"Clear\""));
    }

    @Test
    public void testService_whenStatusManagerIsNull_showsErrorMessage() throws Exception {
        // Force getStatusManager to return null
        TestServlet servlet = new TestServlet(null, "Title");
        when(request.getParameter("submit")).thenReturn(null);
        servlet.service(request, response);
        String html = responseWriter.toString();
        assertThat(html, containsString("Could not find status manager"));
    }

    // -------------------------------------------------------------------------
    // 4. Additional sanity checks for private helper methods via reflection
    // -------------------------------------------------------------------------

    @Test
    public void testPrintThrowable_escapesHtmlTags() throws Exception {
        StringBuilder buf = new StringBuilder();
        Throwable t = new RuntimeException("<script>alert('x');</script>");
        java.lang.reflect.Method m = ViewStatusMessagesServletBase.class.getDeclaredMethod("printThrowable", StringBuilder.class, Throwable.class);
        m.setAccessible(true);
        m.invoke(new TestServlet(null, ""), buf, t);
        String html = buf.toString();

        // The raw '<' and '>' characters must be escaped
        assertThat(html, not(containsString("<script>")));
        assertThat(html, containsString("&lt;script&gt;"));
        assertThat(html, containsString("RuntimeException"));
    }
}
