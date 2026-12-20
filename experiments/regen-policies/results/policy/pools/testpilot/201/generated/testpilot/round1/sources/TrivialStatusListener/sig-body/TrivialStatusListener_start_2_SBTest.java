package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TrivialStatusListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link TrivialStatusListener#start()}.
 */
public class TrivialStatusListener_start_2_SBTest {

    @Test
    public void testStart() throws Exception {
        // Arrange: create a fresh listener instance
        TrivialStatusListener listener = new TrivialStatusListener();

        // Use reflection to access the internal 'start' flag
        Field startField = TrivialStatusListener.class.getDeclaredField("start");
        startField.setAccessible(true);

        // Pre‑condition: the flag should be false before start() is invoked
        boolean beforeStart = (boolean) startField.get(listener);
        assertFalse("The 'start' flag should be false before start()", beforeStart);

        // Act: invoke the method under test
        listener.start();

        // Post‑condition: the flag must now be true
        boolean afterStart = (boolean) startField.get(listener);
        assertTrue("The 'start' flag should be true after start()", afterStart);
    }
}
