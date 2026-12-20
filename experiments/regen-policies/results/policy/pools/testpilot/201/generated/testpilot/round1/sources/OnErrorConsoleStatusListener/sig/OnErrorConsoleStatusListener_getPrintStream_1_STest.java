package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnErrorConsoleStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.PrintStream;

/**
 * Tests for {@link OnErrorConsoleStatusListener#getPrintStream()}.
 */
public class OnErrorConsoleStatusListener_getPrintStream_1_STest {

    @Test
    public void testGetPrintStream() {
        // Arrange
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();

        // Act
        PrintStream actualPrintStream = listener.getPrintStream();

        // Assert
        assertNotNull("PrintStream should not be null", actualPrintStream);
        assertSame("OnErrorConsoleStatusListener should use System.err as its PrintStream",
                System.err, actualPrintStream);
    }
}
