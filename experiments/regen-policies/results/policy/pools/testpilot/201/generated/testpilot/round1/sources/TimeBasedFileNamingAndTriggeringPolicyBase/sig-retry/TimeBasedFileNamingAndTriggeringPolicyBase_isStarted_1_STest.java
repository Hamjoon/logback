package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_isStarted_1_STest {

    @Test
    public void testIsStarted() {
        // Create a concrete TimeBasedRollingPolicy (which extends the abstract base class)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Minimal required configuration
        policy.setContext(new ContextBase());
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");

        // The policy needs a parent appender to obtain the raw file property.
        // A simple FileAppender is sufficient for the test.
        FileAppender<Object> parentAppender = new FileAppender<>();
        parentAppender.setContext(policy.getContext());
        parentAppender.setFile("test.log"); // rawFileProperty() will return this value
        parentAppender.start(); // parent must be started before being attached

        policy.setParent(parentAppender);

        // Before start the policy must report not started
        assertFalse("Policy should not be started before start()", policy.isStarted());

        // Start the policy – it should become started
        policy.start();
        assertTrue("Policy should be started after start()", policy.isStarted());

        // Stop the policy – it should report not started again
        policy.stop();
        assertFalse("Policy should not be started after stop()", policy.isStarted());
    }
}
