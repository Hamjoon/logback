package ch.qos.logback.core.util;

import ch.qos.logback.core.util.SimpleInvocationGate;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Tests for {@link SimpleInvocationGate#isTooSoon(long)}.
 */
public class SimpleInvocationGate_isTooSoon_1_SBTest {

    @Test
    public void testIsTooSoon() throws Exception {
        // -----------------------------------------------------------------
        // 1. Special case: currentTime == -1  →  must return false
        // -----------------------------------------------------------------
        SimpleInvocationGate gate = new SimpleInvocationGate(new Duration(1000));
        assertFalse("isTooSoon(-1) should be false", gate.isTooSoon(-1L));

        // -----------------------------------------------------------------
        // 2. Normal flow with the real AtomicLong inside the gate
        // -----------------------------------------------------------------
        // First invocation (currentTime == 0) – atomicNext is 0, compareAndSet succeeds
        assertFalse("First call at time 0 should not be too soon", gate.isTooSoon(0L));

        // After the first call atomicNext = 1000 (increment = 1000 ms)
        // A call with a time smaller than the next allowed time must be true
        assertTrue("Call at 500 ms (before next) should be too soon", gate.isTooSoon(500L));

        // When the time reaches or exceeds the stored next value, compareAndSet succeeds again
        assertFalse("Call at 1000 ms (exact next) should not be too soon", gate.isTooSoon(1000L));

        // -----------------------------------------------------------------
        // 3. Simulate a compareAndSet failure (another thread wins the race)
        // -----------------------------------------------------------------
        SimpleInvocationGate gateWithMock = new SimpleInvocationGate(new Duration(1000));

        // Create a mock AtomicLong that pretends the CAS fails
        AtomicLong mockAtomic = Mockito.mock(AtomicLong.class);
        Mockito.when(mockAtomic.get()).thenReturn(0L);                     // localNext = 0
        Mockito.when(mockAtomic.compareAndSet(0L, 1000L)).thenReturn(false); // CAS fails

        // Inject the mock into the gate via reflection
        Field atomicField = SimpleInvocationGate.class.getDeclaredField("atomicNext");
        atomicField.setAccessible(true);
        atomicField.set(gateWithMock, mockAtomic);

        // Because the CAS failed, isTooSoon must return true
        assertTrue("When compareAndSet fails, method should report too soon", gateWithMock.isTooSoon(0L));
    }
}
