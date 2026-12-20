package ch.qos.logback.core.util;

import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertTrue;

public class StatusPrinter_print_7_STest {

    @Test
    public void testPrint() throws Exception {
        // Preserve the original System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos, true, "UTF-8"));

        try {
            // Mock a StatusManager
            StatusManager sm = Mockito.mock(StatusManager.class);

            // Mock three Status objects: INFO, WARN, ERROR
            Status infoStatus = Mockito.mock(Status.class);
            Mockito.when(infoStatus.getLevel()).thenReturn(Status.INFO);
            Mockito.when(infoStatus.getLevelString()).thenReturn("INFO");
            Mockito.when(infoStatus.getMessage()).thenReturn("Info message");
            Mockito.when(infoStatus.getThrowable()).thenReturn(null);

            Status warnStatus = Mockito.mock(Status.class);
            Mockito.when(warnStatus.getLevel()).thenReturn(Status.WARN);
            Mockito.when(warnStatus.getLevelString()).thenReturn("WARN");
            Mockito.when(warnStatus.getMessage()).thenReturn("Warn message");
            Mockito.when(warnStatus.getThrowable()).thenReturn(null);

            Status errorStatus = Mockito.mock(Status.class);
            Mockito.when(errorStatus.getLevel()).thenReturn(Status.ERROR);
            Mockito.when(errorStatus.getLevelString()).thenReturn("ERROR");
            Mockito.when(errorStatus.getMessage()).thenReturn("Error message");
            RuntimeException ex = new RuntimeException("boom");
            Mockito.when(errorStatus.getThrowable()).thenReturn(ex);

            // Return the list from the manager
            List<Status> statusList = Arrays.asList(infoStatus, warnStatus, errorStatus);
            Mockito.when(sm.getCopyOfStatusList()).thenReturn(statusList);

            // Invoke the method under test
            StatusPrinter.print(sm);

            // Verify the printed output
            String output = baos.toString("UTF-8");

            // Basic checks for each status line
            assertTrue("Should contain INFO line", output.contains("INFO"));
            assertTrue("Should contain Info message", output.contains("Info message"));
            assertTrue("Should contain WARN line", output.contains("WARN"));
            assertTrue("Should contain Warn message", output.contains("Warn message"));
            assertTrue("Should contain ERROR line", output.contains("ERROR"));
            assertTrue("Should contain Error message", output.contains("Error message"));
            // The stack trace of the throwable should be printed
            assertTrue("Should contain exception class", output.contains("java.lang.RuntimeException"));
            assertTrue("Should contain exception message", output.contains("boom"));
        } finally {
            // Restore original System.out
            System.setOut(originalOut);
        }
    }
}
