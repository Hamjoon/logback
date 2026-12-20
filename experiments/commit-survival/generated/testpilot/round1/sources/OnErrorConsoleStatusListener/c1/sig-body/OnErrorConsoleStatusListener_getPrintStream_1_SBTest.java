package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnErrorConsoleStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.PrintStream;

public class OnErrorConsoleStatusListener_getPrintStream_1_SBTest {

    // Subclass that makes the protected method accessible for testing
    private static class TestableListener extends OnErrorConsoleStatusListener {
        public PrintStream exposeGetPrintStream() {
            return super.getPrintStream();
        }
    }

    @Test
    public void testGetPrintStream() {
        TestableListener listener = new TestableListener();
        PrintStream ps = listener.exposeGetPrintStream();

        assertNotNull("PrintStream should not be null", ps);
        assertSame("OnErrorConsoleStatusListener#getPrintStream() should return System.err", System.err, ps);
    }
}
