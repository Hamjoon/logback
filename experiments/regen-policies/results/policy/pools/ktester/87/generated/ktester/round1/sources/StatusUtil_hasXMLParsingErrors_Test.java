package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class StatusUtil_hasXMLParsingErrors_Test {

    private Context context;

    private StatusUtil statusUtil;

    @BeforeEach
    void setupBeforeEach() {
        // Use a real ContextBase which supplies a real StatusManager
        context = new ContextBase();
        statusUtil = new StatusUtil(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the status list to avoid cross‑test contamination
        context.getStatusManager().clear();
    }

    /**
     * Verify that {@code hasXMLParsingErrors} returns {@code true}
     * when an {@link ErrorStatus} containing the XML parsing marker
     * is present in the {@link StatusManager}.
     */
    @Test
    void hasXMLParsingErrors_returnsTrueWhenErrorExists() {
        // given: an error status whose message contains the XML parsing marker
        String xmlErrorMsg = CoreConstants.XML_PARSING + " - malformed document";
        context.getStatusManager().add(new ErrorStatus(xmlErrorMsg, this));
        // when: we query for XML parsing errors with a threshold that includes all entries
        boolean result = statusUtil.hasXMLParsingErrors(0L);
        // then: the method should detect the error
        assertTrue(result, "Expected XML parsing error to be detected");
    }

    /**
     * Verify that {@code hasXMLParsingErrors} returns {@code false}
     * when no matching error is present after the supplied threshold.
     */
    @Test
    void hasXMLParsingErrors_returnsFalseWhenNoErrorAfterThreshold() throws InterruptedException {
        // given: an error status added *before* the threshold
        String xmlErrorMsg = CoreConstants.XML_PARSING + " - malformed document";
        context.getStatusManager().add(new ErrorStatus(xmlErrorMsg, this));
        // ensure the timestamp advances after the error has been recorded
        long threshold = System.currentTimeMillis();
        // small pause to guarantee the threshold is after the error timestamp
        Thread.sleep(5);
        // when: we query with the threshold that is later than the error's timestamp
        boolean result = statusUtil.hasXMLParsingErrors(threshold);
        // then: no XML parsing errors should be reported
        assertFalse(result, "Expected no XML parsing errors after the given threshold");
    }

    /**
     * Verify that {@code hasXMLParsingErrors} returns {@code false}
     * when the status list contains errors that are unrelated to XML parsing.
     */
    @Test
    void hasXMLParsingErrors_returnsFalseWhenNoMatchingError() {
        // given: an error status with a different message
        context.getStatusManager().add(new ErrorStatus("some other error", this));
        // when: we query for XML parsing errors
        boolean result = statusUtil.hasXMLParsingErrors(0L);
        // then: the method should not falsely detect an XML parsing error
        assertFalse(result, "Expected no XML parsing error to be detected");
    }

//     @ParameterizedTest(name = "[{index}] threshold={0} → expected={1}")
//     @CsvSource({ // threshold, expectedResult, stubbedReturn
//     "1000, true, true", "1000, false, false" })
//     void hasXMLParsingErrors_basicBehaviour(long threshold, boolean expected, boolean stubReturn) {
//         // Spy the real instance so we can stub the protected containsMatch method
//         StatusUtil spy = Mockito.spy(statusUtil);
//         // Stub the three‑argument overload that hasXMLParsingErrors delegates to
//         doReturn(stubReturn).when(spy).containsMatch(eq(threshold), eq(Status.ERROR), eq(CoreConstants.XML_PARSING));
//         boolean result = spy.hasXMLParsingErrors(threshold);
//         assertEquals(expected, result, "hasXMLParsingErrors should return the value provided by the stubbed containsMatch");
//     }

//     @ParameterizedTest(name = "[{index}] threshold={0} → expected={1}")
//     @CsvSource({ "0, true, true", "-1, false, false" })
//     void hasXMLParsingErrors_edgeThresholds(long threshold, boolean expected, boolean stubReturn) {
//         StatusUtil spy = Mockito.spy(statusUtil);
//         doReturn(stubReturn).when(spy).containsMatch(eq(threshold), eq(Status.ERROR), eq(CoreConstants.XML_PARSING));
//         boolean result = spy.hasXMLParsingErrors(threshold);
//         assertEquals(expected, result, "Edge threshold should be forwarded unchanged to containsMatch");
//     }

//     @Test
//     void hasXMLParsingErrors_callsContainsMatchWithExactArguments_true() {
//         long threshold = 5000L;
//         StatusUtil spy = Mockito.spy(statusUtil);
//         doReturn(true).when(spy).containsMatch(eq(threshold), eq(Status.ERROR), eq(CoreConstants.XML_PARSING));
//         assertTrue(spy.hasXMLParsingErrors(threshold));
//         // Verify that the method was called once with the exact arguments
//         verify(spy, times(1)).containsMatch(eq(threshold), eq(Status.ERROR), eq(CoreConstants.XML_PARSING));
//     }

//     @Test
//     void hasXMLParsingErrors_callsContainsMatchWithExactArguments_false() {
//         long threshold = 5000L;
//         StatusUtil spy = Mockito.spy(statusUtil);
//         doReturn(false).when(spy).containsMatch(eq(threshold), eq(Status.ERROR), eq(CoreConstants.XML_PARSING));
//         assertFalse(spy.hasXMLParsingErrors(threshold));
//         verify(spy, times(1)).containsMatch(eq(threshold), eq(Status.ERROR), eq(CoreConstants.XML_PARSING));
//     }

    @Test
    void hasXMLParsingErrors_emptyStatusManager_returnsFalse() {
        // No statuses added → should be false for any threshold
        assertFalse(statusUtil.hasXMLParsingErrors(0L));
    }

    @Test
    void hasXMLParsingErrors_infoLevelWithXmlToken_returnsFalse() {
        // INFO level with XML token – should not be considered an error
        context.getStatusManager().add(new InfoStatus(CoreConstants.XML_PARSING + " - ok", this));
        assertFalse(statusUtil.hasXMLParsingErrors(0L));
    }

    @Test
    void hasXMLParsingErrors_errorLevelWithoutXmlToken_returnsFalse() {
        // ERROR level but message does not contain the XML parsing marker
        context.getStatusManager().add(new ErrorStatus("some unrelated error", this));
        assertFalse(statusUtil.hasXMLParsingErrors(0L));
    }

    @Test
    void hasXMLParsingErrors_errorLevelWithXmlToken_returnsTrue() {
        // Matching ERROR status
        String msg = CoreConstants.XML_PARSING + " - malformed document";
        context.getStatusManager().add(new ErrorStatus(msg, this));
        assertTrue(statusUtil.hasXMLParsingErrors(0L));
    }

    @Test
    void hasXMLParsingErrors_multipleStatusesAtLeastOneMatch_returnsTrue() {
        // Add a non‑matching INFO status
        context.getStatusManager().add(new InfoStatus("just info", this));
        // Add a matching ERROR status
        context.getStatusManager().add(new ErrorStatus(CoreConstants.XML_PARSING + " - bad", this));
        // Add another unrelated ERROR status
        context.getStatusManager().add(new ErrorStatus("other error", this));
        assertTrue(statusUtil.hasXMLParsingErrors(0L));
    }

    @Test
    void hasXMLParsingErrors_nullStatusManager_throwsNullPointerException() throws Exception {
        // Use reflection to set the private field 'sm' to null
        Field smField = StatusUtil.class.getDeclaredField("sm");
        smField.setAccessible(true);
        smField.set(statusUtil, null);
        assertThrows(NullPointerException.class, () -> statusUtil.hasXMLParsingErrors(500L), "When the internal StatusManager is null, a NullPointerException should be propagated");
    }

//     @Test
//     void hasXMLParsingErrors_containsMatchThrowsIllegalStateException_propagates() {
//         StatusUtil spy = Mockito.spy(statusUtil);
//         doThrow(new IllegalStateException("boom")).when(spy).containsMatch(anyLong(), anyInt(), anyString());
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> spy.hasXMLParsingErrors(2000L));
//         assertEquals("boom", ex.getMessage());
//     }

//     @Test
//     void hasXMLParsingErrors_containsMatchThrowsIllegalArgumentException_propagates() {
//         StatusUtil spy = Mockito.spy(statusUtil);
//         doThrow(new IllegalArgumentException("bad regex")).when(spy).containsMatch(anyLong(), anyInt(), anyString());
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> spy.hasXMLParsingErrors(1234L));
//         assertEquals("bad regex", ex.getMessage());
//     }
}