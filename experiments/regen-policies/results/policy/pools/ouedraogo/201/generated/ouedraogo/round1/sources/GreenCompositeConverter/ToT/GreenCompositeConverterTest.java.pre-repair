package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class GreenCompositeConverterTest {

    /**
     * Simple concrete {@link Converter} used as a child converter in the tests.
     * It just returns the string supplied at construction time.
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

        // The default implementation of write() in {@link Converter}
        // simply appends the result of convert() to the buffer,
        // which is sufficient for our tests.
    }

    /**
     * Exposes the protected {@code transform} method of {@link GreenCompositeConverter}
     * so that it can be called directly from the test code.
     */
    private static class ExposedGreenCompositeConverter extends GreenCompositeConverter<Object> {
        @Override
        public String transform(Object event, String in) {
            return super.transform(event, in);
        }

        @Override
        public String getForegroundColorCode(Object event) {
            // delegate to the original implementation – this also lets us
            // verify that the method really returns {@code ANSIConstants.GREEN_FG}
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode_returnsGreenConstant() {
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();
        // The method is protected in the superclass, but we can reach it
        // through a subclass that makes it public.
        String code = ((ForegroundCompositeConverterBase<Object>) converter)
                .getForegroundColorCode(new Object());
        assertNotNull("The foreground color code must not be null", code);
        assertEquals("The foreground color code must be the GREEN constant",
                ANSIConstants.GREEN_FG, code);
    }

    @Test
    public void testTransformWrapsChildOutputWithGreenAnsiCodes() {
        ExposedGreenCompositeConverter converter = new ExposedGreenCompositeConverter();
        StubConverter child = new StubConverter("payload");
        converter.setChildConverter(child);

        // The event object is irrelevant for the current implementation;
        // we use a simple string.
        Object event = "any-event";

        // Call the protected transform method via the exposed subclass.
        String transformed = converter.transform(event, "payload");

        // The expected format (based on Logback's ForegroundCompositeConverterBase)
        // is: GREEN_FG + payload + ANSIConstants.DEFAULT_FG
        // Since the reset code is not part of the public contract we only
        // assert that the GREEN code and the original payload are present
        // and that the result length is greater than the payload length.
        assertThat(transformed, allOf(
                containsString(ANSIConstants.GREEN_FG),
                containsString("payload")
        ));
        assertTrue("Result should be longer than the original payload",
                transformed.length() > "payload".length());
    }

    @Test
    public void testConvertUsesChildConverterAndAddsGreenCode() {
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();
        StubConverter child = new StubConverter("msg");
        converter.setChildConverter(child);

        Object event = new Object();
        String result = converter.convert(event);

        // The result must contain the GREEN ANSI code and the child's output.
        assertThat(result, allOf(
                containsString(ANSIConstants.GREEN_FG),
                containsString("msg")
        ));
    }

    @Test
    public void testConvertWhenChildReturnsNullProducesOnlyColorCode() {
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();
        // Child that deliberately returns null.
        StubConverter child = new StubConverter(null);
        converter.setChildConverter(child);

        Object event = new Object();
        String result = converter.convert(event);

        // The contract of CompositeConverter is to treat a null child result as an empty string.
        // Therefore the output should consist of the GREEN code (and possibly a reset code),
        // but must not contain the literal string "null".
        assertThat(result, containsString(ANSIConstants.GREEN_FG));
        assertThat(result, not(containsString("null")));
    }

    @Test
    public void testLifecycleMethodsDelegateToBaseImplementation() {
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();

        // Initially the converter is not started.
        assertFalse("Converter should not be started before start()", converter.isStarted());

        // Start the component and verify the state.
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // Stop the component and verify the state.
        converter.stop();
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }

    @Test
    public void testFormattingInfoPropagationDoesNotAffectColorWrapping() {
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();
        StubConverter child = new StubConverter("data");
        converter.setChildConverter(child);

        // Set a non‑default formatting info; the color wrapping must remain unchanged.
        FormatInfo fmt = new FormatInfo();
        fmt.setMinLength(10);
        fmt.setMaxLength(20);
        fmt.setLeftPad(true);
        converter.setFormattingInfo(fmt);

        Object event = new Object();
        String result = converter.convert(event);

        // Verify that the formatting info does not strip the color code.
        assertThat(result, containsString(ANSIConstants.GREEN_FG));
        assertThat(result, containsString("data"));
    }

    @Test
    public void testContextAwareMethodsDoNotThrow() {
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();
        // Use a dummy context implementation – the real Context interface
        // has many methods but we only need a concrete instance.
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
            @Override public java.util.List<ch.qos.logback.core.spi.LifeCycle> getInstanceListenerList() { return null; }
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return false; }
        };

        // The methods should accept the context without throwing.
        converter.setContext(dummyContext);
        assertSame("Context must be stored correctly", dummyContext, converter.getContext());

        // The status/info/warn/error methods are no‑ops for this test;
        // we just ensure they do not raise exceptions.
        converter.addInfo("info");
        converter.addWarn("warn");
        converter.addError("error");
    }
}
