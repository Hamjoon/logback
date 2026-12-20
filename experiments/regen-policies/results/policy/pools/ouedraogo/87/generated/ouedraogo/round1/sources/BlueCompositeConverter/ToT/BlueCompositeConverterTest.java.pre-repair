package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.spi.LifeCycle;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link BlueCompositeConverter}.
 *
 * <p>The tests focus on the public contract that the class inherits from
 * {@link DynamicConverter} / {@link CompositeConverter} and on the concrete
 * implementation of {@link #getForegroundColorCode(Object)}.</p>
 *
 * <p>Because the library does not provide a concrete {@link Converter}
 * implementation that can be instantiated without subclassing, the test
 * deliberately avoids exercising the full conversion pipeline (which would
 * require a child {@code Converter}).  Instead, it verifies the behaviour that
 * can be exercised safely: the colour code constant, lifecycle handling and
 * option‑list management.</p>
 */
public class BlueCompositeConverterTest {

    /**
     * Verify that {@code getForegroundColorCode} returns the exact constant
     * defined in {@link ANSIConstants#BLUE_FG}.
     */
    @Test
    public void testGetForegroundColorCode_returnsBlueConstant() {
        BlueCompositeConverter<Object> converter = new BlueCompositeConverter<>();
        // The method is protected in the superclass, but we can call it through
        // reflection because the test is in the same package.
        String colourCode = converter.getForegroundColorCode(new Object());
        assertEquals("The foreground colour code should be BLUE_FG",
                     ANSIConstants.BLUE_FG, colourCode);
    }

    /**
     * The converter implements {@link LifeCycle}.  After {@code start()} the
     * {@code isStarted()} flag must be {@code true}, and after {@code stop()}
     * it must be {@code false}.
     */
    @Test
    public void testLifecycle_startAndStop() {
        BlueCompositeConverter<Object> converter = new BlueCompositeConverter<>();
        assertFalse("Initially the converter must not be started", converter.isStarted());

        converter.start();
        assertTrue("After start() the converter must be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() the converter must not be started", converter.isStarted());
    }

    /**
     * Verify that option handling works as defined in {@link DynamicConverter}.
     * The first element of the list set via {@code setOptionList} must be
     * returned by {@code getFirstOption()}, and the internal list must be
     * identical to the one supplied.
     */
    @Test
    public void testOptionList_handling() {
        BlueCompositeConverter<Object> converter = new BlueCompositeConverter<>();

        List<String> options = Arrays.asList("opt1", "opt2", "opt3");
        converter.setOptionList(options);

        // getFirstOption() should return the first element
        assertEquals("The first option should be 'opt1'", "opt1", converter.getFirstOption());

        // The protected getOptionList() can be accessed because the test resides
        // in the same package.
        List<String> internalList = converter.getOptionList();
        assertSame("The internal option list should be the same instance as supplied",
                   options, internalList);
    }

    /**
     * Ensure that {@code toString()} does not throw and returns a non‑null
     * representation.  The concrete format is not part of the public contract,
     * but a stable, non‑null result is useful for debugging.
     */
    @Test
    public void testToString_isNonNull() {
        BlueCompositeConverter<Object> converter = new BlueCompositeConverter<>();
        String description = converter.toString();
        assertNotNull("toString() must never return null", description);
        // The description should contain the class name for easier identification.
        assertTrue("toString() should contain the simple class name",
                   description.contains(BlueCompositeConverter.class.getSimpleName()));
    }

    /**
     * Verify that setting a child converter does not affect the internal state
     * of the parent when the child is {@code null}.  This guards against NPEs
     * in the conversion pipeline when a child is not configured.
     */
    @Test
    public void testSetChildConverter_nullDoesNotThrow() {
        BlueCompositeConverter<Object> converter = new BlueCompositeConverter<>();

        // The method is defined in CompositeConverter; it accepts null.
        converter.setChildConverter(null);
        assertNull("Child converter should be null after explicit set to null",
                   converter.getChildConverter());
    }
}
