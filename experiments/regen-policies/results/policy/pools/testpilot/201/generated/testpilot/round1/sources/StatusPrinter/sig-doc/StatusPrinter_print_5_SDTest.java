package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.InfoStatus;
import org.junit.Test;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Test for {@link StatusPrinter#print(Context)}.
 */
public class StatusPrinter_print_5_SDTest {

    @Test
    public void testPrint() {
        // ----- arrange -------------------------------------------------------
        // Mock a Context that returns a mocked StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create a concrete Status instance with a known message
        Status testStatus = new InfoStatus("hello world", this);
        List<Status> statusList = new ArrayList<>();
        statusList.add(testStatus);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

        // Capture System.out so we can inspect what StatusPrinter prints
        PrintStream originalOut = System.out;
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        System.setOut(new PrintStream(capturedOut));

        try {
            // ----- act ---------------------------------------------------------
            StatusPrinter.print(mockContext);
        } finally {
            // Restore the original System.out even if the test fails
            System.setOut(originalOut);
        }

        // ----- assert --------------------------------------------------------
        String output = capturedOut.toString();
        // The printed output should contain the message we put into the status
        assertThat(output, Matchers.containsString("hello world"));
    }
}
