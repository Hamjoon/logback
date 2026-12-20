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
        // Arrange – create two mock Status objects with predictable toString() output
        Status statusA = Mockito.mock(Status.class);
        Status statusB = Mockito.mock(Status.class);
        Mockito.when(statusA.toString()).thenReturn("first status line");
        Mockito.when(statusB.toString()).thenReturn("second status line");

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

        // Assert – the printed output should contain the two lines, each terminated by a line‑separator
        String expected = "first status line" + System.lineSeparator()
                        + "second status line" + System.lineSeparator();
        assertEquals(expected, baos.toString());
    }
}
