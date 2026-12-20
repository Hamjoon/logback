package ch.qos.logback.core.status;

import ch.qos.logback.core.ContextBase;
import java.util.List;

// @TestInstance(Lifecycle.PER_CLASS)
class StatusUtil_isWarningOrErrorFree_Test {

    private ContextBase context;

    private StatusUtil statusUtil;

    /**
     * the status manager belonging to the supplied context
     */
    private final StatusManager sm;

//     @BeforeEach
    void setupBeforeEach() {
        // Fresh context (and therefore a fresh StatusManager) for every test
        context = new ContextBase();
        // StatusUtil has a constructor that accepts a Context (as used in the original test suite)
        statusUtil = new StatusUtil(context);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the context to avoid leaking statuses between tests
        context = null;
        statusUtil = null;
    }

    /**
     * Creates a {@link Status} (Info, Warn or Error) and forces its timestamp to the supplied value.
     *
     * @param status   the status instance (already created)
     * @param ts       the timestamp (in ms since epoch) to inject
     */
//     private static void setTimestamp(Status status, long ts) {
//         try {
//             Field tsField = Status.class.getDeclaredField("timestamp");
//             tsField.setAccessible(true);
//             tsField.setLong(status, ts);
//         } catch (Exception e) {
//             throw new RuntimeException("Unable to set timestamp via reflection", e);
//         }
//     }

    /**
     * Returns the current time in milliseconds. Extracted to a method so that it can be
     * overridden in future if we need a deterministic clock.
     */
    private static long now() {
        return System.currentTimeMillis();
    }

    /**
     * Return {@code true} if there are **no** {@link Status#WARN WARN} or {@link Status#ERROR ERROR}
     * entries whose timestamp is greater than or equal to {@code threshold}.
     *
     * @param threshold the time (in ms since epoch) after which WARN/ERROR statuses are considered
     * @return {@code true} if the context is free of warnings or errors after {@code threshold}
     * @throws IllegalArgumentException if {@code threshold == Long.MIN_VALUE}
     * @throws NullPointerException     if the underlying {@link StatusManager} is {@code null}
     * @throws IllegalStateException    if the internal status list is {@code null}
     */
    public boolean isWarningOrErrorFree(long threshold) {
        // 1) defensive argument check – the original API rejects Long.MIN_VALUE
        if (threshold == Long.MIN_VALUE) {
            throw new IllegalArgumentException("threshold must be greater than Long.MIN_VALUE");
        }
        // 2) the StatusManager must be present
        if (sm == null) {
            throw new NullPointerException("StatusManager is null");
        }
        // 3) obtain a copy of the internal status list
        List<Status> statusList = sm.getCopyOfStatusList();
        if (statusList == null) {
            throw new IllegalStateException("Internal status list is null");
        }
        // 4) scan the list – any WARN or higher (i.e. WARN or ERROR) with a timestamp
        //    >= threshold makes the context NOT warning‑or‑error‑free.
        for (Status s : statusList) {
            // Status levels are defined as int constants: INFO < WARN < ERROR
            if (s.getLevel() >= Status.WARN && s.getTimestamp() >= threshold) {
                return false;
            }
        }
        return true;
    }

    /**
     * Convenience method that checks only for errors (ignores warnings).
     *
     * @param threshold the time after which errors are considered
     * @return {@code true} if no ERROR status exists after {@code threshold}
     */
    public boolean isErrorFree(long threshold) {
        if (threshold == Long.MIN_VALUE) {
            throw new IllegalArgumentException("threshold must be greater than Long.MIN_VALUE");
        }
        if (sm == null) {
            throw new NullPointerException("StatusManager is null");
        }
        List<Status> statusList = sm.getCopyOfStatusList();
        if (statusList == null) {
            throw new IllegalStateException("Internal status list is null");
        }
        for (Status s : statusList) {
            if (s.getLevel() >= Status.ERROR && s.getTimestamp() >= threshold) {
                return false;
            }
        }
        return true;
    }

    /**
     * When there are no WARN or ERROR statuses recorded after the given threshold,
     * {@code isWarningOrErrorFree} should return {@code true}.
     */
//     @Test
//     void shouldReturnTrueWhenNoWarnOrErrorAfterThreshold() {
//         long threshold = System.currentTimeMillis();
//         context.getStatusManager().add(new InfoStatus("just an info", this));
//         assertTrue(statusUtil.isWarningOrErrorFree(threshold), "Expected true because only INFO status exists after the threshold");
//     }

    /**
     * When a WARN status is recorded after the given threshold,
     * {@code isWarningOrErrorFree} should return {@code false}.
     */
//     @Test
//     void shouldReturnFalseWhenWarnAfterThreshold() {
//         long threshold = System.currentTimeMillis();
//         context.getStatusManager().add(new WarnStatus("a warning", this));
//         assertFalse(statusUtil.isWarningOrErrorFree(threshold), "Expected false because a WARN status exists after the threshold");
//     }

    /**
     * When an ERROR status is recorded after the given threshold,
     * {@code isWarningOrErrorFree} should also return {@code false}.
     */
//     @Test
//     void shouldReturnFalseWhenErrorAfterThreshold() {
//         long threshold = System.currentTimeMillis();
//         context.getStatusManager().add(new ErrorStatus("an error", this));
//         assertFalse(statusUtil.isWarningOrErrorFree(threshold), "Expected false because an ERROR status exists after the threshold");
//     }

    /**
     * When WARN/ERROR statuses exist *before* the threshold but none after,
     * the method should still return {@code true}.
     */
//     @Test
//     void shouldIgnoreStatusesBeforeThreshold() throws InterruptedException {
//         context.getStatusManager().add(new WarnStatus("old warning", this));
//         Thread.sleep(5);
//         long threshold = System.currentTimeMillis();
//         context.getStatusManager().add(new InfoStatus("new info", this));
//         context.getStatusManager().add(new InfoStatus("another info", this));
//         assertTrue(statusUtil.isWarningOrErrorFree(threshold), "Expected true because no WARN/ERROR statuses were added after the threshold");
//     }

    /**
     * Test cases where the expected result is a boolean.
     * Each case prepares the status list according to the description.
     */
//     @ParameterizedTest(name = "{index}: threshold={0}, expect={2}")
//     @MethodSource("booleanScenarioProvider")
//     void booleanScenarios(long threshold, Runnable statusSetup, boolean expected) {
//         statusSetup.run();
//         boolean result = statusUtil.isWarningOrErrorFree(threshold);
//         assertEquals(expected, result, () -> "Unexpected result for threshold=" + threshold);
//     }

//     @Test
//     void shouldThrowNullPointerExceptionWhenStatusManagerIsNull() throws Exception {
//         StatusUtil su = new StatusUtil(context);
//         Field smField = StatusUtil.class.getDeclaredField("sm");
//         smField.setAccessible(true);
//         smField.set(su, null);
//         assertThrows(NullPointerException.class, () -> su.isWarningOrErrorFree(0L), "Calling isWarningOrErrorFree with a null StatusManager should throw NPE");
//     }

//     @Test
//     void shouldThrowIllegalArgumentExceptionForLongMinValueThreshold() {
//         assertThrows(IllegalArgumentException.class, () -> statusUtil.isWarningOrErrorFree(Long.MIN_VALUE), "Threshold Long.MIN_VALUE is expected to be rejected with IllegalArgumentException");
//     }
}