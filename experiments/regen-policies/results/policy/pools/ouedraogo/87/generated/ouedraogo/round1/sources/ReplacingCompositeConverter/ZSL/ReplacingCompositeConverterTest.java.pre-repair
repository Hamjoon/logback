package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Unit tests for {@link ReplacingCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Behaviour when no option list is supplied.</li>
 *   <li>Behaviour when the option list contains fewer than two elements.</li>
 *   <li>Successful initialisation with a valid option list.</li>
 *   <li>Transformation when the converter is started.</li>
 *   <li>Transformation when the converter is not started (should be a no‑op).</li>
 *   <li>Replacement using regular‑expression groups.</li>
 * </ul>
 *
 * All interactions use real Logback objects – no mocking or subclassing of library
 * abstract classes/interfaces is performed.
 */
public class ReplacingCompositeConverterTest {

    /**
     * Helper to invoke the protected {@code transform} method via reflection.
     */
    private String invokeTransform(ReplacingCompositeConverter<String> conv, String event, String input) throws Exception {
        Method m = ReplacingCompositeConverter.class.getDeclaredMethod("transform", Object.class, String.class);
        m.setAccessible(true);
        return (String) m.invoke(conv, event, input);
    }

    /**
     * Helper to read a private field via reflection.
     */
    private Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = ReplacingCompositeConverter.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    @Test
    public void testStartWithNullOptionList() throws Exception {
        ReplacingCompositeConverter<String> conv = new ReplacingCompositeConverter<>();

        // Do NOT set an option list – it remains null.
        conv.start();

        // Converter must not be marked as started.
        assertFalse("Converter should not be started when option list is null", conv.isStarted());

        // transform must return the original string unchanged.
        String original = "noChange";
        String result = invokeTransform(conv, null, original);
        assertEquals("When not started, transform should return the input unchanged", original, result);
    }

    @Test
    public void testStartWithInsufficientOptions() throws Exception {
        ReplacingCompositeConverter<String> conv = new ReplacingCompositeConverter<>();

        // Provide only one option (regex) – the replacement is missing.
        conv.setOptionList(Collections.singletonList("\\d+"));
        conv.start();

        assertFalse("Converter should not be started with fewer than two options", conv.isStarted());

        String original = "12345";
        String result = invokeTransform(conv, null, original);
        assertEquals("When not started, transform should return the input unchanged", original, result);
    }

    @Test
    public void testStartWithValidOptionsAndSimpleReplacement() throws Exception {
        ReplacingCompositeConverter<String> conv = new ReplacingCompositeConverter<>();

        List<String> opts = Arrays.asList("\\d+", "#");
        conv.setOptionList(opts);
        conv.start();

        assertTrue("Converter should be started with valid options", conv.isStarted());

        // Verify internal fields are correctly initialised.
        assertEquals("Regex field must match the first option", "\\d+", getPrivateField(conv, "regex"));
        assertEquals("Replacement field must match the second option", "#", getPrivateField(conv, "replacement"));
        assertNotNull("Pattern must be compiled", getPrivateField(conv, "pattern"));

        // Perform a transformation.
        String input = "a1b22c333";
        String expected = "a#b##c###";
        String actual = invokeTransform(conv, null, input);
        assertEquals("All digit sequences should be replaced by '#'", expected, actual);
    }

    @Test
    public void testTransformWhenNotStarted() throws Exception {
        ReplacingCompositeConverter<String> conv = new ReplacingCompositeConverter<>();

        // No start() call – converter remains not started.
        assertFalse(conv.isStarted());

        String input = "sample123text";
        String result = invokeTransform(conv, null, input);
        assertEquals("When not started, transform must be a no‑op", input, result);
    }

    @Test
    public void testReplacementUsingCaptureGroups() throws Exception {
        ReplacingCompositeConverter<String> conv = new ReplacingCompositeConverter<>();

        // Regex with two capture groups; replacement swaps them.
        List<String> opts = Arrays.asList("(\\w)(\\w+)", "$2$1");
        conv.setOptionList(opts);
        conv.start();

        assertTrue("Converter should be started with proper group‑based options", conv.isStarted());

        String input = "abcde fghij";
        // Expected: "bcdea ijfgh"
        String expected = "bcdea ijfgh";
        String actual = invokeTransform(conv, null, input);
        assertEquals("Capture groups should be reordered according to the replacement pattern", expected, actual);
    }
}
