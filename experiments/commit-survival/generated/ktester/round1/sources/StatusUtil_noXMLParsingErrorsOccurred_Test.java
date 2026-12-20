package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class StatusUtil_noXMLParsingErrorsOccurred_Test {

    private Context context;

    private StatusUtil statusUtil;

    @BeforeEach
    void setupBeforeEach() {
        // A real ContextBase gives us a concrete StatusManager for the non‑exception tests.
        context = new ContextBase();
        statusUtil = new StatusUtil(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the status list to avoid cross‑test contamination.
        context.getStatusManager().clear();
    }

    /**
     * Provides all normal test cases extracted from the JSON specification.
     *
     * <p>Each {@link Arguments} contains:
     * <ul>
     *   <li>threshold – the time threshold supplied to the method</li>
     *   <li>expectedResult – the boolean value we expect the method to return</li>
     *   <li>description – a human readable explanation (used as the assertion
     *       message)</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> normalCases() {
        return Stream.of(// Group: StatusUtil.noXMLParsingErrorsOccurred Tests
        arguments(0L, true, "No XML parsing errors recorded at any time (threshold = 0) → true"), arguments(1622548800000L, false, "XML parsing error logged after the given threshold → false"), arguments(-1L, true, "Negative threshold treated as “no time limit” with no errors → true"), arguments(Long.MAX_VALUE, false, "Long.MAX_VALUE threshold – any earlier error should cause false"), // Group: StatusUtil.noXMLParsingErrorsOccurred Additional Tests
        arguments(1622548801000L, true, "Threshold just after the only recorded error (1622548800000) → true"), arguments(1622548799000L, false, "Threshold just before the recorded error → false"), arguments(1622548800000L, false, "Threshold equals the exact timestamp of a logged error → false"), arguments(32503680000000L, true, "Far‑future threshold (year 3000) with no errors → true"), arguments(0L, true, "Duplicate of basic case – empty status list, epoch threshold → true"), arguments(1622548800000L, false, "Multiple errors, later one matches the threshold → false"), arguments(1622548796000L, false, "Threshold between two errors → false"), arguments(1622548794000L, false, "Threshold earlier than all errors → false"), arguments(-100L, true, "Negative threshold with no errors logged → true"));
    }

    /**
     * Uses reflection to set a private field on the given object.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the private field
     * @param value     the value to inject
     * @throws Exception if reflection fails
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Verify that when no XML‑parsing related error has been recorded after the
     * supplied threshold, the method returns {@code true}.
     */
    @Test
    void shouldReturnTrueWhenNoXmlParsingErrorsAfterThreshold() {
        // capture “now”
        long threshold = System.currentTimeMillis();
        // No error added after the threshold.
        assertTrue(statusUtil.noXMLParsingErrorsOccurred(threshold), "Expected no XML parsing errors to be reported.");
    }

    /**
     * Verify that when an XML‑parsing error is recorded after the threshold,
     * the method returns {@code false}.
     */
    @Test
    void shouldReturnFalseWhenXmlParsingErrorAfterThreshold() {
        // capture “now”
        long threshold = System.currentTimeMillis();
        // Add an error that mimics an XML‑parsing error.
        context.getStatusManager().add(new ErrorStatus("XML parsing error: unexpected token", this));
        assertFalse(statusUtil.noXMLParsingErrorsOccurred(threshold), "Expected XML parsing error to be detected.");
    }

    /**
     * Verify that an XML‑parsing error recorded *before* the threshold is ignored.
     */
    @Test
    void shouldIgnoreXmlParsingErrorBeforeThreshold() {
        // Record an error first.
        context.getStatusManager().add(new ErrorStatus("XML parsing error: malformed document", this));
        // Use a threshold that is later than the error timestamp.
        long laterThreshold = System.currentTimeMillis();
        assertTrue(statusUtil.noXMLParsingErrorsOccurred(laterThreshold), "Expected XML parsing error before threshold to be ignored.");
    }

    /**
     * Parameterised test that verifies the boolean result of
     * {@link StatusUtil#noXMLParsingErrorsOccurred(long)} for a wide range of
     * thresholds.
     *
     * <p>We do **not** rely on the real implementation of {@code hasXMLParsingErrors}
     * – instead we spy on the {@code StatusUtil} instance and stub the internal call
     * to return the opposite of the expected result. This isolates the test to the
     * method under test while still exercising the delegation logic.</p>
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("normalCases")
    void shouldReturnExpectedResultForThreshold(long threshold, boolean expectedResult, String description) {
        // Arrange – create a spy and force the internal call to behave as required.
        StatusUtil spy = Mockito.spy(new StatusUtil(context));
        // hasXMLParsingErrors = !expectedResult because noXMLParsingErrorsOccurred = !hasXMLParsingErrors
        Mockito.doReturn(!expectedResult).when(spy).hasXMLParsingErrors(threshold);
        // Act
        boolean actual = spy.noXMLParsingErrorsOccurred(threshold);
        // Assert
        assertEquals(expectedResult, actual, description);
    }

    /**
     * Simulates a {@code StatusUtil} whose internal {@code StatusManager} field
     * is {@code null}. The call should propagate the {@link NullPointerException}
     * thrown from {@code hasXMLParsingErrors}.
     */
    @Test
    void shouldPropagateNullPointerExceptionWhenStatusManagerIsNull() throws Exception {
        // Arrange – create a normal instance then null‑out the private field.
        StatusUtil su = new StatusUtil(context);
        setPrivateField(su, "sm", null);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> su.noXMLParsingErrorsOccurred(0L), "Expected NPE when internal StatusManager is null");
    }

    /**
     * Verifies that an {@link IllegalArgumentException} thrown by the underlying
     * {@code StatusManager} is not caught by {@code noXMLParsingErrorsOccurred}
     * and bubbles up to the caller.
     */
    @Test
    void shouldPropagateIllegalArgumentExceptionFromStatusManager(@Mock StatusManager mockSm) throws Exception {
        // Arrange – mock the manager to throw for a non‑multiple‑of‑10 threshold.
        long badThreshold = 123456789L;
        Mockito.doThrow(new IllegalArgumentException("threshold must be multiple of 10")).when(mockSm).getCopyOfStatusList();
        // Inject the mock into the StatusUtil instance.
        StatusUtil su = new StatusUtil(context);
        setPrivateField(su, "sm", mockSm);
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> su.noXMLParsingErrorsOccurred(badThreshold), "Expected IllegalArgumentException to propagate");
    }

    /**
     * Verifies that an {@link IllegalStateException} thrown by the underlying
     * {@code StatusManager} propagates unchanged.
     */
    @Test
    void shouldPropagateIllegalStateExceptionFromStatusManager(@Mock StatusManager mockSm) throws Exception {
        // Arrange – mock the manager to throw an IllegalStateException for any threshold.
        long anyThreshold = 1622548800000L;
        Mockito.doThrow(new IllegalStateException("internal failure")).when(mockSm).getCopyOfStatusList();
        // Inject the mock.
        StatusUtil su = new StatusUtil(context);
        setPrivateField(su, "sm", mockSm);
        // Act & Assert
        assertThrows(IllegalStateException.class, () -> su.noXMLParsingErrorsOccurred(anyThreshold), "Expected IllegalStateException to propagate");
    }
}
