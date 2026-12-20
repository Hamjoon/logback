package ch.qos.logback.core.status;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ViewStatusMessagesServletBase_printList_Test {

    /**
     * Concrete instance of the abstract servlet used for testing.
     */
    private ViewStatusMessagesServletBase servlet;

    /**
     * Mocked {@link StatusManager} that will supply a list of {@link Status}.
     */
    @Mock
    private StatusManager statusManagerMock;

    /**
     * Two dummy {@link Status} objects used in the “non‑empty” test case.
     */
    @Mock
    private Status status1;

    @Mock
    private Status status2;

    /**
     * Mocked {@link Status} object – created per‑test where needed.
     */
    @Mock
    private Status statusMock;

    /**
     * Counter of processed {@link Status} objects – cumulative across calls.
     */
    int count = 0;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete subclass that satisfies the abstract contract.
        servlet = new ViewStatusMessagesServletBase() {

            @Override
            protected String getPageTitle(HttpServletRequest req, HttpServletResponse resp) {
                return "<title>Test</title>";
            }

            @Override
            protected StatusManager getStatusManager(HttpServletRequest req, HttpServletResponse resp) {
                // Not used in the printList tests.
                return null;
            }

            @Override
            public void printCSS(String localRef, PrintWriter output) {
                // No‑op for tests.
            }

            @Override
            public void printHeader(StringBuilder buf) {
                // Simplified header – just a placeholder.
                buf.append("<thead></thead>\r\n");
            }
        };
        // Ensure the servlet starts with a clean count for each test.
        servlet.count = 0;
    }

    private static Stream<Arguments> statusListsProvider() {
        return Stream.of(
                Arguments.of(Collections.emptyList(), 0),
                Arguments.of(Collections.singletonList(mockStatus("msg1")), 1),
                Arguments.of(Arrays.asList(mockStatus("a"), mockStatus("b")), 2),
                Arguments.of(Arrays.asList(mockStatus("x"), mockStatus("y"), mockStatus("z")), 3)
        );
    }

    private static Status mockStatus(String message) {
        Status s = mock(Status.class);
        when(s.getMessage()).thenReturn(message);
        return s;
    }

    @Test
    void printList_withTwoStatusEntries_appendsTableAndIncrementsCount() {
        // GIVEN – a list containing two status objects.
        List<Status> statusList = Arrays.asList(status1, status2);
        when(statusManagerMock.getCopyOfStatusList()).thenReturn(statusList);
        StringBuilder buf = new StringBuilder();
        // WHEN – the method under test is invoked.
        servlet.printList(buf, statusManagerMock);
        // THEN – the buffer must contain the opening and closing table tags.
        String result = buf.toString();
        assertTrue(result.startsWith("<table>\r\n"), "Result should start with opening <table> tag");
        assertTrue(result.endsWith("</table>\r\n"), "Result should end with closing </table> tag");
        // The header is added by printHeader; we verify its presence as well.
        assertTrue(result.contains("<thead></thead>"), "Result should contain the header produced by printHeader");
        // The count field must reflect the number of processed Status objects.
        assertEquals(2, servlet.count, "Count should be incremented for each status entry");
    }

    @Test
    void printList_withEmptyStatusList_appendsEmptyTableAndLeavesCountUnchanged() {
        // GIVEN – an empty status list.
        when(statusManagerMock.getCopyOfStatusList()).thenReturn(Collections.emptyList());
        StringBuilder buf = new StringBuilder();
        // WHEN
        servlet.printList(buf, statusManagerMock);
        // THEN – only the table tags (and header) should be present.
        String result = buf.toString();
        assertTrue(result.startsWith("<table>\r\n"));
        assertTrue(result.endsWith("</table>\r\n"));
        // No status rows, therefore count stays at its initial value (0).
        assertEquals(0, servlet.count, "Count should remain zero when there are no status entries");
    }

    @Test
    void printList_withEmptyStatusList_appendsOnlyTableAndHeader_andCountRemainsZero() {
        when(statusManagerMock.getCopyOfStatusList()).thenReturn(Collections.emptyList());
        StringBuilder buf = new StringBuilder();
        servlet.printList(buf, statusManagerMock);
        String result = buf.toString();
        assertTrue(result.startsWith("<table>\r\n"));
        assertTrue(result.endsWith("</table>\r\n"));
        assertTrue(result.contains("<thead></thead>"));
        assertEquals(0, servlet.count, "Count must stay at 0 for an empty list");
    }

    @Test
    void printList_withOneStatusEntry_appendsRowAndIncrementsCount() {
        when(statusMock.getMessage()).thenReturn("msg");
        when(statusManagerMock.getCopyOfStatusList()).thenReturn(Collections.singletonList(statusMock));
        StringBuilder buf = new StringBuilder();
        servlet.printList(buf, statusManagerMock);
        String result = buf.toString();
        assertTrue(result.contains("<thead></thead>"));
        // we only know that the message string appears somewhere after the header
        assertTrue(result.contains("msg"));
        assertEquals(1, servlet.count, "Count should be 1 after processing a single status");
    }

    @Test
    void printList_withTwoStatusEntries_appendsBothRows_andCountIsTwo() {
        Status s1 = mock(Status.class);
        Status s2 = mock(Status.class);
        when(s1.getMessage()).thenReturn("first");
        when(s2.getMessage()).thenReturn("second");
        when(statusManagerMock.getCopyOfStatusList()).thenReturn(Arrays.asList(s1, s2));
        StringBuilder buf = new StringBuilder();
        servlet.printList(buf, statusManagerMock);
        String result = buf.toString();
        assertTrue(result.contains("first"));
        assertTrue(result.contains("second"));
        assertEquals(2, servlet.count);
    }

    @Test
    void printList_withThreeStatusEntries_appendsAllRows_andCountIsThree() {
        Status a = mock(Status.class);
        Status b = mock(Status.class);
        Status c = mock(Status.class);
        when(a.getMessage()).thenReturn("a");
        when(b.getMessage()).thenReturn("b");
        when(c.getMessage()).thenReturn("c");
        when(statusManagerMock.getCopyOfStatusList()).thenReturn(Arrays.asList(a, b, c));
        StringBuilder buf = new StringBuilder();
        servlet.printList(buf, statusManagerMock);
        String result = buf.toString();
        assertTrue(result.indexOf("a") < result.indexOf("b"));
        assertTrue(result.indexOf("b") < result.indexOf("c"));
        assertEquals(3, servlet.count);
    }

    @Test
    void printList_statusMessageContainsHtml_isWrittenVerbatim() {
        when(statusMock.getMessage()).thenReturn("<b>bold</b>");
        when(statusManagerMock.getCopyOfStatusList()).thenReturn(Collections.singletonList(statusMock));
        StringBuilder buf = new StringBuilder();
        servlet.printList(buf, statusManagerMock);
        String result = buf.toString();
        assertTrue(result.contains("<b>bold</b>"), "HTML markup must be emitted unchanged");
        assertEquals(1, servlet.count);
    }

    @Test
    void printList_multipleInvocations_accumulateCountAndProduceConsecutiveTables() {
        Status s1 = mock(Status.class);
        Status s2 = mock(Status.class);
        when(s1.getMessage()).thenReturn("first");
        when(s2.getMessage()).thenReturn("second");
        when(statusManagerMock.getCopyOfStatusList()).thenReturn(Arrays.asList(s1, s2));
        StringBuilder firstBuf = new StringBuilder();
        servlet.printList(firstBuf, statusManagerMock);
        assertEquals(2, servlet.count);
        assertTrue(firstBuf.toString().contains("first"));
        assertTrue(firstBuf.toString().contains("second"));
        StringBuilder secondBuf = new StringBuilder();
        servlet.printList(secondBuf, statusManagerMock);
        assertEquals(4, servlet.count, "Count must be cumulative across calls");
        // the second buffer should also contain the two messages
        assertTrue(secondBuf.toString().contains("first"));
        assertTrue(secondBuf.toString().contains("second"));
    }

    @Test
    void printList_nullStringBuilder_throwsNullPointerException() {
        when(statusManagerMock.getCopyOfStatusList()).thenReturn(Collections.emptyList());
        assertThrows(NullPointerException.class, () -> servlet.printList(null, statusManagerMock));
    }

    @Test
    void printList_nullStatusManager_throwsNullPointerException() {
        StringBuilder buf = new StringBuilder();
        assertThrows(NullPointerException.class, () -> servlet.printList(buf, null));
    }

    @Test
    void printList_statusManagerReturnsNullList_throwsNullPointerException() {
        when(statusManagerMock.getCopyOfStatusList()).thenReturn(null);
        StringBuilder buf = new StringBuilder();
        assertThrows(NullPointerException.class, () -> servlet.printList(buf, statusManagerMock));
    }

    @Test
    void printList_statusListContainsNullElement_throwsNullPointerException() {
        when(statusManagerMock.getCopyOfStatusList()).thenReturn(Arrays.asList(statusMock, null));
        when(statusMock.getMessage()).thenReturn("valid");
        StringBuilder buf = new StringBuilder();
        assertThrows(NullPointerException.class, () -> servlet.printList(buf, statusManagerMock));
    }

    @Test
    void printList_statusMessageIsNull_throwsNullPointerException() {
        when(statusMock.getMessage()).thenReturn(null);
        when(statusManagerMock.getCopyOfStatusList()).thenReturn(Collections.singletonList(statusMock));
        StringBuilder buf = new StringBuilder();
        assertThrows(NullPointerException.class, () -> servlet.printList(buf, statusManagerMock));
    }

    @ParameterizedTest
    @MethodSource("statusListsProvider")
    void printList_variousListSizes_verifiesCountAndMessagePresence(List<Status> list, int expectedCount) {
        when(statusManagerMock.getCopyOfStatusList()).thenReturn(list);
        StringBuilder buf = new StringBuilder();
        servlet.printList(buf, statusManagerMock);
        assertEquals(expectedCount, servlet.count);
        for (Status s : list) {
            // each mocked status returns a non‑null message; verify its presence
            assertTrue(buf.toString().contains(s.getMessage()));
        }
    }
}