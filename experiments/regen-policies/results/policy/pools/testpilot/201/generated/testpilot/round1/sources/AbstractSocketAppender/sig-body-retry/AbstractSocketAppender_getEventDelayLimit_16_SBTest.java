package ch.qos.logback.core.net;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractSocketAppender#getEventDelayLimit()}.
 */
public class AbstractSocketAppender_getEventDelayLimit_16_SBTest {

    @Test
    public void testGetEventDelayLimit() {
        // Create a partial mock that calls real methods for the concrete logic.
        @SuppressWarnings("unchecked")
        AbstractSocketAppender<Object> appender = (AbstractSocketAppender<Object>) Mockito.mock(
                AbstractSocketAppender.class,
                Mockito.CALLS_REAL_METHODS);

        // The default value is expected to be null (the implementation does not initialise it).
        Duration defaultLimit = appender.getEventDelayLimit();
        assertNull("Default eventDelayLimit should be null", defaultLimit);

        // Set a custom Duration and verify the getter returns the exact same instance.
        Duration customLimit = Duration.buildByMilliseconds(1234);
        appender.setEventDelayLimit(customLimit);
        Duration retrieved = appender.getEventDelayLimit();

        // The getter should return the same object that was set.
        assertThat("Getter should return the Duration that was set", retrieved,
                Matchers.sameInstance(customLimit));
    }
}
