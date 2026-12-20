package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class FormatInfo_equals_Test {

    private FormatInfo defaultInfo;

    private FormatInfo infoA;

    private FormatInfo infoB;

    @BeforeEach
    void setupBeforeEach() {
        // defaultInfo uses the no‑arg constructor (min = Integer.MIN_VALUE,
        // max = Integer.MAX_VALUE, leftPad = true, leftTruncate = true)
        defaultInfo = new FormatInfo();
        // infoA and infoB will be created with the same values for the "equal"
        // test cases
        infoA = new FormatInfo(5, 10, false, true);
        infoB = new FormatInfo(5, 10, false, true);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC (not strictly necessary but keeps the pattern consistent)
        defaultInfo = null;
        infoA = null;
        infoB = null;
    }

    /**
     * Provides a stream of arguments for {@link #equals_parameterised(Object, boolean, String)}.
     *
     * <p>Each {@link Arguments} instance contains:
     * <ul>
     *   <li>The {@code other} object to compare with a freshly created {@link FormatInfo}
     *       having default values.</li>
     *   <li>The expected boolean result of {@code equals}.</li>
     *   <li>A short description used as the display name of the test case.</li>
     * </ul>
     * </p>
     */
    static Stream<Arguments> provideEqualsCases() {
        return Stream.of(// Identical values but different instance
        Arguments.of(new FormatInfo(Integer.MIN_VALUE, Integer.MAX_VALUE, true, true), true, "Identical field values (different instance) should be equal"), // Different min
        Arguments.of(new FormatInfo(10, Integer.MAX_VALUE, true, true), false, "Different 'min' value must cause inequality"), // Different max
        Arguments.of(new FormatInfo(Integer.MIN_VALUE, 100, true, true), false, "Different 'max' value must cause inequality"), // Different leftPad
        Arguments.of(new FormatInfo(Integer.MIN_VALUE, Integer.MAX_VALUE, false, true), false, "Different 'leftPad' flag must cause inequality"), // Different leftTruncate
        Arguments.of(new FormatInfo(Integer.MIN_VALUE, Integer.MAX_VALUE, true, false), false, "Different 'leftTruncate' flag must cause inequality"), // Null argument
        Arguments.of(null, false, "Null argument must return false"), // Argument of a different class
        Arguments.of("String object", false, "Object of unrelated class must return false"));
    }

    @Test
    void equals_sameInstance_returnsTrue() {
        assertTrue(defaultInfo.equals(defaultInfo), "An object must be equal to itself");
    }

    @Test
    void equals_nullObject_returnsFalse() {
        assertFalse(defaultInfo.equals(null), "Comparing with null must return false");
    }

    @Test
    void equals_differentClass_returnsFalse() {
        assertFalse(defaultInfo.equals("some string"), "Comparing with an object of a different class must return false");
    }

    @Test
    void equals_identicalValues_returnsTrue() {
        // infoA and infoB have identical constructor arguments
        assertTrue(infoA.equals(infoB), "Objects with identical field values must be equal");
        assertTrue(infoB.equals(infoA), "Equality must be symmetric");
    }

    @Test
    void equals_differentMin_returnsFalse() {
        FormatInfo differentMin = new FormatInfo(99, infoA.getMax(), infoA.isLeftPad(), infoA.isLeftTruncate());
        assertFalse(infoA.equals(differentMin), "Objects differing in 'min' must not be equal");
    }

    @Test
    void equals_differentMax_returnsFalse() {
        FormatInfo differentMax = new FormatInfo(infoA.getMin(), 999, infoA.isLeftPad(), infoA.isLeftTruncate());
        assertFalse(infoA.equals(differentMax), "Objects differing in 'max' must not be equal");
    }

    @Test
    void equals_differentLeftPad_returnsFalse() {
        FormatInfo differentLeftPad = new FormatInfo(infoA.getMin(), infoA.getMax(), !infoA.isLeftPad(), infoA.isLeftTruncate());
        assertFalse(infoA.equals(differentLeftPad), "Objects differing in 'leftPad' must not be equal");
    }

    @Test
    void equals_differentLeftTruncate_returnsFalse() {
        FormatInfo differentLeftTruncate = new FormatInfo(infoA.getMin(), infoA.getMax(), infoA.isLeftPad(), !infoA.isLeftTruncate());
        assertFalse(infoA.equals(differentLeftTruncate), "Objects differing in 'leftTruncate' must not be equal");
    }

    /**
     * Parameterised test that exercises all branches of {@code FormatInfo.equals(Object)}.
     *
     * @param other       the object to compare with a default {@link FormatInfo}
     * @param expected    the expected result of {@code equals}
     * @param description a short description displayed by the test runner
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("provideEqualsCases")
    void equals_parameterised(Object other, boolean expected, String description) {
        // The subject under test uses the default constructor (same values as the
        // JSON test matrix's "reference" object).
        FormatInfo subject = new FormatInfo();
        // Perform the equality check and assert the expected outcome.
        assertEquals(expected, subject.equals(other), description);
    }
}