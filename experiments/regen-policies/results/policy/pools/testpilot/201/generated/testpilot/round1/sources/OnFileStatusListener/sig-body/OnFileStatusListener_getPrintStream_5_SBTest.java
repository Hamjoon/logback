package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnFileStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;

public class OnFileStatusListener_getPrintStream_5_SBTest {

    @Test
    public void testGetPrintStream() throws Exception {
        // Prepare a PrintStream that writes to an in‑memory buffer
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream customPs = new PrintStream(baos);

        // Create the listener using the no‑arg constructor
        OnFileStatusListener listener = new OnFileStatusListener();

        // Inject the custom PrintStream into the protected field 'ps'
        Field psField = OnFileStatusListener.class.getDeclaredField("ps");
        psField.setAccessible(true);
        psField.set(listener, customPs);

        // Retrieve the PrintStream via the protected getter (accessible because we are in the same package)
        PrintStream retrieved = listener.getPrintStream();

        // Verify that the getter returns the exact instance we injected
        assertNotNull("getPrintStream() should not return null", retrieved);
        assertSame("getPrintStream() should return the same PrintStream instance that was set", customPs, retrieved);

        // Write a test message through the retrieved stream and ensure it reaches the underlying buffer
        String testMessage = "logback-test-message";
        retrieved.println(testMessage);
        retrieved.flush();

        String output = baos.toString().trim();
        assertThat("The message written via the retrieved PrintStream should appear in the buffer",
                output, Matchers.equalTo(testMessage));
    }
}
