package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ConsoleAppender_isWithJansi_4_SBTest {

    @Test
    public void testIsWithJansi() {
        // Create a ConsoleAppender instance (raw type is sufficient for this test)
        ConsoleAppender appender = new ConsoleAppender();

        // By default the withJansi flag should be false
        assertThat(appender.isWithJansi(), Matchers.is(false));

        // Enable Jansi and verify the flag reflects the change
        appender.setWithJansi(true);
        assertThat(appender.isWithJansi(), Matchers.is(true));

        // Disable Jansi again and verify
        appender.setWithJansi(false);
        assertThat(appender.isWithJansi(), Matchers.is(false));
    }
}
