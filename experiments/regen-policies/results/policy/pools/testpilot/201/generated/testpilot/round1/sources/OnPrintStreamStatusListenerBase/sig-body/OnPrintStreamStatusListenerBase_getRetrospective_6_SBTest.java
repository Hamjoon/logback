package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link OnPrintStreamStatusListenerBase#getRetrospective()}.
 */
public class OnPrintStreamStatusListenerBase_getRetrospective_6_SBTest {

    @Test
    public void testGetRetrospective() throws Exception {
        // Create a minimal concrete instance of the abstract base class.
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return false; }
        };

        // 1. Verify the default retrospective threshold (should be 0L).
        assertEquals("Default retrospective threshold should be 0", 0L, listener.getRetrospective());

        // 2. Change the retrospective threshold via reflection (the field is protected).
        long newThreshold = 12_345L;
        Field field = OnPrintStreamStatusListenerBase.class
                .getDeclaredField("retrospectiveThresold");
        field.setAccessible(true);
        field.setLong(listener, newThreshold);

        // 3. Verify that getRetrospective returns the newly set value.
        assertEquals("Retrospective threshold should reflect the updated value",
                newThreshold, listener.getRetrospective());
    }
}
