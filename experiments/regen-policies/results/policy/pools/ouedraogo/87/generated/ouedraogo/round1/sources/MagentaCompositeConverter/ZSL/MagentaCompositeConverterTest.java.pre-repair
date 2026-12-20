package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.MagentaCompositeConverter;
import ch.qos.logback.core.pattern.color.ForegroundCompositeConverterBase;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormattingConverter;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.List;
import java.util.ArrayList;
import java.lang.reflect.Method;

/**
 * Comprehensive JUnit 4 tests for {@link MagentaCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Correct foreground colour code retrieval.</li>
 *   <li>Transformation logic (wrapping of the input string).</li>
 *   <li>Interaction with a child {@link Converter} via {@code convert()}.</li>
 *   <li>Lifecycle methods inherited from {@link LifeCycle}.</li>
 *   <li>Option handling (list of options, first option).</li>
 *   <li>Basic {@code toString()} contract.</li>
 * </ul>
 *
 * The generic type used for the converter is {@code String} – any type would work
 * because the colour logic does not depend on the event instance.
 */
public class MagentaCompositeConverterTest {

    /**
     * Helper child converter that simply returns a constant string.
     */
    private static class ConstantStringConverter extends Converter<String> {
        private final String constant;

        ConstantStringConverter(String constant) {
            this.constant = constant;
        }

        @Override
        public String convert(String event) {
            return constant;
        }
    }

    /**
     * Verifies that the overridden {@code getForegroundColorCode} method returns
     * the exact constant defined in {@link ANSIConstants#MAGENTA_FG}.
     */
    @Test
    public void testGetForegroundColorCode() throws Exception {
        MagentaCompositeConverter<String> converter = new MagentaCompositeConverter<>();

        // The method is protected; use reflection to invoke it.
        Method method = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        String result = (String) method.invoke(converter, (Object) null);

        assertEquals("Foreground colour code should be the magenta constant",
                ANSIConstants.MAGENTA_FG, result);
    }

    /**
     * Ensures that the {@code transform} method prefixes the input with the magenta
     * colour code and appends the reset code (if any). The exact reset code is not
     * part of the public contract, therefore the test only asserts that the result
     * starts with the magenta code and contains the original payload.
     */
    @Test
    public void testTransformWrapsInput() throws Exception {
        MagentaCompositeConverter<String> converter = new MagentaCompositeConverter<>();

        // Access the protected transform method via reflection.
        Method transformMethod = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);

        String payload = "payload-text";
        String transformed = (String) transformMethod.invoke(converter, null, payload);

        // The transformed string must start with the magenta colour escape sequence.
        assertTrue("Result should start with magenta colour code",
                transformed.startsWith(ANSIConstants.MAGENTA_FG));

        // It must contain the original payload.
        assertThat("Result should contain the original payload", transformed, containsString(payload));
    }

    /**
     * Tests the full conversion chain: a child converter produces a string,
     * which is then wrapped by the magenta colour codes via {@code convert}.
     */
    @Test
    public void testConvertUsesChildConverterAndTransformation() {
        MagentaCompositeConverter<String> converter = new MagentaCompositeConverter<>();

        // Set a simple child that returns a known value.
        String childOutput = "child-output";
        converter.setChildConverter(new ConstantStringConverter(childOutput));

        // Perform conversion.
        String result = converter.convert(null);

        // Verify that the result starts with the magenta code.
        assertTrue("Converted result should start with magenta colour code",
                result.startsWith(ANSIConstants.MAGENTA_FG));

        // Verify that the child output is present inside the coloured string.
        assertThat("Converted result should contain child converter output",
                result, containsString(childOutput));
    }

    /**
     * Checks the lifecycle behaviour inherited from {@link LifeCycle}.
     */
    @Test
    public void testLifecycleMethods() {
        MagentaCompositeConverter<String> converter = new MagentaCompositeConverter<>();

        // Initially not started.
        assertFalse("Converter should not be started initially", converter.isStarted());

        // Start and verify.
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // Stop and verify.
        converter.stop();
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }

    /**
     * Validates option handling: setting an option list, retrieving the first
     * option and the full list.
     */
    @Test
    public void testOptionHandling() {
        MagentaCompositeConverter<String> converter = new MagentaCompositeConverter<>();

        List<String> options = new ArrayList<>();
        options.add("firstOption");
        options.add("secondOption");
        converter.setOptionList(options);

        // First option should be the first element.
        assertEquals("First option should be returned correctly",
                "firstOption", converter.getFirstOption());

        // The internal list should be identical to the one we supplied.
        assertSame("Option list reference should be preserved",
                options, converter.getOptionList());
    }

    /**
     * Ensures that {@code toString()} returns a non‑null, informative representation.
     */
    @Test
    public void testToStringProvidesMeaningfulInfo() {
        MagentaCompositeConverter<String> converter = new MagentaCompositeConverter<>();
        String description = converter.toString();

        assertNotNull("toString() must not return null", description);
        // The default implementation typically includes the class name.
        assertThat("toString() should contain class name",
                description, containsString(MagentaCompositeConverter.class.getSimpleName()));
    }
}
