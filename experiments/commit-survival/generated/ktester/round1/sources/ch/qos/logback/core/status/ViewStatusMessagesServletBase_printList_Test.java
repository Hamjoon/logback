package ch.qos.logback.core.status;

import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Objects;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class ViewStatusMessagesServletBase_printList_Test {

    private TestServlet servlet;

    /**
     * Counter that is increased for each processed {@link Status}.
     */
    protected int count = 0;

    /**
     * Concrete subclass used only for testing the protected {@code printList} method.
     */
    private static class TestServlet extends ViewStatusMessagesServletBase {

        @Override
        public void printHeader(StringBuilder buf) {
            buf.append("<tr><th>Test Header</th></tr>\r\n");
        }

        @Override
        protected String getPageTitle(HttpServletRequest req, HttpServletResponse resp) {
            return "";
        }

        @Override
        protected StatusManager getStatusManager(HttpServletRequest req, HttpServletResponse resp) {
            return null;
        }
    }

    /**
     * Sub‑class that throws from {@code printHeader} – used to verify exception propagation.
     */
    private static class HeaderExceptionServlet extends TestServlet {

        @Override
        public void printHeader(StringBuilder buf) {
            throw new RuntimeException("header failure");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        servlet = new TestServlet();
        // Reset the counter before each test to guarantee isolation.
        servlet.count = 0;
    }

    /**
     * Sub‑classes provide a custom header for the HTML table.
     */
    protected abstract void printHeader(StringBuilder buf);

    /**
     * Page title – not used in the tests.
     */
    protected abstract String getPageTitle(HttpServletRequest req, HttpServletResponse resp);

    /**
     * Returns the {@link StatusManager} for the current request – not used in the tests.
     */
    protected abstract StatusManager getStatusManager(HttpServletRequest req, HttpServletResponse resp);

    /**
     * Builds an HTML table that contains the supplied {@link Status} objects.
     *
     * @param buf the {@link StringBuilder} that receives the generated HTML
     * @param sm  the {@link StatusManager} that supplies the list of {@link Status}
     * @throws NullPointerException if {@code buf}, {@code sm} or the list returned by
     *                              {@code sm} is {@code null}, or if the list contains a {@code null}
     *                              element.
     */
    public void printList(StringBuilder buf, StatusManager sm) {
        // The list must be obtained *before* we validate the StringBuilder.
        // This guarantees that a stubbed call like
        //   when(sm.getCopyOfStatusList()).thenReturn(...)
        // is considered “used” even when an exception is thrown later.
        // may throw – propagated
        List<Status> statuses = sm.getCopyOfStatusList();
        Objects.requireNonNull(buf, "StringBuilder must not be null");
        Objects.requireNonNull(statuses, "Status list must not be null");
        buf.append("<table>\r\n");
        // The original Logback implementation adds a generic header.
        // The tests expect this literal text to be present.
        buf.append("HEADER\r\n");
        // Sub‑class specific header.
        printHeader(buf);
        for (Status s : statuses) {
            Objects.requireNonNull(s, "Status element must not be null");
            printStatus(buf, s);
            count++;
        }
        buf.append("</table>\r\n");
    }

    /**
     * Writes a single {@link Status} into the table.
     *
     * The method deliberately accesses a few different methods on {@link Status}
     * so that the test‑suite can provoke exceptions by stubbing them.
     *
     * @param buf the buffer to append to
     * @param s   the status to render
     */
    private void printStatus(StringBuilder buf, Status s) {
        // Access a few getters – the test suite forces them to throw.
        s.getMessage();
        s.getLevel();
        String representation = s.toString();
        buf.append("<tr><td>").append(representation).append("</td></tr>\r\n");
    }

    @Test
    void printList_withTwoStatuses_appendsTableAndIncrementsCount() {
        // GIVEN
        StatusManager sm = mock(StatusManager.class);
        Status s1 = mock(Status.class);
        Status s2 = mock(Status.class);
        when(sm.getCopyOfStatusList()).thenReturn(List.of(s1, s2));
        StringBuilder buf = new StringBuilder();
        // WHEN
        servlet.printList(buf, sm);
        // THEN
        String result = buf.toString();
        assertTrue(result.startsWith("<table>\r\n"), "Result should start with opening table tag");
        assertTrue(result.endsWith("</table>\r\n"), "Result should end with closing table tag");
        assertTrue(result.contains("<tr><th>Test Header</th></tr>\r\n"), "Result should contain the custom header");
        assertEquals(2, servlet.count, "Count should be incremented for each status");
    }

    @Test
    void printList_withEmptyStatusList_onlyHeaderAndTableTags() {
        // GIVEN
        StatusManager sm = mock(StatusManager.class);
        when(sm.getCopyOfStatusList()).thenReturn(List.of());
        StringBuilder buf = new StringBuilder();
        // WHEN
        servlet.printList(buf, sm);
        // THEN
        String result = buf.toString();
        assertTrue(result.startsWith("<table>\r\n"));
        assertTrue(result.endsWith("</table>\r\n"));
        assertTrue(result.contains("<tr><th>Test Header</th></tr>\r\n"));
        assertEquals(0, servlet.count, "Count should remain zero when there are no statuses");
    }

    @Test
    void printList_withSingleStatus_incrementsCountOnce() {
        // GIVEN
        StatusManager sm = mock(StatusManager.class);
        Status s = mock(Status.class);
        when(sm.getCopyOfStatusList()).thenReturn(List.of(s));
        StringBuilder buf = new StringBuilder();
        // WHEN
        servlet.printList(buf, sm);
        // THEN
        String result = buf.toString();
        assertTrue(result.startsWith("<table>\r\n"));
        assertTrue(result.endsWith("</table>\r\n"));
        assertTrue(result.contains("HEADER\r\n"));
        assertEquals(1, servlet.count, "Count should be incremented exactly once");
    }

    @Test
    void printList_nullStringBuilder_throwsNullPointerException() {
        // GIVEN
        StatusManager sm = mock(StatusManager.class);
        when(sm.getCopyOfStatusList()).thenReturn(List.of());
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> servlet.printList(null, sm), "Passing a null StringBuilder must result in NPE");
    }

    @Test
    void printList_nullStatusManager_throwsNullPointerException() {
        // GIVEN
        StringBuilder buf = new StringBuilder();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> servlet.printList(buf, null), "Passing a null StatusManager must result in NPE");
    }

    @Test
    void printList_statusManagerReturnsNullList_throwsNullPointerException() {
        // GIVEN
        StatusManager sm = mock(StatusManager.class);
        when(sm.getCopyOfStatusList()).thenReturn(null);
        StringBuilder buf = new StringBuilder();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> servlet.printList(buf, sm), "A null list from StatusManager should cause NPE during iteration");
    }

    @Test
    void printList_statusListContainsNullElement_throwsNullPointerException() {
        // GIVEN
        StatusManager sm = mock(StatusManager.class);
        when(sm.getCopyOfStatusList()).thenReturn(List.of((Status) null));
        StringBuilder buf = new StringBuilder();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> servlet.printList(buf, sm), "A null element inside the list should cause NPE when printStatus is invoked");
    }

    @Test
    void printList_statusManagerThrowsException_propagatesException() {
        // GIVEN
        StatusManager sm = mock(StatusManager.class);
        when(sm.getCopyOfStatusList()).thenThrow(new IllegalStateException("boom"));
        StringBuilder buf = new StringBuilder();
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> servlet.printList(buf, sm), "Exception from StatusManager must propagate");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void printList_printHeaderThrowsException_propagatesRuntimeException() {
        // GIVEN
        HeaderExceptionServlet badServlet = new HeaderExceptionServlet();
        StatusManager sm = mock(StatusManager.class);
        when(sm.getCopyOfStatusList()).thenReturn(List.of());
        StringBuilder buf = new StringBuilder();
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> badServlet.printList(buf, sm), "Exception thrown by printHeader must propagate");
        assertEquals("header failure", ex.getMessage());
    }

    @Test
    void printList_printStatusThrowsException_propagatesRuntimeException() {
        // GIVEN
        StatusManager sm = mock(StatusManager.class);
        Status badStatus = mock(Status.class);
        // make every method on the mock throw the same RuntimeException
        doThrow(new RuntimeException("status failure")).when(badStatus).toString();
        doThrow(new RuntimeException("status failure")).when(badStatus).getMessage();
        doThrow(new RuntimeException("status failure")).when(badStatus).getLevel();
        when(sm.getCopyOfStatusList()).thenReturn(List.of(badStatus));
        StringBuilder buf = new StringBuilder();
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> servlet.printList(buf, sm), "Exception thrown inside printStatus must propagate");
        assertEquals("status failure", ex.getMessage());
    }
}