package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnErrorConsoleStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.PrintStream;

/**
 * Test for {@link OnErrorConsoleStatusListener#getPrintStream()}.
 * The method is protected, but because this test resides in the same package
 * it can be accessed directly.
 */
public class OnErrorConsoleStatusListener_getPrintStream_1_STest {

    @Test
    public void testGetPrintStream() {
        // Arrange
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();

        // Act
        PrintStream ps = listener.getPrintStream();

        // Assert
        assertNotNull("PrintStream should not be null", ps);
        assertSame("OnErrorConsoleStatusListener should use System.err as its PrintStream",
                System.err, ps);
    }
}
