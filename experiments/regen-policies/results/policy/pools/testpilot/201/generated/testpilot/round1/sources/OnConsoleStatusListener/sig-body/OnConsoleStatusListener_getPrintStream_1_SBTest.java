package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnConsoleStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;

public class OnConsoleStatusListener_getPrintStream_1_SBTest {

    @Test
    public void testGetPrintStream() {
        // Arrange: create an instance of the class under test
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        // Act: invoke the protected method (accessible because this test class is in the same package)
        java.io.PrintStream actualPrintStream = listener.getPrintStream();

        // Assert: the returned PrintStream should be the standard output stream
        assertNotNull("PrintStream should not be null", actualPrintStream);
        assertSame("OnConsoleStatusListener#getPrintStream() should return System.out", System.out, actualPrintStream);
    }
}
