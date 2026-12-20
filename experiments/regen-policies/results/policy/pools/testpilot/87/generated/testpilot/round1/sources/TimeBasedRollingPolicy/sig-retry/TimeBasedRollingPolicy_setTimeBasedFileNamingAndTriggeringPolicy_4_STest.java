package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link TimeBasedRollingPolicy#setTimeBasedFileNamingAndTriggeringPolicy(TimeBasedFileNamingAndTriggeringPolicy)}.
 */
public class TimeBasedRollingPolicy_setTimeBasedFileNamingAndTriggeringPolicy_4_STest {

    @Test
    public void testSetTimeBasedFileNamingAndTriggeringPolicy() {
        // Arrange: create a rolling policy with a simple context
        TimeBasedRollingPolicy<Object> rollingPolicy = new TimeBasedRollingPolicy<>();
        rollingPolicy.setContext(new ContextBase());

        // Create a mock TimeBasedFileNamingAndTriggeringPolicy
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicy<Object> mockTrigger =
                (TimeBasedFileNamingAndTriggeringPolicy<Object>) Mockito.mock(TimeBasedFileNamingAndTriggeringPolicy.class);

        // Act: set the mock policy
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(mockTrigger);

        // Assert: the internal reference is the mock we supplied
        assertThat(rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy(), sameInstance(mockTrigger));

        // Verify that the mock received the expected callbacks
        Mockito.verify(mockTrigger, Mockito.times(1)).setContext(rollingPolicy.getContext());
        // setParent expects a RollingPolicy, so we cast the argument accordingly
        Mockito.verify(mockTrigger, Mockito.times(1)).setParent(Mockito.eq((RollingPolicy) rollingPolicy));

        // Act again: set a null policy – this should clear the reference without invoking callbacks
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(null);

        // Assert: the internal reference is now null
        assertNull(rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy());

        // No further interactions should have occurred on the mock after the null assignment
        Mockito.verifyNoMoreInteractions(mockTrigger);
    }
}
