package ch.qos.logback.core.pattern.color;
import ch.qos.logback.core.pattern.Converter;


import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class BoldBlueCompositeConverterTest {

    /**
     * A very small concrete {@link Converter} implementation that simply returns a fixed string.
     */
    private static class SimpleConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return "simple-output";
        }
    }

    /**
     * Tests the protected {@code getForegroundColorCode} method directly via reflection.
     * The method must always return the ANSI sequence for bold blue irrespective of the
     * supplied event (the event is not used by the implementation).
     */
    @Test
    public void testGetForegroundColorCode_returnsBoldBlue() throws Exception {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();

        Method method = BoldBlueCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);

        String code = (String) method.invoke(converter, new Object());
        assertEquals(ANSIConstants.BOLD + ANSIConstants.BLUE_FG, code);
    }

    /**
     * Verifies that {@code convert(..)} correctly delegates to the child converter,
     * then wraps the child output with the expected ANSI colour codes.
     */
    @Test
    public void testConvertWrapsChildOutputWithColorCodes() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        SimpleConverter child = new SimpleConverter();

        converter.setChildConverter(child);
        String result = converter.convert(null); // the event is irrelevant for colour code

        // The result must start with the bold‑blue prefix.
        assertTrue("Result should start with bold‑blue ANSI code",
                result.startsWith(ANSIConstants.BOLD + ANSIConstants.BLUE_FG));

        // The child output must be present somewhere in the result.
        assertTrue("Result should contain the child converter output",
                result.contains("simple-output"));
    }

    /**
     * If no child converter is configured {@code convert(..)} should return {@code null}
     * (the behaviour of the superclass when the child is {@code null}).
     */
    @Test
    public void testConvertWithNullChildReturnsNull() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        converter.setChildConverter(null);
        assertNull("convert() should return null when child converter is null",
                converter.convert(null));
    }

    /**
     * Basic lifecycle testing – start, stop and {@code isStarted()}.
     */
    @Test
    public void testLifecycleMethods() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();

        assertFalse("Initially the converter must not be started", converter.isStarted());

        converter.start();
        assertTrue("Converter should report started after start()", converter.isStarted());

        converter.stop();
        assertFalse("Converter should report not started after stop()", converter.isStarted());
    }

    /**
     * Checks that option handling works as defined in {@link DynamicConverter}.
     * The first option should be retrievable via {@code getFirstOption()} and the
     * full list via {@code getOptionList()}.
     */
    @Test
    public void testOptionListHandling() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();

        List<String> options = Collections.singletonList("firstOption");
        converter.setOptionList(options);

        assertEquals("The first option should be returned correctly",
                "firstOption", converter.getFirstOption());
        assertEquals("The option list should be stored unchanged",
                options, converter.getOptionList());
    }

    /**
     * Verifies that the converter participates correctly in the {@link ContextAware}
     * contract.
     */
    @Test
    public void testContextAware() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();

        Context mockContext = Mockito.mock(Context.class);
        converter.setContext(mockContext);

        assertSame("The context retrieved must be the one that was set",
                mockContext, converter.getContext());
    }
}
