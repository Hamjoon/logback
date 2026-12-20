package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.PrintStream;

/**
 * Test for {@link OnConsoleStatusListener#getPrintStream()}.
 *
 * The original test tried to call {@code setTarget(String)} directly,
 * but that method is not public in the version of Logback used for the
 * kata.  To keep the test focused on the behaviour of {@code getPrintStream()}
 * we expose the setter via a subclass that lives in the same package.
 */
public class OnConsoleStatusListener_getPrintStream_1_STest {

    /**
     * Subclass that makes the protected/package‑private members of
     * {@link OnConsoleStatusListener} accessible to the test.
     */
    private static class TestableOnConsoleStatusListener extends OnConsoleStatusListener {
        /** expose the protected {@code getPrintStream()} */
        PrintStream getPrintStreamPublic() {
            return super.getPrintStream();
        }

        /** expose the (protected/package‑private) {@code setTarget(String)} */
        void setTargetPublic(String target) {
            // The original method may be protected or package‑private.
            // Because this subclass is in the same package we can call it directly.
            super.setTarget(target);
        }
    }

    @Test
    public void testGetPrintStream() {
        TestableOnConsoleStatusListener listener = new TestableOnConsoleStatusListener();

        // Verify the default print stream is System.out
        PrintStream defaultStream = listener.getPrintStreamPublic();
        assertSame("Default print stream should be System.out", System.out, defaultStream);

        // Change the target to System.err and verify the change
        listener.setTargetPublic("System.err");
        PrintStream errStream = listener.getPrintStreamPublic();
        assertSame("After setting target to System.err, print stream should be System.err",
                System.err, errStream);
    }
}
