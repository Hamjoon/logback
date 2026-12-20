package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.*;
import java.util.List;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_addError_Test {

    private TestDynamicConverter converter;

    @Mock
    private ContextAwareBase // mock that will replace the real ContextAwareBase
    mockCab;

    /* --------------------------------------------------------------
     *  Helper concrete class – DynamicConverter is abstract.
     * -------------------------------------------------------------- */
    private static class TestDynamicConverter extends DynamicConverter<Object> {

        @Override
        public String convert(Object event) {
            // not needed for these tests
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create a fresh instance for each test
        converter = new TestDynamicConverter();
        // Replace the default ContextAwareBase (field name: cab) with the Mockito mock.
        // The field has package‑private visibility, so we can access it via reflection.
        Field cabField = DynamicConverter.class.getDeclaredField("cab");
        cabField.setAccessible(true);
        cabField.set(converter, mockCab);
    }

    @AfterEach
    void teardownAfterEach() {
        // MockitoExtension will automatically reset the mock between tests,
        // but we can also clear the reference to aid GC.
        converter = null;
    }

    /* --------------------------------------------------------------
     *  Utility to replace the private 'cab' field with a mock.
     * -------------------------------------------------------------- */
    private void injectMockCab() throws Exception {
        Field cabField = DynamicConverter.class.getDeclaredField("cab");
        cabField.setAccessible(true);
        cabField.set(converter, mockCab);
    }

    private static Stream<Arguments> provideMessagesWithoutContext() {
        return Stream.of(Arguments.of("Simple error message", "Simple error message"), Arguments.of("", ""), Arguments.of(null, "null"), Arguments.of("   ", "   "), Arguments.of("\"Quote\" and \n new line", "\"Quote\" and \n new line"), Arguments.of("Ошибка", "Ошибка"));
    }

    private static Stream<Arguments> provideMessagesWithContext() {
        return Stream.of(Arguments.of("Contextual error", "Contextual error"), Arguments.of("", ""), Arguments.of(null, "null"), Arguments.of("   ", "   "), Arguments.of("\"Quote\" and \n new line", "\"Quote\" and \n new line"), Arguments.of("Ошибка", "Ошибка"));
    }

    @Test
    void addError_delegatesToContextAwareBase() {
        // GIVEN
        String errorMessage = "sample error";
        // WHEN
        converter.addError(errorMessage);
        // THEN
        verify(mockCab).addError(errorMessage);
    }

    @Test
    void addError_delegatesToContextAwareBase_withoutContext() throws Exception {
        // GIVEN
        injectMockCab();
        String errorMessage = "sample error";
        // WHEN
        converter.addError(errorMessage);
        // THEN
        verify(mockCab).addError(errorMessage);
    }

    @ParameterizedTest(name = "{index} => msg={0}")
    @MethodSource("provideMessagesWithoutContext")
    void addError_recordsMessage_withoutContext(String msg, String expectedMessage) throws Exception {
        // GIVEN
        injectMockCab();
        // WHEN
        converter.addError(msg);
        // THEN
        // The mock should receive exactly one call with the *same* argument we passed.
        // For a null argument we expect the literal string "null" because ContextAwareBase
        // converts null to the string "null".
        String passed = (msg == null) ? "null" : msg;
        verify(mockCab).addError(passed);
        verifyNoMoreInteractions(mockCab);
    }

    @Test
    void addError_multipleInvocations_withoutContext() throws Exception {
        // GIVEN
        injectMockCab();
        List<String> msgs = List.of("First error", "Second error", "Third error");
        // WHEN
        msgs.forEach(converter::addError);
        // THEN
        InOrder inOrder = inOrder(mockCab);
        msgs.forEach(msg -> inOrder.verify(mockCab).addError(msg));
        verifyNoMoreInteractions(mockCab);
    }

    @Test
    void addError_afterStop_withoutContext() throws Exception {
        // GIVEN
        injectMockCab();
        // lifecycle stopped
        converter.stop();
        String msg = "Error after stop";
        // WHEN
        converter.addError(msg);
        // THEN
        verify(mockCab).addError(msg);
    }

    @Test
    void addError_delegatesToContextStatusManager_withContext() {
        // GIVEN
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        converter.setContext(mockContext);
        String errorMessage = "Contextual error";
        // WHEN
        converter.addError(errorMessage);
        // THEN
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(captor.capture());
        Status captured = captor.getValue();
        assertTrue(captured instanceof ErrorStatus, "Status should be an ErrorStatus");
        assertEquals(errorMessage, captured.getMessage());
    }

    @ParameterizedTest(name = "{index} => msg={0}")
    @MethodSource("provideMessagesWithContext")
    void addError_recordsMessage_withContext(String msg, String expectedMessage) {
        // GIVEN
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        converter.setContext(mockContext);
        // can be null
        String input = msg;
        // WHEN
        converter.addError(input);
        // THEN
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(captor.capture());
        Status captured = captor.getValue();
        assertTrue(captured instanceof ErrorStatus, "Status should be an ErrorStatus");
        // ContextAwareBase converts null to the string "null"
        String expected = (msg == null) ? "null" : msg;
        assertEquals(expected, captured.getMessage());
    }

    @Test
    void addError_multipleInvocations_withContext() {
        // GIVEN
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        converter.setContext(mockContext);
        List<String> msgs = List.of("First error", "Second error", "Third error");
        // WHEN
        msgs.forEach(converter::addError);
        // THEN
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(msgs.size())).add(captor.capture());
        List<Status> captured = captor.getAllValues();
        for (int i = 0; i < msgs.size(); i++) {
            Status s = captured.get(i);
            assertTrue(s instanceof ErrorStatus, "Status should be an ErrorStatus");
            assertEquals(msgs.get(i), s.getMessage(), "Message order must be preserved");
        }
    }

    @Test
    void addError_afterStop_withContext() {
        // GIVEN
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        converter.setContext(mockContext);
        // lifecycle stopped
        converter.stop();
        String msg = "Error after stop";
        // WHEN
        converter.addError(msg);
        // THEN
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(captor.capture());
        Status captured = captor.getValue();
        assertTrue(captured instanceof ErrorStatus);
        assertEquals(msg, captured.getMessage());
    }
}
