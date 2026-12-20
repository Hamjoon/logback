package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BoldBlueCompositeConverterTest {

    /**
     * A very small {@link Converter} implementation used only for testing.
     * It simply returns the string supplied at construction time.
     */
    private static class StubConverter extends Converter<Object> {
        private final String result;

        StubConverter(String result) {
            this.result = result;
        }

        @Override
        public String convert(Object event) {
            return result;
        }
    }

    /**
     * Helper method to create a fresh instance of the class under test.
     */
    private BoldBlueCompositeConverter<Object> newConverter() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        // The converter implements LifeCycle – start it so that any internal
        // state that depends on being started is initialised.
        converter.start();
        return converter;
    }

    @Test
    public void testGetForegroundColorCode_returnsBoldBlue() {
        BoldBlueCompositeConverter<Object> converter = newConverter();

        // The method is protected, but we are in the same package, so we can call it directly.
        String code = converter.getForegroundColorCode(new Object());

        assertNotNull("Foreground color code must not be null", code);
        assertThat("Code must contain the BOLD ANSI sequence",
                code, containsString(ANSIConstants.BOLD));
        assertThat("Code must contain the BLUE foreground ANSI sequence",
                code, containsString(ANSIConstants.BLUE_FG));
        // The expected exact value is the concatenation of the two constants.
        assertEquals("Exact color code must be BOLD + BLUE_FG",
                ANSIConstants.BOLD + ANSIConstants.BLUE_FG, code);
    }

    @Test
    public void testTransform_wrapsInputWithBoldBlue() {
        BoldBlueCompositeConverter<Object> converter = newConverter();

        String original = "payload";
        // The transform method receives the *already* converted child output.
        String transformed = converter.transform(new Object(), original);

        assertNotNull("Transformed string must not be null", transformed);
        // The transformed string must start with the colour code.
        assertTrue("Transformed string should start with colour code",
                transformed.startsWith(ANSIConstants.BOLD + ANSIConstants.BLUE_FG));
        // It must contain the original payload somewhere after the colour code.
        assertThat("Transformed string must contain the original payload",
                transformed, containsString(original));
    }

    @Test
    public void testConvert_delegatesToChildAndAppliesTransform() {
        BoldBlueCompositeConverter<Object> converter = newConverter();

        // Child converter that returns a known string.
        StubConverter child = new StubConverter("child-output");
        converter.setChildConverter(child);

        // The convert method (inherited from CompositeConverter) should invoke the child,
        // then wrap the result via transform().
        String result = converter.convert(new Object());

        assertNotNull("Result of convert must not be null", result);
        // Verify that the colour code is present.
        assertThat(result, startsWith(ANSIConstants.BOLD + ANSIConstants.BLUE_FG));
        // Verify that the child's output is present.
        assertThat(result, containsString("child-output"));
    }

    @Test
    public void testSetAndGetChildConverter_behaviour() {
        BoldBlueCompositeConverter<Object> converter = newConverter();

        StubConverter child = new StubConverter("x");
        converter.setChildConverter(child);

        Converter<Object> retrieved = converter.getChildConverter();
        assertSame("Getter must return the same instance that was set", child, retrieved);
    }

    @Test
    public void testLifecycle_startAndStop() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();

        // By default a converter is not started.
        assertFalse("Converter should not be started initially", converter.isStarted());

        // Starting the converter must flip the flag.
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // Stopping must revert the flag.
        converter.stop();
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }

    @Test
    public void testToString_isNotNullAndContainsClassName() {
        BoldBlueCompositeConverter<Object> converter = newConverter();
        String s = converter.toString();
        assertNotNull("toString() must not return null", s);
        assertThat("toString() should contain the simple class name",
                s, containsString(BoldBlueCompositeConverter.class.getSimpleName()));
    }

    @Test(expected = NullPointerException.class)
    public void testConvert_withoutChild_throwsNPE() {
        BoldBlueCompositeConverter<Object> converter = newConverter();
        // No child is set – the implementation of CompositeConverter is expected to
        // attempt to delegate to a null child, which should result in a NPE.
        // The exact exception type is not part of the public contract, but the
        // test documents the current behaviour.
        converter.convert(new Object());
    }
}
