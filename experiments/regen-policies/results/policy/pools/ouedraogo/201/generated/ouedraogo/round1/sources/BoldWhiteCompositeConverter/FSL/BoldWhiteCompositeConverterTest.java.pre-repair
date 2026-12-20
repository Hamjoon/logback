package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.spi.Context;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Unit tests for {@link BoldWhiteCompositeConverter}.
 *
 * The tests focus on the concrete behaviour of the class and on the
 * functionality inherited from {@link ForegroundCompositeConverterBase}.
 *
 * No external libraries (apart from JUnit and Hamcrest) are used and no
 * mocking frameworks are employed – real objects are instantiated.
 */
public class BoldWhiteCompositeConverterTest {

    /**
     * Helper concrete child converter that simply returns a predefined string.
     */
    private static class FixedStringConverter extends Converter<String> {
        private final String fixed;

        FixedStringConverter(String fixed) {
            this.fixed = fixed;
        }

        @Override
        public String convert(String event) {
            return fixed;
        }
    }

    /**
     * A thin wrapper around {@link BoldWhiteCompositeConverter} that exposes the
     * protected {@code getForegroundColorCode} and {@code transform} methods for
     * testing purposes.
     */
    private static class TestableBoldWhiteCompositeConverter extends BoldWhiteCompositeConverter<String> {
        @Override
        public String exposeGetForegroundColorCode(String event) {
            return super.getForegroundColorCode(event);
        }

        public String exposeTransform(String event, String in) {
            return super.transform(event, in);
        }
    }

    @Test
    public void getForegroundColorCode_returnsBoldWhiteSequence() {
        TestableBoldWhiteCompositeConverter converter = new TestableBoldWhiteCompositeConverter();
        String code = converter.exposeGetForegroundColorCode("any-event");
        assertEquals("The foreground colour code must be BOLD + WHITE_FG",
                ANSIConstants.BOLD + ANSIConstants.WHITE_FG, code);
    }

    @Test
    public void transform_wrapsInputWithBoldWhiteCode() {
        TestableBoldWhiteCompositeConverter converter = new TestableBoldWhiteCompositeConverter();
        String input = "payload";
        String transformed = converter.exposeTransform("event", input);
        // According to the contract of ForegroundCompositeConverterBase the
        // transformation is simply the colour code prefixed to the input.
        assertThat(transformed, startsWith(ANSIConstants.BOLD + ANSIConstants.WHITE_FG));
        assertThat(transformed, endsWith(input));
        assertEquals(ANSIConstants.BOLD + ANSIConstants.WHITE_FG + input, transformed);
    }

    @Test
    public void convert_delegatesToChildAndAppliesColour() {
        // Arrange: a converter that returns a known string.
        FixedStringConverter child = new FixedStringConverter("child-output");
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();
        converter.setChildConverter(child);

        // Act
        String result = converter.convert("ignored-event");

        // Assert
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.WHITE_FG;
        assertThat(result, startsWith(expectedPrefix));
        assertThat(result, endsWith("child-output"));
        assertEquals(expectedPrefix + "child-output", result);
    }

    @Test
    public void convert_returnsNullWhenNoChildIsSet() {
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();
        // No child converter is attached.
        assertNull("convert() should return null when there is no child converter", converter.convert("event"));
    }

    @Test
    public void lifecycle_startAndStopBehaviour() {
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();

        // Initially the converter is not started.
        assertFalse("Converter should not be started before start() is called", converter.isStarted());

        // Start the component.
        converter.start();
        assertTrue("Converter should report started after start()", converter.isStarted());

        // Stop the component.
        converter.stop();
        assertFalse("Converter should report not started after stop()", converter.isStarted());
    }

    @Test
    public void optionListHandling_isInheritedCorrectly() {
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();

        // Set an option list and verify that the first option is accessible.
        converter.setOptionList(Collections.singletonList("firstOption"));
        assertEquals("firstOption", converter.getFirstOption());

        // The internal list should contain exactly the supplied element.
        assertThat(converter.getOptionList(), contains("firstOption"));
    }

    @Test
    public void contextAwareMethods_doNotThrow() {
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();

        // Provide a dummy Context implementation.
        Context dummyContext = new Context() {
            @Override public String getName() { return "dummy"; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void setName(String name) {}
        };

        // The calls should simply store the context without throwing.
        converter.setContext(dummyContext);
        assertSame("The retrieved context must be the one that was set", dummyContext, converter.getContext());

        // The remaining ContextAware methods are no‑ops in the real implementation,
        // but we verify that they can be called safely.
        converter.addInfo("info message");
        converter.addWarn("warn message");
        converter.addError("error message");
    }
}
