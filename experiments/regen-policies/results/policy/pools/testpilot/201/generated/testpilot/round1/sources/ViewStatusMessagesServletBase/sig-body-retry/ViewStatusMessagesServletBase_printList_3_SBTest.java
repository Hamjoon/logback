package ch.qos.logback.core.status;

import ch.qos.logback.core.status.ViewStatusMessagesServletBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Tests the {@code printList(StringBuilder, StatusManager)} method of
 * {@link ViewStatusMessagesServletBase}. The test verifies that the generated
 * HTML contains the expected table structure and that the messages from the
 * supplied {@link Status} objects are rendered.
 */
public class ViewStatusMessagesServletBase_printList_3_SBTest {

    @Test
    public void testPrintList() {
        // ----- arrange -------------------------------------------------------
        // Mock two Status objects with distinct messages.
        Status status1 = Mockito.mock(Status.class);
        Mockito.when(status1.getMessage()).thenReturn("msg1");
        Mockito.when(status1.getLevel()).thenReturn(Status.INFO);
        Mockito.when(status1.getTimestamp()).thenReturn(System.currentTimeMillis());

        Status status2 = Mockito.mock(Status.class);
        Mockito.when(status2.getMessage()).thenReturn("msg2");
        Mockito.when(status2.getLevel()).thenReturn(Status.WARN);
        Mockito.when(status2.getTimestamp()).thenReturn(System.currentTimeMillis());

        // Assemble the list that the mocked StatusManager will return.
        List<Status> statusList = new ArrayList<>();
        statusList.add(status1);
        statusList.add(status2);

        // Mock the StatusManager.
        StatusManager sm = Mockito.mock(StatusManager.class);
        Mockito.when(sm.getCopyOfStatusList()).thenReturn(statusList);

        // Create a concrete instance of the abstract servlet base.
        ViewStatusMessagesServletBase servlet = new ViewStatusMessagesServletBase() {
            @Override
            public String getPageTitle(HttpServletRequest request, HttpServletResponse response) {
                // Simple title sufficient for the test.
                return "Test Title";
            }

            @Override
            public String getPageHeader(HttpServletRequest request, HttpServletResponse response) {
                // Simple header sufficient for the test.
                return "Test Header";
            }
        };

        StringBuilder buf = new StringBuilder();

        // ----- act -----------------------------------------------------------
        servlet.printList(buf, sm);

        // ----- assert --------------------------------------------------------
        String output = buf.toString();

        // Basic table structure must be present.
        assertThat(output, Matchers.containsString("<table>"));
        assertThat(output, Matchers.containsString("</table>"));

        // Both mocked messages must appear in the generated HTML.
        assertThat(output, Matchers.containsString("msg1"));
        assertThat(output, Matchers.containsString("msg2"));
    }
}
