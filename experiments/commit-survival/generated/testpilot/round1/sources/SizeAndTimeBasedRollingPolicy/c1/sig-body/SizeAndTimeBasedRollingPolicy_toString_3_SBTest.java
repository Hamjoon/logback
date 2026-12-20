package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class SizeAndTimeBasedRollingPolicy_toString_3_SBTest {

    @Test
    public void testToString() {
        // instantiate the policy (raw type is sufficient for this test)
        SizeAndTimeBasedRollingPolicy policy = new SizeAndTimeBasedRollingPolicy();

        // invoke toString()
        String actual = policy.toString();

        // build the expected representation
        String expected = "c.q.l.core.rolling.SizeAndTimeBasedRollingPolicy@" + policy.hashCode();

        // verify that the string matches the expected format
        assertEquals(expected, actual);
    }
}
