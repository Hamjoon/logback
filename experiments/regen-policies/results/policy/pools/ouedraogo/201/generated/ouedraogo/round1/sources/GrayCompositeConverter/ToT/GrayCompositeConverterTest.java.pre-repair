package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class GrayCompositeConverterTest {

    /**
     * The {@link GrayCompositeConverter} only overrides {@code getForegroundColorCode}.
     * This test verifies that the method always returns the expected ANSI sequence,
     * regardless of the event object (including {@code null}).
     */
    @Test
    public void getForegroundColorCode_returnsBoldBlack_forAnyEvent() {
        GrayCompositeConverter<Object> converter = new GrayCompositeConverter<>();

        // Normal (non‑null) event
        String code = converter.getForegroundColorCode(new Object());
        assertEquals(ANSIConstants.BOLD + ANSIConstants.BLACK_FG, code);

        // Null event – the implementation must not depend on the argument
        String codeWithNull = converter.getForegroundColorCode(null);
        assertEquals(ANSIConstants.BOLD + ANSIConstants.BLACK_FG, codeWithNull);
    }

    /**
     * The converter inherits the {@link LifeCycle} methods from {@link DynamicConverter}.
     * A freshly created instance must be stopped, become started after {@code start()},
     * and stop again after {@code stop()}.
     */
    @Test
    public void lifecycle_startAndStop_behaveCorrectly() {
        GrayCompositeConverter<Object> converter = new GrayCompositeConverter<>();

        // By default it is not started
        assertFalse("Converter should be stopped initially", converter.isStarted());

        // Start it and verify state
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // Stop it and verify state again
        converter.stop();
        assertFalse("Converter should be stopped after stop()", converter.isStarted());
    }

    /**
     * {@link DynamicConverter} provides option handling. The test makes sure that
     * {@code setOptionList} and {@code getFirstOption} work as specified.
     */
    @Test
    public void optionList_handling_returnsFirstOption() {
        GrayCompositeConverter<Object> converter = new GrayCompositeConverter<>();

        List<String> options = Arrays.asList("firstOption", "secondOption");
        converter.setOptionList(options);

        assertEquals("The first option should be returned", "firstOption", converter.getFirstOption());

        // Also verify that the internal list is the same instance (no copy is required by the contract)
        assertSame("Option list reference should be preserved", options, converter.getOptionList());
    }

    /**
     * The {@code transform} method is defined in {@link ForegroundCompositeConverterBase}.
     * It is {@code protected}, therefore we access it via reflection.
     * The expected contract (as implemented by the library) is:
     * <pre>
     *   return getForegroundColorCode(event) + in + ANSIConstants.DEFAULT_FG;
     * </pre>
     * We assert that the returned string starts with the colour code, contains the original
     * text, and ends with the default reset code.
     */
    @Test
    public void transform_wrapsInputWithAnsiCodes() throws Exception {
        GrayCompositeConverter<String> converter = new GrayCompositeConverter<>();

        // Obtain the protected method via reflection
        Method transformMethod = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);

        String original = "payload";
        String result = (String) transformMethod.invoke(converter, "anyEvent", original);

        // Expected prefix and suffix according to ANSIConstants
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.BLACK_FG;
        String expectedSuffix = ANSIConstants.DEFAULT_FG; // reset / default colour

        assertTrue("Result should start with the colour prefix", result.startsWith(expectedPrefix));
        assertTrue("Result should contain the original payload", result.contains(original));
        assertTrue("Result should end with the default colour suffix", result.endsWith(expectedSuffix));
    }

    /**
     * Verify that calling {@code convert} when no child converter has been set does not
     * throw an exception and simply returns {@code null}. This behaviour is defined in
     * {@link CompositeConverter#convert(Object)} – it delegates to the child if present,
     * otherwise returns {@code null}.
     */
    @Test
    public void convert_withoutChild_returnsNull() {
        GrayCompositeConverter<Object> converter = new GrayCompositeConverter<>();

        // No child converter has been attached
        assertNull("convert should return null when child is not set", converter.convert(new Object()));
    }

    /**
     * Ensure that {@code toString} does not throw and returns a non‑null description.
     * The actual format is not part of the public contract, but a useful sanity check.
     */
    @Test
    public void toString_isNonNull() {
        GrayCompositeConverter<Object> converter = new GrayCompositeConverter<>();
        assertNotNull("toString must never return null", converter.toString());
    }

    /**
     * Confirm that the converter can be associated with a {@link Context} without
     * causing any side‑effects. The method is part of {@link ContextAware}.
     */
    @Test
    public void contextAware_setAndGetContext_work() {
        GrayCompositeConverter<Object> converter = new GrayCompositeConverter<>();
        Context dummyContext = new Context() {
            // Minimal stub implementation – all methods are no‑ops
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public Context getContext() { return this; }
            @Override public void setContext(Context context) {}
        };

        converter.setContext(dummyContext);
        assertSame("The context retrieved should be the same instance that was set",
                dummyContext, converter.getContext());
    }
}
