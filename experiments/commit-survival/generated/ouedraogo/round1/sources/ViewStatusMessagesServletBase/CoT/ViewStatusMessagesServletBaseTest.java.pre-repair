/**
 * JUnit 4 test suite for {@link ViewStatusMessagesServletBase}.
 *
 * The tests cover:
 *   1. Extraction of public method signatures.
 *   2. Basic functionality of each public method.
 *   3. Edge‑case handling (null arguments, unknown status levels, null origins, etc.).
 *   4. The {@code service(..)} method – HTML generation and interaction with a {@link StatusManager}.
 *
 * The test uses simple concrete implementations of {@link Status} and {@link StatusManager}
 * defined as inner classes. No external mocking of Logback‑specific interfaces is performed,
 * complying with the requirement to construct real objects instead of using Mockito for those
 * types. Jakarta servlet request/response objects are mocked with Mockito because they are
 * outside the Logback library.
 */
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
import org.mockito.Mockito;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ViewStatusMessagesServletBaseTest {

    /** -----------------------------------------------------------------------
     *  1.  PUBLIC METHOD SIGNATURES (extracted from the class under test)
     *  -----------------------------------------------------------------------
     *
     *  public void printCSS(String localRef, PrintWriter output)
     *  public void printList(StringBuilder buf, StatusManager sm)
     *  public void printHeader(StringBuilder buf)
     *
     *  (The remaining methods are protected, package‑private or private and are tested
     *   indirectly or via reflection where appropriate.)
     */

    /** -----------------------------------------------------------------------
     *  Helper concrete implementations for the Logback interfaces
     *  -----------------------------------------------------------------------
     */

    /** Simple {@link Status} implementation used in the tests. */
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

        @Override public int INFO() { return INFO; }
        @Override public int WARN() { return WARN; }
        @Override public int ERROR() { return ERROR; }

        @Override public int getLevel() { return level; }
        @Override public int getEffectiveLevel() { return level; }
        @Override public Object getOrigin() { return origin; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public long getTimestamp() { return timestamp; }

        // The remaining methods are not needed for the current tests.
        @Override public Long getDate() { return null; }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) {}
        @Override public boolean remove(Status child) { return false; }
        @Override public java.util.Iterator<Status> iterator() { return Collections.emptyIterator(); }
    }

    /** Simple {@link StatusManager} implementation used in the tests. */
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

        /** Helper to check if {@code clear()} was invoked. */
        boolean isCleared() { return cleared; }
    }

    /** Concrete servlet used for testing – supplies the abstract methods. */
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

    private StringWriter responseWriter;
    private PrintWriter printWriter;
    private HttpServletRequest mockRequest;
    private HttpServletResponse mockResponse;
    private SimpleStatusManager statusManager;
    private TestServlet servlet;

    @Before
    public void setUp() throws Exception {
        responseWriter = new StringWriter();
        printWriter = new PrintWriter(responseWriter);
        mockRequest = Mockito.mock(HttpServletRequest.class);
        mockResponse = Mockito.mock(HttpServletResponse.class);
        Mockito.when(mockResponse.getWriter()).thenReturn(printWriter);
        Mockito.when(mockRequest.getContextPath()).thenReturn("/test");

        statusManager = new SimpleStatusManager();
        servlet = new TestServlet(statusManager, "<h1>Test Title</h1>");
    }

    @After
    public void tearDown() throws Exception {
        printWriter.close();
    }

    /** -----------------------------------------------------------------------
     *  2. BASIC TESTS FOR PUBLIC METHODS
     *  -----------------------------------------------------------------------
     */

    @Test
    public void testPrintCSSOutputsExpectedContent() {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        servlet.printCSS("/myapp", pw);
        pw.flush();

        String css = sw.toString();

        // Verify a few key CSS fragments are present
        assertThat(css, containsString(".warn  { font-weight: bold; color: #FF6600;}"));
        assertThat(css, containsString(".error { font-weight: bold; color: #CC0000;}"));
        assertThat(css, containsString("table { margin-left: 2em;"));
        assertThat(css, containsString("tr.header { background: #596ED5;"));
        // Verify that line separators from CoreConstants are used
        assertThat(css, containsString(CoreConstants.LINE_SEPARATOR));
    }

    @Test
    public void testPrintHeaderGeneratesCorrectTableHeader() {
        StringBuilder sb = new StringBuilder();
        servlet.printHeader(sb);
        String header = sb.toString();

        assertThat(header, containsString("<tr class=\"header\">"));
        assertThat(header, containsString("<th>Date </th>"));
        assertThat(header, containsString("<th>Level</th>"));
        assertThat(header, containsString("<th>Origin</th>"));
        assertThat(header, containsString("<th>Message</th>"));
    }

    @Test
    public void testPrintListCreatesRowsAndUpdatesCount() throws Exception {
        // Prepare two status objects with different levels
        SimpleStatus s1 = new SimpleStatus(Status.INFO, this, "Info message", null, System.currentTimeMillis());
        SimpleStatus s2 = new SimpleStatus(Status.ERROR, this, "Error message", null, System.currentTimeMillis());

        statusManager.add(s1);
        statusManager.add(s2);

        StringBuilder buf = new StringBuilder();
        servlet.printList(buf, statusManager);
        String result = buf.toString();

        // The generated HTML should contain a nested <table> (as per implementation)
        assertThat(result, startsWith("<table>"));
        // Verify that both messages appear
        assertThat(result, containsString("Info message"));
        assertThat(result, containsString("Error message"));
        // Verify that the CSS class for even/odd rows is applied correctly (first row = odd)
        assertThat(result, containsString("<tr class=\"odd\">"));
        assertThat(result, containsString("<tr class=\"even\">"));

        // Access the private 'count' field to ensure it reflects the number of processed statuses
        java.lang.reflect.Field countField = ViewStatusMessagesServletBase.class.getDeclaredField("count");
        countField.setAccessible(true);
        int countValue = (int) countField.get(servlet);
        assertEquals(2, countValue);
    }

    /** -----------------------------------------------------------------------
     *  3. EDGE‑CASE AND EXCEPTION TESTS
     *  -----------------------------------------------------------------------
     */

    @Test(expected = NullPointerException.class)
    public void testPrintCSSWithNullWriterThrowsNPE() {
        servlet.printCSS("/any", null);
    }

    @Test(expected = NullPointerException.class)
    public void testPrintHeaderWithNullBuilderThrowsNPE() {
        servlet.printHeader(null);
    }

    @Test(expected = NullPointerException.class)
    public void testPrintListWithNullStringBuilderThrowsNPE() {
        servlet.printList(null, statusManager);
    }

    @Test(expected = NullPointerException.class)
    public void testPrintListWithNullStatusManagerThrowsNPE() {
        StringBuilder sb = new StringBuilder();
        servlet.printList(sb, null);
    }

    /** Test the package‑private statusLevelAsString method for all defined levels
     *  and an unknown level. */
    @Test
    public void testStatusLevelAsStringMappings() throws Exception {
        java.lang.reflect.Method m = ViewStatusMessagesServletBase.class
                .getDeclaredMethod("statusLevelAsString", Status.class);
        m.setAccessible(true);

        SimpleStatus info = new SimpleStatus(Status.INFO, null, "", null, 0);
        SimpleStatus warn = new SimpleStatus(Status.WARN, null, "", null, 0);
        SimpleStatus error = new SimpleStatus(Status.ERROR, null, "", null, 0);
        SimpleStatus unknown = new SimpleStatus(999, null, "", null, 0);

        assertEquals("INFO", m.invoke(servlet, info));
        assertEquals("<span class=\"warn\">WARN</span>", m.invoke(servlet, warn));
        assertEquals("<span class=\"error\">ERROR</span>", m.invoke(servlet, error));
        assertNull(m.invoke(servlet, unknown));
    }

    /** Test the abbreviatedOrigin helper for null origin, simple class name,
     *  and fully qualified class name. */
    @Test
    public void testAbbreviatedOriginVariousScenarios() throws Exception {
        java.lang.reflect.Method m = ViewStatusMessagesServletBase.class
                .getDeclaredMethod("abbreviatedOrigin", Status.class);
        m.setAccessible(true);

        // Null origin
        SimpleStatus nullOrigin = new SimpleStatus(Status.INFO, null, "", null, 0);
        assertNull(m.invoke(servlet, nullOrigin));

        // Origin with no package (inner test class)
        class SimpleOrigin {}
        SimpleOrigin originInstance = new SimpleOrigin();
        SimpleStatus noPackage = new SimpleStatus(Status.INFO, originInstance, "", null, 0);
        assertEquals("SimpleOrigin", m.invoke(servlet, noPackage));

        // Origin with package – use ViewStatusMessagesServletBaseTest itself
        SimpleStatus withPackage = new SimpleStatus(Status.INFO, this, "", null, 0);
        // Expected abbreviation is the simple class name of this test class
        assertEquals(this.getClass().getSimpleName(), m.invoke(servlet, withPackage));
    }

    /** -----------------------------------------------------------------------
     *  4. TESTS FOR THE SERVICE METHOD
     *  -----------------------------------------------------------------------
     */

    @Test
    public void testServiceGeneratesHtmlContainingTitleAndStatusTable() throws Exception {
        // Add a single status so that the table is not empty
        SimpleStatus status = new SimpleStatus(Status.WARN, this, "A warning", null, System.currentTimeMillis());
        statusManager.add(status);

        // No "clear" parameter – normal rendering path
        Mockito.when(mockRequest.getParameter("submit")).thenReturn(null);

        servlet.service(mockRequest, mockResponse);
        printWriter.flush();

        String html = responseWriter.toString();

        // Basic HTML structure checks
        assertThat(html, startsWith("<html>"));
        assertThat(html, containsString("<head>"));
        assertThat(html, containsString("<body>"));
        assertThat(html, endsWith("</html>\r\n"));

        // Verify that the page title we supplied appears
        assertThat(html, containsString("<h1>Test Title</h1>"));

        // Verify that the status row appears with the expected message
        assertThat(html, containsString("A warning"));
        // Verify that the CSS class for WARN level is used
        assertThat(html, containsString("<span class=\"warn\">WARN</span>"));
    }

    @Test
    public void testServiceHandlesNullStatusManagerGracefully() throws Exception {
        // Create a servlet that returns null for the StatusManager
        TestServlet nullSmServlet = new TestServlet(null, "<h1>Null SM</h1>");

        Mockito.when(mockRequest.getParameter("submit")).thenReturn(null);
        nullSmServlet.service(mockRequest, mockResponse);
        printWriter.flush();

        String html = responseWriter.toString();

        // The special message should be displayed
        assertThat(html, containsString("Could not find status manager"));
        // No table rows should be generated beyond the outer table tags
        assertThat(html, not(containsString("<tr class=\"odd\">")));
    }

    @Test
    public void testServiceClearParameterTriggersStatusManagerClear() throws Exception {
        // Populate the manager with two entries
        statusManager.add(new SimpleStatus(Status.INFO, this, "First", null, System.currentTimeMillis()));
        statusManager.add(new SimpleStatus(Status.INFO, this, "Second", null, System.currentTimeMillis()));

        // Simulate a request with the clear parameter (case‑insensitive)
        Mockito.when(mockRequest.getParameter("submit")).thenReturn("CLEAR");

        servlet.service(mockRequest, mockResponse);
        printWriter.flush();

        // After service execution, the manager should have been cleared.
        // The concrete servlet adds an InfoStatus after clearing, but because we
        // cannot instantiate Logback's InfoStatus we only verify that the original
        // entries are gone.
        assertTrue(statusManager.isCleared());
        // The list should now be empty (or contain only the new InfoStatus which we
        // cannot inspect). We assert that the original messages are no longer present.
        String html = responseWriter.toString();
        assertThat(html, not(containsString("First")));
        assertThat(html, not(containsString("Second")));
    }
}
