package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.spi.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link BoldGreenCompositeConverter}.
 * <p>
 * The tests focus on the concrete behaviour introduced by this class
 * (the colour code) as well as the inherited contract of the
 * {@link CompositeConverter} hierarchy (child handling, lifecycle, option handling, etc.).
 * </p>
 */
public class BoldGreenCompositeConverterTest {

    private BoldGreenCompositeConverter<String> converter;
    private static final String CHILD_OUTPUT = "CHILD_OUTPUT";

    /**
     * Simple {@link Converter} that always returns a constant string.
     */
    private static class ConstantConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return CHILD_OUTPUT;
        }
    }

    @Before
    public void setUp() {
        converter = new BoldGreenCompositeConverter<>();
    }

    /**
     * Verify that the colour code returned by {@code getForegroundColorCode}
     * matches the constants defined in {@link ANSIConstants}.
     */
    @Test
    public void testGetForegroundColorCodeReturnsBoldGreen() {
        String code = converter.getForegroundColorCode("anyEvent");
        assertNotNull("Colour code must not be null", code);
        assertEquals("Colour code must be BOLD + GREEN_FG",
                ANSIConstants.BOLD + ANSIConstants.GREEN_FG,
                code);
    }

    /**
     * When a child converter is supplied, {@code convert} must wrap the child's
     * output with the expected ANSI colour prefix. The exact suffix is not part
     * of the public contract of this class, therefore the test only asserts
     * that the result starts with the colour prefix and contains the child's
     * raw output.
     */
    @Test
    public void testConvertWrapsChildOutputWithBoldGreenPrefix() {
        // arrange
        Converter<String> child = new ConstantConverter();
        converter.setChildConverter(child);

        // act
        String result = converter.convert("ignoredEvent");

        // assert
        assertNotNull("Result must not be null when child is present", result);
        assertThat("Result must start with the bold‑green ANSI prefix",
                result, startsWith(ANSIConstants.BOLD + ANSIConstants.GREEN_FG));
        assertThat("Result must contain the raw child output",
                result, containsString(CHILD_OUTPUT));
    }

    /**
     * When no child converter is set, {@code convert} should return {@code null}
     * (the behaviour defined in {@link CompositeConverter}).
     */
    @Test
    public void testConvertReturnsNullWhenNoChild() {
        // No child is set on purpose
        String result = converter.convert("anyEvent");
        assertNull("Result must be null when no child converter is configured", result);
    }

    /**
     * The {@code transform} method (inherited from {@link ForegroundCompositeConverterBase})
     * should prepend the colour code to the supplied string.
     */
    @Test
    public void testTransformPrependsColourCode() {
        String inner = "innerString";
        String transformed = converter.transform("anyEvent", inner);
        assertNotNull("Transformed string must not be null", transformed);
        assertThat("Transformed string must start with colour code",
                transformed, startsWith(ANSIConstants.BOLD + ANSIConstants.GREEN_FG));
        assertThat("Transformed string must contain the original inner string",
                transformed, containsString(inner));
    }

    /**
     * Verify the lifecycle methods delegated from {@link DynamicConverter}.
     */
    @Test
    public void testLifecycleStartAndStop() {
        assertFalse("Converter should not be started initially", converter.isStarted());

        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        converter.stop();
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }

    /**
     * Verify option handling – when no options are set, {@code getFirstOption}
     * returns {@code null}.
     */
    @Test
    public void testOptionHandlingWhenNoneSet() {
        assertNull("First option should be null when option list is empty", converter.getFirstOption());
    }

    /**
     * Verify that an option list can be set and retrieved correctly.
     */
    @Test
    public void testOptionHandlingWithValues() {
        List<String> options = Collections.singletonList("firstOption");
        converter.setOptionList(options);

        assertEquals("First option must match the one set", "firstOption", converter.getFirstOption());
        assertSame("Internal option list reference should be the same as supplied",
                options, converter.getOptionList());
    }

    /**
     * The {@code toString} implementation of {@link CompositeConverter}
     * should include the class name and information about the child converter.
     */
    @Test
    public void testToStringIncludesChildInfo() {
        // without child
        String withoutChild = converter.toString();
        assertThat(withoutChild, containsString(BoldGreenCompositeConverter.class.getSimpleName()));
        assertThat(withoutChild, not(containsString(CHILD_OUTPUT)));

        // with child
        converter.setChildConverter(new ConstantConverter());
        String withChild = converter.toString();
        assertThat(withChild, containsString(BoldGreenCompositeConverter.class.getSimpleName()));
        assertThat(withChild, containsString(CHILD_OUTPUT));
    }

    /**
     * Verify that {@code setContext} and {@code getContext} work as expected.
     * A lightweight dummy {@link Context} implementation is used.
     */
    @Test
    public void testContextAwareMethods() {
        Context dummyContext = new Context() {
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void setName(String name) {}
            @Override public String getName() { return "dummy"; }
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
            @Override public void setStatusManager(ch.qos.logback.core.status.StatusManager sm) {}
            @Override public ch.qos.logback.core.status.StatusManager getStatusManager() { return null; }
        };

        converter.setContext(dummyContext);
        assertSame("Context retrieved must be the one that was set", dummyContext, converter.getContext());
    }

    /**
     * Verify that {@code write} (inherited from {@link FormattingConverter})
     * correctly delegates to {@code convert} and writes to the supplied buffer.
     */
    @Test
    public void testWriteDelegatesToConvert() {
        Converter<String> child = new ConstantConverter();
        converter.setChildConverter(child);

        StringBuilder sb = new StringBuilder();
        converter.write(sb, "anyEvent");

        String written = sb.toString();
        assertNotNull("Buffer must contain something after write", written);
        assertThat(written, startsWith(ANSIConstants.BOLD + ANSIConstants.GREEN_FG));
        assertThat(written, containsString(CHILD_OUTPUT));
    }

    /**
     * Validate that {@code setFormattingInfo} and {@code getFormattingInfo}
     * (inherited from {@link FormattingConverter}) accept and return a non‑null
     * {@link FormatInfo} instance without side effects.
     */
    @Test
    public void testFormattingInfoPropagation() {
        FormatInfo fmtInfo = new FormatInfo(0, 10, true);
        converter.setFormattingInfo(fmtInfo);
        assertSame("FormattingInfo returned must be the same instance set earlier",
                fmtInfo, converter.getFormattingInfo());
    }
}
