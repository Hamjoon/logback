package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnErrorConsoleStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.PrintStream;
import java.lang.reflect.Method;

/**
 * Test for {@link OnErrorConsoleStatusListener#getPrintStream()}.
 */
public class OnErrorConsoleStatusListener_getPrintStream_1_STest {

    @Test
    public void testGetPrintStream() throws Exception {
        // Arrange: create the listener instance
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();

        // Act: access the protected getPrintStream() via reflection
        Method getPrintStreamMethod = OnErrorConsoleStatusListener.class
                .getDeclaredMethod("getPrintStream");
        getPrintStreamMethod.setAccessible(true);
        PrintStream result = (PrintStream) getPrintStreamMethod.invoke(listener);

        // Assert: the method should return System.err
        assertSame("OnErrorConsoleStatusListener should use System.err as its PrintStream",
                System.err, result);
    }
}
