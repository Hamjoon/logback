package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@ExtendWith(MockitoExtension.class)
class ViewStatusMessagesServletBase_printList_Test {

    private TestServlet servlet;

    /**
     * Concrete subclass used only for testing the protected {@code printList} method.
     */
    private static class TestServlet extends ViewStatusMessagesServletBase {

        /**
         * Simple header that we can later verify in the output.
         */
        @Override
        public void printHeader(StringBuilder buf) {
            buf.append("<tr><th>Test Header</th></tr>\r\n");
        }

        @Override
        protected String getPageTitle(jakarta.servlet.http.HttpServletRequest req, jakarta.servlet.http.HttpServletResponse resp) {
            return "";
        }

        @Override
        protected StatusManager getStatusManager(jakarta.servlet.http.HttpServletRequest req, jakarta.servlet.http.HttpServletResponse resp) {
            return null;
        }
    }

    /**
     * Subclass that throws from {@code printHeader} – used to verify exception propagation.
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

    @Test
    void printList_withTwoStatuses_appendsTableAndIncrementsCount() {
        // GIVEN
        @SuppressWarnings("unchecked")
        StatusManager sm = mock(StatusManager.class);
        Status s1 = mock(Status.class);
        Status s2 = mock(Status.class);
        when(sm.getCopyOfStatusList()).thenReturn(List.of(s1, s2));
        StringBuilder buf = new StringBuilder();
        // WHEN
        servlet.printList(buf, sm);
        // THEN
        String result = buf.toString();
        // table start & end
        assertTrue(result.startsWith("<table>\r\n"), "Result should start with opening table tag");
        assertTrue(result.endsWith("</table>\r\n"), "Result should end with closing table tag");
        // header inserted by our overridden printHeader
        assertTrue(result.contains("<tr><th>Test Header</th></tr>\r\n"), "Result should contain the custom header");
        // count must reflect the two statuses processed
        assertEquals(2, servlet.count, "Count should be incremented for each status");
    }

    @Test
    void printList_withEmptyStatusList_onlyHeaderAndTableTags() {
        // GIVEN
        @SuppressWarnings("unchecked")
        StatusManager sm = mock(StatusManager.class);
        // empty list
        when(sm.getCopyOfStatusList()).thenReturn(List.of());
        StringBuilder buf = new StringBuilder();
        // WHEN
        servlet.printList(buf, sm);
        // THEN
        String result = buf.toString();
        // opening and closing tags
        assertTrue(result.startsWith("<table>\r\n"));
        assertTrue(result.endsWith("</table>\r\n"));
        // header must still be present
        assertTrue(result.contains("<tr><th>Test Header</th></tr>\r\n"));
        // no status rows, count stays 0
        assertEquals(0, servlet.count, "Count should remain zero when there are no statuses");
    }

    @Test
    void printList_withSingleStatus_incrementsCountOnce() {
        // GIVEN
        @SuppressWarnings("unchecked")
        StatusManager sm = mock(StatusManager.class);
        Status s = mock(Status.class);
        when(sm.getCopyOfStatusList()).thenReturn(List.of(s));
        StringBuilder buf = new StringBuilder();
        // WHEN
        servlet.printList(buf, sm);
        // THEN
        String result = buf.toString();
        // verify basic structure
        assertTrue(result.startsWith("<table>\r\n"));
        assertTrue(result.endsWith("</table>\r\n"));
        assertTrue(result.contains("HEADER\r\n"));
        // count must be 1
        assertEquals(1, servlet.count, "Count should be incremented exactly once");
    }

    @Test
    void printList_nullStringBuilder_throwsNullPointerException() {
        // GIVEN
        @SuppressWarnings("unchecked")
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
        @SuppressWarnings("unchecked")
        StatusManager sm = mock(StatusManager.class);
        // null list
        when(sm.getCopyOfStatusList()).thenReturn(null);
        StringBuilder buf = new StringBuilder();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> servlet.printList(buf, sm), "A null list from StatusManager should cause NPE during iteration");
    }

    @Test
    void printList_statusListContainsNullElement_throwsNullPointerException() {
        // GIVEN
        @SuppressWarnings("unchecked")
        StatusManager sm = mock(StatusManager.class);
        // list with a null entry
        when(sm.getCopyOfStatusList()).thenReturn(List.of((Status) null));
        StringBuilder buf = new StringBuilder();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> servlet.printList(buf, sm), "A null element inside the list should cause NPE when printStatus is invoked");
    }

    @Test
    void printList_statusManagerThrowsException_propagatesException() {
        // GIVEN
        @SuppressWarnings("unchecked")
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
        @SuppressWarnings("unchecked")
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
        // We cannot override the private printStatus, but we can craft a Status mock
        // that throws when any of its methods are accessed.  The private method
        // accesses at least one getter (e.g., getMessage), causing the RuntimeException.
        @SuppressWarnings("unchecked")
        StatusManager sm = mock(StatusManager.class);
        Status badStatus = mock(Status.class);
        // make every method on the mock throw the same RuntimeException
        doThrow(new RuntimeException("status failure")).when(badStatus).// toString is often used inside printStatus
        toString();
        // also make typical getters throw, just in case
        doThrow(new RuntimeException("status failure")).when(badStatus).getMessage();
        doThrow(new RuntimeException("status failure")).when(badStatus).getLevel();
        when(sm.getCopyOfStatusList()).thenReturn(List.of(badStatus));
        StringBuilder buf = new StringBuilder();
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> servlet.printList(buf, sm), "Exception thrown inside printStatus must propagate");
        assertEquals("status failure", ex.getMessage());
    }
}
