package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnConsoleStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.PrintStream;

/**
 * Test for {@link OnConsoleStatusListener#getPrintStream()}.
 */
public class OnConsoleStatusListener_getPrintStream_1_SBTest {

    /**
     * Subclass that exposes the protected {@code getPrintStream()} method.
     */
    private static class ExposedListener extends OnConsoleStatusListener {
        PrintStream exposeGetPrintStream() {
            return super.getPrintStream();
        }
    }

    @Test
    public void testGetPrintStream() {
        ExposedListener listener = new ExposedListener();
        PrintStream ps = listener.exposeGetPrintStream();
        // The implementation should return System.out
        assertSame("OnConsoleStatusListener#getPrintStream() should return System.out", System.out, ps);
    }
}
