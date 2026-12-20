package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.Collections;

/**
 * JUnit‑4 test suite for {@link BlueCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API inherited from {@link CompositeConverter}.</li>
 *   <li>Correct foreground colour code returned by {@code getForegroundColorCode}.</li>
 *   <li>Normal conversion flow with a simple child converter.</li>
 *   <li>Edge‑case handling (null child, null event, child returning {@code null} or empty string).</li>
 * </ul>
 *
 * The test class deliberately avoids any mocking framework and builds concrete
 * {@link Converter} implementations inline, as required by the task description.
 */
public class BlueCompositeConverterTest {

    /** Helper child converter that returns a constant string. */
    private static class ConstantConverter extends Converter<Object> {
        private final String payload;

        ConstantConverter(String payload) {
            this.payload = payload;
        }

        @Override
        public String convert(Object event) {
            return payload;
        }
    }

    /** Helper child converter that returns {@code null}. */
    private static class NullReturningConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return null;
        }
    }

    /** Helper child converter that throws a RuntimeException (used to verify propagation). */
    private static class ExceptionThrowingConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            throw new IllegalStateException("forced exception");
        }
    }

    // -----------------------------------------------------------------------
    // 1. List of public methods (inherited) – no test code required, just documentation.
    // -----------------------------------------------------------------------
    // public String convert(E event)               – inherited from CompositeConverter
    // public Converter<E> getChildConverter()      – inherited from CompositeConverter
    // public void setChildConverter(Converter<E>)  – inherited from CompositeConverter
    // public String toString()                     – inherited from CompositeConverter

    // -----------------------------------------------------------------------
    // 2. Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testGetForegroundColorCode_returnsBlueConstant() throws Exception {
        BlueCompositeConverter<Object> converter = new BlueCompositeConverter<>();
        // The method is protected; use reflection to invoke it.
        java.lang.reflect.Method m = BlueCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        m.setAccessible(true);
        String colourCode = (String) m.invoke(converter, new Object());
        assertThat(colourCode, is(equalTo(ANSIConstants.BLUE_FG)));
    }

    @Test
    public void testConvert_wrapsChildOutputWithBlueAnsiCode() {
        BlueCompositeConverter<Object> converter = new BlueCompositeConverter<>();
        converter.setChildConverter(new ConstantConverter("payload"));

        String result = converter.convert(new Object());

        // Expected format: BLUE_FG + payload + (optional reset code)
        assertThat(result, startsWith(ANSIConstants.BLUE_FG));
        assertThat(result, containsString("payload"));
        // Most implementations append the reset code after the payload.
        // If ANSIConstants contains a reset constant, it should appear at the end.
        // We simply verify that the result is longer than the raw payload.
        assertThat(result.length(), greaterThan("payload".length()));
    }

    @Test
    public void testConvert_withEmptyStringPayload() {
        BlueCompositeConverter<Object> converter = new BlueCompositeConverter<>();
        converter.setChildConverter(new ConstantConverter(""));

        String result = converter.convert(new Object());

        assertThat(result, startsWith(ANSIConstants.BLUE_FG));
        // When payload is empty, the result should still contain the colour code.
        assertThat(result, is(equalTo(ANSIConstants.BLUE_FG)));
    }

    @Test
    public void testConvert_childReturnsNull() {
        BlueCompositeConverter<Object> converter = new BlueCompositeConverter<>();
        converter.setChildConverter(new NullReturningConverter());

        String result = converter.convert(new Object());

        // The contract of CompositeConverter is to treat a null child result as an empty string.
        // Hence we expect only the colour code (and possibly a reset code).
        assertThat(result, startsWith(ANSIConstants.BLUE_FG));
        // No "null" literal should appear.
        assertThat(result, not(containsString("null")));
    }

    // -----------------------------------------------------------------------
    // 3. Edge‑case & exception handling tests
    // -----------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testConvert_withoutChildConverter_throwsNPE() {
        BlueCompositeConverter<Object> converter = new BlueCompositeConverter<>();
        // No child converter is set – invoking convert should trigger NPE inside the base class.
        converter.convert(new Object());
    }

    @Test
    public void testConvert_withNullEvent_doesNotThrow() {
        BlueCompositeConverter<Object> converter = new BlueCompositeConverter<>();
        converter.setChildConverter(new ConstantConverter("nullEventPayload"));

        // Pass a null event; the child converter we supplied ignores the event argument.
        String result = converter.convert(null);

        assertThat(result, startsWith(ANSIConstants.BLUE_FG));
        assertThat(result, containsString("nullEventPayload"));
    }

    @Test
    public void testLifecycleMethods_areDelegatedToBaseImplementation() {
        BlueCompositeConverter<Object> converter = new BlueCompositeConverter<>();

        // The base class implements LifeCycle; we just verify that start/stop behave as expected.
        assertFalse(converter.isStarted());
        converter.start();
        assertTrue(converter.isStarted());
        converter.stop();
        assertFalse(converter.isStarted());
    }

    @Test
    public void testSetAndGetChildConverter_roundTrip() {
        BlueCompositeConverter<Object> converter = new BlueCompositeConverter<>();
        ConstantConverter child = new ConstantConverter("roundTrip");
        converter.setChildConverter(child);

        Converter<Object> retrieved = converter.getChildConverter();
        assertThat(retrieved, sameInstance(child));
    }

    @Test
    public void testToString_containsClassName() {
        BlueCompositeConverter<Object> converter = new BlueCompositeConverter<>();
        String s = converter.toString();
        assertThat(s, containsString(BlueCompositeConverter.class.getSimpleName()));
    }

    @Test
    public void testExceptionPropagationFromChildConverter() {
        BlueCompositeConverter<Object> converter = new BlueCompositeConverter<>();
        converter.setChildConverter(new ExceptionThrowingConverter());

        try {
            converter.convert(new Object());
            fail("Expected exception from child converter to propagate");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), is("forced exception"));
        }
    }

    // -----------------------------------------------------------------------
    // 4. Helper – verify that the converter correctly respects option lists (even though
    //    BlueCompositeConverter does not use them, the base class must not fail).
    // -----------------------------------------------------------------------
    @Test
    public void testOptionListDoesNotAffectConversion() {
        BlueCompositeConverter<Object> converter = new BlueCompositeConverter<>();
        converter.setChildConverter(new ConstantConverter("optPayload"));
        converter.setOptionList(Collections.singletonList("unusedOption"));

        String result = converter.convert(new Object());

        assertThat(result, startsWith(ANSIConstants.BLUE_FG));
        assertThat(result, containsString("optPayload"));
    }
}
