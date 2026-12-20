package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultTimeBasedFileNamingAndTriggeringPolicy_toString_3_SBTest {

    @Test
    public void testToString() {
        // Instantiate the policy (raw type is sufficient for this test)
        DefaultTimeBasedFileNamingAndTriggeringPolicy<?> policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        // Invoke the method under test
        String result = policy.toString();
        // Verify the exact string representation
        assertEquals("c.q.l.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy", result);
    }
}
