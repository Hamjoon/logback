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
 * Tests for {@link AbstractSocketAppender#getReconnectionDelay()}.
 */
public class AbstractSocketAppender_getReconnectionDelay_12_SDTest {

    @Test
    public void testGetReconnectionDelay() {
        // Create a real‑method mock of the abstract class so that we can call the
        // concrete getter/setter without having to implement all abstract members.
        AbstractSocketAppender<Object> appender = Mockito.mock(
                AbstractSocketAppender.class,
                Mockito.CALLS_REAL_METHODS);

        // Verify the default is non‑null (the implementation supplies a default value).
        Duration defaultDelay = appender.getReconnectionDelay();
        assertNotNull("Default reconnectionDelay should not be null", defaultDelay);

        // Set a custom reconnection delay and verify the getter returns the same instance.
        Duration customDelay = Duration.buildDuration("5 seconds");
        appender.setReconnectionDelay(customDelay);
        Duration retrievedDelay = appender.getReconnectionDelay();

        // The getter should return exactly the Duration we set.
        assertSame("Getter should return the Duration that was set", customDelay, retrievedDelay);
    }
}
