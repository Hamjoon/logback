package ch.qos.logback.core.pattern.color;
import ch.qos.logback.core.pattern.Converter;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;

/**
 * Comprehensive JUnit‑4 test suite for {@link BlackCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Correctness of {@code getForegroundColorCode}</li>
 *   <li>Behaviour of {@code convert} when a child converter is present</li>
 *   <li>Lifecycle handling (start / stop / isStarted)</li>
 *   <li>Option handling (setOptionList / getFirstOption)</li>
 *   <li>Context handling (setContext / getContext)</li>
 * </ul>
 *
 * No mocking frameworks are used – concrete implementations are created
 * directly as required by the specification.
 */
public class BlackCompositeConverterTest {

    /**
     * Simple {@link Converter} implementation that returns a constant string.
     * Used as the child converter for the composite.
     */
    private static class DummyChildConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return "CHILD_OUTPUT";
        }
    }

    /**
     * Helper method to create a fully‑initialised {@link BlackCompositeConverter}
     * with a dummy child converter attached.
     */
    private BlackCompositeConverter<Object> createConverterWithChild() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        converter.setChildConverter(new DummyChildConverter());
        return converter;
    }

    /** --------------------------------------------------------------------- **/
    /** 1.  getForegroundColorCode                                               **/
    /** --------------------------------------------------------------------- **/

    @Test
    public void getForegroundColorCode_ShouldReturnBlackConstant_ForNonNullEvent() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        String code = converter.getForegroundColorCode(new Object());
        assertEquals("Foreground color code must be the ANSI black constant",
                ANSIConstants.BLACK_FG, code);
    }

    @Test
    public void getForegroundColorCode_ShouldReturnBlackConstant_ForNullEvent() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        String code = converter.getForegroundColorCode(null);
        assertEquals("Foreground color code must be the ANSI black constant even for null event",
                ANSIConstants.BLACK_FG, code);
    }

    /** --------------------------------------------------------------------- **/
    /** 2.  convert (integration of child converter & color wrapping)            **/
    /** --------------------------------------------------------------------- **/

    @Test
    public void convert_ShouldWrapChildOutputWithBlackAnsiCode() {
        BlackCompositeConverter<Object> converter = createConverterWithChild();

        // The converter does not need to be started for the test – the base class
        // does not require a started state for convert().
        String result = converter.convert(new Object());

        // Expected pattern: <BLACK_CODE><child output> (reset code may follow,
        // but we only assert that the black code and the child output appear
        // in the correct order).
        assertThat("Result must contain the ANSI black foreground code",
                result, Matchers.containsString(ANSIConstants.BLACK_FG));
        assertThat("Result must contain the child converter output",
                result, Matchers.containsString("CHILD_OUTPUT"));
        // The black code should appear before the child output.
        int blackIdx = result.indexOf(ANSIConstants.BLACK_FG);
        int childIdx = result.indexOf("CHILD_OUTPUT");
        assertTrue("Black code must precede child output", blackIdx >= 0 && childIdx > blackIdx);
    }

    @Test
    public void convert_ShouldReturnNullWhenNoChildConverterIsSet() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        // No child converter attached – the contract of CompositeConverter is to
        // return null (the base implementation simply delegates to the child).
        assertNull("convert() should return null when child converter is absent",
                converter.convert(new Object()));
    }

    /** --------------------------------------------------------------------- **/
    /** 3.  Lifecycle handling (start / stop / isStarted)                        **/
    /** --------------------------------------------------------------------- **/

    @Test
    public void lifecycle_StartShouldMarkConverterAsStarted() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        assertFalse("Initially not started", converter.isStarted());
        converter.start();
        assertTrue("After start() it must be started", converter.isStarted());
    }

    @Test
    public void lifecycle_StopShouldMarkConverterAsStopped() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        converter.start();
        assertTrue("Pre‑condition: must be started before stopping", converter.isStarted());
        converter.stop();
        assertFalse("After stop() it must not be started", converter.isStarted());
    }

    /** --------------------------------------------------------------------- **/
    /** 4.  Option handling (setOptionList / getFirstOption)                     **/
    /** --------------------------------------------------------------------- **/

    @Test
    public void optionHandling_FirstOptionReturnedCorrectly() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        java.util.List<String> options = java.util.Arrays.asList("opt1", "opt2");
        converter.setOptionList(options);

        assertEquals("First option must be 'opt1'", "opt1", converter.getFirstOption());
    }

    @Test
    public void optionHandling_NullOrEmptyOptionListReturnsNullFirstOption() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();

        // Empty list
        converter.setOptionList(java.util.Collections.emptyList());
        assertNull("First option should be null for empty list", converter.getFirstOption());

        // Null list – the implementation treats null as no options
        converter.setOptionList(null);
        assertNull("First option should be null for null list", converter.getFirstOption());
    }

    /** --------------------------------------------------------------------- **/
    /** 5.  Context handling (setContext / getContext)                           **/
    /** --------------------------------------------------------------------- **/

    private static class DummyContext implements Context {
        // Minimal stub – all methods are no‑ops because the converter does not
        // depend on them for the behaviour we test.
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return this; }
    }

    @Test
    public void contextHandling_SetAndGetContextWorks() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        DummyContext dummy = new DummyContext();

        converter.setContext(dummy);
        assertSame("The context retrieved must be the same instance that was set",
                dummy, converter.getContext());
    }

    /** --------------------------------------------------------------------- **/
    /** 6.  toString delegation – ensure it does not throw and contains class name **/
    /** --------------------------------------------------------------------- **/

    @Test
    public void toString_ShouldContainClassNameAndNotThrow() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        String description = converter.toString();

        assertNotNull("toString() must not return null", description);
        assertThat("toString() should contain simple class name",
                description, Matchers.containsString(BlackCompositeConverter.class.getSimpleName()));
    }
}
