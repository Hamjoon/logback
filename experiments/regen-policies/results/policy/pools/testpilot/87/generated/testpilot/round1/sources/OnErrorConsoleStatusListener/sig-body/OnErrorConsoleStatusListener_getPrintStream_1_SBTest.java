package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnErrorConsoleStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.PrintStream;

/**
 * Test for {@link OnErrorConsoleStatusListener#getPrintStream()}.
 * The method is protected, so we expose it via a concrete subclass.
 */
public class OnErrorConsoleStatusListener_getPrintStream_1_SBTest {

    /**
     * Simple concrete subclass that makes the protected {@code getPrintStream()}
     * method accessible for testing.
     */
    private static class TestListener extends OnErrorConsoleStatusListener {
        PrintStream getPrintStreamPublic() {
            return super.getPrintStream();
        }
    }

    @Test
    public void testGetPrintStream() {
        TestListener listener = new TestListener();
        PrintStream ps = listener.getPrintStreamPublic();

        // The implementation should return System.err
        assertSame("OnErrorConsoleStatusListener#getPrintStream() should return System.err",
                System.err, ps);
    }
}
