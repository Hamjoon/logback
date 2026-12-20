package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.color.YellowCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link YellowCompositeConverter}.
 *
 * <p>The class under test does not declare any public methods itself;
 * it inherits the public API from {@link CompositeConverter}.
 * The tests therefore focus on the concrete behaviour that
 * {@link YellowCompositeConverter} adds – namely the colour‑code
 * supplied by {@code getForegroundColorCode} – and on the life‑cycle
 * methods that it inherits from {@link DynamicConverter}.</p>
 *
 * <p>All tests use only the public or protected members that are part
 * of the supplied API.  No mocking or subclassing of library abstract
 * classes is performed, in accordance with the constraints.</p>
 */
public class YellowCompositeConverterTest {

    /**
     * Verify that the LifeCycle methods work as specified by the
     * {@link DynamicConverter} base class – the component should be
     * reported as started after {@code start()} and not started after
     * {@code stop()}.
     */
    @Test
    public void testLifeCycleStartStop() {
        YellowCompositeConverter<String> converter = new YellowCompositeConverter<>();

        // initially not started
        assertFalse("Converter should not be started initially", converter.isStarted());

        // start and verify state
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // stop and verify state
        converter.stop();
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }

    /**
     * The protected {@code getForegroundColorCode} method must always
     * return the ANSI yellow foreground constant, irrespective of the
     * supplied event (including {@code null}).
     *
     * <p>Because the method is protected we use reflection to invoke it.
     * This also verifies that the method is accessible to subclasses
     * (the normal usage scenario).</p>
     */
    @Test
    public void testGetForegroundColorCodeWithNonNullEvent() throws Exception {
        YellowCompositeConverter<String> converter = new YellowCompositeConverter<>();

        // Obtain the protected method via reflection
        Method method = YellowCompositeConverter.class.getDeclaredMethod(
                "getForegroundColorCode", Object.class);
        method.setAccessible(true);

        // Invoke with a non‑null event
        String result = (String) method.invoke(converter, "any event");

        assertEquals("Foreground colour code must be the ANSI yellow constant",
                ANSIConstants.YELLOW_FG, result);
    }

    /**
     * The same method must also behave correctly when the event argument
     * is {@code null}.  The contract of the concrete implementation does
     * not depend on the event, so a {@code null} value must be accepted
     * without throwing an exception and must still return the yellow code.
     */
    @Test
    public void testGetForegroundColorCodeWithNullEvent() throws Exception {
        YellowCompositeConverter<String> converter = new YellowCompositeConverter<>();

        Method method = YellowCompositeConverter.class.getDeclaredMethod(
                "getForegroundColorCode", Object.class);
        method.setAccessible(true);

        // Invoke with a null event – should not throw and return the constant
        String result = (String) method.invoke(converter, new Object[] { null });

        assertEquals("Even with null event the colour code must be the ANSI yellow constant",
                ANSIConstants.YELLOW_FG, result);
    }

    /**
     * Basic sanity check that {@code toString()} does not return {@code null}.
     * The concrete implementation inherits this method from {@link CompositeConverter},
     * but it should never be {@code null} for a properly instantiated object.
     */
    @Test
    public void testToStringNotNull() {
        YellowCompositeConverter<String> converter = new YellowCompositeConverter<>();
        assertNotNull("toString() should never return null", converter.toString());
    }
}
