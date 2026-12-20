package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Collections;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

public class StatusPrinter_print_5_SBTest {

    @Test
    public void testPrint() {
        // Arrange – mock Context and StatusManager, use a real Status implementation
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);

        // Use a concrete Status (InfoStatus) so that its toString() contains the message
        Status realStatus = new InfoStatus("Test status message", mockContext);

        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        Mockito.when(mockStatusManager.getCopyOfStatusList())
               .thenReturn(Collections.singletonList(realStatus));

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
