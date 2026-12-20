import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.function.Executable;

// import ch.qos.logback.core.status.StatusManagerImpl;
@ExtendWith(MockitoExtension.class)
class StatusUtil_isErrorFree_Test {

    // Mocked dependency required by the StatusUtil constructor
    @Mock
//     StatusManager mockStatusManager;

    // The real object under test (constructed with the mock)
//     StatusUtil realStatusUtil;

    // A spy wrapping the real object so we can stub getHighestLevel()
//     StatusUtil spyStatusUtil;

    /**
     * Helper data holder used by the parameterised test.
     */
    static class Scenario {

        final long threshold;

//         final Status[] statuses;

        // null means exception expected
        final Boolean expected;

        final String description;

//         Scenario(long threshold, Status[] statuses, Boolean expected, String description) {
            this.threshold = threshold;
            this.statuses = statuses;
            this.expected = expected;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh StatusUtil for each test
//         realStatusUtil = new StatusUtil(mockStatusManager);
        // Spy allows us to stub selected methods while keeping the rest of the
        // implementation intact.
        spyStatusUtil = spy(realStatusUtil);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions to avoid cross‑test contamination
        clearInvocations(mockStatusManager);
        // Reset the spy to its original state
        reset(spyStatusUtil);
        clearInvocations(mockStatusManager);
    }

    /**
     * Helper that creates a {@link Status} of the requested level and then
     * forces its timestamp to the supplied value (relative to {@code now}).
     */
//     private static Status createStatusWithTimestamp(int level, long timestamp) throws Exception {
//         Status status;
//         switch(level) {
//             case Status.INFO:
//                 status = new InfoStatus("info", null);
//                 break;
//             case Status.WARN:
//                 status = new WarnStatus("warn", null);
//                 break;
//             case Status.ERROR:
//                 status = new ErrorStatus("error", null);
//                 break;
//             default:
//                 // For levels > ERROR we create a mock Status that returns the custom level.
//                 status = mock(Status.class);
//                 when(status.getLevel()).thenReturn(level);
//                 when(status.toString()).thenReturn("custom level " + level);
//                 break;
//         }
//         // Use reflection to set the private 'timestamp' field in StatusBase.
//         Field tsField = StatusBase.class.getDeclaredField("timestamp");
//         tsField.setAccessible(true);
//         tsField.setLong(status, timestamp);
//         return status;
//     }

    /**
     * Supplies the exhaustive set of scenarios described in the JSON test
     * specification.  Each {@code Arguments} entry contains:
     * <ul>
     *   <li>threshold value</li>
     *   <li>array of {@link Status} objects to add (already timestamp‑adjusted)</li>
     *   <li>expected boolean result (or {@code null} when an exception is expected)</li>
     *   <li>description – used only for readability in the test name</li>
     * </ul>
     */
//     private static Stream<Arguments> provideScenarios() throws Exception {
//         long now = System.currentTimeMillis();
//         return Stream.of(new Scenario(0L, new Status[] {}, true, "No status objects added – should be error‑free"), new Scenario(0L, new Status[] { createStatusWithTimestamp(Status.WARN, now) }, true, "WARN status only – below ERROR"), new Scenario(0L, new Status[] { createStatusWithTimestamp(Status.ERROR, now) }, false, "ERROR status present – not error‑free"), new Scenario(0L, new Status[] { createStatusWithTimestamp(Status.ERROR + 1, now) }, false, "Fatal‑like status (level > ERROR) – not error‑free"), new Scenario(1000L, new Status[] { createStatusWithTimestamp(Status.INFO, now - 2000L), createStatusWithTimestamp(Status.ERROR, now - 3000L) }, true, "Both statuses older than threshold – ignored, thus error‑free"), new Scenario(1000L, new Status[] { createStatusWithTimestamp(Status.INFO, now - 500L), createStatusWithTimestamp(Status.ERROR, now - 200L) }, false, "INFO and ERROR within window – highest level is ERROR"), new Scenario(-1L, new Status[] {}, true, "Negative threshold, empty list – still error‑free"), new Scenario(-5L, new Status[] { createStatusWithTimestamp(Status.WARN, now) }, true, "Negative threshold, only WARN – error‑free"), new Scenario(-5L, new Status[] { createStatusWithTimestamp(Status.ERROR, now) }, false, "Negative threshold, ERROR present – not error‑free"), new Scenario(0L, new Status[] { createStatusWithTimestamp(Status.ERROR, now + 10L) }, false, "Future ERROR with threshold 0 – considered, not error‑free"), new Scenario(0L, new Status[] { createStatusWithTimestamp(Status.ERROR, now - 10L) }, true, "Past ERROR excluded by threshold 0 – error‑free"), new Scenario(0L, new Status[] { createStatusWithTimestamp(Status.ERROR, now - 10L), createStatusWithTimestamp(Status.WARN, now + 5L) }, true, "Only WARN is within window – error‑free"), new Scenario(Long.MAX_VALUE, new Status[] { createStatusWithTimestamp(Status.INFO, now - 100L), createStatusWithTimestamp(Status.WARN, now - 50L), createStatusWithTimestamp(Status.ERROR, now - 10L) }, false, "All statuses considered, ERROR present – not error‑free"), new Scenario(Long.MAX_VALUE, new Status[] { createStatusWithTimestamp(Status.INFO, now - 100L), createStatusWithTimestamp(Status.WARN, now - 50L) }, true, "All statuses considered, highest is WARN – error‑free"), new Scenario(1000L, new Status[] { createStatusWithTimestamp(Status.ERROR, now - 1000L) }, false, "ERROR exactly on boundary – considered, not error‑free"), new Scenario(1000L, new Status[] { createStatusWithTimestamp(Status.INFO, now - 1000L) }, true, "INFO exactly on boundary – error‑free"), new Scenario(0L, null, null, "NPE when StatusManager is null")).map(s -> org.junit.jupiter.params.provider.Arguments.of(s.threshold, s.statuses, s.expected, s.description));
//     }

//     @Test
//     void isErrorFree_whenHighestLevelBelowError_returnsTrue() {
//         // GIVEN
//         long threshold = 1000L;
//         when(spyStatusUtil.getHighestLevel(threshold)).thenReturn(Status.INFO);
//         // WHEN
//         boolean result = spyStatusUtil.isErrorFree(threshold);
//         // THEN
//         assertTrue(result, "isErrorFree should return true when highest level is below ERROR");
//         verify(spyStatusUtil, times(1)).getHighestLevel(threshold);
//     }

//     @Test
//     void isErrorFree_whenHighestLevelIsError_returnsFalse() {
//         // GIVEN
//         long threshold = 2000L;
//         when(spyStatusUtil.getHighestLevel(threshold)).thenReturn(Status.ERROR);
//         // WHEN
//         boolean result = spyStatusUtil.isErrorFree(threshold);
//         // THEN
//         assertFalse(result, "isErrorFree should return false when highest level is ERROR");
//         verify(spyStatusUtil, times(1)).getHighestLevel(threshold);
//     }

//     @Test
//     void isErrorFree_whenHighestLevelAboveError_returnsFalse() {
//         // GIVEN
//         long threshold = 3000L;
//         int levelAboveError = Status.ERROR + 1;
//         when(spyStatusUtil.getHighestLevel(threshold)).thenReturn(levelAboveError);
//         // WHEN
//         boolean result = spyStatusUtil.isErrorFree(threshold);
//         // THEN
//         assertFalse(result, "isErrorFree should return false when highest level exceeds ERROR");
//         verify(spyStatusUtil, times(1)).getHighestLevel(threshold);
//     }

    /**
     * Verifies that a {@link NullPointerException} is thrown when the internal
     * {@link StatusManager} reference is {@code null}.  This matches the two
     * JSON cases in the “NullPointerException when internal StatusManager is null”
     * group.
     */
//     @Test
//     void isErrorFree_whenStatusManagerIsNull_throwsNPE() {
//         // Construct a StatusUtil with a null StatusManager (cast to disambiguate the constructor)
//         StatusUtil su = new StatusUtil((StatusManager) null);
//         Executable callWithZero = () -> su.isErrorFree(0L);
//         Executable callWithNonZero = () -> su.isErrorFree(12345L);
//         assertAll(() -> assertThrows(NullPointerException.class, callWithZero, "Expected NPE when StatusManager is null and threshold=0"), () -> assertThrows(NullPointerException.class, callWithNonZero, "Expected NPE when StatusManager is null and threshold=12345"));
//     }
}