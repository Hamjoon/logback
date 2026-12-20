package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.Context;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link YellowCompositeConverter}.
 *
 * The tests focus on the behaviour provided by the concrete class
 * (the colour code it returns) as well as the behaviour inherited from
 * {@link ForegroundCompositeConverterBase} – namely that the output of a
 * child {@link Converter} is wrapped with the correct ANSI escape sequence.
 *
 * No external libraries (e.g. Mockito) are used; a tiny concrete
 * {@link Converter} implementation is created to serve as a child.
 */
public class YellowCompositeConverterTest {

    /** Simple {@link Converter} that always returns a fixed string. */
    private static class FixedStringConverter extends Converter<Object> {
        private final String fixed;

        FixedStringConverter(String fixed) {
            this.fixed = fixed;
        }

        @Override
        public String convert(Object event) {
            return fixed;
        }
    }

    /** Helper to build a fresh instance of the class under test. */
    private YellowCompositeConverter<Object> createConverter() {
        return new YellowCompositeConverter<>();
    }

    @Test
    public void getForegroundColorCode_returnsYellowConstant() {
        YellowCompositeConverter<Object> conv = createConverter();

        // The method is protected – we are in the same package, so we can call it directly.
        String colourCode = conv.getForegroundColorCode(new Object());

        assertEquals("The colour code supplied by YellowCompositeConverter must be the YELLOW constant",
                ANSIConstants.YELLOW_FG, colourCode);
    }

    @Test
    public void transform_wrapsChildOutputWithYellowAnsiCodes() {
        YellowCompositeConverter<Object> conv = createConverter();

        // arrange a child that returns a known payload
        FixedStringConverter child = new FixedStringConverter("payload");
        conv.setChildConverter(child);

        // act – invoke the public convert() method which internally calls transform()
        String result = conv.convert(new Object());

        // assert – the result must contain the original payload
        assertNotNull("convert() must not return null when a child is present", result);
        assertTrue("Result must contain the child payload", result.contains("payload"));

        // The expected ANSI sequence is: ESC_START + YELLOW_FG + ESC_END   payload   ESC_START + "0" + ESC_END
        String expectedPrefix = ANSIConstants.ESC_START + ANSIConstants.YELLOW_FG + ANSIConstants.ESC_END;
        String expectedSuffix = ANSIConstants.ESC_START + ANSIConstants.RESET + ANSIConstants.ESC_END;

        assertTrue("Result must start with the yellow colour start sequence",
                result.startsWith(expectedPrefix));
        assertTrue("Result must end with the reset sequence",
                result.endsWith(expectedSuffix));
    }

    @Test
    public void convert_returnsNullWhenNoChildIsSet() {
        YellowCompositeConverter<Object> conv = createConverter();

        // No child converter is attached.
        String result = conv.convert(new Object());

        assertNull("When no child converter is defined, convert() should return null", result);
    }

    @Test
    public void converterCanBeStartedAndStoppedWithoutException() {
        YellowCompositeConverter<Object> conv = createConverter();

        // The start/stop lifecycle methods are defined in DynamicConverter.
        // They should be callable without throwing an exception even if the
        // converter has not been fully configured.
        conv.start();
        assertTrue("After start() the converter should report being started", conv.isStarted());

        conv.stop();
        assertFalse("After stop() the converter should report not being started", conv.isStarted());
    }

    @Test
    public void setAndGetContextWorks() {
        YellowCompositeConverter<Object> conv = createConverter();

        // Use a minimal stub Context implementation.
        Context dummyContext = new Context() {
            // All methods are no‑ops for the purpose of this test.
            @Override public String getName() { return "dummy"; }
            @Override public void setName(String name) {}
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void setContext(Context context) {}
            @Override public Context getContext() { return this; }
        };

        conv.setContext(dummyContext);
        assertSame("The context retrieved must be the one that was set", dummyContext, conv.getContext());
    }
}
