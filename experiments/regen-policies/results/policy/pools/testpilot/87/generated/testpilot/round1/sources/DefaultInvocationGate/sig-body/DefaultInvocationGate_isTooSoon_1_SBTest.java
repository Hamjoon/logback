package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DefaultInvocationGate;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.is;
import java.lang.reflect.Field;

/**
 * Tests for {@link DefaultInvocationGate#isTooSoon(long)}.
 * The test manipulates the internal state of {@code DefaultInvocationGate}
 * via reflection to exercise the different logical branches of the method.
 */
public class DefaultInvocationGate_isTooSoon_1_SBTest {

    /**
     * Verifies the three distinct behaviours of {@code isTooSoon}:
     * <ul>
     *   <li>When {@code maskMatch} is true the method returns {@code false}.</li>
     *   <li>When {@code maskMatch} is false and {@code currentTime} exceeds {@code upperLimitForNoMaskMatch}
     *       the method returns {@code false}.</li>
     *   <li>When {@code maskMatch} is false and {@code currentTime} does not exceed the upper limit
     *       the method returns {@code true}.</li>
     * </ul>
     */
    @Test
    public void testIsTooSoon() throws Exception {
        // -----------------------------------------------------------------
        // Scenario 1: maskMatch == true  → should return false
        // -----------------------------------------------------------------
        DefaultInvocationGate gateMaskMatch = new DefaultInvocationGate();
        setPrivateField(gateMaskMatch, "mask", 0);                     // any value & 0 == 0 → maskMatch true
        setPrivateField(gateMaskMatch, "invocationCounter", 0L);
        setPrivateField(gateMaskMatch, "lowerLimitForMaskMatch", 100L);
        // currentTime < lowerLimit forces increaseMask() but the return value is still false
        boolean resultMaskMatch = gateMaskMatch.isTooSoon(50L);
        assertThat("maskMatch true should yield false", resultMaskMatch, is(false));

        // -----------------------------------------------------------------
        // Scenario 2: maskMatch == false && currentTime > upperLimit → false
        // -----------------------------------------------------------------
        DefaultInvocationGate gateTooLate = new DefaultInvocationGate();
        setPrivateField(gateTooLate, "mask", 1);                       // mask = 1
        setPrivateField(gateTooLate, "invocationCounter", 0L);        // (0 & 1) != 1 → maskMatch false
        setPrivateField(gateTooLate, "upperLimitForNoMaskMatch", 100L);
        // currentTime > upperLimit forces decreaseMask() and returns false
        boolean resultTooLate = gateTooLate.isTooSoon(150L);
        assertThat("maskMatch false & time > upper limit should yield false", resultTooLate, is(false));

        // -----------------------------------------------------------------
        // Scenario 3: maskMatch == false && currentTime <= upperLimit → true
        // -----------------------------------------------------------------
        DefaultInvocationGate gateOk = new DefaultInvocationGate();
        setPrivateField(gateOk, "mask", 1);                           // mask = 1
        setPrivateField(gateOk, "invocationCounter", 0L);            // (0 & 1) != 1 → maskMatch false
        setPrivateField(gateOk, "upperLimitForNoMaskMatch", 100L);
        // currentTime within limit → method returns !maskMatch == true
        boolean resultOk = gateOk.isTooSoon(50L);
        assertThat("maskMatch false & time <= upper limit should yield true", resultOk, is(true));
    }

    /**
     * Utility to set a private field via reflection.
     *
     * @param target the object whose field should be modified
     * @param fieldName the name of the field
     * @param value the new value for the field
     * @throws Exception if reflection fails
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
