package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SizeAndTimeBasedRollingPolicy_start_1_STest {

    @Test
    public void testStart() throws Exception {
        // Arrange – create a rolling policy and configure the minimal required properties
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();
        policy.setContext(new ContextBase());

        // a valid file name pattern that contains a date token and an index token
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.%i.log");

        // set a max file size – the policy should propagate this to its triggering policy
        FileSize maxSize = FileSize.valueOf("10MB");
        policy.setMaxFileSize(maxSize);

        // Act – start the policy
        policy.start();

        // Assert – the policy must be started
        assertTrue("Policy should be started", policy.isStarted());

        // The internal triggering policy must have been created
        assertNotNull("TimeBasedFileNamingAndTriggeringPolicy should not be null",
                policy.getTimeBasedFileNamingAndTriggeringPolicy());

        // It must be an instance of SizeAndTimeBasedFileNamingAndTriggeringPolicy
        assertTrue("Triggering policy should be a SizeAndTimeBasedFileNamingAndTriggeringPolicy",
                policy.getTimeBasedFileNamingAndTriggeringPolicy()
                        instanceof SizeAndTimeBasedFileNamingAndTriggeringPolicy);

        // The max file size set on the rolling policy must be reflected in the triggering policy.
        // The triggering policy does not expose a public getter, so we obtain the value via reflection.
        @SuppressWarnings("unchecked")
        SizeAndTimeBasedFileNamingAndTriggeringPolicy<Object> triggeringPolicy =
                (SizeAndTimeBasedFileNamingAndTriggeringPolicy<Object>) policy.getTimeBasedFileNamingAndTriggeringPolicy();

        Field maxFileSizeField = triggeringPolicy.getClass()
                .getDeclaredField("maxFileSize");
        maxFileSizeField.setAccessible(true);
        FileSize propagatedSize = (FileSize) maxFileSizeField.get(triggeringPolicy);

        assertEquals("Max file size should be propagated to the triggering policy",
                maxSize, propagatedSize);
    }
}
