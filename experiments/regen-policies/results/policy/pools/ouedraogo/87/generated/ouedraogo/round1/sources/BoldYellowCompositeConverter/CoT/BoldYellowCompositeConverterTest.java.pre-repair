package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BoldYellowCompositeConverterTest {

    /**
     * Helper converter that returns a fixed string when {@code convert} is called.
     */
    private static class FixedStringConverter extends Converter<Object> {
        private final String value;

        FixedStringConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(Object event) {
            return value;
        }
    }

    /**
     * 1. List of public methods inherited by {@link BoldYellowCompositeConverter}.
     *
     * <pre>
     *   String convert(E event)                 // from CompositeConverter
     *   Converter<E> getChildConverter()        // from CompositeConverter
     *   void setChildConverter(Converter<E>)    // from CompositeConverter
     *   String toString()                       // from CompositeConverter
     *   void start()                            // from DynamicConverter / LifeCycle
     *   void stop()                             // from DynamicConverter / LifeCycle
     *   boolean isStarted()                    // from DynamicConverter / LifeCycle
     *   void setOptionList(List<String>)        // from DynamicConverter
     *   List<String> getOptionList()            // from DynamicConverter (protected)
     *   String getFirstOption()                 // from DynamicConverter
     *   void setContext(Context)                // from ContextAware
     *   Context getContext()                    // from ContextAware
     *   void addStatus(Status)                  // from ContextAware
     *   void addInfo(String)                    // from ContextAware
     *   void addInfo(String, Throwable)         // from ContextAware
     *   void addWarn(String)                    // from ContextAware
     *   void addWarn(String, Throwable)         // from ContextAware
     *   void addError(String)                   // from ContextAware
     *   void addError(String, Throwable)        // from ContextAware
     * </pre>
     *
     * The only method that {@code BoldYellowCompositeConverter} overrides is
     * {@code protected String getForegroundColorCode(E event)}.
     */

    /**
     * Verify that {@code getForegroundColorCode} always returns the ANSI sequence for
     * bold yellow, regardless of the event argument (including {@code null}).
     */
    @Test
    public void testGetForegroundColorCodeReturnsBoldYellow() throws Exception {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();

        // Use reflection because the method is protected.
        java.lang.reflect.Method method = BoldYellowCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);

        // Test with a regular event object
        String result = (String) method.invoke(converter, new Object());
        assertEquals(ANSIConstants.BOLD + ANSIConstants.YELLOW_FG, result);

        // Test with {@code null}
        String nullResult = (String) method.invoke(converter, (Object) null);
        assertEquals(ANSIConstants.BOLD + ANSIConstants.YELLOW_FG, nullResult);
    }

    /**
     * The composite converter should wrap the output of its child converter with the
     * ANSI colour code returned by {@code getForegroundColorCode}.
     */
    @Test
    public void testConvertWrapsChildOutput() {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();

        // Child that returns a known string
        FixedStringConverter child = new FixedStringConverter("payload");
        converter.setChildConverter(child);

        String result = converter.convert(new Object());

        // The result must start with the colour code and contain the child's payload.
        assertThat(result, startsWith(ANSIConstants.BOLD + ANSIConstants.YELLOW_FG));
        assertThat(result, containsString("payload"));
    }

    /**
     * Edge case: when no child converter is set, {@code convert} should return {@code null}
     * (the behaviour defined in {@link CompositeConverter} for a missing child).
     */
    @Test
    public void testConvertWithNoChildReturnsNull() {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();

        // No child is set
        assertNull("convert should return null when child converter is not set", converter.convert(new Object()));
    }

    /**
     * Edge case: child converter returns {@code null}. The composite should also return {@code null}
     * (it cannot wrap a {@code null} payload).
     */
    @Test
    public void testConvertWhenChildReturnsNull() {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();

        FixedStringConverter nullReturningChild = new FixedStringConverter(null);
        converter.setChildConverter(nullReturningChild);

        assertNull("convert should return null when child converter returns null", converter.convert(new Object()));
    }

    /**
     * Verify that {@code setChildConverter(null)} does not throw an exception and that
     * subsequent calls to {@code convert} behave as if no child were present.
     */
    @Test
    public void testSetChildConverterWithNull() {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();

        // Setting a null child should be a no‑op, not an exception.
        converter.setChildConverter(null);

        // Behaviour after setting null: convert returns null.
        assertNull(converter.convert(new Object()));
    }

    /**
     * Verify lifecycle methods do not interfere with colour code generation.
     * The converter should be usable before and after {@code start}/{@code stop}.
     */
    @Test
    public void testLifecycleDoesNotAffectConversion() {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();
        converter.setChildConverter(new FixedStringConverter("msg"));

        // Before start
        String beforeStart = converter.convert(new Object());
        assertThat(beforeStart, startsWith(ANSIConstants.BOLD + ANSIConstants.YELLOW_FG));

        // After start
        converter.start();
        assertTrue("converter should report started", converter.isStarted());
        String afterStart = converter.convert(new Object());
        assertThat(afterStart, startsWith(ANSIConstants.BOLD + ANSIConstants.YELLOW_FG));

        // After stop
        converter.stop();
        assertFalse("converter should report stopped", converter.isStarted());
        String afterStop = converter.convert(new Object());
        assertThat(afterStop, startsWith(ANSIConstants.BOLD + ANSIConstants.YELLOW_FG));
    }
}
