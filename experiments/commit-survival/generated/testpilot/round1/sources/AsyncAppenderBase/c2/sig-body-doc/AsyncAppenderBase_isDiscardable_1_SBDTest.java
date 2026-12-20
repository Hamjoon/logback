package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class AsyncAppenderBase_isDiscardable_1_SBDTest {

    @Test
    public void testIsDiscardable() throws Exception {
        // Create an instance of the (concrete) AsyncAppenderBase via an anonymous subclass
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<Object>() {};

        // Access the protected isDiscardable(E) method via reflection
        Method isDiscardableMethod = AsyncAppenderBase.class
                .getDeclaredMethod("isDiscardable", Object.class);
        isDiscardableMethod.setAccessible(true);

        // Invoke the method with a dummy event object
        Object dummyEvent = new Object();
        boolean discardable = (Boolean) isDiscardableMethod.invoke(appender, dummyEvent);

        // The base implementation must always return false
        assertFalse("AsyncAppenderBase.isDiscardable should return false for any event", discardable);
    }
}
