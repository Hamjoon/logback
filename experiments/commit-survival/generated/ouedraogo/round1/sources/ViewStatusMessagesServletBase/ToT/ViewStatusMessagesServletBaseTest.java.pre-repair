package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.Transform;
import ch.qos.logback.core.util.CachingDateFormatter;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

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
 *   <li>CSS generation (printCSS)</li>
 *   <li>Status level conversion (statusLevelAsString)</li>
 *   <li>Origin abbreviation (abbreviatedOrigin)</li>
 *   <li>Header rendering (printHeader)</li>
 *   <li>List rendering including even/odd row handling (printList / printStatus)</li>
 *   <li>Throwable rendering and HTML‑escaping (printThrowable)</li>
 *   <li>Full servlet service flow – normal rendering and null‑manager handling</li>
 * </ul>
 *
 * No external mocking of library interfaces (Status, StatusManager) is performed.
 * Simple concrete implementations are provided inside the test class.
 */
public class ViewStatusMessagesServletBaseTest {

    /* --------------------------------------------------------------------- */
    /* Helper concrete implementations of library interfaces                */
    /* --------------------------------------------------------------------- */

    /** Minimal {@link Status} implementation used only for testing. */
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

        @Override public int INFO() { return INFO; }
        @Override public int WARN() { return WARN; }
        @Override public int ERROR() { return ERROR; }

        @Override public int getLevel() { return level; }
        @Override public int getEffectiveLevel() { return level; }
        @Override public Object getOrigin() { return origin; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public Long getDate() { return null; }
        @Override public long getTimestamp() { return timestamp; }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) { /* no‑op */ }
        @Override public boolean remove(Status child) { return false; }
        @Override public java.util.Iterator<Status> iterator() { return Collections.emptyIterator(); }
    }

    /** Minimal {@link StatusManager} implementation used only for testing. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> list = new ArrayList<>();
        private boolean cleared = false;

        @Override public void add(Status status) { list.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(list); }
        @Override public int getCount() { return list.size(); }
        @Override public boolean add(StatusListener listener) { return false; }
        @Override public void remove(StatusListener listener) { /* no‑op */ }
        @Override public void clear() { cleared = true; list.clear(); }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }

        boolean isCleared() { return cleared; }
    }

    /** Concrete servlet that supplies a fixed page title and a configurable manager. */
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
        Mockito.when(request.getContextPath()).thenReturn("/app");
    }

    /* --------------------------------------------------------------------- */
    /* 1. printCSS – basic sanity check                                      */
    /* --------------------------------------------------------------------- */
    @Test
    public void testPrintCSSProducesExpectedContent() throws Exception {
        TestServlet servlet = new TestServlet(null, "");
        PrintWriter pw = new PrintWriter(new StringWriter());
        servlet.printCSS("/app", pw);
        String css = pw.toString();

        // Verify a few distinctive lines are present
        assertThat(css, containsString(".warn  { font-weight: bold; color: #FF6600;}"));
        assertThat(css, containsString(".error { font-weight: bold; color: #CC0000;}"));
        assertThat(css, containsString("tr.header { background: #596ED5;"));
        // Ensure the platform line‑separator constant is used
        assertThat(css, containsString(CoreConstants.LINE_SEPARATOR));
    }

    /* --------------------------------------------------------------------- */
    /* 2. statusLevelAsString – all defined levels + unknown                */
    /* --------------------------------------------------------------------- */
    @Test
    public void testStatusLevelAsString() {
        TestServlet servlet = new TestServlet(null, "");

        // INFO
        Status info = new SimpleStatus(Status.INFO, null, "info");
        assertEquals("INFO", servlet.statusLevelAsString(info));

        // WARN – must be wrapped in a span with class "warn"
        Status warn = new SimpleStatus(Status.WARN, null, "warn");
        assertEquals("<span class=\"warn\">WARN</span>", servlet.statusLevelAsString(warn));

        // ERROR – must be wrapped in a span with class "error"
        Status error = new SimpleStatus(Status.ERROR, null, "error");
        assertEquals("<span class=\"error\">ERROR</span>", servlet.statusLevelAsString(error));

        // Unknown level – the method returns null
        Status unknown = new SimpleStatus(999, null, "unknown");
        assertNull(servlet.statusLevelAsString(unknown));
    }

    /* --------------------------------------------------------------------- */
    /* 3. abbreviatedOrigin – null, simple name, fully qualified name       */
    /* --------------------------------------------------------------------- */
    @Test
    public void testAbbreviatedOrigin() {
        TestServlet servlet = new TestServlet(null, "");

        // null origin
        Status sNull = new SimpleStatus(Status.INFO, null, "msg");
        assertNull(servlet.abbreviatedOrigin(sNull));

        // origin with simple class name
        class SimpleOrigin {}
        Status sSimple = new SimpleStatus(Status.INFO, new SimpleOrigin(), "msg");
        assertEquals("SimpleOrigin", servlet.abbreviatedOrigin(sSimple));

        // origin with fully qualified name
        Status sFqn = new SimpleStatus(Status.INFO, new java.util.ArrayList<>(), "msg");
        assertEquals("ArrayList", servlet.abbreviatedOrigin(sFqn));
    }

    /* --------------------------------------------------------------------- */
    /* 4. printHeader – exact markup verification                             */
    /* --------------------------------------------------------------------- */
    @Test
    public void testPrintHeader() {
        TestServlet servlet = new TestServlet(null, "");
        StringBuilder buf = new StringBuilder();
        servlet.printHeader(buf);
        String expected =
                "  <tr class=\"header\">\r\n" +
                "    <th>Date </th>\r\n" +
                "    <th>Level</th>\r\n" +
                "    <th>Origin</th>\r\n" +
                "    <th>Message</th>\r\n" +
                "  </tr>\r\n";
        assertEquals(expected, buf.toString());
    }

    /* --------------------------------------------------------------------- */
    /* 5. printList / printStatus – even/odd row handling and data content   */
    /* --------------------------------------------------------------------- */
    @Test
    public void testPrintListRendersRowsWithEvenOddClasses() {
        SimpleStatusManager manager = new SimpleStatusManager();
        // Two statuses to exercise both even and odd row classes
        manager.add(new SimpleStatus(Status.INFO, new StringBuilder(), "first"));
        manager.add(new SimpleStatus(Status.WARN, new Integer(5), "second"));

        TestServlet servlet = new TestServlet(manager, "<h1>Title</h1>");
        StringBuilder buf = new StringBuilder();
        servlet.printList(buf, manager);
        String html = buf.toString();

        // Verify outer table tags are present
        assertThat(html, startsWith("<table>\r\n"));
        assertThat(html, containsString("</table>\r\n"));

        // Verify header appears
        assertThat(html, containsString("<tr class=\"header\">"));

        // First row should be odd (count starts at 0, then incremented to 1)
        assertThat(html, containsString("<tr class=\"odd\">"));
        // Second row should be even
        assertThat(html, containsString("<tr class=\"even\">"));

        // Verify that the level strings are correctly rendered
        assertThat(html, containsString("<td class=\"level\">INFO</td>"));
        assertThat(html, containsString("<td class=\"level\"><span class=\"warn\">WARN</span></td>"));

        // Verify origin abbreviation
        assertThat(html, containsString("<td>StringBuilder</td>"));
        assertThat(html, containsString("<td>Integer</td>"));
    }

    /* --------------------------------------------------------------------- */
    /* 6. printThrowable – stack‑trace is escaped correctly                    */
    /* --------------------------------------------------------------------- */
    @Test
    public void testPrintThrowableEscapesHtml() {
        SimpleStatusManager manager = new SimpleStatusManager();
        Exception ex = new IllegalArgumentException("<illegal> & \"quote\"");
        manager.add(new SimpleStatus(Status.ERROR, this, "boom", ex, System.currentTimeMillis()));

        TestServlet servlet = new TestServlet(manager, "");
        StringBuilder buf = new StringBuilder();
        servlet.printList(buf, manager);
        String html = buf.toString();

        // The exception row must exist
        assertThat(html, containsString("class=\"exception\""));
        // The raw '<' character from the exception message must be escaped
        String escaped = Transform.escapeTags(ex.toString());
        assertThat(html, containsString(escaped));
    }

    /* --------------------------------------------------------------------- */
    /* 7. service – normal rendering (non‑null manager)                      */
    /* --------------------------------------------------------------------- */
    @Test
    public void testServiceRendersFullPageWhenManagerPresent() throws Exception {
        SimpleStatusManager manager = new SimpleStatusManager();
        manager.add(new SimpleStatus(Status.INFO, this, "hello"));
        TestServlet servlet = new TestServlet(manager, "<title>Test Page</title>");

        // No request parameters – CLEAR branch not taken
        Mockito.when(request.getParameter(ViewStatusMessagesServletBase.SUBMIT)).thenReturn(null);

        servlet.service(request, response);

        String out = responseWriter.toString();

        // Basic HTML structure
        assertThat(out, startsWith("<html>\r\n<head>\r\n"));
        assertThat(out, containsString("<title>Test Page</title>")); // page title injected
        // Form must be present
        assertThat(out, containsString("<form method=\"POST\">"));
        // Table with at least one row (the status we added)
        assertThat(out, containsString("hello"));
        // Footer tags
        assertThat(out, endsWith("</html>\r\n"));
    }

    /* --------------------------------------------------------------------- */
    /* 8. service – manager is null (fallback message)                        */
    /* --------------------------------------------------------------------- */
    @Test
    public void testServiceHandlesNullStatusManagerGracefully() throws Exception {
        TestServlet servlet = new TestServlet(null, "<title>Null Manager</title>");
        Mockito.when(request.getParameter(ViewStatusMessagesServletBase.SUBMIT)).thenReturn(null);

        servlet.service(request, response);
        String out = responseWriter.toString();

        // The special fallback message must appear
        assertThat(out, containsString("Could not find status manager"));
        // No NullPointerException should have been thrown – test passes if we reach here
    }
}
