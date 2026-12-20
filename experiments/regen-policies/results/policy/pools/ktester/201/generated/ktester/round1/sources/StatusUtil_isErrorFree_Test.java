package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class StatusUtil_isErrorFree_Test {

    private Context context;

    private StatusUtil statusUtil;

    @BeforeEach
    void setupBeforeEach() {
        // A fresh ContextBase gives us a fresh StatusManager for every test
        context = new ContextBase();
        statusUtil = new StatusUtil(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the status list to avoid cross‑test contamination
        context.getStatusManager().clear();
    }

    /**
     * When the status list contains only INFO and WARN entries, the highest
     * level is below {@link Status#ERROR}. Hence {@code isErrorFree} must
     * return {@code true}.
     */
    @Test
    void whenNoErrorStatus_isErrorFreeReturnsTrue() {
        // given
        context.getStatusManager().add(new InfoStatus("info message", this));
        context.getStatusManager().add(new WarnStatus("warn message", this));
        // when
        // 0 → include all entries
        boolean result = statusUtil.isErrorFree(0L);
        // then
        assertTrue(result, "StatusUtil should report error‑free when no ERROR status is present");
    }

    /**
     * When an {@link ErrorStatus} is present, the highest level is
     * {@link Status#ERROR}. Therefore {@code isErrorFree} must return
     * {@code false}.
     */
    @Test
    void whenErrorStatusPresent_isErrorFreeReturnsFalse() {
        // given
        context.getStatusManager().add(new InfoStatus("info before error", this));
        context.getStatusManager().add(new ErrorStatus("error occurred", this, new RuntimeException("boom")));
        context.getStatusManager().add(new WarnStatus("warn after error", this));
        // when
        // include all entries
        boolean result = statusUtil.isErrorFree(0L);
        // then
        assertFalse(result, "StatusUtil should report not error‑free when an ERROR status is present");
    }

    /**
     * Verify that the time‑threshold argument works: if the threshold
     * excludes the error status (because it is older than the threshold),
     * {@code isErrorFree} should return {@code true}.
     *
     * The test creates an error status, records its timestamp, then
     * invokes {@code isErrorFree} with a threshold that is newer than that
     * timestamp, effectively filtering the error out.
     */
    @Test
    void whenErrorStatusIsOlderThanThreshold_isErrorFreeReturnsTrue() throws InterruptedException {
        // given
        // Add an error status first
        context.getStatusManager().add(new ErrorStatus("old error", this, null));
        long errorTimestamp = System.currentTimeMillis();
        // Ensure a measurable gap between the error and the threshold
        Thread.sleep(5);
        // Add a later info status (so the manager is not empty)
        context.getStatusManager().add(new InfoStatus("new info", this));
        // when: use a threshold that is after the error timestamp
        boolean result = statusUtil.isErrorFree(errorTimestamp + 1L);
        // then
        assertTrue(result, "StatusUtil should be error‑free when the error status is filtered out by the threshold");
    }

    /**
     * {@code isErrorFree} should return {@code true} when the {@link StatusManager}
     * contains no {@link Status} objects at all. The default highest level is
     * {@link Status#INFO}, which is lower than {@link Status#ERROR}.
     */
    @Test
    void testIsErrorFree_NoStatuses_returnsTrue() {
        // given – the manager is already empty because of @BeforeEach teardown
        assertTrue(context.getStatusManager().getCopyOfStatusList().isEmpty(), "Pre‑condition: status list must be empty");
        // when
        boolean result = statusUtil.isErrorFree(0L);
        // then
        assertTrue(result, "isErrorFree should return true when no statuses are present");
    }

    /**
     * When {@code StatusUtil} is instantiated with a {@code null} internal
     * {@code StatusManager} (field {@code sm}), calling {@code isErrorFree}
     * must propagate a {@link NullPointerException}.
     *
     * <p>We create a normal instance via the public constructor and then
     * use reflection to nullify the private {@code sm} field.</p>
     */
    @Test
    void testIsErrorFree_NullStatusManager_throwsNPE() throws Exception {
        // given – force the private field `sm` to null via reflection
        Field smField = StatusUtil.class.getDeclaredField("sm");
        smField.setAccessible(true);
        smField.set(statusUtil, null);
        // when / then
        assertThrows(NullPointerException.class, () -> statusUtil.isErrorFree(0L), "Calling isErrorFree with a null StatusManager should throw NullPointerException");
    }

    /**
     * Passing a negative time threshold is considered illegal. The underlying
     * {@code getHighestLevel(long)} method validates the argument and throws
     * {@link IllegalArgumentException}, which should propagate through
     * {@code isErrorFree}.
     */
    @Test
    void testIsErrorFree_NegativeThreshold_throwsIllegalArgumentException() {
        // given
        long negativeThreshold = -1L;
        // when / then
        assertThrows(IllegalArgumentException.class, () -> statusUtil.isErrorFree(negativeThreshold), "A negative threshold should cause IllegalArgumentException");
    }
}
