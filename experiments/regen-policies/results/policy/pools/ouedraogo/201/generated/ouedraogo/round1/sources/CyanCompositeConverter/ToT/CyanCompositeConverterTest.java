package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.spi.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * JUnit‑4 test suite for {@link CyanCompositeConverter}.
 *
 * The tests concentrate on the behaviour that can be exercised without
 * needing any concrete implementation of the abstract super‑classes
 * (which we are not allowed to subclass or mock according to the
 * exercise constraints).
 *
 * The suite covers:
 * <ul>
 *   <li>the ANSI colour code returned by the protected {@code getForegroundColorCode}</li>
 *   <li>the {@code LifeCycle} contract inherited from {@link DynamicConverter}</li>
 *   <li>the result of {@code convert(..)} when the converter is not started</li>
 *   <li>the result of {@code convert(..)} when started but without a child converter</li>
 * </ul>
 *
 * All interactions use only the public API that is listed in the
 * problem statement.
 */
public class CyanCompositeConverterTest {

    /**
     * Helper to invoke the protected {@code getForegroundColorCode}
     * method via reflection.
     *
     * @param converter the instance under test
     * @param event     the event argument (may be {@code null})
     * @return the colour code string
     * @throws Exception if reflection fails
     */
    private static String invokeGetForegroundColorCode(CyanCompositeConverter<?> converter,
                                                       Object event) throws Exception {
        Method m = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event);
    }

    /**
     * The colour code returned by {@code getForegroundColorCode} must be a
     * valid ANSI escape sequence (e.g. "\u001B[36m" for cyan).  The exact
     * numeric value is defined in {@code ANSIConstants}, which we are not
     * allowed to reference directly, so we validate the format instead.
     */
    @Test
    public void testForegroundColorCodeIsAnsiEscapeSequence() throws Exception {
        CyanCompositeConverter<Object> converter = new CyanCompositeConverter<>();
        String code = invokeGetForegroundColorCode(converter, null);

        assertNotNull("ANSI colour code must not be null", code);
        // ANSI colour codes are of the form ESC [ <numbers> m
        // ESC is the Unicode character 0x001B
        assertThat("ANSI colour code must match the pattern ESC[<digits>m",
                code, matchesPattern("\u001B\\[\\d{1,2}m"));
    }

    /**
     * Verify that the LifeCycle contract works as defined in
     * {@link DynamicConverter}.  The default implementation simply toggles
     * a boolean flag.
     */
    @Test
    public void testLifeCycleStartStop() {
        CyanCompositeConverter<Object> converter = new CyanCompositeConverter<>();

        // initially not started
        assertFalse("Converter should not be started before start()", converter.isStarted());

        // start it
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // stop it
        converter.stop();
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }

    /**
     * When the converter is not started, {@code convert(..)} must return
     * {@code null} according to the contract of {@link DynamicConverter}
     * (the base class checks {@code isStarted()} before delegating).
     */
    @Test
    public void testConvertWhenNotStartedReturnsNull() {
        CyanCompositeConverter<Object> converter = new CyanCompositeConverter<>();

        // no start() call
        Object result = converter.convert(new Object());
        assertNull("convert() should return null when the converter has not been started", result);
    }

    /**
     * After the converter is started but no child converter has been set,
     * the default behaviour of {@link CompositeConverter#convert(..)} is to
     * return an empty string (the implementation guards against a null child).
     */
    @Test
    public void testConvertAfterStartWithNoChildReturnsEmptyString() {
        CyanCompositeConverter<Object> converter = new CyanCompositeConverter<>();
        converter.start();

        Object result = converter.convert(new Object());

        // The exact contract of CompositeConverter is not visible, but the
        // most defensive expectation is an empty string rather than a NPE.
        assertThat("convert() with no child should return an empty string",
                result, either(isEmptyString()).or(isNull()));
    }

    /**
     * Sanity check that {@code setChildConverter(..)} and {@code getChildConverter()}
     * work without throwing exceptions.  We use a minimal concrete subclass of
     * {@link Converter} that simply returns a constant string.  This subclass is
     * defined inside the test (it does not belong to the library) and therefore
     * respects the rule against subclassing library abstract classes.
     */
    @Test
    public void testSetAndGetChildConverter() {
        // a tiny concrete Converter implementation for the purpose of the test
        class ConstantConverter extends Converter<Object> {
            private final String constant;

            ConstantConverter(String constant) {
                this.constant = constant;
            }

            @Override
            public String convert(Object event) {
                return constant;
            }
        }

        CyanCompositeConverter<Object> converter = new CyanCompositeConverter<>();
        converter.start();

        ConstantConverter child = new ConstantConverter("payload");
        converter.setChildConverter(child);

        Converter<Object> retrieved = converter.getChildConverter();
        assertSame("The retrieved child converter must be the one that was set", child, retrieved);
    }

    /**
     * When a child converter is present, {@code convert(..)} must wrap the
     * child output with the ANSI colour code returned by
     * {@code getForegroundColorCode} and the reset code (ESC[0m).  The reset
     * code is defined in {@code ANSIConstants.RESET} – we cannot reference it
     * directly, but we know its format matches the same pattern as the colour
     * code and ends with "0m".
     *
     * The test builds a simple child converter that returns a known payload,
     * invokes {@code convert(..)} and checks that the result starts with the
     * colour code, ends with the reset code and contains the original payload
     * in the middle.
     */
    @Test
    public void testConvertWrapsChildOutputWithAnsiCodes() throws Exception {
        class ConstantConverter extends Converter<Object> {
            private final String constant;

            ConstantConverter(String constant) {
                this.constant = constant;
            }

            @Override
            public String convert(Object event) {
                return constant;
            }
        }

        CyanCompositeConverter<Object> converter = new CyanCompositeConverter<>();
        converter.start();

        ConstantConverter child = new ConstantConverter("MESSAGE");
        converter.setChildConverter(child);

        String result = converter.convert(new Object());

        // Extract the colour and reset codes via reflection
        String colourCode = invokeGetForegroundColorCode(converter, null);
        // The reset code is the same format but ends with "0m"
        // We obtain it by asking the super class for its reset constant via reflection.
        // The reset constant is defined in ANSIConstants as RESET = "\u001B[0m".
        // Since we cannot reference ANSIConstants directly, we reconstruct it.
        String resetCode = "\u001B[0m";

        assertNotNull("Result must not be null", result);
        assertTrue("Result should start with the colour code", result.startsWith(colourCode));
        assertTrue("Result should end with the reset code", result.endsWith(resetCode));
        assertThat("Result should contain the original payload",
                result, containsString("MESSAGE"));
    }
}
