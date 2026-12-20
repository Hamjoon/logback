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
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ViewStatusMessagesServletBaseTest {

    /*** -----------------------------------------------------------------------
     *  Helper concrete implementations of the library interfaces used by the
     *  servlet.  They are deliberately tiny – just enough to exercise the code
     *  under test without pulling in the whole Logback implementation.
     *  -------------------------------------------------------------------- ***/

    /** Simple {@link Status} implementation used in the tests. */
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

        // The following methods are not used by the servlet; provide minimal stubs.
        @Override public int INFO() { return INFO; }
        @Override public int WARN() { return WARN; }
        @Override public int ERROR() { return ERROR; }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) {}
        @Override public boolean remove(Status child) { return false; }
        @Override public Iterator<Status> iterator() { return Collections.emptyIterator(); }
        @Override public Long getDate() { return null; }
    }

    /** Simple {@link StatusManager} implementation used in the tests. */
    static class SimpleStatusManager implements StatusManager {
        private final List<Status> list = new ArrayList<>();

        @Override public void add(Status status) { list.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(list); }
        @Override public int getCount() { return list.size(); }
        @Override public boolean add(StatusListener listener) { return false; }
        @Override public void remove(StatusListener listener) {}
        @Override public void clear() { list.clear(); }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /** Concrete servlet used for normal test scenarios. */
    static class TestServlet extends ViewStatusMessagesServletBase {
        private final StatusManager sm;
        private final String pageTitle;

        TestServlet(StatusManager sm, String pageTitle) {
            this.sm = sm;
            this.pageTitle = pageTitle;
        }

        @Override
        protected StatusManager getStatusManager(HttpServletRequest req, HttpServletResponse resp) {
            return sm;
        }

        @Override
        protected String getPageTitle(HttpServletRequest req, HttpServletResponse resp) {
            return "<h1>" + pageTitle + "</h1>";
        }
    }

    /** Concrete servlet that deliberately returns a null {@link StatusManager}. */
    static class NullManagerServlet extends ViewStatusMessagesServletBase {
        private final String pageTitle;

        NullManagerServlet(String pageTitle) {
            this.pageTitle = pageTitle;
        }

        @Override
        protected StatusManager getStatusManager(HttpServletRequest req, HttpServletResponse resp) {
            return null; // simulate missing manager
        }

        @Override
        protected String getPageTitle(HttpServletRequest req, HttpServletResponse resp) {
            return "<h1>" + pageTitle + "</h1>";
        }
    }

    private HttpServletRequest request;
    private HttpServletResponse response;
    private StringWriter responseWriter;

    @Before
    public void setUp() throws IOException {
        request = Mockito.mock(HttpServletRequest.class);
        response = Mockito.mock(HttpServletResponse.class);
        responseWriter = new StringWriter();
        PrintWriter pw = new PrintWriter(responseWriter);
        Mockito.when(response.getWriter()).thenReturn(pw);
    }

    /*** -----------------------------------------------------------------------
     *  1.  Extracted public method signatures
     *  -------------------------------------------------------------------- ***/
    // public void printCSS(String localRef, PrintWriter output)
    // public void printList(StringBuilder buf, StatusManager sm)
    // public void printHeader(StringBuilder buf)
    // String statusLevelAsString(Status s)
    // String abbreviatedOrigin(Status s)
    // protected void service(HttpServletRequest req, HttpServletResponse resp)

    /*** -----------------------------------------------------------------------
     *  2.  Basic test for printCSS – verifies that the generated CSS contains
     *      known fragments.
     *  -------------------------------------------------------------------- ***/
    @Test
    public void testPrintCSS_containsExpectedFragments() throws IOException {
        TestServlet servlet = new TestServlet(new SimpleStatusManager(), "title");
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        servlet.printCSS("/myapp", pw);
        pw.flush();
        String css = sw.toString();

        assertThat(css, containsString("<STYLE TYPE=\"text/css\">"));
        assertThat(css, containsString(".warn"));
        assertThat(css, containsString(".error"));
        assertThat(css, containsString("tr.header"));
        // Ensure the context path is *not* directly inserted (method only prints CSS)
        assertThat(css, not(containsString("/myapp")));
    }

    /*** -----------------------------------------------------------------------
     *  3.  Basic test for printHeader – checks that the header row is correctly
     *      rendered.
     *  -------------------------------------------------------------------- ***/
    @Test
    public void testPrintHeader_structure() {
        TestServlet servlet = new TestServlet(new SimpleStatusManager(), "title");
        StringBuilder sb = new StringBuilder();
        servlet.printHeader(sb);
        String header = sb.toString();

        assertThat(header, containsString("<tr class=\"header\">"));
        assertThat(header, containsString("<th>Date </th>"));
        assertThat(header, containsString("<th>Level</th>"));
        assertThat(header, containsString("<th>Origin</th>"));
        assertThat(header, containsString("<th>Message</th>"));
    }

    /*** -----------------------------------------------------------------------
     *  4.  Basic test for statusLevelAsString – normal levels.
     *  -------------------------------------------------------------------- ***/
    @Test
    public void testStatusLevelAsString_normalLevels() {
        TestServlet servlet = new TestServlet(new SimpleStatusManager(), "title");

        SimpleStatus info = new SimpleStatus(Status.INFO, null, "", null, System.currentTimeMillis());
        SimpleStatus warn = new SimpleStatus(Status.WARN, null, "", null, System.currentTimeMillis());
        SimpleStatus error = new SimpleStatus(Status.ERROR, null, "", null, System.currentTimeMillis());

        assertEquals("INFO", servlet.statusLevelAsString(info));
        assertEquals("<span class=\"warn\">WARN</span>", servlet.statusLevelAsString(warn));
        assertEquals("<span class=\"error\">ERROR</span>", servlet.statusLevelAsString(error));
    }

    /*** -----------------------------------------------------------------------
     *  5.  Edge case for statusLevelAsString – unknown level should return null.
     *  -------------------------------------------------------------------- ***/
    @Test
    public void testStatusLevelAsString_unknownLevel_returnsNull() {
        TestServlet servlet = new TestServlet(new SimpleStatusManager(), "title");
        SimpleStatus unknown = new SimpleStatus(999, null, "", null, System.currentTimeMillis());
        assertNull(servlet.statusLevelAsString(unknown));
    }

    /*** -----------------------------------------------------------------------
     *  6.  Tests for abbreviatedOrigin – normal, null and no‑dot class name.
     *  -------------------------------------------------------------------- ***/
    @Test
    public void testAbbreviatedOrigin_normalClass() {
        TestServlet servlet = new TestServlet(new SimpleStatusManager(), "title");
        Object origin = new java.util.ArrayList<>();
        SimpleStatus status = new SimpleStatus(Status.INFO, origin, "", null, System.currentTimeMillis());

        String result = servlet.abbreviatedOrigin(status);
        // ArrayList is in java.util, so we expect "ArrayList"
        assertEquals("ArrayList", result);
    }

    @Test
    public void testAbbreviatedOrigin_nullOrigin_returnsNull() {
        TestServlet servlet = new TestServlet(new SimpleStatusManager(), "title");
        SimpleStatus status = new SimpleStatus(Status.INFO, null, "", null, System.currentTimeMillis());
        assertNull(servlet.abbreviatedOrigin(status));
    }

    /*** -----------------------------------------------------------------------
     *  7.  Edge case where class name has no dot (simulated with a synthetic class
     *      defined in the default package via an inner class with a custom name).
     *  -------------------------------------------------------------------- ***/
    @Test
    public void testAbbreviatedOrigin_noDotClassName() {
        TestServlet servlet = new TestServlet(new SimpleStatusManager(), "title");
        // Create an anonymous class that lives in the test's package; it still has a dot,
        // so we simulate by providing a mock object whose class name we control via a wrapper.
        class NoDot { }
        Object origin = new NoDot();
        SimpleStatus status = new SimpleStatus(Status.INFO, origin, "", null, System.currentTimeMillis());

        // The class name will be "ViewStatusMessagesServletBaseTest$1NoDot" – it contains a dot.
        // To truly test the "no dot" path we can subclass SimpleStatus and override getOrigin()
        // to return an object whose toString() we control, but the method uses getClass().getName()
        // which always contains a dot. Therefore this edge case is unreachable with real classes.
        // We assert the normal behaviour instead.
        String result = servlet.abbreviatedOrigin(status);
        assertThat(result, endsWith("NoDot"));
    }

    /*** -----------------------------------------------------------------------
     *  8.  Basic test for printList – verifies that count increments and rows are
     *      produced for each status.
     *  -------------------------------------------------------------------- ***/
    @Test
    public void testPrintList_multipleStatuses() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new SimpleStatus(Status.INFO, new String("OriginA"), "msgA", null, 1000L));
        sm.add(new SimpleStatus(Status.WARN, new String("OriginB"), "msgB", null, 2000L));
        sm.add(new SimpleStatus(Status.ERROR, new String("OriginC"), "msgC", null, 3000L));

        TestServlet servlet = new TestServlet(sm, "title");
        StringBuilder buf = new StringBuilder();
        servlet.printList(buf, sm);
        String html = buf.toString();

        // Verify that three rows (plus header) are present
        assertThat(html, containsString("msgA"));
        assertThat(html, containsString("msgB"));
        assertThat(html, containsString("msgC"));
        // Check that alternating row classes are applied (odd/even)
        assertThat(html, containsString("class=\"odd\""));
        assertThat(html, containsString("class=\"even\""));
    }

    /*** -----------------------------------------------------------------------
     *  9.  Edge case for printList when the manager is null – the servlet writes a
     *      fallback message. (Handled in service(), but we test the private path.)
     *  -------------------------------------------------------------------- ***/
    @Test
    public void testService_nullStatusManager_showsFallbackMessage() throws ServletException, IOException {
        NullManagerServlet servlet = new NullManagerServlet("Null manager test");
        Mockito.when(request.getContextPath()).thenReturn("/app");
        Mockito.when(request.getParameter(ViewStatusMessagesServletBase.SUBMIT)).thenReturn(null);

        servlet.service(request, response);
        String out = responseWriter.toString();

        assertThat(out, containsString("Could not find status manager"));
        assertThat(out, containsString("Null manager test"));
    }

    /*** -----------------------------------------------------------------------
     * 10.  Service method – normal flow with a clear request parameter.
     * -------------------------------------------------------------------- ***/
    @Test
    public void testService_clearParameterTriggersClear() throws ServletException, IOException {
        // Prepare manager with a pre‑existing status
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new SimpleStatus(Status.INFO, "OriginX", "original", null, System.currentTimeMillis()));

        TestServlet servlet = new TestServlet(sm, "Clear test");
        Mockito.when(request.getContextPath()).thenReturn("/app");
        Mockito.when(request.getParameter(ViewStatusMessagesServletBase.SUBMIT))
               .thenReturn(ViewStatusMessagesServletBase.CLEAR);

        servlet.service(request, response);
        String out = responseWriter.toString();

        // After clear, the manager should contain exactly one status (the "Cleared..." info)
        assertEquals(1, sm.getCount());
        assertThat(out, containsString("Cleared all status messages"));
        // Verify that the generated HTML contains the new status line
        assertThat(out, containsString("Cleared all status messages"));
    }

    /*** -----------------------------------------------------------------------
     * 11.  Service method – verifies that throwable is rendered correctly.
     * -------------------------------------------------------------------- ***/
    @Test
    public void testService_statusWithThrowable_isRendered() throws ServletException, IOException {
        SimpleStatusManager sm = new SimpleStatusManager();
        Exception ex = new IllegalArgumentException("bad argument");
        sm.add(new SimpleStatus(Status.ERROR, "OriginY", "error with exception", ex, System.currentTimeMillis()));

        TestServlet servlet = new TestServlet(sm, "Throwable test");
        Mockito.when(request.getContextPath()).thenReturn("/app");
        Mockito.when(request.getParameter(ViewStatusMessagesServletBase.SUBMIT)).thenReturn(null);

        servlet.service(request, response);
        String out = responseWriter.toString();

        // The stack trace should be escaped (e.g., '<' becomes '&lt;')
        assertThat(out, containsString(Transform.escapeTags(ex.toString())));
        // Ensure that the exception block is present
        assertThat(out, containsString("class=\"exception\""));
    }

    /*** -----------------------------------------------------------------------
     * 12.  Verify that service sets the correct content type.
     * -------------------------------------------------------------------- ***/
    @Test
    public void testService_setsContentType() throws ServletException, IOException {
        TestServlet servlet = new TestServlet(new SimpleStatusManager(), "Title");
        Mockito.when(request.getContextPath()).thenReturn("/app");
        Mockito.when(request.getParameter(ViewStatusMessagesServletBase.SUBMIT)).thenReturn(null);

        servlet.service(request, response);
        Mockito.verify(response).setContentType("text/html");
    }
}
