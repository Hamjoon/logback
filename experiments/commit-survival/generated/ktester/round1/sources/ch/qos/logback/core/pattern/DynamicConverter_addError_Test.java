package ch.qos.logback.core.pattern;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_addError_Test {

    /**
     * Mock that will replace the internal {@code cab} field of the converter.
     */
    @Mock
    private ContextAwareBase mockCab;

    /**
     * Instance of the concrete converter under test.
     */
    private TestConverter converter;

    /**
     * Concrete subclass used for testing – the abstract methods are given no‑op implementations.
     */
    private static class TestConverter extends DynamicConverter<Object> {

        // FormattingConverter<E> requires implementation of the abstract method `convert`.
        @Override
        public String convert(Object event) {
            // not needed for the current test
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create the concrete converter.
        converter = new TestConverter();
        // Replace the default ContextAwareBase with a Mockito mock.
        Field cabField = DynamicConverter.class.getDeclaredField("cab");
        cabField.setAccessible(true);
        cabField.set(converter, mockCab);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – helps GC and isolates tests.
        converter = null;
        mockCab = null;
    }

    /**
     * Provides a variety of message inputs for the normal delegation test.
     */
    private static Stream<String> normalMessageProvider() {
        return Stream.of(// regular non‑null, non‑empty
        "Test error message", // empty string
        "", // null reference
        null, // very long message
        "A".repeat(5000));
    }

    @Test
    @DisplayName("addError(String) should delegate to ContextAwareBase.addError(String)")
    void addError_delegatesToContextAwareBase() {
        // GIVEN
        String errorMessage = "sample error";
        // WHEN
        converter.addError(errorMessage);
        // THEN
        verify(mockCab, times(1)).addError(errorMessage);
        verifyNoMoreInteractions(mockCab);
    }

    @ParameterizedTest(name = "addError(\"{0}\") should delegate to ContextAwareBase")
    @MethodSource("normalMessageProvider")
    void addError_delegatesToContextAwareBase_normalMessages(String msg) {
        // WHEN
        converter.addError(msg);
        // THEN
        verify(mockCab, times(1)).addError(msg);
        verifyNoMoreInteractions(mockCab);
    }

    @Test
    @DisplayName("addError called twice with different messages – both are delegated")
    void addError_multipleSequentialCalls() {
        // GIVEN
        String first = "first error";
        String second = "second error";
        // WHEN
        converter.addError(first);
        converter.addError(second);
        // THEN
        verify(mockCab, times(1)).addError(first);
        verify(mockCab, times(1)).addError(second);
        verifyNoMoreInteractions(mockCab);
    }

    @Test
    @DisplayName("addError throws NPE when internal ContextAwareBase (cab) is null")
    void addError_nullInternalCab_throwsNPE() throws Exception {
        // Arrange: replace the cab field with null via reflection
        Field cabField = DynamicConverter.class.getDeclaredField("cab");
        cabField.setAccessible(true);
        cabField.set(converter, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> converter.addError("any message"));
    }

    @Test
    @DisplayName("addError(null) throws NPE when internal ContextAwareBase (cab) is null")
    void addError_nullMessageAndNullCab_throwsNPE() throws Exception {
        // Arrange: nullify the cab field
        Field cabField = DynamicConverter.class.getDeclaredField("cab");
        cabField.setAccessible(true);
        cabField.set(converter, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> converter.addError(null));
    }

    @Test
    @DisplayName("addError propagates RuntimeException thrown by delegate")
    void addError_delegateThrowsRuntimeException_propagated() {
        // Arrange: configure mock to throw a RuntimeException for any argument
        RuntimeException delegateEx = new RuntimeException("delegate failure");
        doThrow(delegateEx).when(mockCab).addError(anyString());
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> converter.addError("trigger exception"));
        assertSame(delegateEx, thrown, "The exception from the delegate must be propagated unchanged");
    }

    @Test
    @DisplayName("addError(null) propagates RuntimeException thrown by delegate")
    void addError_nullMessageDelegateThrowsRuntimeException_propagated() {
        // Arrange: configure mock to throw a RuntimeException even for null input
        RuntimeException delegateEx = new RuntimeException("delegate failure on null");
        doThrow(delegateEx).when(mockCab).addError(isNull());
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> converter.addError(null));
        assertSame(delegateEx, thrown, "The exception from the delegate must be propagated unchanged");
    }
}
