package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnConsoleStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.PrintStream;
import java.lang.reflect.Method;

public class OnConsoleStatusListener_getPrintStream_1_SBTest {

    @Test
    public void testGetPrintStream() throws Exception {
        // Create an instance of the class (anonymous subclass is fine)
        OnConsoleStatusListener listener = new OnConsoleStatusListener() {};

        // Access the protected getPrintStream() method via reflection
        Method getPrintStreamMethod = OnConsoleStatusListener.class
                .getDeclaredMethod("getPrintStream");
        getPrintStreamMethod.setAccessible(true);

        // Invoke the method and capture the result
        PrintStream result = (PrintStream) getPrintStreamMethod.invoke(listener);

        // Verify that the returned PrintStream is exactly System.out
        assertSame("OnConsoleStatusListener#getPrintStream() should return System.out",
                System.out, result);
    }
}
