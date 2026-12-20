package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class FormatInfo_hashCode_Test {

    /**
     * Helper method that reproduces the hashCode algorithm used in {@link FormatInfo}.
     */
    private int computeExpectedHash(int min, int max, boolean leftPad, boolean leftTruncate) {
        int result = min;
        result = (31 * result) + max;
        result = (31 * result) + (leftPad ? 1 : 0);
        result = (31 * result) + (leftTruncate ? 1 : 0);
        return result;
    }

    /**
     * Factory that builds a {@link FormatInfo} instance with the supplied state.
     * The class only exposes setters, so we use them instead of reflection.
     */
    private FormatInfo buildFormatInfo(int min, int max, boolean leftPad, boolean leftTruncate) {
        // default state
        FormatInfo info = new FormatInfo();
        info.setMin(min);
        info.setMax(max);
        info.setLeftPad(leftPad);
        info.setLeftTruncate(leftTruncate);
        return info;
    }

    /**
     * Supplies all test cases described in the JSON document.
     *
     * <p>Values such as {@code Integer.MIN_VALUE} and {@code Integer.MAX_VALUE}
     * are resolved at runtime to avoid hard‑coding magic numbers.</p>
     */
    private static Stream<Arguments> hashCodeVariationsProvider() {
        return Stream.of(// ---- Group: FormatInfo.hashCode() variations ----
        Arguments.of(Integer.MIN_VALUE, Integer.MAX_VALUE, true, true, -929), Arguments.of(Integer.MIN_VALUE, Integer.MAX_VALUE, false, false, -961), Arguments.of(0, 0, true, true, 32), Arguments.of(5, 10, false, true, 158566), Arguments.of(Integer.MAX_VALUE, Integer.MIN_VALUE, false, true, -6726), Arguments.of(0, 0, false, true, 1), Arguments.of(0, 0, true, false, 31), // ---- Group: FormatInfo.hashCode() additional variations ----
        Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE, true, true, -30720), Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE, false, false, -30752), Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE, true, true, 32), Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE, false, false, 0), // fits in int after cast
        Arguments.of(0, Integer.MAX_VALUE, true, false, 2147482718L), Arguments.of(0, Integer.MAX_VALUE, false, true, 2147482688L), Arguments.of(10, 5, true, true, 302747), Arguments.of(10, 5, false, false, 302715), Arguments.of(-5, -10, true, true, -158533), Arguments.of(-5, -10, false, false, -158565), Arguments.of(7, 3, true, false, 211451), Arguments.of(7, 3, false, true, 211421)).map(arg -> {
            // The JSON provides numbers that fit in an int, but two cases use values that
            // exceed Integer.MAX_VALUE when written as literals (e.g., 2147482718). Cast safely.
            Object[] arr = arg.get();
            int expected = ((Number) arr[4]).intValue();
            return Arguments.of((int) arr[0], (int) arr[1], (boolean) arr[2], (boolean) arr[3], expected);
        });
    }

    @Test
    @DisplayName("hashCode() with default constructor values")
    void hashCodeDefaultValues() {
        // given
        // defaults: min = Integer.MIN_VALUE, max = Integer.MAX_VALUE,
        FormatInfo info = new FormatInfo();
        // leftPad = true, leftTruncate = true
        // when
        int actualHash = info.hashCode();
        // then
        int expectedHash = computeExpectedHash(Integer.MIN_VALUE, Integer.MAX_VALUE, true, true);
        assertEquals(expectedHash, actualHash, "hashCode() should match the algorithmic expectation for default values");
    }

    @Test
    @DisplayName("hashCode() with explicit constructor values")
    void hashCodeCustomValues() {
        // given
        int min = -10;
        int max = 20;
        boolean leftPad = false;
        boolean leftTruncate = true;
        // Use the helper to set the fields – the original test assumed a 4‑arg ctor.
        FormatInfo info = buildFormatInfo(min, max, leftPad, leftTruncate);
        // when
        int actualHash = info.hashCode();
        // then
        int expectedHash = computeExpectedHash(min, max, leftPad, leftTruncate);
        assertEquals(expectedHash, actualHash, "hashCode() should reflect the supplied constructor arguments");
    }

    @Test
    @DisplayName("Equal objects must have identical hashCode")
    void hashCodeConsistencyForEqualObjects() {
        // given
        FormatInfo info1 = buildFormatInfo(5, 15, true, false);
        FormatInfo info2 = buildFormatInfo(5, 15, true, false);
        assertEquals(info1, info2, "Precondition: the two instances must be equal");
        // when
        int hash1 = info1.hashCode();
        int hash2 = info2.hashCode();
        // then
        assertEquals(hash1, hash2, "Equal objects must return the same hashCode value");
    }

    @Test
    @DisplayName("Different field values should (likely) produce different hashCodes")
    void hashCodeDifferenceForDifferentObjects() {
        // given
        FormatInfo infoA = buildFormatInfo(1, 2, true, true);
        // only leftPad differs
        FormatInfo infoB = buildFormatInfo(1, 2, false, true);
        // when
        int hashA = infoA.hashCode();
        int hashB = infoB.hashCode();
        // then
        assertNotEquals(hashA, hashB, "Objects with different state should produce different hashCodes");
    }

    @ParameterizedTest(name = "[{index}] min={0}, max={1}, leftPad={2}, leftTruncate={3} → expected={4}")
    @MethodSource("hashCodeVariationsProvider")
    @DisplayName("hashCode() variations from supplied JSON matrix")
    void hashCodeVariations(int min, int max, boolean leftPad, boolean leftTruncate, int expected) {
        // given
        FormatInfo info = buildFormatInfo(min, max, leftPad, leftTruncate);
        // when
        int actual = info.hashCode();
        // then
        assertEquals(expected, actual, () -> String.format("Unexpected hashCode for min=%d, max=%d, leftPad=%b, leftTruncate=%b", min, max, leftPad, leftTruncate));
    }
}
