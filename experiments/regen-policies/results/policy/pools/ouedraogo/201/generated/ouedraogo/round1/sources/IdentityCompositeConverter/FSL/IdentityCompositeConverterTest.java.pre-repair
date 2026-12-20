package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class IdentityCompositeConverterTest {

    /**
     * The {@code IdentityCompositeConverter} is expected to return the input string
     * unchanged. This test verifies that behaviour for a variety of typical and
     * edge‑case inputs.
     */
    @Test
    public void testTransformReturnsExactInput_StringValues() {
        IdentityCompositeConverter<Object> converter = new IdentityCompositeConverter<>();

        // normal string
        assertEquals("simple", converter.transform(new Object(), "simple"));

        // empty string
        assertEquals("", converter.transform(new Object(), ""));

        // whitespace only
        assertEquals("   ", converter.transform(new Object(), "   "));

        // string containing quotes
        assertEquals("\"quoted\"", converter.transform(new Object(), "\"quoted\""));

        // string containing special characters
        assertEquals("!@#$%^&*()_+-=[]{}|;:',.<>/?", 
                     converter.transform(new Object(), "!@#$%^&*()_+-=[]{}|;:',.<>/?"));

        // string with Unicode characters
        assertEquals("こんにちは世界", 
                     converter.transform(new Object(), "こんにちは世界"));
    }

    /**
     * The contract of {@code transform} does not explicitly forbid {@code null}
     * input. The implementation simply returns the supplied argument, so a
     * {@code null} should be propagated unchanged.
     */
    @Test
    public void testTransformReturnsNullWhenInputIsNull() {
        IdentityCompositeConverter<Object> converter = new IdentityCompositeConverter<>();
        assertNull(converter.transform(new Object(), null));
    }

    /**
     * Verify that the generic type parameter does not affect the behaviour of
     * {@code transform}. The method should ignore the event object entirely.
     */
    @Test
    public void testTransformIgnoresEventObject() {
        IdentityCompositeConverter<String> stringEventConverter = new IdentityCompositeConverter<>();
        IdentityCompositeConverter<Integer> integerEventConverter = new IdentityCompositeConverter<>();

        String input = "unchanged";

        // Both converters must return the same string irrespective of the event type
        assertEquals(input, stringEventConverter.transform("anyStringEvent", input));
        assertEquals(input, integerEventConverter.transform(12345, input));
    }

    /**
     * Although {@code IdentityCompositeConverter} does not alter the input,
     * it inherits the {@code convert} method from {@code CompositeConverter}.
     * When no child converter is set, the base implementation should return
     * {@code null} (the default behaviour of the parent class when the child is
     * absent). This test confirms that the method does not throw and returns
     * {@code null} in that scenario.
     */
    @Test
    public void testConvertReturnsNullWhenNoChildConverter() {
        IdentityCompositeConverter<Object> converter = new IdentityCompositeConverter<>();

        // No child converter has been set; convert should safely return null.
        assertNull(converter.convert(new Object()));
    }

    /**
     * When a child converter is supplied, {@code convert} must delegate to the
     * child, then apply {@code transform}. Because {@code IdentityCompositeConverter}
     * does not modify the string, the result should be identical to the child’s
     * output. To avoid mocking or subclassing library abstract classes (as per
     * the constraints), we use the concrete {@code LiteralConverter} that is part
     * of Logback’s public API. This class simply returns a fixed literal string.
     */
    @Test
    public void testConvertDelegatesToChildAndAppliesIdentityTransform() {
        // Create a concrete literal converter that always returns the same text.
        // LiteralConverter is a final concrete subclass of Converter provided by Logback.
        ch.qos.logback.core.pattern.LiteralConverter child = new ch.qos.logback.core.pattern.LiteralConverter();
        child.setLiteral("fixed-output");

        IdentityCompositeConverter<Object> converter = new IdentityCompositeConverter<>();
        converter.setChildConverter(child);

        // The result of convert should be exactly the child's literal.
        assertEquals("fixed-output", converter.convert(new Object()));
    }
}
