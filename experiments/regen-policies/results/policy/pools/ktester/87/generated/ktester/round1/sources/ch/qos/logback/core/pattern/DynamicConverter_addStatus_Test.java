package ch.qos.logback.core.pattern;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.mockito.Mockito.*;
import org.mockito.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Iterator;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_addStatus_Test {

    private TestDynamicConverter converter;

    @Mock
    private ContextAwareBase // mock that will replace the internal ContextAwareBase
    mockCab;

    // to close the MockitoAnnotations opened in @BeforeAll
    private AutoCloseable mocks;

    /**
     * A concrete subclass of the abstract {@link DynamicConverter} used only for testing.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {

        // Minimal implementation required for the abstract method.
        @Override
        public String convert(Object event) {
            return "";
        }
    }

    /**
     * Simple {@link Status} implementation used for non‑mocked instances.
     */
//     private static class SimpleStatus implements Status {

        private final String message;

        SimpleStatus(String message) {
            this.message = message;
        }

        @Override
        public int getLevel() {
            return Status.INFO;
        }

        @Override
        public String getMessage() {
            return message;
        }

        @Override
        public Throwable getThrowable() {
            return null;
        }

//         @Override
//         public int compareTo(Status o) {
//             return Integer.compare(this.getLevel(), o.getLevel());
//         }

//         @Override
//         public void remove(Status status) {
//             // no‑op for this simple implementation
//         }
    }

    /**
     * Custom {@link Status} implementation with a throwable.
     */
//     private static class CustomStatus implements Status {

        private final String message;

        private final Throwable throwable;

        CustomStatus(String message, Throwable t) {
            this.message = message;
            this.throwable = t;
        }

        @Override
        public int getLevel() {
            return Status.INFO;
        }

        @Override
        public String getMessage() {
            return message;
        }

        @Override
        public Throwable getThrowable() {
            return throwable;
        }

//         @Override
//         public int compareTo(Status o) {
//             return Integer.compare(this.getLevel(), o.getLevel());
//         }

//         @Override
//         public void remove(Status status) {
//             // no‑op for this custom implementation
//         }
    }

    /**
     * {@link Status} implementation whose {@code toString()} throws.
     */
//     private static class ExplodingStatus implements Status {

        ExplodingStatus() {
        }

        @Override
        public int getLevel() {
            return Status.INFO;
        }

        @Override
        public String getMessage() {
            return "exploding";
        }

        @Override
        public Throwable getThrowable() {
            return null;
        }

//         @Override
//         public int compareTo(Status o) {
//             return Integer.compare(this.getLevel(), o.getLevel());
//         }

//         @Override
//         public void remove(Status status) {
//             // no‑op – we never intend to remove anything in the test
//         }

        @Override
        public String toString() {
            throw new RuntimeException("boom");
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Initialise Mockito annotations (required because we use @Mock without a runner)
        mocks = MockitoAnnotations.openMocks(this);
        // Create the concrete converter instance.
        converter = new TestDynamicConverter();
        // Replace the package‑private field `cab` with our mock using reflection.
        Field cabField = DynamicConverter.class.getDeclaredField("cab");
        cabField.setAccessible(true);
        cabField.set(converter, mockCab);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Reset the mock to avoid cross‑test interference.
        reset(mockCab);
        // Close the Mockito open‑mocks resource.
        mocks.close();
    }

    @Test
    void addStatus_delegatesToContextAwareBase() {
        // GIVEN
        Status mockStatus = mock(Status.class);
        // WHEN
        converter.addStatus(mockStatus);
        // THEN
        verify(mockCab, times(1)).addStatus(mockStatus);
    }

    @Test
    void addStatus_nullStatus_throwsNullPointerException() {
        // GIVEN
        doThrow(new NullPointerException()).when(mockCab).addStatus(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> converter.addStatus(null));
        verify(mockCab, times(1)).addStatus(null);
    }

    @Test
    void addStatus_multipleCalls_preservesOrder() {
        // GIVEN
        Status first = mock(Status.class);
        Status second = mock(Status.class);
        // WHEN
        converter.addStatus(first);
        converter.addStatus(second);
        // THEN
        InOrder inOrder = inOrder(mockCab);
        inOrder.verify(mockCab).addStatus(first);
        inOrder.verify(mockCab).addStatus(second);
    }

    @Test
    void addStatus_statusWithNullMessage_isAccepted() {
        // GIVEN
        Status statusWithNullMessage = mock(Status.class);
        when(statusWithNullMessage.getMessage()).thenReturn(null);
        // WHEN
        converter.addStatus(statusWithNullMessage);
        // THEN
        verify(mockCab, times(1)).addStatus(statusWithNullMessage);
    }

    @Test
    void addStatus_whenStarted_doesNotChangeStartedFlag() throws Exception {
        // GIVEN
        // set started = true
        converter.start();
        Field startedField = DynamicConverter.class.getDeclaredField("started");
        startedField.setAccessible(true);
        assertTrue((boolean) startedField.get(converter));
        Status status = mock(Status.class);
        // WHEN
        converter.addStatus(status);
        // THEN
        assertTrue((boolean) startedField.get(converter), "started flag should stay true");
        verify(mockCab, times(1)).addStatus(status);
    }

    @Test
    void addStatus_whenStopped_doesNotChangeStartedFlag() throws Exception {
        // GIVEN
        // set started = false
        converter.stop();
        Field startedField = DynamicConverter.class.getDeclaredField("started");
        startedField.setAccessible(true);
        assertFalse((boolean) startedField.get(converter));
        Status status = mock(Status.class);
        // WHEN
        converter.addStatus(status);
        // THEN
        assertFalse((boolean) startedField.get(converter), "started flag should stay false");
        verify(mockCab, times(1)).addStatus(status);
    }

    @Test
    void addStatus_customStatusSubclass_isDelegated() {
        // GIVEN
        CustomStatus customStatus = new CustomStatus("CUSTOM", new IllegalStateException("boom"));
        // WHEN
        converter.addStatus(customStatus);
        // THEN
        verify(mockCab, times(1)).addStatus(customStatus);
        // No exception should be thrown – the test would fail otherwise.
    }

    @Test
    void addStatus_explodingStatus_isHandledWithoutCallingToString() {
        // GIVEN
        ExplodingStatus explodingStatus = new ExplodingStatus();
        // WHEN / THEN
        // The method should simply forward the reference; any exception from toString()
        // would surface only if addStatus called it, which it does not.
        assertDoesNotThrow(() -> converter.addStatus(explodingStatus));
        verify(mockCab, times(1)).addStatus(explodingStatus);
    }

    @Test
    void addStatus_doesNotAffectOptionListOrContext() throws Exception {
        // GIVEN
        // Ensure that no context or option list has been set.
        Method getContextMethod = DynamicConverter.class.getMethod("getContext");
        assertNull(getContextMethod.invoke(converter));
        // option list is protected in FormattingConverter – we verify it stays null via reflection.
        Field optionListField = null;
        Class<?> clazz = converter.getClass().getSuperclass();
        while (clazz != null && optionListField == null) {
            try {
                optionListField = clazz.getDeclaredField("optionList");
            } catch (NoSuchFieldException ignored) {
                clazz = clazz.getSuperclass();
            }
        }
        if (optionListField != null) {
            optionListField.setAccessible(true);
            assertNull(optionListField.get(converter), "optionList should be null before addStatus");
        }
        Status status = mock(Status.class);
        // WHEN
        converter.addStatus(status);
        // THEN
        verify(mockCab, times(1)).addStatus(status);
        // Re‑check that context and option list are still unchanged.
        assertNull(getContextMethod.invoke(converter), "context should remain null");
        if (optionListField != null) {
            assertNull(optionListField.get(converter), "optionList should remain null");
        }
    }

    @Test
    void addStatus_sameInstanceMultipleTimes_recordsEachCall() {
        // GIVEN
        Status sameStatus = mock(Status.class);
        // WHEN
        converter.addStatus(sameStatus);
        converter.addStatus(sameStatus);
        // THEN
        verify(mockCab, times(2)).addStatus(sameStatus);
    }
}