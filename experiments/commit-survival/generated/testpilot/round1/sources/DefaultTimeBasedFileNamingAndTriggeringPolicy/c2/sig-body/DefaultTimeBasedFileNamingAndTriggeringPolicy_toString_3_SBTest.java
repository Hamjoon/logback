package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class DefaultTimeBasedFileNamingAndTriggeringPolicy_toString_3_SBTest {

    @Test
    public void testToString() {
        // Instantiate the policy (raw type is sufficient for this test)
        DefaultTimeBasedFileNamingAndTriggeringPolicy policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy();

        // Verify that toString returns the expected constant string
        String expected = "c.q.l.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy";
        assertEquals(expected, policy.toString());

        // Also demonstrate Hamcrest style assertion for completeness
        assertThat(policy.toString(), Matchers.is(expected));
    }
}
