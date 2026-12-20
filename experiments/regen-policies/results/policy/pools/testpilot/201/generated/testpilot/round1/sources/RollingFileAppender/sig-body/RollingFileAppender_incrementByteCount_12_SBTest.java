package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.LengthCounter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class RollingFileAppender_incrementByteCount_12_SBTest {

    @Test
    public void testIncrementByteCount() {
        // ---------- Scenario 1: lengthCounter is null ----------
        RollingFileAppender<Object> appenderWithNullCounter = new RollingFileAppender<Object>() {
            @Override
            protected LengthCounter getLengthCounter() {
                return null; // simulate no LengthCounter
            }
        };
        // Should not throw any exception
        appenderWithNullCounter.incrementByteCount(10L);

        // ---------- Scenario 2: increment > 0 ----------
        LengthCounter mockCounter = mock(LengthCounter.class);
        RollingFileAppender<Object> appenderWithCounter = new RollingFileAppender<Object>() {
            @Override
            protected LengthCounter getLengthCounter() {
                return mockCounter;
            }
        };
        appenderWithCounter.incrementByteCount(123L);
        // verify that add was called exactly once with the given increment
        verify(mockCounter, times(1)).add(123L);

        // ---------- Scenario 3: increment <= 0 ----------
        // reset mock to clear previous interactions
        reset(mockCounter);
        appenderWithCounter.incrementByteCount(0L);
        appenderWithCounter.incrementByteCount(-5L);
        // verify that add was never called for non‑positive increments
        verify(mockCounter, never()).add(anyLong());
    }
}
