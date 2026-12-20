package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnErrorConsoleStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.PrintStream;

public class OnErrorConsoleStatusListener_getPrintStream_1_STest {

    @Test
    public void testGetPrintStream() {
        // Arrange: create an instance of the listener
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();

        // Act: invoke the protected method (accessible because the test is in the same package)
        PrintStream result = listener.getPrintStream();

        // Assert: the listener should use System.err as its output stream
        assertSame("OnErrorConsoleStatusListener should return System.err as its PrintStream",
                System.err, result);
    }
}
