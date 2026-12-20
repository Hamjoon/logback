package ch.qos.logback.core.util;

import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class StatusPrinter_print_9_STest {

    @Test
    public void testPrint() {
        // Arrange – create two mock Status objects with predictable toString() output and date
        Status statusA = Mockito.mock(Status.class);
        Status statusB = Mockito.mock(Status.class);
        Mockito.when(statusA.toString()).thenReturn("first status line");
        Mockito.when(statusB.toString()).thenReturn("second status line");
        // The printer formats the date; mock getDate() to return epoch start (0L)
        Mockito.when(statusA.getDate()).thenReturn(0L);
        Mockito.when(statusB.getDate()).thenReturn(0L);

        List<Status> statusList = Arrays.asList(statusA, statusB);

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

        // Assert – the printed output should contain the two lines with timestamp and separator
        String lineSep = System.lineSeparator();
        String expected = "00:00:00,000 |-first status line" + lineSep
                        + "00:00:00,000 |-second status line" + lineSep;
        assertEquals(expected, baos.toString());
    }
}
