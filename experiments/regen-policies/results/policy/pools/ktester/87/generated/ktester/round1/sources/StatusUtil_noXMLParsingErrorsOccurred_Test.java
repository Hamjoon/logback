package ch.qos.logback.core.status;

import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.MockedStatic;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class StatusUtil_noXMLParsingErrorsOccurred_Test {

    private ContextBase context;

    private StatusUtil statusUtil;

    @BeforeEach
    void setupBeforeEach() {
        // a fresh Context (and thus a fresh StatusManager) for every test
        context = new ContextBase();
        statusUtil = new StatusUtil(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // ContextBase does not hold external resources that need explicit cleanup
        context = null;
        statusUtil = null;
    }

    private static Stream<Arguments> provideBooleanScenarios() {
        return Stream.of(// from the first group in the JSON
        Arguments.of(0L, false, true), Arguments.of(123456789L, true, false), Arguments.of(-1L, false, true), Arguments.of(Long.MAX_VALUE, true, false), // additional group – explicit stubbing of true/false
        Arguments.of(1L, false, true), Arguments.of(1L, true, false), Arguments.of(Long.MIN_VALUE, false, true), Arguments.of(Long.MIN_VALUE, true, false));
    }

    private static Stream<Arguments> provideExceptionScenarios() {
        return Stream.of(// from the exceptionScenarios group in the JSON
        Arguments.of(-5L, IllegalArgumentException.class), Arguments.of(42L, AssertionError.class), // The case where the StatusUtil reference itself is null is handled separately
        Arguments.of(0L, NullPointerException.class), Arguments.of(Long.MAX_VALUE, ArithmeticException.class));
    }

    /**
     * When there are no error statuses at all, the method should return {@code true}
     * because no XML parsing errors have occurred.
     */
    @Test
    void whenNoErrorStatuses_thenNoXMLParsingErrorsOccurredReturnsTrue() {
        long threshold = System.currentTimeMillis();
        // no status added to the manager
        assertTrue(statusUtil.noXMLParsingErrorsOccurred(threshold), "Expected no XML parsing errors when the status list is empty");
    }

    /**
     * When an {@link ErrorStatus} whose message contains the word "XML"
     * is added after the threshold, the method must return {@code false}.
     */
    @Test
    void whenXmlErrorAfterThreshold_thenNoXMLParsingErrorsOccurredReturnsFalse() {
        long threshold = System.currentTimeMillis();
        // add an XML‑parsing related error after the threshold
        context.getStatusManager().add(new ErrorStatus("XML parsing error while reading config", this));
        assertFalse(statusUtil.noXMLParsingErrorsOccurred(threshold), "Expected XML parsing error to be detected");
    }

    /**
     * An error that occurred *before* the threshold must be ignored.
     * The method should therefore return {@code true}.
     */
    @Test
    void whenXmlErrorBeforeThreshold_thenNoXMLParsingErrorsOccurredReturnsTrue() {
        // add an error first
        context.getStatusManager().add(new ErrorStatus("XML parsing error occurred earlier", this));
        // capture the threshold *after* the error has been recorded
        long threshold = System.currentTimeMillis();
        // no further XML errors after the threshold
        assertTrue(statusUtil.noXMLParsingErrorsOccurred(threshold), "XML error before threshold should not affect the result");
    }

    /**
     * An error that does not mention XML (even if it is after the threshold)
     * must not be considered an XML parsing error.
     */
    @Test
    void whenNonXmlErrorAfterThreshold_thenNoXMLParsingErrorsOccurredReturnsTrue() {
        long threshold = System.currentTimeMillis();
        // add a generic error that does not contain the word "XML"
        context.getStatusManager().add(new ErrorStatus("Some other configuration error", this));
        assertTrue(statusUtil.noXMLParsingErrorsOccurred(threshold), "Non‑XML error should not be treated as an XML parsing error");
    }

    /**
     * Scenarios where {@code hasXMLParsingErrors} returns a boolean value.
     * The wrapper must simply invert that value.
     */
    @ParameterizedTest(name = "[{index}] threshold={0}, hasXMLParsingErrors={1} → expected={2}")
    @MethodSource("provideBooleanScenarios")
    void booleanScenarios(long threshold, boolean hasXMLParsingErrorsResult, boolean expected) {
        // Spy the real instance so we can stub the protected method
        StatusUtil spy = Mockito.spy(statusUtil);
        // stub the underlying call
        Mockito.doReturn(hasXMLParsingErrorsResult).when(spy).hasXMLParsingErrors(threshold);
        boolean actual = spy.noXMLParsingErrorsOccurred(threshold);
        assertEquals(expected, actual, () -> String.format("For threshold %d, hasXMLParsingErrors returned %b, expected noXMLParsingErrorsOccurred to be %b", threshold, hasXMLParsingErrorsResult, expected));
    }

    /**
     * Scenarios where {@code hasXMLParsingErrors} throws an exception.
     * The wrapper must propagate the same exception unchanged.
     */
    @ParameterizedTest(name = "[{index}] threshold={0}, exception={1}")
    @MethodSource("provideExceptionScenarios")
    void exceptionScenarios(long threshold, Class<? extends Throwable> exceptionClass) {
        StatusUtil spy = Mockito.spy(statusUtil);
        // stub the method to throw the desired exception
        Mockito.doThrow(exceptionClass).when(spy).hasXMLParsingErrors(threshold);
        // The wrapper should let the exception bubble up unchanged
        Throwable thrown = assertThrows(exceptionClass, () -> spy.noXMLParsingErrorsOccurred(threshold), () -> "Expected exception " + exceptionClass.getSimpleName() + " to be propagated");
        assertNotNull(thrown);
    }

    /**
     * Special case: invoking the method on a {@code null} reference.
     * This is a pure Java NPE and must be verified.
     */
    @Test
    void whenStatusUtilIsNull_thenCallingMethodThrowsNullPointerException() {
        StatusUtil nullUtil = null;
        assertThrows(NullPointerException.class, () -> nullUtil.noXMLParsingErrorsOccurred(0L), "Calling a method on a null reference should throw NullPointerException");
    }

    /**
     * Special case: the internal {@code StatusManager} is {@code null}.
     * The real implementation of {@code hasXMLParsingErrors} dereferences it,
     * so a {@link NullPointerException} is expected.
     *
     * <p>We create a normal {@link StatusUtil} instance and then, via reflection,
     * set its private {@code sm} field to {@code null}.</p>
     */
    @Test
    void whenStatusManagerIsNull_thenNoXMLParsingErrorsOccurredThrowsNullPointerException() throws Exception {
        // Use reflection to null‑out the private field 'sm'
        Field smField = StatusUtil.class.getDeclaredField("sm");
        smField.setAccessible(true);
        smField.set(statusUtil, null);
        assertThrows(NullPointerException.class, () -> statusUtil.noXMLParsingErrorsOccurred(12345L), "If the internal StatusManager is null, a NullPointerException should be thrown");
    }
}
