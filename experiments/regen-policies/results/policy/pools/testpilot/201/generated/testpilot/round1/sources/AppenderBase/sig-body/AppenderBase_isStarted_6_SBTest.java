package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AppenderBase_isStarted_6_SBTest {

    @Test
    public void testIsStarted() {
        // Create a concrete AppenderBase instance via anonymous subclass
        AppenderBase<Object> appender = new AppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No-op for testing
            }
        };

        // Initially the appender should not be started
        assertThat("Appender should be not started before start()", appender.isStarted(), is(false));

        // Start the appender and verify the state changes to started
        appender.start();
        assertThat("Appender should be started after start()", appender.isStarted(), is(true));

        // Stop the appender and verify the state reverts to not started
        appender.stop();
        assertThat("Appender should be not started after stop()", appender.isStarted(), is(false));
    }
}
