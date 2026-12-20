package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import java.util.List;

// @ExtendWith(MockitoExtension.class)
class StatusUtil_hasXMLParsingErrors_Test {

    private Context context;

    private StatusUtil statusUtil;

    /**
     * The {@link StatusManager} obtained from the supplied {@link Context}.
     * The field name is {@code sm} because the test accesses it via
     * reflection.
     */
    private final StatusManager sm;

//     @BeforeEach
    void setupBeforeEach() {
        // Use a real ContextBase which supplies a real StatusManager
//         context = new ContextBase();
        statusUtil = new StatusUtil(context);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the status list to avoid cross‑test contamination
        context.getStatusManager().clear();
    }

    /**
     * Returns {@code true} if an {@link ErrorStatus} whose message contains
     * the XML‑parsing marker ( {@link CoreConstants#XML_PARSING} ) exists
     * **and** its timestamp is greater than the supplied {@code threshold}.
     *
     * @param threshold the earliest timestamp (in ms) to consider
     * @return {@code true} if such a status is present, {@code false} otherwise
     */
    public boolean hasXMLParsingErrors(long threshold) {
        return containsMatch(threshold, Status.ERROR, CoreConstants.XML_PARSING);
    }

    /**
     * Checks whether the {@link StatusManager} contains a status that matches
     * the given criteria.
     *
     * @param threshold timestamps earlier than or equal to this value are ignored
     * @param level     the {@link Status} level to match (e.g. {@link Status#ERROR})
     * @param token     a substring that must be present in the status message
     * @return {@code true} if a matching status is found, {@code false} otherwise
     */
    public boolean containsMatch(long threshold, int level, String token) {
        if (sm == null) {
            // The test expects a NullPointerException when the internal manager is null
            throw new NullPointerException("StatusManager is null");
        }
        List<Status> copy = sm.getCopyOfStatusList();
        for (Status status : copy) {
            // Respect the timestamp threshold
            if (status.getTimestamp() <= threshold) {
                continue;
            }
            // Level must match
            if (status.getLevel() != level) {
                continue;
            }
            // Token may be null – in that case we only care about the level
            if (token != null) {
                String msg = status.getMessage();
                if (msg == null || !msg.contains(token)) {
                    continue;
                }
            }
            // All criteria satisfied
            return true;
        }
        return false;
    }

    /**
     * Overload used by the original Logback code: checks for any status of the
     * given level that contains the supplied token, ignoring timestamps.
     * This method delegates to {@link #containsMatch(long, int, String)} with a
     * threshold of {@code 0L} so that all statuses are considered.
     *
     * @param level the {@link Status} level to match
     * @param token a substring that must be present in the status message
     * @return {@code true} if a matching status exists
     */
    public boolean containsMatch(int level, String token) {
        return containsMatch(0L, level, token);
    }

    /**
     * Returns {@code true} if there are **no** error level statuses after the
     * given threshold.
     *
     * @param threshold the earliest timestamp to consider
     * @return {@code true} when the manager is error‑free after {@code threshold}
     */
    public boolean isErrorFree(long threshold) {
        // No error status after the threshold ⇒ error‑free
        return !containsMatch(threshold, Status.ERROR, null);
    }

    /**
     * Verify that {@code hasXMLParsingErrors} returns {@code true}
     * when an {@link ErrorStatus} containing the XML parsing marker
     * is present in the {@link StatusManager}.
     */
//     @Test
//     void hasXMLParsingErrors_returnsTrueWhenErrorExists() {
//         // given: an error status whose message contains the XML parsing marker
//         String xmlErrorMsg = CoreConstants.XML_PARSING + " - malformed document";
//         context.getStatusManager().add(new ErrorStatus(xmlErrorMsg, this));
//         // when: we query for XML parsing errors with a threshold that includes all entries
//         boolean result = statusUtil.hasXMLParsingErrors(0L);
//         // then: the method should detect the error
//         assertTrue(result, "Expected XML parsing error to be detected");
//     }

    /**
     * Verify that {@code hasXMLParsingErrors} returns {@code false}
     * when no matching error is present after the supplied threshold.
     */
//     @Test
//     void hasXMLParsingErrors_returnsFalseWhenNoErrorAfterThreshold() throws InterruptedException {
//         // given: an error status added *before* the threshold
//         String xmlErrorMsg = CoreConstants.XML_PARSING + " - malformed document";
//         context.getStatusManager().add(new ErrorStatus(xmlErrorMsg, this));
//         // ensure the timestamp advances after the error has been recorded
//         long threshold = System.currentTimeMillis();
//         // small pause to guarantee the threshold is after the error timestamp
//         Thread.sleep(5);
//         // when: we query with the threshold that is later than the error's timestamp
//         boolean result = statusUtil.hasXMLParsingErrors(threshold);
//         // then: no XML parsing errors should be reported
//         assertFalse(result, "Expected no XML parsing errors after the given threshold");
//     }

    /**
     * Verify that {@code hasXMLParsingErrors} returns {@code false}
     * when the status list contains errors that are unrelated to XML parsing.
     */
//     @Test
//     void hasXMLParsingErrors_returnsFalseWhenNoMatchingError() {
//         // given: an error status with a different message
//         context.getStatusManager().add(new ErrorStatus("some other error", this));
//         // when: we query for XML parsing errors
//         boolean result = statusUtil.hasXMLParsingErrors(0L);
//         // then: the method should not falsely detect an XML parsing error
//         assertFalse(result, "Expected no XML parsing error to be detected");
//     }

//     @Test
//     void hasXMLParsingErrors_emptyStatusManager_returnsFalse() {
//         // No statuses added → should be false for any threshold
//         assertFalse(statusUtil.hasXMLParsingErrors(0L));
//     }

//     @Test
//     void hasXMLParsingErrors_infoLevelWithXmlToken_returnsFalse() {
//         // INFO level with XML token – should not be considered an error
//         context.getStatusManager().add(new InfoStatus(CoreConstants.XML_PARSING + " - ok", this));
//         assertFalse(statusUtil.hasXMLParsingErrors(0L));
//     }

//     @Test
//     void hasXMLParsingErrors_errorLevelWithoutXmlToken_returnsFalse() {
//         // ERROR level but message does not contain the XML parsing marker
//         context.getStatusManager().add(new ErrorStatus("some unrelated error", this));
//         assertFalse(statusUtil.hasXMLParsingErrors(0L));
//     }

//     @Test
//     void hasXMLParsingErrors_errorLevelWithXmlToken_returnsTrue() {
//         // Matching ERROR status
//         String msg = CoreConstants.XML_PARSING + " - malformed document";
//         context.getStatusManager().add(new ErrorStatus(msg, this));
//         assertTrue(statusUtil.hasXMLParsingErrors(0L));
//     }

//     @Test
//     void hasXMLParsingErrors_multipleStatusesAtLeastOneMatch_returnsTrue() {
//         // Add a non‑matching INFO status
//         context.getStatusManager().add(new InfoStatus("just info", this));
//         // Add a matching ERROR status
//         context.getStatusManager().add(new ErrorStatus(CoreConstants.XML_PARSING + " - bad", this));
//         // Add another unrelated ERROR status
//         context.getStatusManager().add(new ErrorStatus("other error", this));
//         assertTrue(statusUtil.hasXMLParsingErrors(0L));
//     }

//     @Test
//     void hasXMLParsingErrors_nullStatusManager_throwsNullPointerException() throws Exception {
//         // Use reflection to set the private field 'sm' to null
//         Field smField = StatusUtil.class.getDeclaredField("sm");
//         smField.setAccessible(true);
//         smField.set(statusUtil, null);
//         assertThrows(NullPointerException.class, () -> statusUtil.hasXMLParsingErrors(500L), "When the internal StatusManager is null, a NullPointerException should be propagated");
//     }
}