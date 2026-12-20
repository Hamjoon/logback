package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultTimeBasedFileNamingAndTriggeringPolicy_toString_3_SBTest {

    @Test
    public void testToString() {
        // Arrange: create an instance of the policy (raw type is sufficient for toString)
        DefaultTimeBasedFileNamingAndTriggeringPolicy policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy();

        // Act: invoke the method under test
        String result = policy.toString();

        // Assert: verify that the string matches the expected constant
        assertEquals("c.q.l.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy", result);
    }
}
