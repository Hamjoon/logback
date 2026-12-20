package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BlueCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;

public class BlueCompositeConverterTest {

    /**
     * The {@code BlueCompositeConverter} does not make use of the event object
     * when determining the colour code.  The protected method {@code getForegroundColorCode}
     * must therefore always return {@link ANSIConstants#BLUE_FG}, regardless of the
     * supplied event (including {@code null}).
     */
    @Test
    public void getForegroundColorCode_alwaysReturnsBlueConstant() {
        BlueCompositeConverter<Object> converter = new BlueCompositeConverter<>();

        // regular (non‑null) event
        String code1 = converter.getForegroundColorCode(new Object());
        assertEquals("The colour code must be the blue foreground constant",
                ANSIConstants.BLUE_FG, code1);

        // null event – the implementation must ignore the argument
        String code2 = converter.getForegroundColorCode(null);
        assertEquals("The colour code must still be the blue foreground constant when event is null",
                ANSIConstants.BLUE_FG, code2);
    }

    /**
     * The converter inherits the {@link LifeCycle} contract from {@link DynamicConverter}.
     * After a call to {@code start()} the converter must report {@code isStarted()==true},
     * and after {@code stop()} it must report {@code false}.
     */
    @Test
    public void lifecycle_startAndStopBehaveAsSpecified() {
        BlueCompositeConverter<Object> converter = new BlueCompositeConverter<>();

        // initially not started
        assertFalse("Converter should not be started before start() is invoked", converter.isStarted());

        // start and verify
        converter.start();
        assertTrue("Converter should be started after start() is invoked", converter.isStarted());

        // stop and verify
        converter.stop();
        assertFalse("Converter should not be started after stop() is invoked", converter.isStarted());
    }

    /**
     * When no child converter is attached, {@link CompositeConverter#convert(Object)}
     * must return {@code null}.  This is the default behaviour of the base class
     * and we verify that {@code BlueCompositeConverter} does not alter it.
     */
    @Test
    public void convert_withoutChild_returnsNull() {
        BlueCompositeConverter<Object> converter = new BlueCompositeConverter<>();

        // No child has been set – the contract is to return null
        assertNull("convert() should return null when no child converter is configured",
                converter.convert(new Object()));
    }

    /**
     * The {@code toString()} implementation of the base class should never return {@code null}
     * and must contain the simple class name of the concrete converter.  This sanity check
     * guards against accidental overrides that could break logging frameworks relying on it.
     */
    @Test
    public void toString_isNonNullAndContainsClassName() {
        BlueCompositeConverter<Object> converter = new BlueCompositeConverter<>();
        String description = converter.toString();

        assertNotNull("toString() must never return null", description);
        assertTrue("toString() should contain the concrete class name",
                description.contains(BlueCompositeConverter.class.getSimpleName()));
    }
}
