package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_isUnboundedTotalSizeCap_Test {

    /**
     * Instance of the class under test.
     */
    private TimeBasedRollingPolicy<Object> policy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh policy instance before each test.
        policy = new TimeBasedRollingPolicy<>();
        // The default constructor sets totalSizeCap to UNBOUNDED_TOTAL_SIZE_CAP,
        // which is exactly what we want for the first test case.
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the GC and mirrors typical cleanup.
        policy = null;
    }

    /**
     * Supplies the test data for {@link #isUnboundedTotalSizeCap_various(FileSize, boolean)}.
     *
     * <ul>
     *   <li>Default configuration – should be {@code true}.</li>
     *   <li>Bounded size (100 MiB) – should be {@code false}.</li>
     *   <li>Explicitly set to the unbounded constant – should be {@code true}.</li>
     *   <li>Zero size – should be {@code false} (only the exact constant is treated as unbounded).</li>
     * </ul>
     */
    private static Stream<Arguments> isUnboundedTotalSizeCapProvider() {
        return Stream.of(// Default: no explicit call to setTotalSizeCap()
        Arguments.of(null, true), // Bounded cap: 100 MB
        Arguments.of(new FileSize(100L * 1024L * 1024L), false), // Explicitly set to the unbounded constant value
        Arguments.of(new FileSize(CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP), true), // Edge case: zero size cap – Logback treats this as unbounded
        Arguments.of(new FileSize(0L), true));
    }

    /**
     * Verify that the policy reports an unbounded total‑size cap when the
     * {@code totalSizeCap} field retains its default value (i.e. {@code UNBOUNDED_TOTAL_SIZE_CAP}).
     */
    @Test
    void isUnboundedTotalSizeCap_returnsTrueWhenDefault() {
        // given – the policy is freshly constructed (default totalSizeCap)
        // when
        boolean result = policy.isUnboundedTotalSizeCap();
        // then
        assertTrue(result, "Expected isUnboundedTotalSizeCap() to be true for the default totalSizeCap");
    }

    /**
     * Verify that the policy reports a bounded total‑size cap after the cap is
     * explicitly set to a finite value.
     */
    @Test
    void isUnboundedTotalSizeCap_returnsFalseWhenBounded() {
        // given – a bounded size (e.g., 10 MiB)
        FileSize boundedCap = new FileSize(10L * 1024L * 1024L);
        policy.setTotalSizeCap(boundedCap);
        // when
        boolean result = policy.isUnboundedTotalSizeCap();
        // then
        assertFalse(result, "Expected isUnboundedTotalSizeCap() to be false after setting a bounded totalSizeCap");
    }

    /**
     * Parameterized test that verifies {@code isUnboundedTotalSizeCap()} for a
     * variety of {@link FileSize} configurations.
     *
     * <p>The first argument may be {@code null}, meaning “do not call
     * {@code setTotalSizeCap}”, thereby exercising the default state.
     */
    @ParameterizedTest(name = "[{index}] size={0}, expected={1}")
    @MethodSource("isUnboundedTotalSizeCapProvider")
    void isUnboundedTotalSizeCap_various(FileSize size, boolean expected) {
        // given – optionally configure a custom totalSizeCap
        if (size != null) {
            policy.setTotalSizeCap(size);
        }
        // when
        boolean result = policy.isUnboundedTotalSizeCap();
        // then
        assertEquals(expected, result, () -> String.format("Unexpected result for size=%s (expected %s)", size == null ? "default" : size.toString(), expected));
    }
}
