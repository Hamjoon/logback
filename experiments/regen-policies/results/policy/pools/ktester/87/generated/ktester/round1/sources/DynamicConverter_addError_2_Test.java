package ch.qos.logback.core.pattern;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.List;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_addError_2_Test {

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
     * Concrete implementation DynamicConverter_addError_2_Testthe abstract {@link DynamicConverter}.
     */
    static class DummyConverter extends DynamicConverter<Object> {

        // FormattingConverter<E> (the superclass DynamicConverter_addError_2_TestDynamicConverter) defines an abstract
        // {@code convert(E event)} method.  Providing a trivial implementation satisfies the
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
        // The default constructor already created a real cab, but we replace it to be explicit.
        ContextAwareBase realCab = new ContextAwareBase(converter);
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
        // Verify that the call is delegated exactly once with the same arguments.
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
}
