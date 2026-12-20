package ch.qos.logback.core.rolling;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.lang.reflect.Field;

/**
 * Tests the {@link RollingFileAppender#incrementByteCount(long)} method.
 *
 * The original test tried to override a non‑existent {@code getLengthCounter()}
 * method and imported {@code LengthCounter}, which is package‑private.
 * This fixed version accesses the private {@code lengthCounter} field via
 * reflection and uses a Mockito mock of the package‑private {@code LengthCounter}
 * class (allowed because the test resides in the same package).
 */
public class RollingFileAppender_incrementByteCount_12_SBTest {

    private static final String LENGTH_COUNTER_FIELD = "lengthCounter";

    /** Helper to inject a {@code LengthCounter} (or {@code null}) into the appender. */
    private void setLengthCounter(RollingFileAppender<?> appender,
                                  LengthCounter counter) throws Exception {
        Field f = RollingFileAppender.class.getDeclaredField(LENGTH_COUNTER_FIELD);
        f.setAccessible(true);
        f.set(appender, counter);
    }

    @Test
    public void testIncrementByteCount() throws Exception {
        // ---------- Scenario 1: lengthCounter is null ----------
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        setLengthCounter(appender, null);               // simulate no LengthCounter
        // Should not throw any exception
        appender.incrementByteCount(10L);

        // ---------- Scenario 2: increment > 0 ----------
        LengthCounter mockCounter = mock(LengthCounter.class);
        setLengthCounter(appender, mockCounter);
        appender.incrementByteCount(123L);
        // verify that add was called exactly once with the given increment
        verify(mockCounter, times(1)).add(123L);

        // ---------- Scenario 3: increment <= 0 ----------
        // reset mock to clear previous interactions
        reset(mockCounter);
        // (counter is already set, no need to set again)
        appender.incrementByteCount(0L);
        appender.incrementByteCount(-5L);
        // verify that add was never called for non‑positive increments
        verify(mockCounter, never()).add(anyLong());
    }
}
