package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.color.BoldRedCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BoldRedCompositeConverterTest {

    /** 
     * Simple concrete Converter that just returns the {@code toString()} of the event.
     */
    private static class EchoConverter<E> extends Converter<E> {
        @Override
        public String convert(E event) {
            return event == null ? "null" : event.toString();
        }
    }

    private BoldRedCompositeConverter<String> converter;
    private EchoConverter<String> child;

    @Before
    public void setUp() {
        converter = new BoldRedCompositeConverter<>();
        child = new EchoConverter<>();
        // attach child so that the composite can delegate to it
        converter.setChildConverter(child);
    }

    /* ----------------------------------------------------------------------
     *  1.  Public method list (extracted from the class hierarchy)
     * ----------------------------------------------------------------------
     *
     *  - String convert(E event)                // from CompositeConverter
     *  - void setChildConverter(Converter<E>)  // from CompositeConverter
     *  - Converter<E> getChildConverter()      // from CompositeConverter
     *  - String toString()                     // from CompositeConverter
     *  - void start()                          // from DynamicConverter / LifeCycle
     *  - void stop()                           // from DynamicConverter / LifeCycle
     *  - boolean isStarted()                   // from LifeCycle
     *  - void setOptionList(List<String>)      // from DynamicConverter
     *  - String getFirstOption()               // from DynamicConverter
     *  - List<String> getOptionList()           // from DynamicConverter
     *  - void setContext(Context)               // from ContextAware
     *  - Context getContext()                  // from ContextAware
     *  - void addStatus(Status)                // from ContextAware
     *  - void addInfo(String)                  // from ContextAware
     *  - void addInfo(String, Throwable)       // from ContextAware
     *  - void addWarn(String)                  // from ContextAware
     *  - void addWarn(String, Throwable)       // from ContextAware
     *  - void addError(String)                 // from ContextAware
     *  - void addError(String, Throwable)      // from ContextAware
     *
     *  The only method that BoldRedCompositeConverter overrides is:
     *
     *  - protected String getForegroundColorCode(E event)   // from ForegroundCompositeConverterBase
     *
     * ---------------------------------------------------------------------- */

    /* ----------------------------------------------------------------------
     *  2.  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testConvertAddsBoldRedAnsiCodes() {
        String input = "hello world";
        String result = converter.convert(input);
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.RED_FG;
        String expectedSuffix = ANSIConstants.ANSI_RESET; // assumed reset code is defined in ANSIConstants
        // The concrete implementation of ForegroundCompositeConverterBase adds the reset code.
        // We only assert that the result starts with the expected prefix and contains the original text.
        assertThat(result, startsWith(expectedPrefix));
        assertThat(result, containsString(input));
        assertThat(result, endsWith(expectedSuffix));
    }

    @Test
    public void testGetForegroundColorCodeReturnsBoldRedConstant() throws Exception {
        // Use reflection to invoke the protected method
        java.lang.reflect.Method method = BoldRedCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        String code = (String) method.invoke(converter, "anyEvent");
        assertEquals(ANSIConstants.BOLD + ANSIConstants.RED_FG, code);
    }

    @Test
    public void testSetAndGetChildConverter() {
        EchoConverter<String> newChild = new EchoConverter<>();
        converter.setChildConverter(newChild);
        assertSame(newChild, converter.getChildConverter());
    }

    @Test
    public void testToStringDelegatesToParentImplementation() {
        // The default toString of CompositeConverter returns the class name; we just ensure it does not throw.
        assertNotNull(converter.toString());
    }

    /* ----------------------------------------------------------------------
     *  3.  Edge‑case and exception tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testConvertWithNullEvent() {
        // Child converter returns the string "null" for a null event (as defined in EchoConverter)
        String result = converter.convert(null);
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.RED_FG;
        assertThat(result, startsWith(expectedPrefix));
        assertThat(result, containsString("null"));
    }

    @Test
    public void testConvertWhenChildReturnsNull() {
        // Create a child converter that deliberately returns null
        Converter<String> nullReturningChild = new Converter<String>() {
            @Override
            public String convert(String event) {
                return null;
            }
        };
        converter.setChildConverter(nullReturningChild);
        String result = converter.convert("any");
        // The composite should handle a null child output gracefully – it should still produce the ANSI codes.
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.RED_FG;
        assertThat(result, startsWith(expectedPrefix));
        // When child returns null the body between the codes is empty
        assertEquals(expectedPrefix + ANSIConstants.ANSI_RESET, result);
    }

    @Test(expected = NullPointerException.class)
    public void testConvertWithoutChildConverterThrowsNPE() {
        // Remove the child converter – the base implementation expects a non‑null child.
        converter.setChildConverter(null);
        converter.convert("test");
    }

    @Test
    public void testLifecycleMethods() {
        // start/stop/isStarted are defined in LifeCycle; they default to no‑op in this class.
        assertFalse(converter.isStarted());
        converter.start();
        // start does not change the state in this concrete class, but it must not throw.
        assertFalse(converter.isStarted());
        converter.stop(); // also a no‑op
        assertFalse(converter.isStarted());
    }

    @Test
    public void testOptionListHandlingDoesNotAffectColoring() {
        // Setting an option list should not interfere with the ANSI codes.
        java.util.List<String> options = java.util.Collections.singletonList("unusedOption");
        converter.setOptionList(options);
        assertEquals("unusedOption", converter.getFirstOption());
        String result = converter.convert("optTest");
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.RED_FG;
        assertThat(result, startsWith(expectedPrefix));
        assertThat(result, containsString("optTest"));
    }
}
