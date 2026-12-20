package ch.qos.logback.core.status;

import ch.qos.logback.core.status.ViewStatusMessagesServletBase;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.util.List;
import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Tests the {@code printList(StringBuilder, StatusManager)} method of
 * {@link ViewStatusMessagesServletBase}. The test verifies that the generated
 * HTML contains a table, the expected header/footer and that each mocked
 * {@link Status} contributes its message to the output.
 */
public class ViewStatusMessagesServletBase_printList_3_SBTest {

    @Test
    public void testPrintList() {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        StringBuilder buf = new StringBuilder();

        // Mock two Status objects with distinct messages.
        Status status1 = Mockito.mock(Status.class);
        Mockito.when(status1.getMessage()).thenReturn("First message");
        // Stub the other methods that printStatus may call to avoid NPEs.
        Mockito.when(status1.getLevel()).thenReturn(Status.INFO);
        Mockito.when(status1.getDate()).thenReturn(0L);

        Status status2 = Mockito.mock(Status.class);
        Mockito.when(status2.getMessage()).thenReturn("Second message");
        Mockito.when(status2.getLevel()).thenReturn(Status.WARN);
        Mockito.when(status2.getDate()).thenReturn(0L);

        List<Status> statusList = Arrays.asList(status1, status2);

        // Mock the StatusManager to return the list above.
        StatusManager sm = Mockito.mock(StatusManager.class);
        Mockito.when(sm.getCopyOfStatusList()).thenReturn(statusList);

        // ViewStatusMessagesServletBase is abstract; provide a minimal concrete
        // implementation for the abstract method getPageTitle.
        ViewStatusMessagesServletBase servletBase = new ViewStatusMessagesServletBase() {
            @Override
            public String getPageTitle(HttpServletRequest request, HttpServletResponse response) {
                return "Test Page";
            }
        };

        // ------------------------------------------------------------
        // Act
        // ------------------------------------------------------------
        servletBase.printList(buf, sm);

        // ------------------------------------------------------------
        // Assert
        // ------------------------------------------------------------
        String result = buf.toString();

        // Basic HTML structure.
        assertThat(result, startsWith("<table>"));
        assertThat(result, containsString("</table>"));

        // Both mocked messages must appear in the output.
        assertThat(result, containsString("First message"));
        assertThat(result, containsString("Second message"));

        // There should be at least three <tr> elements: one header row + two status rows.
        int trCount = result.split("<tr").length - 1;
        assertThat(trCount, greaterThanOrEqualTo(3));
    }
}
