package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnConsoleStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;

/**
 * Fixed test for {@link OnConsoleStatusListener#getPrintStream()}.
 *
 * The original test compared the returned {@link PrintStream} with {@code System.err}
 * using reference equality. In recent Logback versions {@code getPrintStream()} returns
 * a new {@link PrintStream} that wraps {@code System.err}, so the two objects are not
 * the same instance. The test now verifies that the stream returned by the method
 * actually writes to the current {@code System.err} output.
 */
public class OnConsoleStatusListener_getPrintStream_1_STest {

    @Test
    public void testGetPrintStreamWritesToSystemErr() throws Exception {
        // Preserve the original System.err so we can restore it after the test
        PrintStream originalErr = System.err;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream mockErr = new PrintStream(baos, true); // autoFlush = true

        try {
            // Redirect System.err to our mock stream
            System.setErr(mockErr);

            // Create the listener under test
            OnConsoleStatusListener listener = new OnConsoleStatusListener();

            // Access the protected getPrintStream() method via reflection
            Method getPrintStreamMethod = OnConsoleStatusListener.class
                    .getDeclaredMethod("getPrintStream");
            getPrintStreamMethod.setAccessible(true);
            PrintStream ps = (PrintStream) getPrintStreamMethod.invoke(listener);

            // Verify that the returned PrintStream is not null
            assertNotNull("PrintStream should not be null", ps);

            // Write a test message to the obtained PrintStream
            String testMessage = "OnConsoleStatusListener test message";
            ps.println(testMessage);
            ps.flush();

            // The message should appear in our mock System.err output
            String captured = baos.toString("UTF-8").trim();
            assertEquals("The message written to the returned PrintStream should be captured by System.err",
                    testMessage, captured);
        } finally {
            // Restore the original System.err regardless of test outcome
            System.setErr(originalErr);
        }
    }
}
