package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FileSize_hashCode_Test {

    /**
     * Sample sizes used across the tests.
     */
    private static final long[] SIZES = { 0L, 1L, 8L, // 8 KB
    8 * 1024L, // 12 MB
    12 * 1024 * 1024L, // 5 GB
    5L * 1024 * 1024 * 1024L };

    /**
     * Instance created before each test (may be reused).
     */
    private FileSize fileSizeUnderTest;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise with a deterministic size; individual tests can overwrite.
        fileSizeUnderTest = new FileSize(SIZES[0]);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required.
        fileSizeUnderTest = null;
    }

    /**
     * Supplies the (size, expectedHash) pairs for the boundary test.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> boundaryValuesProvider() {
        return Stream.of(// size, expected hash (pre‑computed with Long.hashCode)
        // zero
        org.junit.jupiter.params.provider.Arguments.of(0L, 0), // one
        org.junit.jupiter.params.provider.Arguments.of(1L, 1), // negative one
        org.junit.jupiter.params.provider.Arguments.of(-1L, 0), // max long
        org.junit.jupiter.params.provider.Arguments.of(Long.MAX_VALUE, -2147483648), // min long
        org.junit.jupiter.params.provider.Arguments.of(Long.MIN_VALUE, -2147483648), // 1 KB
        org.junit.jupiter.params.provider.Arguments.of(1024L, 1024), // 1 MB
        org.junit.jupiter.params.provider.Arguments.of(1024L * 1024L, 1_048_576), // 1 GB
        org.junit.jupiter.params.provider.Arguments.of(1024L * 1024L * 1024L, 1_073_741_824), org.junit.jupiter.params.provider.Arguments.of(// 1 TB = 2^40
        1024L * 1024L * 1024L * 1024L, // Long.hashCode(2^40) == 256
        256));
    }

    @Test
    void hashCodeShouldMatchLongHashCode() {
        for (long size : SIZES) {
            FileSize fs = new FileSize(size);
            // Objects.hashCode(Long.valueOf(size))
            int expected = Long.hashCode(size);
            assertEquals(expected, fs.hashCode(), () -> "hashCode mismatch for size=" + size);
        }
    }

    @Test
    void hashCodeIsConsistentForEqualObjects() {
        for (long size : SIZES) {
            FileSize a = new FileSize(size);
            FileSize b = new FileSize(size);
            assertEquals(a, b, "Objects with same size should be equal");
            assertEquals(a.hashCode(), b.hashCode(), () -> "hashCode should be equal for equal objects with size=" + size);
        }
    }

    @Test
    void hashCodeUsuallyDiffersForDifferentSizes() {
        // Pick two distinct sizes and ensure hash codes differ.
        // While hash collisions are theoretically possible, the selected values
        // are far apart, making a collision extremely unlikely.
        FileSize small = new FileSize(1L);
        // a very large number
        FileSize large = new FileSize(1L << 40);
        assertNotEquals(small, large, "Objects with different sizes must not be equal");
        assertNotEquals(small.hashCode(), large.hashCode(), "hashCode should differ for objects with different sizes");
    }

    @Test
    void hashCodeRemainsStableAcrossMultipleInvocations() {
        FileSize fs = new FileSize(123456789L);
        int first = fs.hashCode();
        int second = fs.hashCode();
        int third = fs.hashCode();
        assertEquals(first, second, "hashCode should be stable across calls");
        assertEquals(second, third, "hashCode should be stable across calls");
    }

    /**
     * Parameterised test for a set of boundary values.
     *
     * <p>The expected hash code is calculated with {@link Long#hashCode(long)}.
     * The JSON test suite already provides the expected integer values for
     * most of these constants.</p>
     */
    @ParameterizedTest(name = "hashCode({0}) = {1}")
    @MethodSource("boundaryValuesProvider")
    void hashCodeBoundaryValues(long size, int expectedHash) {
        FileSize fs = new FileSize(size);
        assertEquals(expectedHash, fs.hashCode(), () -> "Unexpected hashCode for size=" + size);
    }

    /**
     * Verifies that two distinct {@code FileSize} instances with the same
     * underlying size produce identical hash codes – a direct check of the
     * {@code equals ↔ hashCode} contract.
     */
    @Test
    void hashCodeEqualityForIdenticalSizes() {
        long size = 987_654_321L;
        FileSize a = new FileSize(size);
        FileSize b = new FileSize(size);
        assertEquals(a, b, "Objects with identical size must be equal");
        assertEquals(a.hashCode(), b.hashCode(), "hashCode values must be equal for equal objects");
    }

    /**
     * Ensures that different sizes almost always yield different hash codes.
     * The chosen values (1234 and 5678) are small enough that a collision
     * would be extremely unlikely, making the test reliable.
     */
    @Test
    void hashCodeDistinctForDifferentValues() {
        FileSize first = new FileSize(1_234L);
        FileSize second = new FileSize(5_678L);
        assertNotEquals(first, second, "Objects with different sizes must not be equal");
        assertNotEquals(first.hashCode(), second.hashCode(), "hashCodes should differ for sizes 1234L and 5678L");
    }

    /**
     * Additional sanity check: the hash code of a large positive number
     * (2^40) – which corresponds to 1 TB – should be 256, as demonstrated
     * in the boundary test. This explicit test mirrors the JSON entry
     * {@code hashCode_boundary_one_tb}.
     */
    @Test
    void hashCodeOneTerabyte() {
        // 2^40
        long oneTB = 1024L * 1024L * 1024L * 1024L;
        FileSize fs = new FileSize(oneTB);
        assertEquals(256, fs.hashCode(), "hashCode for 1 TB (2^40) should be 256");
    }

    /**
     * Re‑uses the stability test from the original suite but renamed to match
     * the JSON description {@code hashCode_consistency}.
     */
    @Test
    void hashCodeConsistencyMultipleInvocations() {
        FileSize fs = new FileSize(123_456_789L);
        int first = fs.hashCode();
        int second = fs.hashCode();
        assertEquals(first, second, "hashCode value is stable across multiple invocations for a FileSize of 123456789L");
    }
}