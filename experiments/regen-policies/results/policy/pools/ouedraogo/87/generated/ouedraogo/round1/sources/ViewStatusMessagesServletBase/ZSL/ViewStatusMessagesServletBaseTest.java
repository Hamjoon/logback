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

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive JUnit4 test suite for {@link ViewStatusMessagesServletBase}.
 * <p>
 * The test creates concrete stub implementations of {@link Status} and {@link StatusManager}
 * (the library provides only interfaces).  Real servlet request/response objects are
 * mocked with Mockito because they belong to the Jakarta servlet API, not to the Logback
 * library.
 * </p>
 */
public class ViewStatusMessagesServletBaseTest {

    // -------------------------------------------------------------------------
    // Helper concrete implementations of Logback interfaces
    // -------------------------------------------------------------------------

    /**
     * Minimal {@link Status} implementation used for testing.
     */
    private static class TestStatus implements Status {
        static final int INFO = 0;
        static final int WARN = 1;
        static final int ERROR = 2;

        private final int level;
        private final int effectiveLevel;
        private final Object origin;
        private final String message;
        private final Throwable throwable;
        private final long timestamp;

        TestStatus(int level, int effectiveLevel, Object origin, String message, Throwable throwable, long timestamp) {
            this.level = level;
            this.effectiveLevel = effectiveLevel;
            this.origin = origin;
            this.message = message;
            this.throwable = throwable;
            this.timestamp = timestamp;
        }

        @Override public int getLevel() { return level; }

        @Override public int getEffectiveLevel() { return effectiveLevel; }

        @Override public Object getOrigin() { return origin; }

        @Override public String getMessage() { return message; }

        @Override public Throwable getThrowable() { return throwable; }

        @Override public long getTimestamp() { return timestamp; }

        // ----- Unused methods for the purpose of this test -------------------
        @Override public Long getDate() { return null; }

        @Override public boolean hasChildren() { return false; }

        @Override public void add(Status child) { /* no‑op */ }

        @Override public boolean remove(Status child) { return false; }

        @Override public java.util.Iterator<Status> iterator() { return Collections.emptyIterator(); }
    }

    /**
     * Minimal {@link StatusManager} implementation used for testing.
     */
    private static class TestStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) {
            statusList.add(status);
        }

        @Override public List<Status> getCopyOfStatusList() {
            // Return a shallow copy to mimic the real contract.
            return new ArrayList<>(statusList);
        }

        @Override public int getCount() {
            return statusList.size();
        }

        @Override public boolean add(StatusListener listener) { return false; }

        @Override public void remove(StatusListener listener) { /* no‑op */ }

        @Override public void clear() {
            statusList.clear();
        }

        @Override public List<StatusListener> getCopyOfStatusListenerList() {
            return Collections.emptyList();
        }
    }

    // -------------------------------------------------------------------------
    // Concrete servlet used for the tests
    // -------------------------------------------------------------------------

    /**
     * Concrete subclass of the abstract servlet that supplies a {@link TestStatusManager}
     * and a simple page title.
     */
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
    // Test fixtures
    // -------------------------------------------------------------------------

    private HttpServletRequest request;
    private HttpServletResponse response;
    private StringWriter responseWriter;

    @Before
    public void setUp() throws IOException {
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        responseWriter = new StringWriter();
        when(response.getWriter()).thenReturn(new PrintWriter(responseWriter));
    }

    // -------------------------------------------------------------------------
    // Individual test cases
    // -------------------------------------------------------------------------

    @Test
    public void testServiceGeneratesHtmlStructureAndRendersStatuses() throws ServletException, IOException {
        // Arrange
        TestStatusManager manager = new TestStatusManager();
        // two statuses: INFO and WARN
        manager.add(new TestStatus(TestStatus.INFO, TestStatus.INFO, this, "Info message", null, System.currentTimeMillis()));
        manager.add(new TestStatus(TestStatus.WARN, TestStatus.WARN, this, "Warn message", null, System.currentTimeMillis()));

        when(request.getContextPath()).thenReturn("/myapp");
        when(request.getParameter("submit")).thenReturn(null); // not a clear request

        TestServlet servlet = new TestServlet(manager, "<h1>Test Page</h1>");

        // Act
        servlet.service(request, response);

        // Assert
        String html = responseWriter.toString();

        // Basic structure
        assertThat(html, containsString("<html>"));
        assertThat(html, containsString("<head>"));
        assertThat(html, containsString("<body>"));
        assertThat(html, containsString("<h1>Test Page</h1>"));

        // Form for clearing
        assertThat(html, containsString("<form method=\"POST\">"));
        assertThat(html, containsString("name=\"submit\""));
        assertThat(html, containsString("value=\"Clear\""));

        // Table and rows
        assertThat(html, containsString("<table>"));
        // header row
        assertThat(html, containsString("<th>Date </th>"));
        assertThat(html, containsString("<th>Level</th>"));
        assertThat(html, containsString("<th>Origin</th>"));
        assertThat(html, containsString("<th>Message</th>"));

        // status rows – we expect the level strings to be rendered correctly
        assertThat(html, containsString(">INFO<"));
        assertThat(html, containsString("<span class=\"warn\">WARN</span>"));
        assertThat(html, containsString("Info message"));
        assertThat(html, containsString("Warn message"));

        // Verify content‑type was set
        verify(response).setContentType("text/html");
    }

    @Test
    public void testClearParameterTriggersClearAndAddsClearedMessage() throws ServletException, IOException {
        // Arrange
        TestStatusManager manager = new TestStatusManager();
        manager.add(new TestStatus(TestStatus.ERROR, TestStatus.ERROR, this, "Original error", null, System.currentTimeMillis()));

        when(request.getContextPath()).thenReturn("/app");
        // Simulate a clear request (case‑insensitive)
        when(request.getParameter("submit")).thenReturn("clear");

        TestServlet servlet = new TestServlet(manager, "<h1>Clear Test</h1>");

        // Act
        servlet.service(request, response);
        String html = responseWriter.toString();

        // Assert
        // After clear, the manager should contain exactly one status: the "Cleared ..." message.
        assertEquals(1, manager.getCount());
        Status clearedStatus = manager.getCopyOfStatusList().get(0);
        assertEquals("Cleared all status messages", clearedStatus.getMessage());

        // The HTML output must contain the cleared message.
        assertThat(html, containsString("Cleared all status messages"));
    }

    @Test
    public void testServiceHandlesMissingStatusManagerGracefully() throws ServletException, IOException {
        // Arrange – servlet that returns null for the manager
        TestServlet servlet = new TestServlet(null, "<h1>No Manager</h1>");

        when(request.getContextPath()).thenReturn("/none");
        when(request.getParameter("submit")).thenReturn(null);

        // Act
        servlet.service(request, response);
        String html = responseWriter.toString();

        // Assert – the placeholder text should be present
        assertThat(html, containsString("Could not find status manager"));
    }

    @Test
    public void testPrintCSSContainsExpectedRules() throws IOException {
        // Arrange
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        TestServlet servlet = new TestServlet(null, "");

        // Act
        servlet.printCSS("/myapp", pw);
        pw.flush();
        String css = sw.toString();

        // Assert – look for a few characteristic CSS fragments
        assertThat(css, containsString(".warn  { font-weight: bold; color: #FF6600;}"));
        assertThat(css, containsString(".error { font-weight: bold; color: #CC0000;}"));
        assertThat(css, containsString("tr.header { background: #596ED5;"));
        assertThat(css, containsString("td.exception { background: #A2AEE8;"));
    }

    @Test
    public void testStatusLevelAsStringMapping() {
        // Arrange
        TestServlet servlet = new TestServlet(null, "");

        // INFO
        TestStatus infoStatus = new TestStatus(TestStatus.INFO, TestStatus.INFO, null, "", null, 0);
        assertEquals("INFO", servlet.statusLevelAsString(infoStatus));

        // WARN
        TestStatus warnStatus = new TestStatus(TestStatus.WARN, TestStatus.WARN, null, "", null, 0);
        assertEquals("<span class=\"warn\">WARN</span>", servlet.statusLevelAsString(warnStatus));

        // ERROR
        TestStatus errorStatus = new TestStatus(TestStatus.ERROR, TestStatus.ERROR, null, "", null, 0);
        assertEquals("<span class=\"error\">ERROR</span>", servlet.statusLevelAsString(errorStatus));
    }

    @Test
    public void testAbbreviatedOrigin() {
        // Arrange
        TestServlet servlet = new TestServlet(null, "");

        // Null origin
        TestStatus nullOrigin = new TestStatus(TestStatus.INFO, TestStatus.INFO, null, "", null, 0);
        assertNull(servlet.abbreviatedOrigin(nullOrigin));

        // Fully qualified class name
        class SomeInnerClass {}
        SomeInnerClass instance = new SomeInnerClass();
        TestStatus withOrigin = new TestStatus(TestStatus.INFO, TestStatus.INFO, instance, "", null, 0);
        String abbrev = servlet.abbreviatedOrigin(withOrigin);
        // Expect only the simple class name
        assertEquals("SomeInnerClass", abbrev);
    }

    @Test
    public void testPrintThrowableEscapesHtml() {
        // Arrange
        TestStatusManager manager = new TestStatusManager();
        RuntimeException ex = new RuntimeException("<bad> & \"quote\"");
        manager.add(new TestStatus(TestStatus.ERROR, TestStatus.ERROR, this, "Error with exception", ex, System.currentTimeMillis()));

        TestServlet servlet = new TestServlet(manager, "");

        StringBuilder buf = new StringBuilder();
        servlet.printList(buf, manager);
        String html = buf.toString();

        // The stack trace is HTML‑escaped; verify that the raw characters are escaped.
        String escaped = Transform.escapeTags(ex.toString());
        assertThat(html, containsString(escaped));
        // Also ensure that the surrounding <pre> tag is present
        assertThat(html, containsString("<pre>"));
        assertThat(html, containsString("</pre>"));
    }

    @Test
    public void testPrintHeaderProducesCorrectMarkup() {
        // Arrange
        TestServlet servlet = new TestServlet(null, "");
        StringBuilder buf = new StringBuilder();

        // Act
        servlet.printHeader(buf);
        String header = buf.toString();

        // Assert – check the exact expected rows
        assertThat(header, containsString("<tr class=\"header\">"));
        assertThat(header, containsString("<th>Date </th>"));
        assertThat(header, containsString("<th>Level</th>"));
        assertThat(header, containsString("<th>Origin</th>"));
        assertThat(header, containsString("<th>Message</th>"));
        assertThat(header, containsString("</tr>"));
    }

    @Test
    public void testPrintListProducesNestedTableAndRowCount() {
        // Arrange
        TestStatusManager manager = new TestStatusManager();
        manager.add(new TestStatus(TestStatus.INFO, TestStatus.INFO, this, "First", null, 0));
        manager.add(new TestStatus(TestStatus.WARN, TestStatus.WARN, this, "Second", null, 0));

        TestServlet servlet = new TestServlet(manager, "");

        StringBuilder buf = new StringBuilder();

        // Act
        servlet.printList(buf, manager);
        String output = buf.toString();

        // Assert – outer <table> wrapper from printList and inner table from printStatus
        assertThat(output, startsWith("<table>"));
        // Two rows + header => three <tr> elements inside the inner table
        int occurrences = output.split("<tr").length - 1; // crude count of <tr
        // header + two data rows = 3
        assertEquals(3, occurrences);
    }
}
