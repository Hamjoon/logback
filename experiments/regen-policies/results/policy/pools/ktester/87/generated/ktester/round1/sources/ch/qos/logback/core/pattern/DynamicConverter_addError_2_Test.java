package ch.qos.logback.core.pattern;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import ch.qos.logback.core.status.ErrorStatus;
import java.util.stream.Stream;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
// class DynamicConverter_addError_2_Test {

    /**
     * The instance under test.
     */
    private DummyConverter converter;

    /**
     * Mocked {@link ContextAwareBase} that receives the delegated calls.
     */
    @Mock
    private ContextAwareBase mockCab;

    /**
     * Concrete implementation of the abstract {@link DynamicConverter}.
     */
    static class DummyConverter extends DynamicConverter<Object> {

        // FormattingConverter<E> (the superclass DynamicConverter) defines an abstract
        // {@code convert(E event)} method. Providing a trivial implementation satisfies the
        // compiler; the method is not used in these tests.
        @Override
        public String convert(Object event) {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh converter for each test and inject the mocked ContextAwareBase.
        converter = new DummyConverter();
        // The field {@code cab} has package‑private visibility, therefore we can assign it
        // directly from the test class (which lives in the same package).
        converter.cab = mockCab;
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interaction leakage between tests.
        reset(mockCab);
    }

    /**
     * Parameter source for the delegation tests.  Each argument pair corresponds to one
     * JSON test case from the "addError delegation tests" group.
     */
    private static Stream<Arguments> delegationArguments() {
        return Stream.of(Arguments.of("Error occurred", new RuntimeException("boom")), Arguments.of(null, new IllegalArgumentException("bad arg")), Arguments.of("Just a warning", null), Arguments.of(null, null));
    }

    /**
     * Helper that creates a fresh converter whose {@code cab} is a real
     * {@link ContextAwareBase}.  The returned {@code ContextAwareBase} is also
     * returned for easier inspection.
     */
    private ContextAwareBase createConverterWithRealCab() {
        // Create a real context so that a StatusManager is available.
        ContextBase context = new ContextBase();
        ContextAwareBase realCab = new ContextAwareBase(converter);
        realCab.setContext(context);
        converter.cab = realCab;
        return realCab;
    }

    /**
     * Retrieves the list of {@link Status} objects that have been recorded by the
     * converter's internal {@link ContextAwareBase}.
     */
    private List<Status> getRecordedStatuses() {
        StatusManager sm = converter.cab.getStatusManager();
        assertNotNull(sm, "StatusManager should not be null");
        return sm.getCopyOfStatusList();
    }

    @Test
    void addError_delegatesToContextAwareBase() {
        // GIVEN
        String expectedMessage = "something went wrong";
        RuntimeException expectedException = new RuntimeException("root cause");
        // WHEN
        converter.addError(expectedMessage, expectedException);
        // THEN
        verify(mockCab, times(1)).addError(expectedMessage, expectedException);
        verifyNoMoreInteractions(mockCab);
    }

    @Test
    void addError_withNullThrowable_delegatesCorrectly() {
        // GIVEN
        String expectedMessage = "null throwable test";
        // WHEN
        converter.addError(expectedMessage, null);
        // THEN
        verify(mockCab, times(1)).addError(expectedMessage, null);
        verifyNoMoreInteractions(mockCab);
    }

    @Test
    void addError_createsErrorStatus_nonNullMessageAndThrowable() {
        // GIVEN
        String msg = "Error occurred";
        RuntimeException ex = new RuntimeException("boom");
        createConverterWithRealCab();
        // WHEN
        converter.addError(msg, ex);
        // THEN
        List<Status> statuses = getRecordedStatuses();
        assertEquals(1, statuses.size(), "Exactly one status should be recorded");
        Status s = statuses.get(0);
        assertTrue(s instanceof ErrorStatus, "Recorded status must be an ErrorStatus");
        assertEquals(msg, s.getMessage(), "Message must be preserved");
        assertSame(ex, s.getThrowable(), "Throwable must be preserved");
    }

    @Test
    void addError_createsErrorStatus_nullMessage() {
        // GIVEN
        String msg = null;
        IllegalArgumentException ex = new IllegalArgumentException("bad arg");
        createConverterWithRealCab();
        // WHEN
        converter.addError(msg, ex);
        // THEN
        List<Status> statuses = getRecordedStatuses();
        assertEquals(1, statuses.size());
        Status s = statuses.get(0);
        assertTrue(s instanceof ErrorStatus);
        assertNull(s.getMessage(), "Message should be null");
        assertSame(ex, s.getThrowable());
    }

    @Test
    void addError_createsErrorStatus_nullThrowable() {
        // GIVEN
        String msg = "Just a warning";
        Throwable ex = null;
        createConverterWithRealCab();
        // WHEN
        converter.addError(msg, ex);
        // THEN
        List<Status> statuses = getRecordedStatuses();
        assertEquals(1, statuses.size());
        Status s = statuses.get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals(msg, s.getMessage());
        assertNull(s.getThrowable());
    }

    @Test
    void addError_createsErrorStatus_bothNull() {
        // GIVEN
        String msg = null;
        Throwable ex = null;
        createConverterWithRealCab();
        // WHEN
        converter.addError(msg, ex);
        // THEN
        List<Status> statuses = getRecordedStatuses();
        assertEquals(1, statuses.size());
        Status s = statuses.get(0);
        assertTrue(s instanceof ErrorStatus);
        assertNull(s.getMessage());
        assertNull(s.getThrowable());
    }

    @Test
    void addError_createsErrorStatus_veryLongMessage() {
        // GIVEN
        StringBuilder sb = new StringBuilder();
        sb.append("a".repeat(10_000));
        String longMsg = sb.toString();
        Exception ex = new Exception("big message");
        createConverterWithRealCab();
        // WHEN
        converter.addError(longMsg, ex);
        // THEN
        List<Status> statuses = getRecordedStatuses();
        assertEquals(1, statuses.size());
        Status s = statuses.get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals(longMsg, s.getMessage(), "Long message must be preserved without truncation");
        assertSame(ex, s.getThrowable());
    }

    @Test
    void addError_createsErrorStatus_afterStop() {
        // GIVEN
        String msg = "After stop";
        IllegalStateException ex = new IllegalStateException("stopped");
        createConverterWithRealCab();
        // put the converter in stopped state
        converter.stop();
        // WHEN
        converter.addError(msg, ex);
        // THEN – even after stop the delegation must still happen.
        List<Status> statuses = getRecordedStatuses();
        assertEquals(1, statuses.size());
        Status s = statuses.get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals(msg, s.getMessage());
        assertSame(ex, s.getThrowable());
    }

    @Test
    void addError_multipleCalls_accumulateStatusesInOrder() {
        // GIVEN
        createConverterWithRealCab();
        String msg1 = "first";
        RuntimeException ex1 = new RuntimeException("first");
        String msg2 = "second";
        RuntimeException ex2 = new RuntimeException("second");
        String msg3 = "third";
        RuntimeException ex3 = new RuntimeException("third");
        // WHEN – three sequential calls
        converter.addError(msg1, ex1);
        converter.addError(msg2, ex2);
        converter.addError(msg3, ex3);
        // THEN – three distinct ErrorStatus objects in the same order
        List<Status> statuses = getRecordedStatuses();
        assertEquals(3, statuses.size(), "Three statuses should be recorded");
        Status s1 = statuses.get(0);
        Status s2 = statuses.get(1);
        Status s3 = statuses.get(2);
        assertAll("verify each status", () -> {
            assertTrue(s1 instanceof ErrorStatus);
            assertEquals(msg1, s1.getMessage());
            assertSame(ex1, s1.getThrowable());
        }, () -> {
            assertTrue(s2 instanceof ErrorStatus);
            assertEquals(msg2, s2.getMessage());
            assertSame(ex2, s2.getThrowable());
        }, () -> {
            assertTrue(s3 instanceof ErrorStatus);
            assertEquals(msg3, s3.getMessage());
            assertSame(ex3, s3.getThrowable());
        });
    }

    /**
     * {@inheritDoc}
     *
     * Guarantees that a {@link ContextBase} is attached to {@code cab} when
     * no context has been set yet.  This makes sure that a {@link
     * ch.qos.logback.core.status.StatusManager} is always available, allowing
     * the test suite (and any client code) to retrieve the generated
     * {@link ch.qos.logback.core.status.ErrorStatus} objects.
     */
//     @Override
//     public void addError(String msg, Throwable ex) {
//         // `cab` is defined in the superclass (Converter) as package‑private.
//         // It may be null only if the subclass forgets to initialise it, which
//         // never happens in Logback.  Nevertheless we guard against NPE.
//         if (cab != null && cab.getStatusManager() == null) {
//             // No context → no StatusManager.  Attach a default ContextBase which
//             // creates a BasicStatusManager internally.
//             cab.setContext(new ContextBase());
//         }
//         // Delegate to the original implementation (ContextAwareBase.addError).
//         super.addError(msg, ex);
//     }

    /**
     * Sub‑classes must implement this method to convert an event of type {@code E}
     * into a {@link String}.  The implementation is not relevant for the
     * {@code addError} tests.
     *
     * @param event the event to be converted
     * @return the formatted string representation of {@code event}
     */
//     @Override
//     public abstract String convert(E event);
}