package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Tests for {@link SimpleInvocationGate#isTooSoon(long)}.
 * The single test method checks the three distinct logical branches:
 * <ul>
 *   <li>currentTime == -1 → always false</li>
 *   <li>currentTime < atomicNext → true (invocation is too soon)</li>
 *   <li>currentTime >= atomicNext → false when the CAS succeeds (first thread wins)</li>
 * </ul>
 */
public class SimpleInvocationGate_isTooSoon_1_SBTest {

    @Test
    public void testIsTooSoon() throws Exception {
        // -----------------------------------------------------------------
        // Prepare a gate with a known increment (1 000 ms)
        // -----------------------------------------------------------------
        Duration increment = new Duration(1_000L); // 1 second
        SimpleInvocationGate gate = new SimpleInvocationGate(increment);

        // Access the private AtomicLong field 'atomicNext' via reflection
        Field atomicNextField = SimpleInvocationGate.class.getDeclaredField("atomicNext");
        atomicNextField.setAccessible(true);
        AtomicLong atomicNext = (AtomicLong) atomicNextField.get(gate);

        // -----------------------------------------------------------------
        // 1) currentTime == -1 must always return false
        // -----------------------------------------------------------------
        assertFalse("isTooSoon(-1) should be false", gate.isTooSoon(-1L));

        // -----------------------------------------------------------------
        // 2) currentTime < atomicNext → should be true (too soon)
        // -----------------------------------------------------------------
        atomicNext.set(5_000L);               // next allowed time = 5 000 ms
        long currentTimeBefore = 4_000L;      // 4 000 ms < 5 000 ms
        assertTrue("Invocation should be too soon when currentTime < atomicNext",
                gate.isTooSoon(currentTimeBefore));

        // -----------------------------------------------------------------
        // 3) currentTime >= atomicNext → should be false (first thread wins)
        //    and atomicNext must be advanced by the increment.
        // -----------------------------------------------------------------
        atomicNext.set(3_000L);               // next allowed time = 3 000 ms
        long currentTimeNow = 3_000L;         // exactly the threshold
        assertFalse("Invocation should NOT be too soon when currentTime >= atomicNext",
                gate.isTooSoon(currentTimeNow));

        // After a successful CAS, atomicNext should be currentTime + increment
        long expectedNext = currentTimeNow + increment.getMilliseconds(); // 4_000 ms
        assertEquals("atomicNext must be advanced by the increment after a successful call",
                expectedNext, atomicNext.get());
    }
}
