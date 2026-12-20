package ch.qos.logback.core.pattern;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_addInfo_Test {

    /**
     * Mocked {@link ContextAwareBase} that will receive the delegated call.
     */
    @Mock
    private ContextAwareBase mockCab;

    /**
     * Instance of the concrete test class whose {@code cab} field is replaced by the mock.
     */
    private TestDynamicConverter converter;

    /**
     * Concrete subclass used for testing the abstract {@link DynamicConverter}.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {

        // Provide a minimal implementation of the abstract convert method.
        @Override
        public String convert(Object event) {
            // The conversion result is irrelevant for the addInfo tests.
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Initialise mocks (handled by MockitoExtension, but explicit init is harmless)
        MockitoAnnotations.openMocks(this);
        // Create the concrete converter instance.
        converter = new TestDynamicConverter();
        // Replace the default ContextAwareBase (field 'cab') with the mock using reflection.
        Field cabField = DynamicConverter.class.getDeclaredField("cab");
        cabField.setAccessible(true);
        cabField.set(converter, mockCab);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interference between tests.
        reset(mockCab);
    }

    /**
     * Supplies the different message inputs required by the parameterized test.
     */
    private static Stream<Arguments> provideMessagesForDelegation() {
        return Stream.of(Arguments.of("Test message", "normal non‑empty string"), Arguments.of("", "empty string"), Arguments.of(null, "null value"));
    }

    @Test
    void addInfo_delegatesMessageToContextAwareBase() {
        // GIVEN
        String expectedMessage = "test info message";
        // WHEN
        converter.addInfo(expectedMessage);
        // THEN
        verify(mockCab, times(1)).addInfo(expectedMessage);
        verifyNoMoreInteractions(mockCab);
    }

    @Test
    void addInfo_delegatesMessageAndThrowableToContextAwareBase() {
        // GIVEN
        String expectedMessage = "info with exception";
        Throwable throwable = new IllegalArgumentException("bad argument");
        // WHEN
        converter.addInfo(expectedMessage, throwable);
        // THEN
        verify(mockCab, times(1)).addInfo(expectedMessage, throwable);
        verifyNoMoreInteractions(mockCab);
    }

    /**
     * Verifies that {@code addInfo(String)} forwards the supplied message
     * (including empty and null values) to {@link ContextAwareBase#addInfo(String)}.
     */
    @ParameterizedTest(name = "{index} => msg=''{0}'' ({1})")
    @MethodSource("provideMessagesForDelegation")
    void addInfo_delegatesVariousMessages(String msg, String description) {
        // WHEN
        converter.addInfo(msg);
        // THEN
        verify(mockCab, times(1)).addInfo(msg);
        verifyNoMoreInteractions(mockCab);
    }

    /**
     * Ensures that the converter's lifecycle state (started / stopped) does not affect
     * the delegation of {@code addInfo(String)}.
     */
    @Test
    void addInfo_delegatesRegardlessOfLifecycle() {
        String lifecycleMessage = "Message after start/stop";
        // ---- start phase -------------------------------------------------
        // set started = true
        converter.start();
        converter.addInfo(lifecycleMessage);
        verify(mockCab, times(1)).addInfo(lifecycleMessage);
        verifyNoMoreInteractions(mockCab);
        // clean slate for next phase
        reset(mockCab);
        // ---- stop phase --------------------------------------------------
        // set started = false
        converter.stop();
        converter.addInfo(lifecycleMessage);
        verify(mockCab, times(1)).addInfo(lifecycleMessage);
        verifyNoMoreInteractions(mockCab);
    }
}
