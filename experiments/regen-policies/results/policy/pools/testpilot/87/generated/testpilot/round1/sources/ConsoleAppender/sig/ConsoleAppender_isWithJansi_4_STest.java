package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ConsoleAppender#isWithJansi()}.
 */
public class ConsoleAppender_isWithJansi_4_STest {

    @Test
    public void testIsWithJansi() {
        // Create a fresh ConsoleAppender instance.
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // By default the flag should be false.
        assertThat("Default withJansi should be false", appender.isWithJansi(), Matchers.is(false));

        // Explicitly enable Jansi support.
        appender.setWithJansi(true);
        assertThat("withJansi should be true after setter", appender.isWithJansi(), Matchers.is(true));

        // Disable it again.
        appender.setWithJansi(false);
        assertThat("withJansi should be false after resetting", appender.isWithJansi(), Matchers.is(false));
    }
}
