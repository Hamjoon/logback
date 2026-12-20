package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class OnConsoleStatusListener_getPrintStream_1_STest {

    @Test
    public void testGetPrintStream() {
        // Subclass that makes the protected getPrintStream() method public for testing
        class TestListener extends OnConsoleStatusListener {
            public java.io.PrintStream exposeGetPrintStream() {
                return getPrintStream();
            }
        }

        TestListener listener = new TestListener();

        // By default the listener should write to System.out
        assertSame("Default print stream should be System.out", System.out, listener.exposeGetPrintStream());

        // Change the target to System.err and verify the change
        listener.setTarget("System.err");
        assertSame("After setting target to System.err the print stream should be System.err",
                System.err, listener.exposeGetPrintStream());

        // Verify that the target handling is case‑insensitive
        listener.setTarget("system.out");
        assertSame("Target handling should be case‑insensitive and resolve to System.out",
                System.out, listener.exposeGetPrintStream());
    }
}
