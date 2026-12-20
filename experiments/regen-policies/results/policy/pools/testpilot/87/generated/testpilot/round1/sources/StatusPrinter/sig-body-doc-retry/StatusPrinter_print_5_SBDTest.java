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

import static org.junit.Assert.assertTrue;

public class StatusPrinter_print_5_SBDTest {

    @Test
    public void testPrint() {
        // Arrange – mock the Logback context hierarchy
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);

        // a deterministic message that we can look for in the output
        String expectedMessage = "Test status message";

        // Use a real Status implementation (InfoStatus) so that its toString()
        // contains the message. This avoids the mock's default toString() which
        // would not include the message.
        Status realStatus = new InfoStatus(expectedMessage, this);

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

        // Assert – the printed output must contain the status message we supplied
        String output = capturedOut.toString();
        assertTrue("Printed output should contain the status message",
                output.contains(expectedMessage));
    }
}
