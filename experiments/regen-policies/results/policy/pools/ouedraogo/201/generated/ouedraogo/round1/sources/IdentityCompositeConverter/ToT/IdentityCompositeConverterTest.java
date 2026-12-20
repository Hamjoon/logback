package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests for {@link IdentityCompositeConverter}.
 *
 * The {@code IdentityCompositeConverter} is a very small implementation whose
 * {@code transform} method simply returns the supplied input string unchanged.
 * The tests below verify that contract for a variety of inputs and also
 * exercise the public API inherited from {@link CompositeConverter} such as
 * child‑converter handling.
 *
 * No external mocking frameworks are used; only concrete classes that are
 * part of the public API are instantiated.
 */
public class IdentityCompositeConverterTest {

    /**
     * Helper method to create a fresh instance of the class under test.
     */
    private IdentityCompositeConverter<Object> newSUT() {
        return new IdentityCompositeConverter<>();
    }

    /**
     * Verify that {@code transform} returns the exact same {@code String}
     * instance that is passed in, for a typical non‑null, non‑empty value.
     */
    @Test
    public void transform_returnsSameString_forNormalInput() {
        IdentityCompositeConverter<Object> sut = newSUT();
        String input = "Hello, Logback!";
        String result = sut.transform(new Object(), input);
        assertSame("The same String instance should be returned", input, result);
    }

    /**
     * Verify that {@code transform} correctly handles an empty string.
     */
    @Test
    public void transform_returnsSameString_forEmptyInput() {
        IdentityCompositeConverter<Object> sut = newSUT();
        String input = "";
        String result = sut.transform(new Object(), input);
        assertEquals("Empty string should be returned unchanged", input, result);
        assertSame("The same empty String instance should be returned", input, result);
    }

    /**
     * Verify that {@code transform} correctly handles a {@code null} input.
     * The contract of the method does not forbid {@code null}, therefore the
     * implementation should simply return {@code null} unchanged.
     */
    @Test
    public void transform_returnsNull_whenInputIsNull() {
        IdentityCompositeConverter<Object> sut = newSUT();
        String result = sut.transform(new Object(), null);
        assertNull("Null input must result in null output", result);
    }

    /**
     * Verify that {@code transform} does not depend on the event object.
     * Supplying different event instances must not affect the returned value.
     */
    @Test
    public void transform_ignoresEventObject() {
        IdentityCompositeConverter<Object> sut = newSUT();
        String input = "Event‑agnostic test";

        String result1 = sut.transform(new Object(), input);
        String result2 = sut.transform(new StringBuilder("different event"), input);
        String result3 = sut.transform(null, input);

        assertSame("First call should return the same instance", input, result1);
        assertSame("Second call should return the same instance", input, result2);
        assertSame("Third call should return the same instance", input, result3);
    }

    /**
     * Verify that the child‑converter accessor methods work as declared in
     * {@link CompositeConverter}.  The test uses another concrete
     * {@code IdentityCompositeConverter} as the child because it is a concrete
     * implementation of {@code Converter}.
     */
    @Test
    public void childConverter_setAndGet_workCorrectly() {
        IdentityCompositeConverter<Object> parent = newSUT();
        IdentityCompositeConverter<Object> child = new IdentityCompositeConverter<>();

        // Initially there should be no child.
        assertNull("Initially child converter must be null", parent.getChildConverter());

        // Set the child and verify getter returns the same instance.
        parent.setChildConverter(child);
        assertSame("Getter must return the exact instance set via setter", child, parent.getChildConverter());

        // Reset to null and verify.
        parent.setChildConverter(null);
        assertNull("After resetting, child converter must be null again", parent.getChildConverter());
    }

    /**
     * Although the concrete implementation of {@code CompositeConverter.convert}
     * is not part of the supplied source, the contract is that it obtains the
     * string from the child converter (if present) and then applies
     * {@code transform}.  By wiring a child that returns a known constant we
     * can assert that {@code IdentityCompositeConverter.convert} returns that
     * same constant – effectively proving that the identity transformation is
     * applied.
     *
     * To avoid subclassing library abstract classes we use a *real* concrete
     * converter from the library: another {@code IdentityCompositeConverter}
     * that itself has a child converter which is a simple {@code ConstantConverter}
     * defined below.  The {@code ConstantConverter} is a minimal concrete
     * implementation that complies with the library contract without requiring
     * any external dependencies.
     */
    @Test
    public void convert_delegatesToChild_andReturnsUnchangedString() {
        // --- a tiny concrete Converter that always returns a constant string ---
        class ConstantConverter<E> extends Converter<E> {
            private final String constant;

            ConstantConverter(String constant) {
                this.constant = constant;
            }

            @Override
            public String convert(E event) {
                return constant;
            }
        }

        // Build the child chain: constant -> identity (child) -> identity (parent)
        ConstantConverter<Object> leaf = new ConstantConverter<>("fixed-output");
        IdentityCompositeConverter<Object> child = new IdentityCompositeConverter<>();
        child.setChildConverter(leaf);

        IdentityCompositeConverter<Object> parent = new IdentityCompositeConverter<>();
        parent.setChildConverter(child);

        // When we invoke convert on the parent, the constant should ripple up unchanged.
        String result = parent.convert(new Object());

        assertEquals("convert should return the constant string unchanged", "fixed-output", result);
    }

    /**
     * Verify that calling {@code convert} on an {@code IdentityCompositeConverter}
     * that has **no** child converter does not throw an exception and returns
     * {@code null}.  This aligns with the typical behaviour of the base class
     * which returns {@code null} when there is nothing to transform.
     */
    @Test
    public void convert_withoutChild_returnsNull() {
        IdentityCompositeConverter<Object> sut = newSUT();
        String result = sut.convert(new Object());
        assertNull("convert should return null when no child converter is set", result);
    }

    /**
     * The {@code toString} method is inherited from {@code Object} (or possibly
     * overridden in a superclass).  This test merely ensures that it does not
     * throw and returns a non‑null string, which is useful for debugging.
     */
    @Test
    public void toString_isNonNull() {
        IdentityCompositeConverter<Object> sut = newSUT();
        assertNotNull("toString() must not return null", sut.toString());
    }
}
