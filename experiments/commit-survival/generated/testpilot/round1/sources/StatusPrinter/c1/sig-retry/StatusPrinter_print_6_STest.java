package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StatusPrinter_print_6_STest {

    @Test
    public void testPrint() {
        // ------------------------------------------------------------
        // Arrange – a Context whose StatusManager contains several Status
        // ------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);

        // Build the list of statuses that the printer will iterate over
        List<Status> statusList = new ArrayList<>();

        // a low‑level INFO status – should be filtered out for WARN threshold
        statusList.add(new InfoStatus("info message", null));

        // an ERROR status without an exception
        statusList.add(new ErrorStatus("first error", null));

        // an ERROR status with an exception – its stack trace should be printed
        RuntimeException ex = new RuntimeException("boom");
        statusList.add(new ErrorStatus("second error with exception", null, ex));

        // Stub the manager to return our list
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // ------------------------------------------------------------
        // Capture System.out
        // ------------------------------------------------------------
        PrintStream originalOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured));

        try {
            // ------------------------------------------------------------
            // Act – invoke the method under test with WARN threshold
            // ------------------------------------------------------------
            StatusPrinter.print(mockContext, Status.WARN);
        } finally {
            // ------------------------------------------------------------
            // Restore original System.out even if the test fails
            // ------------------------------------------------------------
            System.setOut(originalOut);
        }

        // ------------------------------------------------------------
        // Assert – only the two ERROR messages appear, INFO is filtered out
        // ------------------------------------------------------------
        String output = captured.toString();

        // the INFO message must not be present
        assertThat(output, not(containsString("info message")));

        // both ERROR messages must be present
        assertThat(output, containsString("first error"));
        assertThat(output, containsString("second error with exception"));

        // the stack trace of the exception must be printed (at least one line containing the exception class name)
        assertThat(output, containsString(RuntimeException.class.getName()));
        assertThat(output, containsString("boom"));
    }
}
