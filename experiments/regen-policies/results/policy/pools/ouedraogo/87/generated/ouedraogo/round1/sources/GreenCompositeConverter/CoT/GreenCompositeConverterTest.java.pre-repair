package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class GreenCompositeConverterTest {

    /** -----------------------------------------------------------------------
     *  Helper classes
     *  ----------------------------------------------------------------------- */

    /** Simple concrete Converter that returns a constant string. */
    private static class ConstantConverter extends Converter<Object> {
        private final String value;

        ConstantConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(Object event) {
            return value;
        }
    }

    /** Exposes the protected {@code transform} method for direct testing. */
    private static class ExposedGreenCompositeConverter extends GreenCompositeConverter<Object> {
        @Override
        public String convert(Object event) {
            // use the real implementation from the super‑class
            return super.convert(event);
        }

        /** public wrapper around the protected method */
        public String callTransform(Object event, String in) {
            return super.transform(event, in);
        }
    }

    /** -----------------------------------------------------------------------
     *  1. List of public methods (including inherited ones) that are relevant for
     *     testing.  Only the methods that can be invoked from a test are listed.
     *  ----------------------------------------------------------------------- *
     *
     *  - String getForegroundColorCode(E event)               // overridden
     *  - String convert(E event)                              // inherited from CompositeConverter
     *  - void setChildConverter(Converter<E> child)           // inherited
     *  - Converter<E> getChildConverter()                     // inherited
     *  - void start()                                         // inherited from LifeCycle
     *  - void stop()                                          // inherited from LifeCycle
     *  - boolean isStarted()                                  // inherited from LifeCycle
     *  - void setOptionList(List<String> optionList)          // inherited
     *  - String getFirstOption()                              // inherited
     *  - void setContext(Context context)                     // inherited
     *  - Context getContext()                                 // inherited
     *  - void addInfo(String msg)                             // inherited
     *  - void addWarn(String msg)                             // inherited
     *  - void addError(String msg)                            // inherited
     *
     *  The test suite focuses on the behaviour that is specific to the colour
     *  conversion (i.e. {@code getForegroundColorCode} and {@code convert}).
     */

    /** -----------------------------------------------------------------------
     *  2. Basic functionality tests
     *  ----------------------------------------------------------------------- */

    @Test
    public void testGetForegroundColorCodeReturnsGreenConstant() {
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();
        // the method is protected in the base class, but we can reach it via a subclass
        String colourCode = converter.getForegroundColorCode(null);
        assertNotNull("Colour code must not be null", colourCode);
        // The constant is defined in ANSIConstants; we only verify that the returned
        // value equals the constant that the library provides.
        assertEquals(ANSIConstants.GREEN_FG, colourCode);
    }

    @Test
    public void testConvertWithChildConverterAddsGreenColor() {
        // Arrange
        ConstantConverter child = new ConstantConverter("payload");
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();
        converter.setChildConverter(child);

        // Act
        String result = converter.convert(new Object());

        // Assert
        assertNotNull(result);
        // The result must contain the green foreground code, the payload and a reset code.
        // The reset code is defined as DEFAULT_FG in ANSIConstants (used by the base class).
        assertThat(result, startsWith(ANSIConstants.GREEN_FG));
        assertThat(result, endsWith(ANSIConstants.DEFAULT_FG));
        assertThat(result, containsString("payload"));
    }

    @Test
    public void testConvertWithoutChildConverterReturnsNull() {
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();
        // No child converter is set
        String result = converter.convert(new Object());
        assertNull("When no child converter is set, convert should return null", result);
    }

    @Test
    public void testConvertWhenChildReturnsNull() {
        ConstantConverter child = new ConstantConverter(null);
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();
        converter.setChildConverter(child);

        String result = converter.convert(new Object());

        // The base implementation returns null if the child conversion result is null.
        assertNull("If child converter returns null, the overall result should be null", result);
    }

    /** -----------------------------------------------------------------------
     *  3. Edge‑case / exception handling tests
     *  ----------------------------------------------------------------------- */

    @Test
    public void testTransformWithEmptyString() throws Exception {
        // The protected transform method adds colour codes around the supplied string.
        ExposedGreenCompositeConverter converter = new ExposedGreenCompositeConverter();
        String transformed = converter.callTransform(new Object(), "");

        // Expect the empty string to be wrapped by colour codes only.
        assertEquals(ANSIConstants.GREEN_FG + ANSIConstants.DEFAULT_FG, transformed);
    }

    @Test
    public void testTransformWithNullInputString() throws Exception {
        ExposedGreenCompositeConverter converter = new ExposedGreenCompositeConverter();

        // According to the contract of CompositeConverter, a null input should be treated
        // as an empty string and still receive colour codes.
        String transformed = converter.callTransform(new Object(), null);

        assertEquals(ANSIConstants.GREEN_FG + ANSIConstants.DEFAULT_FG, transformed);
    }

    @Test
    public void testLifecycleMethodsDoNotAffectConversion() {
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();
        converter.start();
        assertTrue("Converter should report started after start()", converter.isStarted());

        // conversion works even when the converter is started
        ConstantConverter child = new ConstantConverter("msg");
        converter.setChildConverter(child);
        String out = converter.convert(null);
        assertNotNull(out);
        assertThat(out, containsString("msg"));

        converter.stop();
        assertFalse("Converter should report not started after stop()", converter.isStarted());
        // conversion after stop should still work because the base class does not guard it
        String outAfterStop = converter.convert(null);
        assertNotNull(outAfterStop);
        assertThat(outAfterStop, containsString("msg"));
    }

    @Test
    public void testOptionListHandlingDoesNotBreakColourConversion() {
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();
        // Provide an empty option list – the colour logic does not depend on options.
        converter.setOptionList(java.util.Collections.emptyList());

        ConstantConverter child = new ConstantConverter("opt");
        converter.setChildConverter(child);
        String result = converter.convert(null);
        assertNotNull(result);
        assertThat(result, containsString("opt"));
        assertThat(result, startsWith(ANSIConstants.GREEN_FG));
    }

    @Test
    public void testContextAwareMethodsDoNotThrow() {
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();
        // Use a dummy Context implementation (the library provides a simple one)
        Context dummyContext = new Context() {
            @Override public String getName() { return "dummy"; }
            @Override public void setName(String name) {}
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void addInstanceListener(ch.qos.logback.core.spi.LifeCycle listener) {}
            @Override public void removeInstanceListener(ch.qos.logback.core.spi.LifeCycle listener) {}
            @Override public java.util.List<Status> getStatusManager() { return java.util.Collections.emptyList(); }
        };

        // No exception should be thrown when setting/getting the context
        converter.setContext(dummyContext);
        assertSame(dummyContext, converter.getContext());

        // The various add* methods should be no‑ops for the test
        converter.addInfo("info");
        converter.addWarn("warn");
        converter.addError("error");
    }
}
