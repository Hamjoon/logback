package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

public class StatusPrinter_print_5_SBTest {

    @Test
    public void testPrint() {
        // Arrange – mock Context, StatusManager and a single Status
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Status mockStatus = Mockito.mock(Status.class);

        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        Mockito.when(mockStatusManager.getCopyOfStatusList())
               .thenReturn(Collections.singletonList(mockStatus));

        // Provide deterministic values for the status
        Mockito.when(mockStatus.getMessage()).thenReturn("Test status message");
        // Use INFO level (the actual numeric value is not important for this test)
        Mockito.when(mockStatus.getLevel()).thenReturn(Status.INFO);

        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        System.setOut(new PrintStream(capturedOut));

        try {
            // Act – invoke the method under test
            StatusPrinter.print(mockContext);
        } finally {
            // Restore original System.out even if the test fails
            System.setOut(originalOut);
        }

        // Assert – the printed output should contain the status message
        String output = capturedOut.toString();
        assertThat(output, containsString("Test status message"));
    }
}
