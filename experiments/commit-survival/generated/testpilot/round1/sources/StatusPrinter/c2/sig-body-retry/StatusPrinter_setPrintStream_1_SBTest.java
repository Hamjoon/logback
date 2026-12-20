package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

public class StatusPrinter_setPrintStream_1_SBTest {

    @Test
    public void testSetPrintStream() throws Exception {
        // Obtain the private static field that holds the current PrintStream
        Field psField = StatusPrinter.class.getDeclaredField("ps");
        psField.setAccessible(true);
        PrintStream originalPrintStream = (PrintStream) psField.get(null);

        // Prepare a custom PrintStream that writes into a byte array
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream customPrintStream = new PrintStream(baos);

        try {
            // Set the custom PrintStream via the method under test
            StatusPrinter.setPrintStream(customPrintStream);

            // Verify that the static field now references the custom stream
            PrintStream currentPrintStream = (PrintStream) psField.get(null);
            assertSame("The static PrintStream should be the one we set", customPrintStream, currentPrintStream);

            // Create a simple StatusManager with a single error status
            Context mockContext = Mockito.mock(Context.class);
            BasicStatusManager basicStatusManager = new BasicStatusManager();
            basicStatusManager.setContext(mockContext);
            basicStatusManager.add(new ErrorStatus("test message from StatusPrinter", this));

            // Invoke the printer – it should write to our custom stream
            StatusPrinter.print(basicStatusManager);
            customPrintStream.flush();

            // Verify that the output contains the expected message
            String output = baos.toString();
            assertThat("Printed output should contain the status message", output, containsString("test message from StatusPrinter"));
        } finally {
            // Restore the original PrintStream to avoid side‑effects for other tests
            StatusPrinter.setPrintStream(originalPrintStream);
        }
    }
}
