package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy;
import ch.qos.logback.core.rolling.SizeAndTimeBasedFNATP;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the {@code toString()} implementation of {@link SizeAndTimeBasedRollingPolicy}.
 */
public class SizeAndTimeBasedRollingPolicy_toString_3_SBTest {

    @Test
    public void testToString() {
        // Create a policy instance (raw type is sufficient for this test)
        SizeAndTimeBasedRollingPolicy<?> policy = new SizeAndTimeBasedRollingPolicy<>();

        // Compute the expected string according to the implementation
        String expected = "c.q.l.core.rolling.SizeAndTimeBasedRollingPolicy@" + policy.hashCode();

        // Verify that toString returns the expected representation
        assertEquals("toString() should return class short name with hash code", expected, policy.toString());
    }
}
