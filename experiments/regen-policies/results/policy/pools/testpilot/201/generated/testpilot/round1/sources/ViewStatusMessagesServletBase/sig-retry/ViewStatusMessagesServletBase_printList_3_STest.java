package ch.qos.logback.core.status;

import ch.qos.logback.core.status.ViewStatusMessagesServletBase;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests the {@code printList(StringBuilder, StatusManager)} method of
 * {@link ViewStatusMessagesServletBase}.
 */
public class ViewStatusMessagesServletBase_printList_3_STest {

    @Test
    public void testPrintList() throws ServletException, IOException {
        // Prepare a StringBuilder that will receive the output
        StringBuilder buf = new StringBuilder();

        // Create a couple of Status objects with distinct content
        InfoStatus infoStatus = new InfoStatus("Info message", this);
        ErrorStatus errorStatus = new ErrorStatus("Error message", this,
                new RuntimeException("boom"));

        // Assemble a list that the mocked StatusManager will return
        List<Status> statusList = new ArrayList<>();
        statusList.add(infoStatus);
        statusList.add(errorStatus);

        // Mock the StatusManager
        StatusManager sm = Mockito.mock(StatusManager.class);
        Mockito.when(sm.getCopyOfStatusList()).thenReturn(statusList);

        // Create a concrete instance of the abstract servlet base class
        ViewStatusMessagesServletBase servlet = new ViewStatusMessagesServletBase() {
            @Override
            protected void doGet(HttpServletRequest req, HttpServletResponse resp)
                    throws ServletException, IOException {
                // No‑op for this test
            }

            @Override
            protected String getPageTitle(HttpServletRequest request,
                                          HttpServletResponse response) {
                // Dummy title – not used in this test
                return "Test Title";
            }
        };

        // Invoke the method under test
        servlet.printList(buf, sm);

        // Verify that the resulting string contains the expected fragments
        String output = buf.toString();

        // The plain messages must be present
        assertThat(output, Matchers.containsString("Info message"));
        assertThat(output, Matchers.containsString("Error message"));

        // The exception information from the ErrorStatus must be rendered
        assertThat(output, Matchers.containsString("java.lang.RuntimeException"));
        assertThat(output, Matchers.containsString("boom"));

        // The origin class name (this test class) should appear as well
        assertThat(output, Matchers.containsString(this.getClass().getName()));
    }
}
