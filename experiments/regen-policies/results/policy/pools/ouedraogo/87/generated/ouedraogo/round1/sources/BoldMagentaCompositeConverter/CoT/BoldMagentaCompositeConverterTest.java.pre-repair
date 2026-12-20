package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * JUnit 4 test cases for {@link BoldMagentaCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public method signatures extracted from the class hierarchy.</li>
 *   <li>Basic functionality of {@code getForegroundColorCode}.</li>
 *   <li>Interaction with a child {@link Converter} via {@code convert}.</li>
 *   <li>Edge‑case handling such as {@code null} events and {@code null} child converters.</li>
 *   <li>Lifecycle methods inherited from {@link DynamicConverter}.</li>
 * </ul>
 */
public class BoldMagentaCompositeConverterTest {

    /*** --------------------------------------------------------------------
     *  1.  List of public methods (including inherited ones) that are
     *      relevant for testing this concrete class.
     *
     *  Declared in BoldMagentaCompositeConverter:
     *      – none (the class only overrides a protected method)
     *
     *  Inherited public methods (selected for testing):
     *      - String convert(E event)                 // from CompositeConverter
     *      - Converter<E> getChildConverter()        // from CompositeConverter
     *      - void setChildConverter(Converter<E>)    // from CompositeConverter
     *      - String toString()                       // from CompositeConverter
     *      - void start()                            // from DynamicConverter / LifeCycle
     *      - void stop()                             // from DynamicConverter / LifeCycle
     *      - boolean isStarted()                     // from DynamicConverter / LifeCycle
     *      - void setOptionList(List<String>)        // from DynamicConverter
     *      - String getFirstOption()                 // from DynamicConverter
     *      - void setContext(Context)                // from ContextAware
     *      - Context getContext()                    // from ContextAware
     * -------------------------------------------------------------------*/

    /**
     * Helper concrete {@link Converter} that simply returns a predefined string.
     */
    private static class StubConverter extends Converter<Object> {
        private final String fixedResult;

        StubConverter(String fixedResult) {
            this.fixedResult = fixedResult;
        }

        @Override
        public String convert(Object event) {
            return fixedResult;
        }
    }

    /**
     * 2. Basic test for the overridden protected method {@code getForegroundColorCode}.
     * The method does not depend on the event, therefore we test it with a normal
     * object as well as with {@code null}.
     */
    @Test
    public void testGetForegroundColorCode_returnsBoldMagenta() {
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<>();

        // Normal (non‑null) event
        String code = converter.getForegroundColorCode(new Object());
        assertThat("Foreground code should be BOLD + MAGENTA_FG",
                code, is(ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG));

        // Null event – the implementation ignores the argument
        String nullCode = converter.getForegroundColorCode(null);
        assertThat(nullCode, is(ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG));
    }

    /**
     * 3. Verify that {@code convert} correctly wraps the child converter's output
     * with the ANSI colour code returned by {@code getForegroundColorCode}.
     */
    @Test
    public void testConvert_wrapsChildOutputWithBoldMagenta() {
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<>();

        // Child that returns a known payload
        String childPayload = "payload";
        StubConverter child = new StubConverter(childPayload);
        converter.setChildConverter(child);

        // Convert an arbitrary event (the event is not used by the stub)
        String result = converter.convert(new Object());

        // Expected prefix and suffix
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG;
        // The concrete implementation of ForegroundCompositeConverterBase adds a reset
        // code (ANSIConstants.DEFAULT) after the payload.  Since we do not have the source,
        // we only assert that the result starts with the expected prefix and contains the payload.
        assertThat(result, startsWith(expectedPrefix));
        assertThat(result, containsString(childPayload));
    }

    /**
     * 4. Edge case: child converter is {@code null}.
     * According to the contract of {@link CompositeConverter}, a {@code null}
     * child should cause {@code convert} to return {@code null} (or throw a
     * NullPointerException).  The test accepts either behaviour but makes the
     * expectation explicit.
     */
    @Test
    public void testConvert_withNullChildConverter() {
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<>();
        converter.setChildConverter(null); // explicitly set to null

        try {
            String result = converter.convert(new Object());
            // If implementation is defensive, it may return null.
            assertNull("When child converter is null, convert should return null", result);
        } catch (NullPointerException npe) {
            // Acceptable alternative – the implementation dereferences the child without a check.
        }
    }

    /**
     * 5. Edge case: the event supplied to {@code convert} is {@code null}.
     * The colour code method does not use the event, so the conversion should
     * still succeed (provided a non‑null child exists).
     */
    @Test
    public void testConvert_withNullEvent() {
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<>();

        StubConverter child = new StubConverter("nullEventPayload");
        converter.setChildConverter(child);

        // Pass null as the event
        String result = converter.convert(null);

        assertThat(result, startsWith(ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG));
        assertThat(result, containsString("nullEventPayload"));
    }

    /**
     * 6. Verify lifecycle methods inherited from {@link LifeCycle}.
     * The default implementation should allow start/stop without side effects.
     */
    @Test
    public void testLifecycleMethods() {
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<>();

        // Initially not started
        assertFalse(converter.isStarted());

        // Start and verify state
        converter.start();
        assertTrue(converter.isStarted());

        // Stop and verify state
        converter.stop();
        assertFalse(converter.isStarted());
    }

    /**
     * 7. Test that {@code toString()} does not throw and returns a non‑null value.
     */
    @Test
    public void testToString_isNonNull() {
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<>();
        String s = converter.toString();
        assertNotNull("toString() should never return null", s);
    }

    /**
     * 8. Verify that option handling (inherited from {@link DynamicConverter})
     * works without throwing exceptions, even though this specific converter
     * does not make use of options.
     */
    @Test
    public void testOptionHandlingDoesNotFail() {
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<>();

        // No options set – getFirstOption should return null
        assertNull(converter.getFirstOption());

        // Set an empty option list
        converter.setOptionList(java.util.Collections.emptyList());
        assertNull(converter.getFirstOption());
    }
}
