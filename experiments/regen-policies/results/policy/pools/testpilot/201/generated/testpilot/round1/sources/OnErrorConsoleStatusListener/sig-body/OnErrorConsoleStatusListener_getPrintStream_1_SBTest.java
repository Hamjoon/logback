package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnErrorConsoleStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.PrintStream;

/**
 * Test for {@link OnErrorConsoleStatusListener#getPrintStream()}.
 */
public class OnErrorConsoleStatusListener_getPrintStream_1_SBTest {

    /**
     * Verifies that the protected {@code getPrintStream()} method returns {@code System.err}.
     */
    @Test
    public void testGetPrintStream() {
        // Create a concrete subclass that exposes the protected method.
        class TestListener extends OnErrorConsoleStatusListener {
            PrintStream getPrintStreamPublic() {
                return super.getPrintStream();
            }
        }

        TestListener listener = new TestListener();
        PrintStream ps = listener.getPrintStreamPublic();

        // The listener should use System.err as its output stream.
        assertSame("OnErrorConsoleStatusListener should return System.err", System.err, ps);
    }
}
