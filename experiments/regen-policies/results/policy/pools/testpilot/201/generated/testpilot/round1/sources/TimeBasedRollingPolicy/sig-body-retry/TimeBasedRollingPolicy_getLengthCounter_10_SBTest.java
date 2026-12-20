package ch.qos.logback.core.rolling;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_getLengthCounter_10_SBTest {

    @Test
    public void testGetLengthCounter() throws Exception {
        // Create a real TimeBasedRollingPolicy instance (raw type to avoid generic hassles)
        TimeBasedRollingPolicy<?> policy = new TimeBasedRollingPolicy<>();

        // Load the LengthCounter class via reflection and create a mock instance
        Class<?> lengthCounterClass = Class.forName("ch.qos.logback.core.rolling.helper.LengthCounter");
        Object expectedCounter = Mockito.mock(lengthCounterClass);

        // Load the TimeBasedFileNamingAndTriggeringPolicy interface via reflection
        Class<?> namingPolicyInterface =
                Class.forName("ch.qos.logback.core.rolling.helper.TimeBasedFileNamingAndTriggeringPolicy");

        // Create a dynamic proxy that implements the naming policy and returns the mock LengthCounter
        Object mockNamingPolicy = Proxy.newProxyInstance(
                namingPolicyInterface.getClassLoader(),
                new Class[]{namingPolicyInterface},
                (proxy, method, args) -> {
                    if ("getLengthCounter".equals(method.getName())) {
                        return expectedCounter;
                    }
                    // For any other method, return default null / false / 0 as appropriate
                    return null;
                });

        // Inject the proxy into the TimeBasedRollingPolicy via reflection
        Field namingPolicyField = TimeBasedRollingPolicy.class
                .getDeclaredField("timeBasedFileNamingAndTriggeringPolicy");
        namingPolicyField.setAccessible(true);
        namingPolicyField.set(policy, mockNamingPolicy);

        // Invoke the method under test via reflection to avoid compile‑time dependency on LengthCounter
        Method getLengthCounterMethod = TimeBasedRollingPolicy.class.getMethod("getLengthCounter");
        Object actualCounter = getLengthCounterMethod.invoke(policy);

        // Verify that the returned LengthCounter is exactly the one supplied by the mock naming policy
        assertSame("TimeBasedRollingPolicy#getLengthCounter should delegate to the naming policy",
                expectedCounter, actualCounter);
    }
}
