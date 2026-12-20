package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * JUnit‑4 test suite for {@link BoldWhiteCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>public method signatures extraction</li>
 *   <li>basic functionality of {@code getForegroundColorCode}</li>
 *   <li>behaviour of {@code convert} when a child converter is present</li>
 *   <li>edge‑case handling (null event, null child, child returning {@code null})</li>
 * </ul>
 */
public class BoldWhiteCompositeConverterTest {

    /**
     * Dummy {@link Converter} that simply returns a predefined string.
     */
    private static class DummyConverter extends Converter<String> {
        private final String toReturn;

        DummyConverter(String toReturn) {
            this.toReturn = toReturn;
        }

        @Override
        public String convert(String event) {
            return toReturn;
        }
    }

    /**
     * 1. Verify that the overridden method returns the expected ANSI colour code.
     */
    @Test
    public void testGetForegroundColorCode_nonNullEvent() {
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();
        String result = converter.getForegroundColorCode("anyEvent");
        assertEquals(ANSIConstants.BOLD + ANSIConstants.WHITE_FG, result);
    }

    /**
     * 2. The implementation does not use the event argument, therefore a {@code null}
     *    event must also yield the same constant.
     */
    @Test
    public void testGetForegroundColorCode_nullEvent() {
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();
        String result = converter.getForegroundColorCode(null);
        assertEquals(ANSIConstants.BOLD + ANSIConstants.WHITE_FG, result);
    }

    /**
     * 3. When a child converter is supplied, {@code convert} should wrap the child's
     *    output with the colour prefix returned by {@code getForegroundColorCode}.
     *    The exact suffix (reset code) is implementation‑dependent, therefore the
     *    test only asserts that the result starts with the expected prefix and
     *    contains the child's raw output.
     */
    @Test
    public void testConvert_withChildConverter() {
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();
        DummyConverter child = new DummyConverter("payload");
        converter.setChildConverter(child);
        converter.start(); // initialise life‑cycle if required

        String result = converter.convert("event");

        // Expected prefix
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.WHITE_FG;
        assertThat(result, startsWith(expectedPrefix));
        // Child's payload must be present somewhere after the prefix
        assertThat(result, containsString("payload"));
    }

    /**
     * 4. Edge case – child converter returns {@code null}.
     *    The contract of {@code CompositeConverter} is to treat a {@code null}
     *    child output as an empty string. The test therefore expects the result
     *    to consist only of the colour prefix (and possibly a reset suffix,
     *    which we cannot assert without knowing the constant). We verify that no
     *    {@link NullPointerException} is thrown and that the result still starts
     *    with the colour prefix.
     */
    @Test
    public void testConvert_childReturnsNull() {
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();
        DummyConverter child = new DummyConverter(null); // returns null
        converter.setChildConverter(child);
        converter.start();

        String result = converter.convert("event");

        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.WHITE_FG;
        assertNotNull("Result should not be null even when child returns null", result);
        assertThat(result, startsWith(expectedPrefix));
    }

    /**
     * 5. Edge case – no child converter is set.
     *    According to the base class implementation, a missing child should lead
     *    to a {@link NullPointerException} when {@code convert} tries to delegate
     *    the call. The test confirms that this exception is indeed thrown.
     */
    @Test(expected = NullPointerException.class)
    public void testConvert_withoutChildConverter_throwsNPE() {
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();
        // deliberately do NOT set a child converter
        converter.start();

        // This should raise NPE
        converter.convert("event");
    }

    /**
     * 6. Verify that the public API of the class matches the expected signatures.
     *    This is a compile‑time check; the test merely compiles if the signatures
     *    are correct.
     */
    @Test
    public void testPublicMethodSignatures() {
        // The class declares only one public method (inherited) plus the protected
        // override. We instantiate it to ensure the signatures are accessible.
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();

        // inherited public method from CompositeConverter
        assertThat(converter, instanceOf(ch.qos.logback.core.pattern.CompositeConverter.class));

        // protected method is accessible only inside the class hierarchy; we test it indirectly
        // via the public behaviour already covered above.
    }
}
