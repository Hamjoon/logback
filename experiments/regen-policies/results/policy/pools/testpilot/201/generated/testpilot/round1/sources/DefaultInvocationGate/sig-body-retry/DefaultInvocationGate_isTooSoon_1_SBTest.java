package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DefaultInvocationGate;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link DefaultInvocationGate#isTooSoon(long)}.
 * The test manipulates the internal state of {@code DefaultInvocationGate}
 * via reflection to exercise the different branches of the method.
 */
public class DefaultInvocationGate_isTooSoon_1_SBTest {

    @Test
    public void testIsTooSoon() throws Exception {
        // -----------------------------------------------------------------
        // 1️⃣  maskMatch == true  &&  currentTime < lowerLimitForMaskMatch
        // -----------------------------------------------------------------
        DefaultInvocationGate gate = new DefaultInvocationGate();

        // force maskMatch to be always true (mask == 0)
        setPrivateField(gate, "mask", 0L);
        // set a lower limit that the supplied time will be below
        setPrivateField(gate, "lowerLimitForMaskMatch", 1_000L);
        // make the upper limit irrelevant for this branch
        setPrivateField(gate, "upperLimitForNoMaskMatch", Long.MAX_VALUE);
        // reset the counter
        setPrivateField(gate, "invocationCounter", 0L);

        // invoke – should return false because maskMatch is true
        boolean resultMaskTrue = gate.isTooSoon(500L);
        assertFalse("When maskMatch is true the method must return false", resultMaskTrue);

        // after a mask‑match the gate must have increased its mask
        int maskAfterIncrease = ((Number) getPrivateField(gate, "mask")).intValue();
        assertNotEquals("Mask should have been increased after a mask‑match", 0, maskAfterIncrease);

        // -----------------------------------------------------------------
        // 2️⃣  maskMatch == false && currentTime > upperLimitForNoMaskMatch
        // -----------------------------------------------------------------
        // re‑configure the same instance for the second scenario
        setPrivateField(gate, "mask", 0x3L);                     // binary 11 → maskMatch only when low 2 bits are 11
        setPrivateField(gate, "upperLimitForNoMaskMatch", 1_000L);
        setPrivateField(gate, "lowerLimitForMaskMatch", 0L);
        setPrivateField(gate, "invocationCounter", 0L);       // (0 & 3) == 3 → false → maskMatch == false

        // invoke with a time that exceeds the upper limit
        boolean resultTooLate = gate.isTooSoon(2_000L);
        assertFalse("When maskMatch is false and time exceeds the upper limit the method must return false",
                resultTooLate);

        // after the branch the mask must have been decreased
        int maskAfterDecrease = ((Number) getPrivateField(gate, "mask")).intValue();
        assertTrue("Mask should have been decreased after the no‑mask‑match branch",
                maskAfterDecrease < 0x3);

        // -----------------------------------------------------------------
        // 3️⃣  maskMatch == false && currentTime <= upperLimitForNoMaskMatch
        // -----------------------------------------------------------------
        // reset to a known state where maskMatch will be false
        setPrivateField(gate, "mask", 0x3L);
        setPrivateField(gate, "upperLimitForNoMaskMatch", 1_000L);
        setPrivateField(gate, "lowerLimitForMaskMatch", 0L);
        setPrivateField(gate, "invocationCounter", 0L); // (0 & 3) == 3 → false

        // invoke with a time that does NOT exceed the upper limit
        boolean resultMaskFalse = gate.isTooSoon(500L);
        // maskMatch is false, so the method should return true (!maskMatch)
        assertTrue("When maskMatch is false and time does not exceed the upper limit the method must return true",
                resultMaskFalse);
    }

    // -----------------------------------------------------------------
    // Helper methods to read/write private fields via reflection
    // -----------------------------------------------------------------
    private static void setPrivateField(Object target, String name, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        // handle primitive types automatically
        if (f.getType().isPrimitive()) {
            if (value instanceof Number) {
                Number n = (Number) value;
                if (f.getType() == int.class) {
                    f.setInt(target, n.intValue());
                } else if (f.getType() == long.class) {
                    f.setLong(target, n.longValue());
                } else if (f.getType() == short.class) {
                    f.setShort(target, n.shortValue());
                } else if (f.getType() == byte.class) {
                    f.setByte(target, n.byteValue());
                } else if (f.getType() == boolean.class) {
                    f.setBoolean(target, (Boolean) value);
                } else if (f.getType() == char.class) {
                    f.setChar(target, (Character) value);
                } else {
                    f.set(target, value);
                }
            } else {
                f.set(target, value);
            }
        } else {
            f.set(target, value);
        }
    }

    private static Object getPrivateField(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }
}
