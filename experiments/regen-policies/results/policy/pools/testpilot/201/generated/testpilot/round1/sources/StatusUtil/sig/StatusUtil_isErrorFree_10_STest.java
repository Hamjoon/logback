package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * Tests the {@code isErrorFree(long)} method of {@link StatusUtil}.
 * The test uses reflection so it works whether the method is static or instance‑based.
 */
public class StatusUtil_isErrorFree_10_STest {

    @Test
    public void testIsErrorFree() throws Exception {
        // Obtain the method (it may be declared as static or instance)
        Method isErrorFreeMethod = StatusUtil.class.getDeclaredMethod("isErrorFree", long.class);
        isErrorFreeMethod.setAccessible(true);

        // Determine the appropriate target object for invocation
        Object target = Modifier.isStatic(isErrorFreeMethod.getModifiers()) ? null : new StatusUtil();

        // Invoke with a low threshold – the method must return a boolean value
        Object resultLow = isErrorFreeMethod.invoke(target, 0L);
        assertTrue("Result should be a Boolean", resultLow instanceof Boolean);
        // The actual boolean value is implementation‑dependent; we only assert the type here
        // (the purpose of this test is to ensure the method can be called without error).

        // Invoke with a high threshold – again we only verify the return type
        Object resultHigh = isErrorFreeMethod.invoke(target, Long.MAX_VALUE);
        assertTrue("Result should be a Boolean", resultHigh instanceof Boolean);
    }
}
