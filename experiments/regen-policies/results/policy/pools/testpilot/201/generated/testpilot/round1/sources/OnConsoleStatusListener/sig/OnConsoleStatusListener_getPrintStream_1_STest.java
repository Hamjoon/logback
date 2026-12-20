package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnConsoleStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.PrintStream;

public class OnConsoleStatusListener_getPrintStream_1_STest {

    // Subclass to expose the protected getPrintStream() method
    private static class TestableOnConsoleStatusListener extends OnConsoleStatusListener {
        PrintStream getPrintStreamPublic() {
            return super.getPrintStream();
        }
    }

    @Test
    public void testGetPrintStream() {
        TestableOnConsoleStatusListener listener = new TestableOnConsoleStatusListener();

        // Verify the default print stream is System.out
        PrintStream defaultStream = listener.getPrintStreamPublic();
        assertSame("Default print stream should be System.out", System.out, defaultStream);

        // Change the target to System.err and verify the change
        listener.setTarget("System.err");
        PrintStream errStream = listener.getPrintStreamPublic();
        assertSame("After setting target to System.err, print stream should be System.err", System.err, errStream);
    }
}
