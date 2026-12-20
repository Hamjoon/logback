package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnConsoleStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.PrintStream;

/**
 * Test class for {@link OnConsoleStatusListener#getPrintStream()}.
 */
public class OnConsoleStatusListener_getPrintStream_1_SBTest {

    @Test
    public void testGetPrintStream() {
        // Arrange: create the listener instance
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        // Act: invoke the protected method (accessible because this test is in the same package)
        PrintStream result = listener.getPrintStream();

        // Assert: the returned PrintStream should be the standard output stream
        assertNotNull("PrintStream should not be null", result);
        assertSame("OnConsoleStatusListener#getPrintStream() should return System.out", System.out, result);
    }
}
