package ch.qos.logback.core.util;

import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertTrue;

public class StatusPrinter_print_9_SBTest {

    @Test
    public void testPrint() {
        // Arrange – create two mock Status objects with distinct messages
        Status status1 = Mockito.mock(Status.class);
        Status status2 = Mockito.mock(Status.class);
        Mockito.when(status1.getMessage()).thenReturn("first status message");
        Mockito.when(status2.getMessage()).thenReturn("second status message");
        // The printer also queries the level; provide a generic level to avoid NPEs
        Mockito.when(status1.getLevel()).thenReturn(ch.qos.logback.core.status.Status.ERROR);
        Mockito.when(status2.getLevel()).thenReturn(ch.qos.logback.core.status.Status.ERROR);

        List<Status> statusList = Arrays.asList(status1, status2);

        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // Act – invoke the method under test
            StatusPrinter.print(statusList);
        } finally {
            // Restore original System.out even if the test fails
            System.setOut(originalOut);
        }

        // Assert – the printed output should contain both messages
        String output = baos.toString();
        assertTrue("Output should contain first status message", output.contains("first status message"));
        assertTrue("Output should contain second status message", output.contains("second status message"));
    }
}
