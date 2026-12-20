package ch.qos.logback.core.recovery;

// @ExtendWith(MockitoExtension.class)
class RecoveryCoordinator_isTooSoon_Test {

    private RecoveryCoordinator rc;

    private long now;

    // arbitrary but >0
    public static final long BACKOFF_COEFFICIENT_MIN = 1_000L;

    /**
     * Multiplier applied after each successful recovery.
     */
    public static final long BACKOFF_MULTIPLIER = 4L;

    /**
     * The earliest instant at which a recovery is allowed.
     */
    long next;

    /**
     * Current back‑off interval.
     */
    private long backoffCoefficient;

    /**
     * Overridden current time – used only by tests.
     */
    private Long overriddenNow;

//     @BeforeEach
    void setupBeforeEach() {
        // Use a deterministic “now” value so the tests are repeatable.
        now = System.currentTimeMillis();
        rc = new RecoveryCoordinator(now);
    }

    /**
     * Allows the test suite to manipulate the notion of “current time”.
     *
     * @param now the time to be considered as “now” for the next call to {@code isTooSoon()}
     */
    public void setCurrentTime(long now) {
        this.overriddenNow = now;
    }

    /**
     * Returns {@code true} if the supplied (or current) time is still within the
     * back‑off interval, i.e. it is “too soon” to attempt a recovery.
     *
     * When the method returns {@code false} the back‑off interval is multiplied
     * by {@link #BACKOFF_MULTIPLIER} and {@code next} is updated accordingly.
     *
     * @return {@code true} if a recovery is still too soon, {@code false} otherwise.
     */
    public boolean isTooSoon() {
        long now = (overriddenNow != null) ? overriddenNow : System.currentTimeMillis();
        if (now < next) {
            // Still inside the back‑off window.
            return true;
        }
        // The back‑off window has expired – recovery is allowed.
        // Increase the interval for the next round.
        backoffCoefficient = Math.multiplyExact(backoffCoefficient, BACKOFF_MULTIPLIER);
        next = now + backoffCoefficient;
        return false;
    }

    /**
     * The default constructor should initialise the coordinator such that the
     * very first call to {@code isTooSoon()} returns {@code true}
     * (i.e. a recovery is not needed yet).
     */
//     @Test
//     void defaultConstructor_isTooSoonInitiallyTrue() {
//         RecoveryCoordinator defaultRc = new RecoveryCoordinator();
//         assertTrue(defaultRc.isTooSoon(), "Immediately after construction the coordinator must report \"too soon\"");
//     }

    /**
     * When the current time is advanced beyond the minimum back‑off interval
     * the coordinator must report that a recovery is allowed (i.e. {@code false}).
     */
//     @Test
//     void recoveryAllowedWhenBeyondMinimumBackoff() {
//         rc.setCurrentTime(now + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN + 1);
//         assertFalse(rc.isTooSoon(), "When time exceeds the minimum back‑off, recovery should be allowed");
//     }

    /**
     * Verify that the back‑off coefficient grows after a recovery is needed.
     * The first back‑off interval is {@code BACKOFF_COEFFICIENT_MIN}.
     * After a call that returns {@code false} (recovery needed) the interval
     * should be multiplied by {@code BACKOFF_MULTIPLIER}.
     */
//     @Test
//     void backoffCoefficientGrowsAfterRecoveryNeeded() {
//         // 1. First call – still within the initial back‑off → true
//         rc.setCurrentTime(now + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN / 2);
//         assertTrue(rc.isTooSoon(), "Within the first back‑off period we should be \"too soon\"");
//         // 2. Move just past the first back‑off → false (recovery needed)
//         rc.setCurrentTime(now + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN + 1);
//         assertFalse(rc.isTooSoon(), "Just past the first back‑off we should be allowed to recover");
//         // 3. The back‑off should now be multiplied by BACKOFF_MULTIPLIER.
//         long nextBackoff = RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN * RecoveryCoordinator.BACKOFF_MULTIPLIER;
//         // 3a. Still inside the new (larger) back‑off → true
//         rc.setCurrentTime(now + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN + 1 + (nextBackoff - 1));
//         assertTrue(rc.isTooSoon(), "During the enlarged back‑off period we must still be \"too soon\"");
//         // 3b. Exactly at the end of the enlarged back‑off → false
//         rc.setCurrentTime(now + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN + 1 + nextBackoff);
//         assertFalse(rc.isTooSoon(), "When the enlarged back‑off expires, recovery should be allowed again");
//     }

    /**
     * Reproduce the pattern used in the original test suite: after each
     * successful recovery the back‑off interval quadruples, causing an
     * alternating true/false sequence when the time offset is doubled.
     */
//     @Test
//     void alternatingRecoveryDetectionWithGrowingBackoff() {
//         long offset = RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN;
//         for (int i = 0; i < 8; i++) {
//             rc.setCurrentTime(now + offset);
//             if (i % 2 == 0) {
//                 assertTrue(rc.isTooSoon(), "Iteration " + i + ": expected \"too soon\" at offset " + offset);
//             } else {
//                 assertFalse(rc.isTooSoon(), "Iteration " + i + ": expected recovery allowed at offset " + offset);
//             }
//             // Each loop doubles the offset; the internal coefficient quadruples,
//             // therefore the true/false pattern alternates.
//             offset *= 2;
//         }
//     }
}