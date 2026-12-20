package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StatusUtil_noXMLParsingErrorsOccurred_Test {

    @Mock
    StatusManager // dependency of StatusUtil
    mockStatusManager;

    // real instance constructed with the mock
    private StatusUtil realStatusUtil;

    // spy that allows us to stub hasXMLParsingErrors
    private StatusUtil spyStatusUtil;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real StatusUtil with the mocked StatusManager and then spy it.
        realStatusUtil = new StatusUtil(mockStatusManager);
        spyStatusUtil = Mockito.spy(realStatusUtil);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock and the spy to avoid cross‑test interference.
        reset(mockStatusManager);
        // Mockito.reset also clears stubbings on the spy.
        reset(spyStatusUtil);
    }

    /**
     * Supplies the data extracted from the JSON test cases (all groups except the
     * one that expects a {@code NullPointerException}).
     *
     * @return a stream of arguments: threshold, expected boolean, description
     */
    private static Stream<Arguments> provideThresholdAndExpected() {
        return Stream.of(// group: noXMLParsingErrorsOccurred_NoStatuses
        Arguments.of(0L, true, "No statuses at all – hasXMLParsingErrors should be false, therefore wrapper returns true."), // group: noXMLParsingErrorsOccurred_NonXMLErrorsOnly
        Arguments.of(1000L, true, "Only non‑XML error statuses – wrapper should return true."), // group: noXMLParsingErrorsOccurred_XMLParsingErrorWithinThreshold
        Arguments.of(5000L, false, "Recent XML‑parsing error within threshold – wrapper should return false."), // group: noXMLParsingErrorsOccurred_XMLParsingErrorOutsideThreshold
        Arguments.of(1000L, true, "XML‑parsing error older than threshold – wrapper should return true."), // group: noXMLParsingErrorsOccurred_MixedStatuses_ThresholdCoversOnlyXML
        Arguments.of(3000L, false, "Mixed statuses with a recent XML error – wrapper should return false."), // group: noXMLParsingErrorsOccurred_MixedStatuses_ThresholdExcludesXML
        Arguments.of(200L, true, "Mixed statuses but XML error is older than threshold – wrapper should return true."), // group: noXMLParsingErrorsOccurred_ZeroThreshold
        Arguments.of(0L, false, "Zero threshold with a fresh XML error – wrapper should return false."), // group: noXMLParsingErrorsOccurred_NegativeThreshold
        Arguments.of(-1000L, true, "Negative threshold – treated as no recent errors, wrapper returns true."));
    }

    @Test
    void noXMLParsingErrorsOccurred_returnsTrueWhenNoParsingErrors() {
        // GIVEN
        long threshold = System.currentTimeMillis();
        // Stub the delegated method to indicate that there are *no* XML parsing errors.
        doReturn(false).when(spyStatusUtil).hasXMLParsingErrors(threshold);
        // WHEN
        boolean result = spyStatusUtil.noXMLParsingErrorsOccurred(threshold);
        // THEN
        assertTrue(result, "Expected noXMLParsingErrorsOccurred to return true when hasXMLParsingErrors is false");
        // Verify that the delegation actually happened.
        verify(spyStatusUtil, times(1)).hasXMLParsingErrors(threshold);
    }

    @Test
    void noXMLParsingErrorsOccurred_returnsFalseWhenParsingErrorsExist() {
        // GIVEN
        long threshold = System.currentTimeMillis();
        // Stub the delegated method to indicate that XML parsing errors are present.
        doReturn(true).when(spyStatusUtil).hasXMLParsingErrors(threshold);
        // WHEN
        boolean result = spyStatusUtil.noXMLParsingErrorsOccurred(threshold);
        // THEN
        assertFalse(result, "Expected noXMLParsingErrorsOccurred to return false when hasXMLParsingErrors is true");
        verify(spyStatusUtil, times(1)).hasXMLParsingErrors(threshold);
    }

    /**
     * Parameterized test that covers all JSON scenarios where a {@code StatusUtil}
     * instance is correctly constructed.  For each case we stub
     * {@code hasXMLParsingErrors} to return the logical opposite of the expected
     * result and then assert that {@code noXMLParsingErrorsOccurred} behaves
     * accordingly.
     *
     * @param threshold   the time‑threshold supplied to the method under test
     * @param expected    the boolean value we expect the method to return
     * @param description textual description of the scenario (used only for readability)
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideThresholdAndExpected")
    void noXMLParsingErrorsOccurred_behaviourBasedOnStub(long threshold, boolean expected, String description) {
        // GIVEN – stub the delegated method to produce the opposite of the expected outcome
        boolean stubValue = !expected;
        doReturn(stubValue).when(spyStatusUtil).hasXMLParsingErrors(threshold);
        // WHEN
        boolean result = spyStatusUtil.noXMLParsingErrorsOccurred(threshold);
        // THEN
        assertEquals(expected, result, () -> "Unexpected result for threshold=" + threshold + ". " + description);
        // Verify that the wrapper really delegated to the stubbed method exactly once.
        verify(spyStatusUtil, times(1)).hasXMLParsingErrors(threshold);
    }

    /**
     * Dedicated test for the scenario where {@code StatusUtil} is instantiated
     * with a {@code null} {@code StatusManager}.  According to the specification,
     * invoking {@code noXMLParsingErrorsOccurred} should propagate a
     * {@link NullPointerException} because the delegated call attempts to use
     * the missing manager.
     */
    @Test
    void noXMLParsingErrorsOccurred_throwsNPEWhenStatusManagerIsNull() {
        // GIVEN – a StatusUtil with a null StatusManager
        StatusUtil utilWithNullManager = new StatusUtil((StatusManager) null);
        long anyThreshold = 1000L;
        // WHEN / THEN – the call must throw NPE
        assertThrows(NullPointerException.class, () -> utilWithNullManager.noXMLParsingErrorsOccurred(anyThreshold), "Expected NullPointerException when StatusManager is null");
    }
}
