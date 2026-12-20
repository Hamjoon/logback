package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.CloseUtil;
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

        // Verify the default value is non‑null (the implementation supplies a default Duration).
        Duration defaultLimit = appender.getEventDelayLimit();
        assertNotNull("Default eventDelayLimit should not be null", defaultLimit);

        // Set a custom Duration and verify the getter returns the exact same instance.
        Duration customLimit = Duration.buildByMilliseconds(1234);
        appender.setEventDelayLimit(customLimit);
        Duration retrieved = appender.getEventDelayLimit();

        // The getter should return the same object that was set.
        assertThat("Getter should return the Duration that was set", retrieved,
                Matchers.sameInstance(customLimit));
    }
}
