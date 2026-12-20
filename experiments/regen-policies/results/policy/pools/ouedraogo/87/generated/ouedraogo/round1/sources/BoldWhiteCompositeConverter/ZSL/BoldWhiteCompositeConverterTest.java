package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.Context;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BoldWhiteCompositeConverterTest {

    /**
     * A simple concrete {@link Converter} that always returns a predefined string.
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
     * Subclass that exposes the protected methods of {@link BoldWhiteCompositeConverter}
     * for testing purposes.
     */
    private static class TestableBoldWhiteCompositeConverter extends BoldWhiteCompositeConverter<Object> {
        String exposeGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }

        String exposeTransform(Object event, String in) {
            return super.transform(event, in);
        }
    }

    private TestableBoldWhiteCompositeConverter converter;
    private Object dummyEvent;

    @Before
    public void setUp() {
        converter = new TestableBoldWhiteCompositeConverter();
        dummyEvent = new Object(); // the event is not used by the implementation
    }

    @Test
    public void getForegroundColorCode_returnsBoldWhiteSequence() {
        String expected = ANSIConstants.BOLD + ANSIConstants.WHITE_FG;
        String actual = converter.exposeGetForegroundColorCode(dummyEvent);
        assertEquals("Foreground color code must be BOLD + WHITE_FG", expected, actual);
    }

    @Test
    public void transform_wrapsChildOutputWithColorCode() {
        // Arrange – a child converter that returns a known payload
        String payload = "test-message";
        FixedStringConverter child = new FixedStringConverter(payload);
        converter.setChildConverter(child);

        // Act – invoke the protected transform method through the testable subclass
        String transformed = converter.exposeTransform(dummyEvent, payload);

        // Assert – the result must start with the color code and contain the original payload
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.WHITE_FG;
        assertThat("Transformed output should start with the ANSI color prefix",
                transformed, startsWith(expectedPrefix));
        assertThat("Transformed output should contain the original payload",
                transformed, containsString(payload));
        // The suffix (reset code) is implementation‑specific; we only verify that the payload is present.
    }

    @Test
    public void convert_delegatesToChildAndAppliesColorWrapping() {
        String payload = "hello-world";
        FixedStringConverter child = new FixedStringConverter(payload);
        converter.setChildConverter(child);

        String result = converter.convert(dummyEvent);

        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.WHITE_FG;
        assertThat(result, allOf(startsWith(expectedPrefix), containsString(payload)));
    }

    @Test
    public void convert_returnsNullWhenNoChildIsSet() {
        // No child converter attached
        assertNull("convert() should return null when there is no child converter", converter.convert(dummyEvent));
    }

    @Test
    public void lifecycle_startAndStopBehaviour() {
        // Initially not started
        assertFalse("Converter should not be started before start()", converter.isStarted());

        // Start the converter
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // Stop the converter
        converter.stop();
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }

    @Test
    public void optionHandling_isPropagatedCorrectly() {
        // Provide a single option and verify that getFirstOption returns it
        converter.setOptionList(Collections.singletonList("myOption"));
        assertEquals("myOption", converter.getFirstOption());

        // Verify that the internal option list is immutable from the caller's perspective
        try {
            converter.getOptionList().add("another");
            fail("Option list should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }

    @Test
    public void toString_containsClassName() {
        // The default toString implementation (in CompositeConverter) should contain the simple class name
        String s = converter.toString();
        assertThat(s, containsString(BoldWhiteCompositeConverter.class.getSimpleName()));
    }

    @Test
    public void setContext_andGetContext_workCorrectly() {
        Context mockContext = Mockito.mock(Context.class);
        converter.setContext(mockContext);
        assertSame("Context must be the same instance that was set", mockContext, converter.getContext());
    }

    @Test
    public void statusLoggingMethodsDoNotThrow() {
        // These methods are part of ContextAware; we just ensure they can be called without NPE.
        converter.addInfo("info message");
        converter.addWarn("warn message");
        converter.addError("error message");
        // No assertions – the test passes if no exception is thrown.
    }
}
