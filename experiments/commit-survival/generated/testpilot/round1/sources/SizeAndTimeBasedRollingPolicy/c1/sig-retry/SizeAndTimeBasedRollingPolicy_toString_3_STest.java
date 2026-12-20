package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link SizeAndTimeBasedRollingPolicy#toString()} implementation.
 */
public class SizeAndTimeBasedRollingPolicy_toString_3_STest {

    @Test
    public void testToString() {
        // Arrange – create and configure a SizeAndTimeBasedRollingPolicy instance
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();
        ContextBase context = new ContextBase();
        policy.setContext(context);

        // required configuration
        String pattern = "test-%d{yyyy-MM-dd}.%i.log";
        policy.setFileNamePattern(pattern);
        policy.setMaxFileSize(FileSize.valueOf("10MB"));
        policy.setTotalSizeCap(FileSize.valueOf("1GB"));

        // attach a triggering policy (the default for this rolling policy)
        SizeAndTimeBasedFNATP<Object> triggeringPolicy = new SizeAndTimeBasedFNATP<>();
        triggeringPolicy.setContext(context);
        policy.setTimeBasedFileNamingAndTriggeringPolicy(triggeringPolicy);

        // The rolling policy expects a parent FileAppender; provide a minimal one.
        FileAppender<Object> parentAppender = new FileAppender<>();
        parentAppender.setContext(context);
        parentAppender.setFile("dummy.log");   // any file name is fine for the test
        parentAppender.start();

        // link the parent to the policy
        policy.setParent(parentAppender);

        // start the policy so that internal state is initialised
        policy.start();

        // Act – obtain the string representation
        String description = policy.toString();

        // Assert – the description must contain the class name and the file name pattern
        assertThat(description, Matchers.allOf(
                Matchers.containsString("SizeAndTimeBasedRollingPolicy"),
                Matchers.containsString(pattern)
        ));
    }
}
