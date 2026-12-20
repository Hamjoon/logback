package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AsyncAppenderBase#setMaxFlushTime(int)}.
 * The test creates a partial mock of the abstract {@code AsyncAppenderBase}
 * (using {@code CALLS_REAL_METHODS}) and verifies that the setter correctly
 * updates the internal {@code maxFlushTime} field, which is exposed via the
 * {@code getMaxFlushTime()} accessor.
 */
public class AsyncAppenderBase_setMaxFlushTime_12_SBTest {

    @Test
    public void testSetMaxFlushTime() {
        // Create a partial mock of the abstract class. Real methods will be used
        // for non‑abstract behaviour (including setMaxFlushTime / getMaxFlushTime).
        @SuppressWarnings("unchecked")
        AsyncAppenderBase<Object> appender = Mockito.mock(AsyncAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Stub the abstract methods so that the mock can be instantiated.
        // The actual implementation is irrelevant for this test.
        Mockito.doNothing().when(appender).append(Mockito.any());
        Mockito.doReturn(null).when(appender).buildEventDispatcher();

        // Verify the default value (as defined by AsyncAppenderBase) is 0.
        assertEquals("Default maxFlushTime should be 0", 0, appender.getMaxFlushTime());

        // Set a new flush time and verify that the getter reflects the change.
        int newFlushTime = 2500; // milliseconds
        appender.setMaxFlushTime(newFlushTime);
        assertEquals("maxFlushTime should be updated by setMaxFlushTime",
                newFlushTime, appender.getMaxFlushTime());

        // Also test that a different value (including a negative one) is stored
        // exactly as supplied – AsyncAppenderBase does not validate the range.
        int anotherValue = -1;
        appender.setMaxFlushTime(anotherValue);
        assertEquals("maxFlushTime should accept negative values as supplied",
                anotherValue, appender.getMaxFlushTime());
    }
}
