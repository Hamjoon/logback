package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnConsoleStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.PrintStream;
import java.lang.reflect.Method;

public class OnConsoleStatusListener_getPrintStream_1_STest {

    @Test
    public void testGetPrintStream() throws Exception {
        // Create an instance of the class under test
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        // Access the protected getPrintStream() method via reflection
        Method getPrintStreamMethod = OnConsoleStatusListener.class.getDeclaredMethod("getPrintStream");
        getPrintStreamMethod.setAccessible(true);
        PrintStream ps = (PrintStream) getPrintStreamMethod.invoke(listener);

        // Verify that the returned PrintStream is not null and is the default System.err
        assertNotNull("PrintStream should not be null", ps);
        assertEquals("Default PrintStream should be System.err", System.err, ps);
    }
}
