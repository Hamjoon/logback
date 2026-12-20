package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class GrayCompositeConverterTest {

    /**
     * Helper subclass that makes the protected methods of {@link GrayCompositeConverter}
     * accessible for testing.
     */
    private static class TestableGrayCompositeConverter extends GrayCompositeConverter<Object> {
        public String exposeGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }

        public String exposeTransform(Object event, String in) {
            // The protected {@code transform} method is defined in the superclass
            // {@link ForegroundCompositeConverterBase}.  Calling it here exercises the
            // actual implementation that adds the ANSI colour codes.
            return super.transform(event, in);
        }
    }

    /**
     * Minimal concrete {@link Converter} that always returns a pre‑defined string.
     */
    private static class FixedStringConverter extends Converter<Object> {
        private final String fixedString;

        FixedStringConverter(String fixedString) {
            this.fixedString = fixedString;
        }

        @Override
        public String convert(Object event) {
            return fixedString;
        }
    }

    @Test
    public void getForegroundColorCode_returnsBoldBlack() {
        TestableGrayCompositeConverter converter = new TestableGrayCompositeConverter();

        String code = converter.exposeGetForegroundColorCode(null);
        String expected = ANSIConstants.BOLD + ANSIConstants.BLACK_FG;

        assertEquals("Foreground colour code should be BOLD + BLACK_FG", expected, code);
    }

    @Test
    public void transform_wrapsInputWithAnsiCodes() {
        TestableGrayCompositeConverter converter = new TestableGrayCompositeConverter();

        String input = "sample text";
        String transformed = converter.exposeTransform(null, input);

        // Expected pattern: <BOLD><BLACK_FG><input><RESET>
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.BLACK_FG;
        String expectedSuffix = ANSIConstants.RESET; // Logback defines RESET as the reset sequence

        assertTrue("Result should start with the colour code prefix", transformed.startsWith(expectedPrefix));
        assertTrue("Result should end with the reset code", transformed.endsWith(expectedSuffix));
        assertTrue("Result should contain the original input", transformed.contains(input));
    }

    @Test
    public void convert_delegatesToChildAndAppliesColour() {
        TestableGrayCompositeConverter converter = new TestableGrayCompositeConverter();

        // Child that returns a known payload
        FixedStringConverter child = new FixedStringConverter("payload");
        converter.setChildConverter(child);

        String result = converter.convert(null);

        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.BLACK_FG;
        String expectedSuffix = ANSIConstants.RESET;

        assertNotNull("convert should never return null", result);
        assertTrue("Result should start with colour prefix", result.startsWith(expectedPrefix));
        assertTrue("Result should end with reset suffix", result.endsWith(expectedSuffix));
        assertTrue("Result should contain the child's output", result.contains("payload"));
        assertSame("getChildConverter should return the same instance that was set", child, converter.getChildConverter());
    }

    @Test
    public void lifecycle_startAndStop_behaveCorrectly() {
        TestableGrayCompositeConverter converter = new TestableGrayCompositeConverter();

        // Initially not started
        assertFalse("Converter should not be started before start()", converter.isStarted());

        // Start and verify state
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // Stop and verify state
        converter.stop();
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }

    @Test
    public void toString_containsClassName() {
        TestableGrayCompositeConverter converter = new TestableGrayCompositeConverter();
        String description = converter.toString();

        assertNotNull("toString should never return null", description);
        assertThat("toString should contain the simple class name",
                description, containsString("GrayCompositeConverter"));
    }

    @Test
    public void setOptionList_and_getFirstOption_behaveAsDeclaredInSuper() {
        TestableGrayCompositeConverter converter = new TestableGrayCompositeConverter();

        // No options initially
        assertNull("First option should be null when no options are set", converter.getFirstOption());

        // Set a list of options
        java.util.List<String> options = java.util.Collections.singletonList("opt1");
        converter.setOptionList(options);

        assertEquals("First option should be the first element of the list", "opt1", converter.getFirstOption());
    }

    @Test
    public void formattingInfo_isPreservedThroughConversion() {
        TestableGrayCompositeConverter converter = new TestableGrayCompositeConverter();

        // Configure a non‑default FormatInfo
        FormatInfo fmt = new FormatInfo(5, 10, true);
        converter.setFormattingInfo(fmt);

        assertSame("FormattingInfo should be the same instance that was set", fmt, converter.getFormattingInfo());
    }
}
