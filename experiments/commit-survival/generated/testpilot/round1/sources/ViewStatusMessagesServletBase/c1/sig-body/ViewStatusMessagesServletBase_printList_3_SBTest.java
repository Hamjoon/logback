package ch.qos.logback.core.status;

import ch.qos.logback.core.status.ViewStatusMessagesServletBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import java.util.Arrays;
import java.util.List;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ViewStatusMessagesServletBase_printList_3_SBTest {

    /**
     * Verify that {@code printList} correctly builds the HTML table by delegating to
     * {@code printHeader} and {@code printStatus} for each {@link Status} returned by the
     * {@link StatusManager}. The test uses a concrete subclass that overrides the two
     * protected helper methods with deterministic output, and a Mockito mock for the
     * {@link StatusManager}.
     */
    @Test
    public void testPrintList() {
        // ----- arrange ---------------------------------------------------------
        // Create two mock Status objects with distinct messages.
        Status status1 = mock(Status.class);
        when(status1.getMessage()).thenReturn("msg1");
        Status status2 = mock(Status.class);
        when(status2.getMessage()).thenReturn("msg2");

        // Mock the StatusManager to return the list containing the two statuses.
        @SuppressWarnings("unchecked")
        StatusManager sm = mock(StatusManager.class);
        List<Status> statusList = Arrays.asList(status1, status2);
        when(sm.getCopyOfStatusList()).thenReturn(statusList);

        // Concrete subclass that records the exact strings produced by the helpers.
        ViewStatusMessagesServletBase servlet = new ViewStatusMessagesServletBase() {
            @Override
            protected void printHeader(StringBuilder buf) {
                buf.append("[HEADER]");
            }

            @Override
            protected void printStatus(StringBuilder buf, Status s) {
                buf.append("[STATUS:").append(s.getMessage()).append(']');
            }
        };

        StringBuilder buf = new StringBuilder();

        // ----- act -------------------------------------------------------------
        servlet.printList(buf, sm);

        // ----- assert ----------------------------------------------------------
        String expected = "<table>\r\n"
                        + "[HEADER]"
                        + "[STATUS:msg1]"
                        + "[STATUS:msg2]"
                        + "</table>\r\n";

        assertEquals("The generated HTML does not match the expected structure.", expected, buf.toString());

        // Verify that the StatusManager was queried exactly once.
        verify(sm, times(1)).getCopyOfStatusList();
        // Verify that each Status object's getMessage() was called exactly once.
        verify(status1, times(1)).getMessage();
        verify(status2, times(1)).getMessage();
    }
}
