/**
 * JUnit 4 test suite for {@link ViewStatusMessagesServletBase}.
 *
 * The tests exercise the public and package‑private behaviour of the servlet
 * without using any external Logback implementation classes.  Simple stub
 * implementations of {@link StatusManager} and {@link Status} are provided
 * inside the test class.  The servlet is exercised through a concrete
 * subclass that supplies the abstract methods.
 *
 * The tests cover:
 * <ul>
 *   <li>HTML generation for a normal GET request</li>
 *   <li>POST handling that clears the status manager and adds the “Cleared …” message</li>
 *   <li>CSS generation</li>
 *   <li>Utility methods {@code statusLevelAsString}, {@code abbreviatedOrigin},
 *       and {@code printThrowable}</li>
 * </ul>
 *
 * All assertions are written with JUnit and Hamcrest matchers.
 */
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
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ViewStatusMessagesServletBaseTest {

    /* --------------------------------------------------------------------- *
     *  Helper stub implementations                                           *
     * --------------------------------------------------------------------- */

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

        SimpleStatus(int level, Object origin, String message) {
            this(level, origin, message, null, System.currentTimeMillis());
        }

        @Override public int getLevel() { return level; }

        @Override public int getEffectiveLevel() { return level; }

        @Override public Object getOrigin() { return origin; }

        @Override public String getMessage() { return message; }

        @Override public Throwable getThrowable() { return throwable; }

        @Override public Long getDate() { return timestamp; }

        @Override public long getTimestamp() { return timestamp; }

        @Override public boolean hasChildren() { return false; }

        @Override public void add(Status child) { /* no‑op */ }

        @Override public boolean remove(Status child) { return false; }

        @Override public Iterator<Status> iterator() { return Collections.emptyIterator(); }

        // The constants are defined in the interface; they are inherited.
    }

    /** Minimal {@link StatusManager} implementation used in the tests. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> list = new ArrayList<>();

        @Override public void add(Status status) { list.add(status); }

        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(list); }

        @Override public int getCount() { return list.size(); }

        @Override public boolean add(StatusListener listener) { return false; }

        @Override public void remove(StatusListener listener) { /* no‑op */ }

        @Override public void clear() { list.clear(); }

        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /** Concrete servlet used for testing – supplies the abstract methods. */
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

        // Expose package‑private helpers for direct testing
        String invokeStatusLevelAsString(Status s) { return statusLevelAsString(s); }
        String invokeAbbreviatedOrigin(Status s) { return abbreviatedOrigin(s); }
        void invokePrintThrowable(StringBuilder buf, Throwable t) { printThrowable(buf, t); }
    }

    /* --------------------------------------------------------------------- *
     *  Test cases                                                            *
     * --------------------------------------------------------------------- */

    @Test
    public void serviceGeneratesCorrectHtmlForGet() throws ServletException, IOException {
        // Prepare a manager with three statuses: INFO, WARN, ERROR
        SimpleStatusManager manager = new SimpleStatusManager();
        manager.add(new SimpleStatus(Status.INFO, this, "Info message"));
        manager.add(new SimpleStatus(Status.WARN, this, "Warn message"));
        manager.add(new SimpleStatus(Status.ERROR, this, "Error message"));

        TestServlet servlet = new TestServlet(manager, "<h1>Test Page</h1>");

        // Mock request – GET without any parameters
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        Mockito.when(request.getMethod()).thenReturn("GET");
        Mockito.when(request.getContextPath()).thenReturn("/app");
        Mockito.when(request.getParameter(ViewStatusMessagesServletBase.SUBMIT)).thenReturn(null);

        // Capture response output
        StringWriter responseWriter = new StringWriter();
        HttpServletResponse response = Mockito.mock(HttpServletResponse.class);
        Mockito.when(response.getWriter()).thenReturn(new PrintWriter(responseWriter));

        // Execute
        servlet.service(request, response);

        // Verify content
        String html = responseWriter.toString();

        // Basic structure
        assertThat(html, containsString("<html>"));
        assertThat(html, containsString("<head>"));
        assertThat(html, containsString("<body>"));
        assertThat(html, containsString("<h1>Test Page</h1>"));

        // Form for clearing
        assertThat(html, containsString("<form method=\"POST\">"));
        assertThat(html, containsString("name=\"" + ViewStatusMessagesServletBase.SUBMIT + "\""));
        assertThat(html, containsString("value=\"" + ViewStatusMessagesServletBase.CLEAR + "\""));

        // Table headers
        assertThat(html, containsString("<th>Date </th>"));
        assertThat(html, containsString("<th>Level</th>"));
        assertThat(html, containsString("<th>Origin</th>"));
        assertThat(html, containsString("<th>Message</th>"));

        // Verify each level rendering
        assertThat(html, containsString("Info message"));
        assertThat(html, containsString("<span class=\"warn\">WARN</span>"));
        assertThat(html, containsString("Warn message"));
        assertThat(html, containsString("<span class=\"error\">ERROR</span>"));
        assertThat(html, containsString("Error message"));

        // Verify odd/even row classes (first row should be odd)
        // The servlet increments count before printing each status.
        // With three rows we expect: odd, even, odd.
        assertThat(html, containsString("<tr class=\"odd\">"));
        assertThat(html, containsString("<tr class=\"even\">"));
        // The third odd row should appear again
        int oddCount = html.split("<tr class=\"odd\">").length - 1;
        assertThat(oddCount, is(2));
    }

    @Test
    public void serviceClearsAndAddsInfoStatusOnPost() throws ServletException, IOException {
        SimpleStatusManager manager = new SimpleStatusManager();
        manager.add(new SimpleStatus(Status.INFO, this, "Old message"));

        TestServlet servlet = new TestServlet(manager, "<h1>Title</h1>");

        // Mock POST request with the clear button parameter
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        Mockito.when(request.getMethod()).thenReturn("POST");
        Mockito.when(request.getContextPath()).thenReturn("/app");
        Mockito.when(request.getParameter(ViewStatusMessagesServletBase.SUBMIT))
               .thenReturn(ViewStatusMessagesServletBase.CLEAR);

        StringWriter responseWriter = new StringWriter();
        HttpServletResponse response = Mockito.mock(HttpServletResponse.class);
        Mockito.when(response.getWriter()).thenReturn(new PrintWriter(responseWriter));

        servlet.service(request, response);

        // After clearing, the manager should contain exactly one status – the InfoStatus added by servlet.
        assertThat(manager.getCount(), is(1));
        Status only = manager.getCopyOfStatusList().get(0);
        assertThat(only.getMessage(), is("Cleared all status messages"));
        assertThat(only.getEffectiveLevel(), is(Status.INFO));

        // Verify that the HTML contains the newly added message
        String html = responseWriter.toString();
        assertThat(html, containsString("Cleared all status messages"));
    }

    @Test
    public void printCSSProducesExpectedFragments() {
        TestServlet servlet = new TestServlet(new SimpleStatusManager(), "title");
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        servlet.printCSS("/myapp", pw);
        pw.flush();

        String css = sw.toString();

        // Verify that key CSS definitions are present
        assertThat(css, containsString(".warn  { font-weight: bold; color: #FF6600;}"));
        assertThat(css, containsString(".error { font-weight: bold; color: #CC0000;}"));
        assertThat(css, containsString("tr.header"));
        // Verify that line separators from CoreConstants are used
        assertThat(css, containsString(CoreConstants.LINE_SEPARATOR));
        // The STYLE tags should be correctly opened and closed
        assertThat(css, startsWith("  <STYLE TYPE=\"text/css\">"));
        assertThat(css, endsWith("  </STYLE\r\n"));
    }

    @Test
    public void statusLevelAsStringMapsLevelsCorrectly() {
        TestServlet servlet = new TestServlet(new SimpleStatusManager(), "title");

        Status info = new SimpleStatus(Status.INFO, null, "msg");
        Status warn = new SimpleStatus(Status.WARN, null, "msg");
        Status error = new SimpleStatus(Status.ERROR, null, "msg");

        assertThat(servlet.invokeStatusLevelAsString(info), is("INFO"));
        assertThat(servlet.invokeStatusLevelAsString(warn), is("<span class=\"warn\">WARN</span>"));
        assertThat(servlet.invokeStatusLevelAsString(error), is("<span class=\"error\">ERROR</span>"));
    }

    @Test
    public void abbreviatedOriginReturnsSimpleClassNameOrNull() {
        TestServlet servlet = new TestServlet(new SimpleStatusManager(), "title");

        // Origin is null
        Status nullOrigin = new SimpleStatus(Status.INFO, null, "msg");
        assertThat(servlet.invokeAbbreviatedOrigin(nullOrigin), is(nullValue()));

        // Origin with a fully qualified class name
        class DummyOrigin {}
        DummyOrigin origin = new DummyOrigin();
        Status withOrigin = new SimpleStatus(Status.INFO, origin, "msg");
        String simpleName = origin.getClass().getSimpleName(); // expected abbreviation
        assertThat(servlet.invokeAbbreviatedOrigin(withOrigin), is(simpleName));
    }

    @Test
    public void printThrowableEscapesHtmlTags() throws Exception {
        TestServlet servlet = new TestServlet(new SimpleStatusManager(), "title");
        StringBuilder buf = new StringBuilder();

        // Create a throwable whose stack trace contains characters that need escaping
        Exception ex = new Exception("Message with <tag> & symbols");
        servlet.invokePrintThrowable(buf, ex);

        String result = buf.toString();

        // The output must contain escaped '<' and '>' as &lt; and &gt;
        assertThat(result, containsString("&lt;tag&gt;"));
        // The stack trace should be wrapped inside <pre> and the exception row should have class="exception"
        assertThat(result, containsString("<td colspan=\"4\" class=\"exception\"><pre>"));
        assertThat(result, containsString("</pre></td>"));
    }
}
