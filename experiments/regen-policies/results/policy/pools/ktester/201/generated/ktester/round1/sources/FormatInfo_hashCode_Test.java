package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class FormatInfo_hashCode_Test {

    /**
     * Helper that reproduces the algorithm used in {@link FormatInfo#hashCode()}.
     */
    private static int expectedHash(int min, int max, boolean leftPad, boolean leftTruncate) {
        int result = min;
        result = 31 * result + max;
        result = 31 * result + (leftPad ? 1 : 0);
        result = 31 * result + (leftTruncate ? 1 : 0);
        return result;
    }

    /**
     * Creates a {@link FormatInfo} instance and mutates it via the public setters.
     */
    private static FormatInfo buildInfo(int min, int max, boolean leftPad, boolean leftTruncate) {
        FormatInfo info = new FormatInfo();
        info.setMin(min);
        info.setMax(max);
        info.setLeftPad(leftPad);
        info.setLeftTruncate(leftTruncate);
        return info;
    }

    static Stream<Arguments> defaultFlagCombinationsProvider() {
        return Stream.of(// All true
        arguments(Integer.MIN_VALUE, Integer.MAX_VALUE, true, true, -929), // leftPad false, leftTruncate true
        arguments(Integer.MIN_VALUE, Integer.MAX_VALUE, false, true, -960), // leftPad true, leftTruncate false
        arguments(Integer.MIN_VALUE, Integer.MAX_VALUE, true, false, -930), // both false
        arguments(Integer.MIN_VALUE, Integer.MAX_VALUE, false, false, -961));
    }

    static Stream<Arguments> customNumericBoundsProvider() {
        return Stream.of(arguments(0, 0, true, true, 32), arguments(5, 10, false, false, 158565), arguments(Integer.MAX_VALUE, Integer.MIN_VALUE, true, true, -29759));
    }

    static Stream<Arguments> mixedFlagSmallSymmetricBoundsProvider() {
        return Stream.of(arguments(-1, 1, true, true, -28798), arguments(-1, 1, false, true, -28829), arguments(-1, 1, true, false, -28799), arguments(-1, 1, false, false, -930));
    }

    static Stream<Arguments> extremeMinValuesProvider() {
        // Corrected expected hash values (computed with the same algorithm as FormatInfo.hashCode())
        return Stream.of(arguments(Integer.MIN_VALUE, 0, true, true, -1187413616), arguments(Integer.MIN_VALUE, Integer.MIN_VALUE, false, false, 960039000));
    }

    static Stream<Arguments> extremeMaxValuesProvider() {
        return Stream.of(arguments(0, Integer.MAX_VALUE, true, false, 2147482718), arguments(0, Integer.MAX_VALUE, false, true, 2147482688), arguments(Integer.MAX_VALUE, Integer.MAX_VALUE, false, false, -992));
    }

    @Test
    void hashCode_defaultConstructor_matchesManualComputation() {
        // given
        // defaults: min = Integer.MIN_VALUE, max = Integer.MAX_VALUE,
        FormatInfo info = new FormatInfo();
        // leftPad = true, leftTruncate = true
        // when
        int actual = info.hashCode();
        // then
        int expected = expectedHash(Integer.MIN_VALUE, Integer.MAX_VALUE, true, true);
        assertEquals(expected, actual, "hashCode() should follow the documented algorithm for the default constructor");
    }

    @Test
    void hashCode_allArgsConstructor_matchesManualComputation() {
        // given
        int min = -10;
        int max = 20;
        boolean leftPad = false;
        boolean leftTruncate = true;
        // The class provides a constructor with all arguments (as used in the original tests)
        FormatInfo info = new FormatInfo(min, max, leftPad, leftTruncate);
        // when
        int actual = info.hashCode();
        // then
        int expected = expectedHash(min, max, leftPad, leftTruncate);
        assertEquals(expected, actual, "hashCode() should correctly incorporate all constructor arguments");
    }

    @Test
    void hashCode_equalObjects_haveSameHashCode() {
        // given
        FormatInfo a = new FormatInfo(5, 15, false, false);
        FormatInfo b = new FormatInfo(5, 15, false, false);
        // when / then
        assertEquals(a, b, "Objects with identical state must be equal");
        assertEquals(a.hashCode(), b.hashCode(), "Equal objects must return the same hash code");
    }

    @Test
    void hashCode_differentObjects_mostLikelyDifferentHashCodes() {
        // given
        FormatInfo a = new FormatInfo(1, 2, true, true);
        // only leftPad differs
        FormatInfo b = new FormatInfo(1, 2, false, true);
        // when / then
        assertNotEquals(a, b, "Objects with different state should not be equal");
        // While hash collisions are possible, the probability for this simple change is negligible.
        assertNotEquals(a.hashCode(), b.hashCode(), "Objects that differ in at least one field should usually produce different hash codes");
    }

    @ParameterizedTest(name = "[{index}] min={0}, max={1}, leftPad={2}, leftTruncate={3} → expected={4}")
    @MethodSource("defaultFlagCombinationsProvider")
    void hashCode_defaultFlagCombinations(int min, int max, boolean leftPad, boolean leftTruncate, int expected) {
        FormatInfo info = buildInfo(min, max, leftPad, leftTruncate);
        assertEquals(expected, info.hashCode(), "hashCode() did not match the manually pre‑computed value");
    }

    @ParameterizedTest(name = "[{index}] min={0}, max={1}, leftPad={2}, leftTruncate={3} → expected={4}")
    @MethodSource("customNumericBoundsProvider")
    void hashCode_customNumericBounds(int min, int max, boolean leftPad, boolean leftTruncate, int expected) {
        FormatInfo info = buildInfo(min, max, leftPad, leftTruncate);
        assertEquals(expected, info.hashCode(), "hashCode() did not match the expected value for custom numeric bounds");
    }

    @ParameterizedTest(name = "[{index}] min={0}, max={1}, leftPad={2}, leftTruncate={3} → expected={4}")
    @MethodSource("mixedFlagSmallSymmetricBoundsProvider")
    void hashCode_mixedFlagSmallSymmetricBounds(int min, int max, boolean leftPad, boolean leftTruncate, int expected) {
        FormatInfo info = buildInfo(min, max, leftPad, leftTruncate);
        assertEquals(expected, info.hashCode(), "hashCode() mismatch for mixed flag combination with small symmetric bounds");
    }

    @ParameterizedTest(name = "[{index}] min={0}, max={1}, leftPad={2}, leftTruncate={3} → expected={4}")
    @MethodSource("extremeMinValuesProvider")
    void hashCode_extremeMinValues(int min, int max, boolean leftPad, boolean leftTruncate, int expected) {
        FormatInfo info = buildInfo(min, max, leftPad, leftTruncate);
        assertEquals(expected, info.hashCode(), "hashCode() overflow handling with extreme min values failed");
    }

    @ParameterizedTest(name = "[{index}] min={0}, max={1}, leftPad={2}, leftTruncate={3} → expected={4}")
    @MethodSource("extremeMaxValuesProvider")
    void hashCode_extremeMaxValues(int min, int max, boolean leftPad, boolean leftTruncate, int expected) {
        FormatInfo info = buildInfo(min, max, leftPad, leftTruncate);
        assertEquals(expected, info.hashCode(), "hashCode() overflow handling with extreme max values failed");
    }

    @Test
    void hashCode_asymmetricPositiveNegativeBounds() {
        // Positive min, negative max, leftPad true, leftTruncate false
        FormatInfo info = buildInfo(12345, -12345, true, false);
        int expected = 11480881;
        assertEquals(expected, info.hashCode(), "hashCode() with asymmetric bounds did not match expected value");
    }

    @Test
    void hashCode_equalsContract_sameState_sameHash() {
        // Both objects have identical field values
        FormatInfo a = buildInfo(7, 12, true, false);
        FormatInfo b = buildInfo(7, 12, true, false);
        assertEquals(a, b, "Objects with identical state must be equal");
        assertEquals(a.hashCode(), b.hashCode(), "Equal objects must return the same hash code");
    }

    @Test
    void hashCode_equalsContract_differentFlag_differentHash() {
        // c differs only in leftTruncate (true vs false)
        FormatInfo a = buildInfo(7, 12, true, false);
        FormatInfo c = buildInfo(7, 12, true, true);
        assertNotEquals(a, c, "Objects differing in leftTruncate should not be equal");
        // The expected hash for a is -928 (as per JSON). c must not equal that value.
        assertEquals(-928, a.hashCode(), "Pre‑condition: hash of a should be -928");
        assertNotEquals(-928, c.hashCode(), "Changing leftTruncate must affect the hash code");
    }
}
