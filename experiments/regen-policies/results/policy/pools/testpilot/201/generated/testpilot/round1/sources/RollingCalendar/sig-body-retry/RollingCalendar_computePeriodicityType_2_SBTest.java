package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Tests {@link RollingCalendar#computePeriodicityType()} using reflection.
 * The generated signature for {@code RollingCalendar} only exposes its
 * constructors, so we cannot call the methods or refer to the inner
 * {@code PeriodicityType} enum directly.  Reflection allows us to invoke the
 * method and inspect the returned enum value by its name.
 */
public class RollingCalendar_computePeriodicityType_2_SBTest {

    @Test
    public void testComputePeriodicityType() throws Exception {
        // Obtain the class object for RollingCalendar
        Class<?> rcClass = RollingCalendar.class;

        // The only available public constructor takes a date‑pattern string
        Constructor<?> ctor = rcClass.getConstructor(String.class);

        // The method we want to test
        Method computeMethod = rcClass.getMethod("computePeriodicityType");

        // ------------------------------------------------------------
        // Scenario 1: a valid day‑level pattern should resolve to TOP_OF_DAY
        // ------------------------------------------------------------
        Object rcDay = ctor.newInstance("yyyy-MM-dd");          // create instance
        Object resultDay = computeMethod.invoke(rcDay);        // invoke method
        assertNotNull("Result should not be null for a valid pattern", resultDay);
        // The returned object is an enum; we compare its name
        assertEquals("TOP_OF_DAY", ((Enum<?>) resultDay).name());

        // ------------------------------------------------------------
        // Scenario 2: a null pattern should yield ERRONEOUS
        // ------------------------------------------------------------
        Object rcErr = ctor.newInstance((Object) null);         // null pattern
        Object resultErr = computeMethod.invoke(rcErr);
        assertNotNull("Result should not be null for a null pattern", resultErr);
        assertEquals("ERRONEOUS", ((Enum<?>) resultErr).name());
    }
}
