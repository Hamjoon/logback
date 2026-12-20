package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.*;
import ch.qos.logback.core.model.conditional.*;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;

@ExtendWith(MockitoExtension.class)
class ModelClassToModelHandlerLinkerBase_link_Test {

    @Mock
    Context // mocked Context – no real behaviour needed
    mockContext;

    @Mock
    DefaultProcessor // the processor whose addHandler method we verify
    mockProcessor;

    // system under test
    ModelClassToModelHandlerLinkerBase linker;

    @Mock
    ModelInterpretationContext // needed for constructing a real DefaultProcessor
    mockMic;

    @BeforeEach
    void setupBeforeEach() {
        // The class under test has a constructor that accepts a Context
        linker = new ModelClassToModelHandlerLinkerBase(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference
        reset(mockProcessor, mockContext, mockMic);
    }

    @Test
    void link_registersAllModelHandlers() {
        // WHEN
        linker.link(mockProcessor);
        // THEN – verify that addHandler was called once for each expected model class
        verify(mockProcessor, times(1)).addHandler(eq(ImportModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(ShutdownHookModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(SequenceNumberGeneratorModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(SerializeModelModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(EventEvaluatorModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(ConversionRuleModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(DefineModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(IncludeModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(ParamModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(PropertyModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(TimestampModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(StatusListenerModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(ImplicitModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(IfModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(ThenModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(ElseModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(SiftModel.class), any());
        // Ensure no unexpected interactions occurred
        verifyNoMoreInteractions(mockProcessor);
    }

    /* --------------------------------------------------------------
     *  2. Null processor – should throw NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void link_null_defaultProcessor_throwsNPE() {
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> linker.link(null), "link(null) is expected to throw NullPointerException");
    }

    /* --------------------------------------------------------------
     *  3. Exception from the first addHandler call propagates
     * -------------------------------------------------------------- */
    @Test
    void link_propagatesExceptionFromFirstAddHandler() {
        // Simulate RuntimeException when ImportModel registration is attempted
        doThrow(new RuntimeException("boom on ImportModel")).when(mockProcessor).addHandler(eq(ImportModel.class), any());
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> linker.link(mockProcessor), "Exception from addHandler should propagate");
        assertEquals("boom on ImportModel", thrown.getMessage());
    }

    /* --------------------------------------------------------------
     *  4. Exception from the last addHandler call propagates
     * -------------------------------------------------------------- */
    @Test
    void link_propagatesExceptionFromLaterAddHandler() {
        // Simulate RuntimeException when SiftModel registration is attempted
        doThrow(new RuntimeException("boom on SiftModel")).when(mockProcessor).addHandler(eq(SiftModel.class), any());
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> linker.link(mockProcessor), "Exception from later addHandler should propagate");
        assertEquals("boom on SiftModel", thrown.getMessage());
    }

    /* --------------------------------------------------------------
     *  5. Duplicate registration on the same processor should fail
     * -------------------------------------------------------------- */
    @Test
    void link_duplicateRegistration_throwsIllegalArgumentException() {
        // Use a real DefaultProcessor instance (no mocking) to test duplicate handling.
        // The concrete class requires a Context and a ModelInterpretationContext.
        DefaultProcessor realProcessor = new DefaultProcessor(mockContext, mockMic);
        // First call – should succeed without exception
        assertDoesNotThrow(() -> linker.link(realProcessor), "First registration should succeed");
        // Second call – the implementation is expected to reject duplicates and throw
        // IllegalArgumentException.
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> linker.link(realProcessor), "Second registration on the same processor should fail");
        // Verify that the message mentions duplication (implementation‑specific)
        assertTrue(thrown.getMessage().toLowerCase().contains("duplicate"), "Exception message should indicate duplicate registration");
    }
}
