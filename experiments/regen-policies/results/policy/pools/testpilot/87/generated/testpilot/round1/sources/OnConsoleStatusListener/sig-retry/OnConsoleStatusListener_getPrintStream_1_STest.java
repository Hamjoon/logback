package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.PrintStream;
import java.lang.reflect.Method;
import java.lang.reflect.Field;

/**
 * Tests for the protected {@code getPrintStream()} method of {@link OnConsoleStatusListener}.
 */
public class OnConsoleStatusListener_getPrintStream_1_STest {

    @Test
    public void testGetPrintStream() throws Exception {
        // Create the listener instance
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        // Access the protected getPrintStream() method via reflection
        Method getPrintStreamMethod = OnConsoleStatusListener.class
                .getDeclaredMethod("getPrintStream");
        getPrintStreamMethod.setAccessible(true);
        PrintStream defaultPs = (PrintStream) getPrintStreamMethod.invoke(listener);

        // By default the listener should use System.out
        assertNotNull("Default PrintStream should not be null", defaultPs);
        assertSame("Default PrintStream should be System.out", System.out, defaultPs);

        // Replace the internal PrintStream with a mock (or a different stream)
        PrintStream mockPs = new PrintStream(new java.io.ByteArrayOutputStream());

        // Prefer the public setter if it exists; otherwise fall back to field injection
        try {
            Method setPrintStreamMethod = OnConsoleStatusListener.class
                    .getMethod("setPrintStream", PrintStream.class);
            setPrintStreamMethod.invoke(listener, mockPs);
        } catch (NoSuchMethodException e) {
            // No public setter – inject directly into the field (field name may differ across versions)
            Field psField = OnConsoleStatusListener.class.getDeclaredField("printStream");
            psField.setAccessible(true);
            psField.set(listener, mockPs);
        }

        // Verify that getPrintStream now returns the injected stream
        PrintStream injectedPs = (PrintStream) getPrintStreamMethod.invoke(listener);
        assertSame("Injected PrintStream should be returned by getPrintStream()", mockPs, injectedPs);
    }
}
