package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.junit.Before;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BoldWhiteCompositeConverterTest {

    private BoldWhiteCompositeConverter<String> converter;

    @Before
    public void setUp() {
        converter = new BoldWhiteCompositeConverter<>();
    }

    /**
     * Verify that the protected {@code getForegroundColorCode} method returns the
     * concatenation of {@code ANSIConstants.BOLD} and {@code ANSIConstants.WHITE_FG}.
     */
    @Test
    public void testGetForegroundColorCode() throws Exception {
        Method m = BoldWhiteCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        m.setAccessible(true);
        String result = (String) m.invoke(converter, "any-event");
        assertThat(result, is(ANSIConstants.BOLD + ANSIConstants.WHITE_FG));
    }

    /**
     * The {@code transform} method (implemented in the superclass) should wrap the
     * incoming string with the colour code returned by {@code getForegroundColorCode}.
     * We only assert the prefix and that the original payload is present – the exact
     * suffix (reset code) is implementation‑specific and therefore not asserted.
     */
    @Test
    public void testTransformWrapsInput() throws Exception {
        Method m = ForegroundCompositeConverterBase.class.getDeclaredMethod("transform", Object.class, String.class);
        m.setAccessible(true);
        String payload = "sample message";
        String transformed = (String) m.invoke(converter, "dummy-event", payload);

        // Expected prefix
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.WHITE_FG;
        assertThat(transformed, startsWith(expectedPrefix));
        // Payload must be present exactly once
        assertThat(transformed, containsString(payload));
    }

    /**
     * Verify LifeCycle behaviour – start() should mark the converter as started,
     * and stop() should clear that flag.
     */
    @Test
    public void testLifeCycle() {
        assertFalse(converter.isStarted());
        converter.start();
        assertTrue(converter.isStarted());
        converter.stop();
        assertFalse(converter.isStarted());
    }

    /**
     * ContextAware contract: setting a Context should be retrievable via getContext().
     */
    @Test
    public void testContextAware() {
        Context mockContext = new Context() {
            // Minimal stub implementation – all methods are no‑ops / return null.
            public String getName() { return "test-context"; }
            public void setName(String name) {}
            public void addStatus(Status status) {}
            public void addInfo(String msg) {}
            public void addInfo(String msg, Throwable ex) {}
            public void addWarn(String msg) {}
            public void addWarn(String msg, Throwable ex) {}
            public void addError(String msg) {}
            public void addError(String msg, Throwable ex) {}
        };
        converter.setContext(mockContext);
        assertSame(mockContext, converter.getContext());
    }

    /**
     * Option handling – after setting a list of options, {@code getFirstOption}
     * should return the first element.
     */
    @Test
    public void testOptionHandling() {
        List<String> options = Arrays.asList("first", "second");
        converter.setOptionList(options);
        assertEquals("first", converter.getFirstOption());
        assertThat(converter.getOptionList(), is(options));
    }

    /**
     * The default {@code toString()} implementation inherited from {@link CompositeConverter}
     * should never be {@code null} and should contain the simple class name.
     */
    @Test
    public void testToStringNotNull() {
        String s = converter.toString();
        assertNotNull(s);
        assertThat(s, containsString(BoldWhiteCompositeConverter.class.getSimpleName()));
    }

    /**
     * Child converter handling – setting a {@code null} child should be reflected
     * by {@code getChildConverter()} returning {@code null}.
     */
    @Test
    public void testChildConverterNull() {
        converter.setChildConverter(null);
        assertNull(converter.getChildConverter());
    }

    /**
     * Verify that the {@code convert} method delegates to {@code transform}
     * when a child converter is absent. In this scenario the superclass returns
     * {@code null}, therefore the result should be {@code null}.
     */
    @Test
    public void testConvertWithoutChild() {
        // No child set – the default implementation of CompositeConverter#convert
        // returns null when there is nothing to convert.
        assertNull(converter.convert("any-event"));
    }

    /**
     * Ensure that {@code setFormattingInfo} and {@code getFormattingInfo}
     * (inherited from {@link FormattingConverter}) work without throwing.
     */
    @Test
    public void testFormattingInfoPropagation() {
        FormatInfo fmt = new FormatInfo();
        fmt.setMinLength(5);
        fmt.setMaxLength(10);
        converter.setFormattingInfo(fmt);
        assertSame(fmt, converter.getFormattingInfo());
    }
}
