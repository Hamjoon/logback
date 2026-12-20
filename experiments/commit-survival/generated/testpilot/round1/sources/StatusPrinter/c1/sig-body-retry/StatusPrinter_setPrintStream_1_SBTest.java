package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.StatusManagerImpl;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class StatusPrinter_setPrintStream_1_SBTest {

    @Test
    public void testSetPrintStream() throws Exception {
        // Preserve the original print stream so we can restore it after the test
        PrintStream originalPs = System.err;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream customPs = new PrintStream(baos);
        try {
            // Set the custom print stream
            StatusPrinter.setPrintStream(customPs);

            // Verify that the private static field 'ps' now references our custom stream
            Field psField = StatusPrinter.class.getDeclaredField("ps");
            psField.setAccessible(true);
            PrintStream fieldValue = (PrintStream) psField.get(null);
            assertSame("StatusPrinter.ps should be the custom PrintStream", customPs, fieldValue);

            // Create a simple status manager with one error status
            Context mockContext = Mockito.mock(Context.class);
            StatusManager sm = new StatusManagerImpl();
            sm.add(new ErrorStatus("test error message", mockContext));

            // Print the status manager – it should write to our custom PrintStream
            StatusPrinter.print(sm);

            // Flush to make sure all data is written to the ByteArrayOutputStream
            customPs.flush();

            String output = baos.toString("UTF-8");
            assertTrue("Output should contain the error message", output.contains("test error message"));
        } finally {
            // Restore the original print stream to avoid side‑effects for other tests
            StatusPrinter.setPrintStream(originalPs);
        }
    }
}
