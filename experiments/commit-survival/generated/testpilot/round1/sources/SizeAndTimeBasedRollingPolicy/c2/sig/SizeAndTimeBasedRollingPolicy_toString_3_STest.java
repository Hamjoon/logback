package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SizeAndTimeBasedRollingPolicy_toString_3_STest {

    @Test
    public void testToString() {
        // Create a mock Context required by the rolling policy
        Context mockContext = Mockito.mock(Context.class);

        // Instantiate the policy and configure it
        SizeAndTimeBasedRollingPolicy policy = new SizeAndTimeBasedRollingPolicy();
        policy.setContext(mockContext);
        policy.setFileNamePattern("mylog-%d{yyyy-MM-dd}.%i.log");
        policy.setMaxFileSize(FileSize.valueOf("5MB"));
        policy.setMaxHistory(7);
        policy.setTotalSizeCap(FileSize.valueOf("100MB"));

        // Start the policy so that internal state is initialised
        policy.start();

        // Obtain the string representation
        String description = policy.toString();

        // Verify that the description contains the class name and the configured pattern
        assertThat(description, Matchers.allOf(
                Matchers.containsString("SizeAndTimeBasedRollingPolicy"),
                Matchers.containsString("mylog-%d{yyyy-MM-dd}.%i.log")
        ));

        // Ensure that the description does not contain a literal "null"
        assertFalse("toString() should not contain 'null'", description.contains("null"));
    }
}
