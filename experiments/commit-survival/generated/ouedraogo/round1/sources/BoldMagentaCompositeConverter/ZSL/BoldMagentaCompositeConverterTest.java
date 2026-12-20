package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class BoldMagentaCompositeConverterTest {

    /**
     * Helper method to create a fresh instance of the converter under test.
     */
    private BoldMagentaCompositeConverter<Object> newConverter() {
        return new BoldMagentaCompositeConverter<>();
    }

    /**
     * Verify that the protected {@code getForegroundColorCode} method returns the exact
     * concatenation of the BOLD and MAGENTA foreground ANSI constants.
     */
    @Test
    public void testGetForegroundColorCode() throws Exception {
        BoldMagentaCompositeConverter<Object> converter = newConverter();

        // Access the protected method via reflection
        Method method = BoldMagentaCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);

        String result = (String) method.invoke(converter, new Object());

        assertEquals(
                "Foreground color code must be BOLD + MAGENTA_FG",
                ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG,
                result);
    }

    /**
     * The {@code transform} method (inherited from {@link ForegroundCompositeConverterBase})
     * should prefix the supplied text with the colour code returned by
     * {@code getForegroundColorCode}.  The test invokes it directly via reflection
     * and checks the resulting format.
     */
    @Test
    public void testTransformPrefixesWithColorCode() throws Exception {
        BoldMagentaCompositeConverter<Object> converter = newConverter();

        Method transformMethod = BoldMagentaCompositeConverter.class
                .getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);

        String payload = "originalMessage";
        String transformed = (String) transformMethod.invoke(converter, new Object(), payload);

        // The transformed string must start with the colour code
        assertTrue("Transformed output should start with colour code",
                transformed.startsWith(ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG));

        // The original payload must be present after the colour code
        assertTrue("Transformed output should contain the original payload",
                transformed.contains(payload));
    }

    /**
     * When a child converter is attached, {@code convert} should delegate to the child
     * and then apply the colour transformation.  This test supplies a simple child
     * converter that returns a known constant string.
     */
    @Test
    public void testConvertUsesChildAndAddsColorCode() {
        BoldMagentaCompositeConverter<Object> converter = newConverter();

        // Simple child converter that returns a deterministic string
        Converter<Object> child = new Converter<Object>() {
            @Override
            public String convert(Object event) {
                return "CHILD_OUTPUT";
            }
        };

        converter.setChildConverter(child);

        String result = converter.convert(new Object());

        // The result must contain the child output
        assertTrue("Result must contain the child converter output",
                result.contains("CHILD_OUTPUT"));

        // It must start with the colour code supplied by the subclass
        assertTrue("Result must start with the expected ANSI colour code",
                result.startsWith(ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG));
    }

    /**
     * Verify the basic LifeCycle contract: {@code start} sets the started flag,
     * {@code stop} clears it, and {@code isStarted} reflects the current state.
     */
    @Test
    public void testLifeCycleMethods() {
        BoldMagentaCompositeConverter<Object> converter = newConverter();

        assertFalse("Initially the converter must not be started", converter.isStarted());

        converter.start();
        assertTrue("After start() the converter must be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() the converter must not be started", converter.isStarted());
    }

    /**
     * The option handling methods are defined in {@link DynamicConverter}.  This
     * test ensures that {@code setOptionList}, {@code getFirstOption} and
     * {@code getOptionList} work as expected.
     */
    @Test
    public void testOptionListHandling() {
        BoldMagentaCompositeConverter<Object> converter = newConverter();

        List<String> opts = Arrays.asList("firstOption", "secondOption");
        converter.setOptionList(opts);

        assertEquals("getFirstOption should return the first element",
                "firstOption", converter.getFirstOption());

        assertEquals("getOptionList should return the same list that was set",
                opts, converter.getOptionList());
    }

    /**
     * The {@code toString} implementation in {@link CompositeConverter}
     * should never return {@code null}.  This simple sanity check guards against
     * accidental regressions.
     */
    @Test
    public void testToStringNeverNull() {
        BoldMagentaCompositeConverter<Object> converter = newConverter();
        assertNotNull("toString() must never return null", converter.toString());
    }

    /**
     * Ensure that the converter correctly implements {@link ContextAware}
     * methods without throwing.  The test sets a dummy {@link Context} and
     * verifies that the getter returns the same instance.
     */
    @Test
    public void testContextAwareImplementation() {
        BoldMagentaCompositeConverter<Object> converter = newConverter();

        // Use a minimal stub for Context (no behaviour needed for this test)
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
            @Override public void addObject(Object o) {}
            @Override public void reset() {}
        };

        // No exception should be thrown
        converter.setContext(dummyContext);
        assertSame("Context getter must return the same instance that was set",
                dummyContext, converter.getContext());
    }
}
