package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnErrorConsoleStatusListener;
import org.junit.Test;
import java.io.PrintStream;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class OnErrorConsoleStatusListener_getPrintStream_1_SBTest {

    @Test
    public void testGetPrintStream() throws Exception {
        // Arrange: create an instance of the class under test
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();

        // Act: use reflection to invoke the protected getPrintStream() method
        Method getPrintStreamMethod = OnErrorConsoleStatusListener.class
                .getDeclaredMethod("getPrintStream");
        getPrintStreamMethod.setAccessible(true);
        PrintStream result = (PrintStream) getPrintStreamMethod.invoke(listener);

        // Assert: the returned PrintStream should be System.err
        assertNotNull("PrintStream should not be null", result);
        assertSame("OnErrorConsoleStatusListener#getPrintStream() must return System.err",
                System.err, result);
    }
}
