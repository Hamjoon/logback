package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.TimeBasedFileNamingAndTriggeringPolicyBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_getTimeBasedFileNamingAndTriggeringPolicy_5_STest {

    @Test
    public void testGetTimeBasedFileNamingAndTriggeringPolicy() {
        // Arrange – create a TimeBasedRollingPolicy and configure the minimal required properties
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(new ContextBase());

        // A valid file name pattern must contain a date token, otherwise start() will fail
        String pattern = "test-%d{yyyy-MM-dd}.log";
        policy.setFileNamePattern(pattern);

        // Act – start the policy (this creates the internal TimeBasedFileNamingAndTriggeringPolicy)
        policy.start();

        // Assert – the policy should be started
        assertTrue("TimeBasedRollingPolicy should be started", policy.isStarted());

        // Retrieve the internal TimeBasedFileNamingAndTriggeringPolicy
        TimeBasedFileNamingAndTriggeringPolicy<Object> namingPolicy = policy.getTimeBasedFileNamingAndTriggeringPolicy();

        // The naming policy must not be null
        assertNotNull("TimeBasedFileNamingAndTriggeringPolicy must not be null after start()", namingPolicy);

        // Cast to the concrete base class to access getFileNamePattern()
        assertTrue("Naming policy should be an instance of TimeBasedFileNamingAndTriggeringPolicyBase",
                namingPolicy instanceof TimeBasedFileNamingAndTriggeringPolicyBase);
        TimeBasedFileNamingAndTriggeringPolicyBase<Object> basePolicy =
                (TimeBasedFileNamingAndTriggeringPolicyBase<Object>) namingPolicy;

        // Its FileNamePattern should match the one we set
        FileNamePattern fnp = basePolicy.getFileNamePattern();
        assertNotNull("FileNamePattern inside naming policy must not be null", fnp);
        assertEquals("FileNamePattern should be the same as the one configured on the rolling policy",
                pattern, fnp.toString());

        // Clean up
        policy.stop();
        assertFalse("TimeBasedRollingPolicy should be stopped", policy.isStarted());
    }
}
