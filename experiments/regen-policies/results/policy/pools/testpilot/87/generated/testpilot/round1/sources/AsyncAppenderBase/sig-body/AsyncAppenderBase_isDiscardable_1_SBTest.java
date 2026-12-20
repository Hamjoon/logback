package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.assertFalse;

public class AsyncAppenderBase_isDiscardable_1_SBTest {

    @Test
    public void testIsDiscardable() throws Exception {
        // Create a minimal concrete subclass of AsyncAppenderBase
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op
            }
        };

        // Obtain the protected method via reflection
        Method isDiscardableMethod = AsyncAppenderBase.class
                .getDeclaredMethod("isDiscardable", Object.class);
        isDiscardableMethod.setAccessible(true);

        // Verify that the default implementation always returns false
        Object dummyEvent = new Object();
        boolean resultWithEvent = (Boolean) isDiscardableMethod.invoke(appender, dummyEvent);
        assertFalse("isDiscardable should return false for a non‑null event", resultWithEvent);

        // Also verify that a null event does not cause an exception and returns false
        boolean resultWithNull = (Boolean) isDiscardableMethod.invoke(appender, (Object) null);
        assertFalse("isDiscardable should return false for a null event", resultWithNull);
    }
}
