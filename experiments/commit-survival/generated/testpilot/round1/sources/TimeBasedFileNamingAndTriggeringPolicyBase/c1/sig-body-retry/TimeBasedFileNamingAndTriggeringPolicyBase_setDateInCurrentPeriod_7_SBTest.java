package ch.qos.logback.core.rolling;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Fixed test for {@code TimeBasedFileNamingAndTriggeringPolicyBase#setDateInCurrentPeriod(long)}.
 *
 * <p>The original test failed because:
 * <ul>
 *   <li>The {@code dateInCurrentPeriod} field is a {@code long}, not an {@code Instant}.</li>
 *   <li>Invoking the protected method via reflection on a {@code TimeBasedRollingPolicy}
 *       instance caused an {@code IllegalArgumentException} (the method belongs to the
 *       generic base class).</li>
 * </ul>
 *
 * <p>This version:
 * <ol>
 *   <li>Creates a concrete test subclass that exposes a public wrapper for the protected method.</li>
 *   <li>Uses reflection only to read the {@code dateInCurrentPeriod} field.</li>
 *   <li>Compares the stored epoch‑millisecond value directly with the supplied timestamp.</li>
 * </ol>
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_setDateInCurrentPeriod_7_SBTest {

    /**
     * Simple concrete subclass that makes the protected {@code setDateInCurrentPeriod}
     * method accessible for the test.
     */
    private static class TestPolicy extends TimeBasedRollingPolicy<Object> {
        void setDateInCurrentPeriodPublic(long timestamp) {
            // Directly delegate to the protected method defined in the base class.
            super.setDateInCurrentPeriod(timestamp);
        }
    }

    @Test
    public void testSetDateInCurrentPeriod() throws Exception {
        // Arrange: create the test policy instance.
        TestPolicy policy = new TestPolicy();

        // Deterministic timestamp: 2022‑01‑01T00:00:00Z.
        long timestamp = 1_640_995_200_000L;

        // Act: invoke the protected method via the public wrapper.
        policy.setDateInCurrentPeriodPublic(timestamp);

        // Assert: the private field {@code dateInCurrentPeriod} now holds the same value.
        Field dateField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("dateInCurrentPeriod");
        dateField.setAccessible(true);
        long actual = (long) dateField.get(policy);

        assertEquals("dateInCurrentPeriod should be set to the supplied timestamp",
                timestamp, actual);
    }
}
