package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultTimeBasedFileNamingAndTriggeringPolicy_toString_3_SBTest {

    @Test
    public void testToString() {
        // The policy class is generic; we can use Object as the type argument.
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        String actual = policy.toString();
        String expected = "c.q.l.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy";
        assertEquals(expected, actual);
    }
}
