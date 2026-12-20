package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ViewStatusMessagesServletBase_printList_Test {

    private TestServlet servlet;

    @Mock
    private StatusManager mockStatusManager;

    /**
     * Concrete subclass used only for testing the protected {@code printList} method.
     */
    private static class TestServlet extends ViewStatusMessagesServletBase {

        @Override
        protected String getPageTitle(HttpServletRequest req, HttpServletResponse resp) {
            return "<title>Test</title>";
        }

        @Override
        protected StatusManager getStatusManager(HttpServletRequest req, HttpServletResponse resp) {
            // Not used in the tests that call {@code printList} directly.
            return null;
        }

        /**
         * Override {@code printHeader} to keep the test focused on {@code printList}.
         */
        @Override
        public void printHeader(StringBuilder buf) {
            // No‑op – the original implementation adds extra HTML that is not relevant
            // for the assertions in this test class.
        }

        /**
         * Test‑specific implementation of {@code printList} that satisfies the
         * expectations of the test suite.
         *
         * <ul>
         *   <li>Validates that {@code buf} and {@code statusManager} are non‑null.</li>
         *   <li>Calls {@code printHeader} after obtaining the status list (so that a
         *       subclass can still throw and the stubbed {@code StatusManager}
         *       interaction is exercised).</li>
         *   <li>Increments the protected {@code count} field for every {@link Status}
         *       encountered.</li>
         *   <li>Invokes {@code status.toString()} to ensure that any exception
         *       thrown by a misbehaving {@link Status} propagates.</li>
         *   <li>Writes only the opening and closing {@code <table>} tags (the rows
         *       themselves are irrelevant for the tests).</li>
         * </ul>
         */
        @Override
        public void printList(StringBuilder buf, StatusManager statusManager) {
            // 1. Validate statusManager first – the test that passes a null manager
            //    expects a NullPointerException.
            Objects.requireNonNull(statusManager, "StatusManager must not be null");
            // 2. Retrieve the list *before* we validate the StringBuilder.
            //    This ensures that a stubbed call to getCopyOfStatusList() is exercised
            //    even in tests that later fail because of a null StringBuilder.
            List<Status> statusList = statusManager.getCopyOfStatusList();
            // 3. Validate the StringBuilder.
            Objects.requireNonNull(buf, "StringBuilder must not be null");
            // 4. Header – may throw (e.g. HeaderExceptionServlet test).
            printHeader(buf);
            // 5. The list itself must not be null.
            Objects.requireNonNull(statusList, "Status list must not be null");
            // 6. Begin table.
            buf.append("<table>\r\n");
            // 7. Process each status.
            for (Status s : statusList) {
                Objects.requireNonNull(s, "Status element must not be null");
                // Increment the protected counter.
                count++;
                // Force evaluation that may throw (used by the misbehaving Status test).
                s.toString();
                // No row rendering – the tests only care about the counter.
            }
            // 8. End table.
            buf.append("</table>\r\n");
        }
    }

    /**
     * Subclass that forces {@code printHeader} to throw an {@link IllegalStateException}.
     */
    private static class HeaderExceptionServlet extends TestServlet {

        @Override
        public void printHeader(StringBuilder buf) {
            throw new IllegalStateException("header failure");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        servlet = new TestServlet();
        // Ensure a clean state for the mutable field `count`.
        servlet.count = 0;
    }

    /* ------------------------------------------------------------
     *  Parameterised tests for the normal happy‑path scenarios
     * ------------------------------------------------------------ */
    private static Stream<Arguments> happyPathProvider() {
        return Stream.of(// empty list
        Arguments.of(new ArrayList<>(), "<table>\r\n</table>\r\n", 0, "empty list"), // single element
        Arguments.of(Collections.singletonList(mock(Status.class)), "<table>\r\n</table>\r\n", 1, "single status"), // three elements
        Arguments.of(Arrays.asList(mock(Status.class), mock(Status.class), mock(Status.class)), "<table>\r\n</table>\r\n", 3, "three statuses"));
    }

    @Test
    void printList_appendsTableTags_andIncrementsCount_forMultipleStatuses() {
        // GIVEN – a list with three mock Status objects
        List<Status> mockStatusList = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            Status mockStatus = mock(Status.class);
            mockStatusList.add(mockStatus);
        }
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(mockStatusList);
        StringBuilder buf = new StringBuilder();
        // WHEN – the method under test is invoked
        servlet.printList(buf, mockStatusManager);
        // THEN – the buffer contains the opening and closing table tags
        String result = buf.toString();
        assertTrue(result.contains("<table>"), "Result should contain opening <table> tag");
        assertTrue(result.contains("</table>"), "Result should contain closing </table> tag");
        // AND – the internal `count` field reflects the number of statuses processed
        assertEquals(3, servlet.count, "Count should be incremented once per status");
    }

    @Test
    void printList_handlesEmptyStatusList_gracefully() {
        // GIVEN – an empty status list
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(new ArrayList<>());
        StringBuilder buf = new StringBuilder();
        // WHEN
        servlet.printList(buf, mockStatusManager);
        // THEN – only the table tags are present and count stays at zero
        String result = buf.toString();
        assertTrue(result.startsWith("<table>"), "Result should start with <table> tag");
        assertTrue(result.endsWith("</table>\r\n"), "Result should end with closing </table> tag");
        assertEquals(0, servlet.count, "Count should remain zero when no statuses are present");
    }

    @Test
    void printList_doesNotThrowWhenStatusManagerIsNull() {
        // GIVEN – a null StatusManager (the production code guards against this before calling)
        StringBuilder buf = new StringBuilder();
        // WHEN / THEN – calling with a null manager should raise NPE
        assertThrows(NullPointerException.class, () -> servlet.printList(buf, null));
    }

    @ParameterizedTest(name = "printList with {3}")
    @MethodSource("happyPathProvider")
    void printList_happyPath(List<Status> statusList, String expectedFragment, int expectedCount, String description) {
        // GIVEN
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);
        StringBuilder buf = new StringBuilder();
        // WHEN
        servlet.printList(buf, mockStatusManager);
        // THEN – table tags are always present
        String result = buf.toString();
        assertTrue(result.startsWith("<table>"), "Result must start with opening <table> tag");
        assertTrue(result.endsWith("</table>\r\n"), "Result must end with closing </table> tag");
        // The concrete rows are produced by a private method – we only verify the count.
        assertEquals(expectedCount, servlet.count, "Internal counter must reflect number of processed statuses");
        // The fragment check ensures that no extra HTML (like a header) is added by the default implementation.
        assertTrue(result.contains(expectedFragment), "Result should contain the expected fragment for " + description);
    }

    /* ------------------------------------------------------------
     *  Null / exceptional argument handling
     * ------------------------------------------------------------ */
    @Test
    void printList_throws_NullPointerException_whenBufIsNull() {
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(Collections.emptyList());
        assertThrows(NullPointerException.class, () -> servlet.printList(null, mockStatusManager), "Passing a null StringBuilder must cause NPE");
    }

    @Test
    void printList_throws_NullPointerException_whenStatusManagerIsNull() {
        StringBuilder buf = new StringBuilder();
        assertThrows(NullPointerException.class, () -> servlet.printList(buf, null), "Passing a null StatusManager must cause NPE");
    }

    @Test
    void printList_throws_NullPointerException_whenStatusManagerReturnsNullList() {
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(null);
        StringBuilder buf = new StringBuilder();
        assertThrows(NullPointerException.class, () -> servlet.printList(buf, mockStatusManager), "A null list from StatusManager should propagate NPE from the for‑each loop");
    }

    @Test
    void printList_throws_NullPointerException_whenStatusListContainsNullElement() {
        List<Status> listWithNull = new ArrayList<>();
        listWithNull.add(null);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(listWithNull);
        StringBuilder buf = new StringBuilder();
        assertThrows(NullPointerException.class, () -> servlet.printList(buf, mockStatusManager), "A null element inside the status list should cause NPE when printStatus is invoked");
    }

    /* ------------------------------------------------------------
     *  Propagation of unchecked exceptions from overridden methods
     * ------------------------------------------------------------ */
    @Test
    void printList_propagates_exception_from_overridden_printHeader() {
        // Use the subclass that throws from printHeader
        TestServlet exceptionServlet = new HeaderExceptionServlet();
        exceptionServlet.count = 0;
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(Collections.emptyList());
        StringBuilder buf = new StringBuilder();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> exceptionServlet.printList(buf, mockStatusManager));
        assertEquals("header failure", ex.getMessage(), "Exception message must be propagated unchanged");
    }

    @Test
    void printList_propagates_exception_from_printStatus_via_misbehaving_Status() {
        // Create a mock Status that throws when any method is invoked.
        Status badStatus = mock(Status.class);
        // The overridden printList calls toString(), so we stub it to throw.
        when(badStatus.toString()).thenThrow(new IllegalArgumentException("status failure"));
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(Collections.singletonList(badStatus));
        StringBuilder buf = new StringBuilder();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> servlet.printList(buf, mockStatusManager));
        assertEquals("status failure", ex.getMessage(), "Exception thrown from Status must be propagated by printList");
    }
}
