package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DefaultInvocationGate;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link DefaultInvocationGate#isTooSoon(long)}.
 * The test manipulates the internal state of {@code DefaultInvocationGate}
 * via reflection to cover the different execution paths of the method.
 */
public class DefaultInvocationGate_isTooSoon_1_SBTest {

    @Test
    public void testIsTooSoon() throws Exception {
        DefaultInvocationGate gate = new DefaultInvocationGate();

        // -----------------------------------------------------------------
        // 1) maskMatch == true  -> method should return false
        // -----------------------------------------------------------------
        setInt(gate, "mask", 0);                     // (x & 0) == 0  => always true
        setLong(gate, "lowerLimitForMaskMatch", Long.MAX_VALUE);
        setLong(gate, "upperLimitForNoMaskMatch", Long.MIN_VALUE);
        setInt(gate, "invocationCounter", 0);

        assertFalse("When maskMatch is true the gate must report NOT too soon",
                gate.isTooSoon(123L));

        // -----------------------------------------------------------------
        // 2) maskMatch == false and currentTime > upperLimitForNoMaskMatch
        //    -> method returns false (early exit)
        // -----------------------------------------------------------------
        setInt(gate, "mask", -1);                    // (x & -1) == -1 only when x == -1, never true here
        setLong(gate, "upperLimitForNoMaskMatch", 0L);
        setInt(gate, "invocationCounter", 0);

        assertFalse("When maskMatch is false and time exceeds upper limit, should return false",
                gate.isTooSoon(1L));                 // 1 > 0  => early false

        // -----------------------------------------------------------------
        // 3) maskMatch == false and currentTime <= upperLimitForNoMaskMatch
        //    -> method returns true
        // -----------------------------------------------------------------
        setInt(gate, "invocationCounter", 0);        // reset counter
        // keep mask = -1 and upperLimit = 0 from previous step
        assertTrue("When maskMatch is false and time does NOT exceed upper limit, should return true",
                gate.isTooSoon(0L));                 // 0 <= 0  => true
    }

    // -----------------------------------------------------------------
    // Reflection helpers
    // -----------------------------------------------------------------
    private static void setInt(Object target, String fieldName, int value) throws Exception {
        Field f = findField(target.getClass(), fieldName);
        f.setAccessible(true);
        f.setInt(target, value);
    }

    private static void setLong(Object target, String fieldName, long value) throws Exception {
        Field f = findField(target.getClass(), fieldName);
        f.setAccessible(true);
        f.setLong(target, value);
    }

    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> c = clazz;
        while (c != null) {
            try {
                return c.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                c = c.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }
}
