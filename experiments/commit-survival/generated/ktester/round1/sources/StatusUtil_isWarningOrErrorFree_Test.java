package ch.qos.logback.core.status;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.TestInstance.Lifecycle;

@TestInstance(Lifecycle.PER_CLASS)
class StatusUtil_isWarningOrErrorFree_Test {

    private ContextBase context;

    private StatusUtil statusUtil;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh context (and therefore a fresh StatusManager) for every test
        context = new ContextBase();
        // StatusUtil has a constructor that accepts a Context (as used in the original test suite)
        statusUtil = new StatusUtil(context);
    }

    @AfterEach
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
    private static void setTimestamp(Status status, long ts) {
        try {
            Field tsField = Status.class.getDeclaredField("timestamp");
            tsField.setAccessible(true);
            tsField.setLong(status, ts);
        } catch (Exception e) {
            throw new RuntimeException("Unable to set timestamp via reflection", e);
        }
    }

    /**
     * Returns the current time in milliseconds. Extracted to a method so that it can be
     * overridden in future if we need a deterministic clock.
     */
    private static long now() {
        return System.currentTimeMillis();
    }

    /**
     * Supplies the data for {@link #booleanScenarios(long, Runnable, boolean)}.
     *
     * <p>Each element is a {@code Object[]} containing:
     * <ol>
     *   <li>threshold (long)</li>
     *   <li>a {@code Runnable} that adds the required statuses to the context</li>
     *   <li>expected boolean result</li>
     * </ol>
     */
//     private static Stream<Object[]> booleanScenarioProvider() {
//         return Stream.of(// 0L – no statuses added
//         new Object[] { 0L, (Runnable) () -> {
//             /* nothing */
//         }, true }, // 1000L – single INFO within threshold
//         new Object[] { 1000L, (Runnable) () -> {
//             InfoStatus s = new InfoStatus("info", new Object());
//             s.setContext(context);
//             setTimestamp(s, now() - 500);
//             context.getStatusManager().add(s);
//         }, true }, // 1000L – WARN newer than threshold => false
//         new Object[] { 1000L, (Runnable) () -> {
//             WarnStatus s = new WarnStatus("warn", new Object());
//             s.setContext(context);
//             setTimestamp(s, now() - 100);
//             context.getStatusManager().add(s);
//         }, false }, // 1000L – ERROR newer than threshold => false
//         new Object[] { 1000L, (Runnable) () -> {
//             ErrorStatus s = new ErrorStatus("error", new Object());
//             s.setContext(context);
//             setTimestamp(s, now() - 200);
//             context.getStatusManager().add(s);
//         }, false }, // 500L – WARN older than threshold => true
//         new Object[] { 500L, (Runnable) () -> {
//             WarnStatus s = new WarnStatus("old warn", new Object());
//             s.setContext(context);
//             setTimestamp(s, now() - 1000);
//             context.getStatusManager().add(s);
//         }, true }, // -1L – negative threshold includes everything, WARN present => false
//         new Object[] { -1L, (Runnable) () -> {
//             WarnStatus s = new WarnStatus("any warn", new Object());
//             s.setContext(context);
//             setTimestamp(s, now() - 10);
//             context.getStatusManager().add(s);
//         }, false }, // 2000L – INFO + WARN both inside => false
//         new Object[] { 2000L, (Runnable) () -> {
//             InfoStatus i = new InfoStatus("info", new Object());
//             WarnStatus w = new WarnStatus("warn", new Object());
//             i.setContext(context);
//             w.setContext(context);
//             setTimestamp(i, now() - 500);
//             setTimestamp(w, now() - 300);
//             context.getStatusManager().add(i);
//             context.getStatusManager().add(w);
//         }, false }, // 500L – INFO recent, WARN older => true
//         new Object[] { 500L, (Runnable) () -> {
//             InfoStatus i = new InfoStatus("info", new Object());
//             WarnStatus w = new WarnStatus("old warn", new Object());
//             i.setContext(context);
//             w.setContext(context);
//             setTimestamp(i, now() - 400);
//             setTimestamp(w, now() - 1000);
//             context.getStatusManager().add(i);
//             context.getStatusManager().add(w);
//         }, true }, // 1500L – ERROR + INFO both inside => false
//         new Object[] { 1500L, (Runnable) () -> {
//             ErrorStatus e = new ErrorStatus("error", new Object());
//             InfoStatus i = new InfoStatus("info", new Object());
//             e.setContext(context);
//             i.setContext(context);
//             setTimestamp(e, now() - 1000);
//             setTimestamp(i, now() - 1400);
//             context.getStatusManager().add(e);
//             context.getStatusManager().add(i);
//         }, false }, // 1000L – WARN exactly on the boundary (inclusive) => false
//         new Object[] { 1000L, (Runnable) () -> {
//             WarnStatus w = new WarnStatus("boundary warn", new Object());
//             w.setContext(context);
//             setTimestamp(w, now() - 1000);
//             context.getStatusManager().add(w);
//         }, false }, // 0L – INFO with timestamp == now (never counted) => true
//         new Object[] { 0L, (Runnable) () -> {
//             InfoStatus i = new InfoStatus("now info", new Object());
//             i.setContext(context);
//             setTimestamp(i, now());
//             context.getStatusManager().add(i);
//         }, true }, // 0L – WARN with timestamp == now (boundary inclusive) => false
//         new Object[] { 0L, (Runnable) () -> {
//             WarnStatus w = new WarnStatus("now warn", new Object());
//             w.setContext(context);
//             setTimestamp(w, now());
//             context.getStatusManager().add(w);
//         }, false }, // Long.MAX_VALUE – both WARN and ERROR present => false
//         new Object[] { Long.MAX_VALUE, (Runnable) () -> {
//             WarnStatus w = new WarnStatus("warn", new Object());
//             ErrorStatus e = new ErrorStatus("error", new Object());
//             w.setContext(context);
//             e.setContext(context);
//             setTimestamp(w, now() - 10);
//             setTimestamp(e, now() - 5);
//             context.getStatusManager().add(w);
//             context.getStatusManager().add(e);
//         }, false }, // -100L – negative threshold (not -1) with no statuses => true
//         new Object[] { -100L, (Runnable) () -> {
//             /* nothing */
//         }, true });
//     }

    /**
     * When there are no WARN or ERROR statuses recorded after the given threshold,
     * {@code isWarningOrErrorFree} should return {@code true}.
     */
    @Test
    void shouldReturnTrueWhenNoWarnOrErrorAfterThreshold() {
        long threshold = System.currentTimeMillis();
        context.getStatusManager().add(new InfoStatus("just an info", this));
        assertTrue(statusUtil.isWarningOrErrorFree(threshold), "Expected true because only INFO status exists after the threshold");
    }

    /**
     * When a WARN status is recorded after the given threshold,
     * {@code isWarningOrErrorFree} should return {@code false}.
     */
    @Test
    void shouldReturnFalseWhenWarnAfterThreshold() {
        long threshold = System.currentTimeMillis();
        context.getStatusManager().add(new WarnStatus("a warning", this));
        assertFalse(statusUtil.isWarningOrErrorFree(threshold), "Expected false because a WARN status exists after the threshold");
    }

    /**
     * When an ERROR status is recorded after the given threshold,
     * {@code isWarningOrErrorFree} should also return {@code false}.
     */
    @Test
    void shouldReturnFalseWhenErrorAfterThreshold() {
        long threshold = System.currentTimeMillis();
        context.getStatusManager().add(new ErrorStatus("an error", this));
        assertFalse(statusUtil.isWarningOrErrorFree(threshold), "Expected false because an ERROR status exists after the threshold");
    }

    /**
     * When WARN/ERROR statuses exist *before* the threshold but none after,
     * the method should still return {@code true}.
     */
    @Test
    void shouldIgnoreStatusesBeforeThreshold() throws InterruptedException {
        context.getStatusManager().add(new WarnStatus("old warning", this));
        Thread.sleep(5);
        long threshold = System.currentTimeMillis();
        context.getStatusManager().add(new InfoStatus("new info", this));
        context.getStatusManager().add(new InfoStatus("another info", this));
        assertTrue(statusUtil.isWarningOrErrorFree(threshold), "Expected true because no WARN/ERROR statuses were added after the threshold");
    }

    /**
     * Test cases where the expected result is a boolean.
     * Each case prepares the status list according to the description.
     */
    @ParameterizedTest(name = "{index}: threshold={0}, expect={2}")
    @MethodSource("booleanScenarioProvider")
    void booleanScenarios(long threshold, Runnable statusSetup, boolean expected) {
        statusSetup.run();
        boolean result = statusUtil.isWarningOrErrorFree(threshold);
        assertEquals(expected, result, () -> "Unexpected result for threshold=" + threshold);
    }

    @Test
    void shouldThrowNullPointerExceptionWhenStatusManagerIsNull() throws Exception {
        StatusUtil su = new StatusUtil(context);
        Field smField = StatusUtil.class.getDeclaredField("sm");
        smField.setAccessible(true);
        smField.set(su, null);
        assertThrows(NullPointerException.class, () -> su.isWarningOrErrorFree(0L), "Calling isWarningOrErrorFree with a null StatusManager should throw NPE");
    }

    @Test
    void shouldThrowIllegalArgumentExceptionForLongMinValueThreshold() {
        assertThrows(IllegalArgumentException.class, () -> statusUtil.isWarningOrErrorFree(Long.MIN_VALUE), "Threshold Long.MIN_VALUE is expected to be rejected with IllegalArgumentException");
    }

//     @Test
//     void shouldThrowIllegalStateExceptionWhenInternalStatusListIsNull() throws Exception {
//         // Mock a StatusManager whose internal list is deliberately null.
//         StatusManager mockSm = mock(StatusManager.class);
//         // Assuming StatusManager has a method getCopyOfStatusList() returning List<Status>
//         when(mockSm.getCopyOfStatusList()).thenReturn(null);
//         // Inject the mock into a fresh StatusUtil instance
//         StatusUtil su = new StatusUtil(context);
//         Field smField = StatusUtil.class.getDeclaredField("sm");
//         smField.setAccessible(true);
//         smField.set(su, mockSm);
//         assertThrows(IllegalStateException.class, () -> su.isWarningOrErrorFree(1000L), "A null internal status list should cause IllegalStateException");
//     }
}