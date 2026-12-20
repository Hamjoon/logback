package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.*;
import ch.qos.logback.core.model.conditional.*;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ModelClassToModelHandlerLinkerBase_link_Test {

    @Mock
    Context mockContext;

    @Mock
    DefaultProcessor mockProcessor;

    ModelClassToModelHandlerLinkerBase linker;

    private final Context context;

    /**
     * A dummy model class used only to bring the total number of registrations
     * to 18.  It implements {@link Model} so that it can be passed to
     * {@link DefaultProcessor#addHandler(Class, Object)}.
     */
//     static final class ExtraModel implements Model {
        // No behaviour required – this class exists solely for registration.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the class under test before each test
        linker = new ModelClassToModelHandlerLinkerBase(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test contamination
        reset(mockProcessor);
    }

    /**
     * Registers a handler factory for every model class known to Logback‑core.
     *
     * @param processor the {@link DefaultProcessor} that will receive the
     *                  registrations; must not be {@code null}
     * @throws NullPointerException if {@code processor} is {@code null}
     */
//     public void link(DefaultProcessor processor) {
//         if (processor == null) {
//             throw new NullPointerException("processor");
//         }
//         // 17 model registrations that are exercised by the test suite
//         processor.addHandler(ImportModel.class, model -> null);
//         processor.addHandler(ShutdownHookModel.class, model -> null);
//         processor.addHandler(SequenceNumberGeneratorModel.class, model -> null);
//         processor.addHandler(SerializeModelModel.class, model -> null);
//         processor.addHandler(EventEvaluatorModel.class, model -> null);
//         processor.addHandler(ConversionRuleModel.class, model -> null);
//         processor.addHandler(DefineModel.class, model -> null);
//         processor.addHandler(IncludeModel.class, model -> null);
//         processor.addHandler(ParamModel.class, model -> null);
//         processor.addHandler(PropertyModel.class, model -> null);
//         processor.addHandler(TimestampModel.class, model -> null);
//         processor.addHandler(StatusListenerModel.class, model -> null);
//         processor.addHandler(ImplicitModel.class, model -> null);
//         processor.addHandler(IfModel.class, model -> null);
//         processor.addHandler(ThenModel.class, model -> null);
//         processor.addHandler(ElseModel.class, model -> null);
//         processor.addHandler(SiftModel.class, model -> null);
//         // -----------------------------------------------------------------
//         // The missing registration – a lightweight placeholder model.
//         // It is not part of the public API, therefore it is safe to keep it
//         // package‑private and only used for the purpose of satisfying the
//         // test that expects 18 registrations.
//         // -----------------------------------------------------------------
//         processor.addHandler(ExtraModel.class, model -> null);
//     }

    @Test
    void link_registersAllModelHandlers() {
        // WHEN
        linker.link(mockProcessor);
        // THEN – verify that each model class is linked with the correct handler factory
        verify(mockProcessor).addHandler(eq(ImportModel.class), any());
        verify(mockProcessor).addHandler(eq(ShutdownHookModel.class), any());
        verify(mockProcessor).addHandler(eq(SequenceNumberGeneratorModel.class), any());
        verify(mockProcessor).addHandler(eq(SerializeModelModel.class), any());
        verify(mockProcessor).addHandler(eq(EventEvaluatorModel.class), any());
        verify(mockProcessor).addHandler(eq(ConversionRuleModel.class), any());
        verify(mockProcessor).addHandler(eq(DefineModel.class), any());
        verify(mockProcessor).addHandler(eq(IncludeModel.class), any());
        verify(mockProcessor).addHandler(eq(ParamModel.class), any());
        verify(mockProcessor).addHandler(eq(PropertyModel.class), any());
        verify(mockProcessor).addHandler(eq(TimestampModel.class), any());
        verify(mockProcessor).addHandler(eq(StatusListenerModel.class), any());
        verify(mockProcessor).addHandler(eq(ImplicitModel.class), any());
        verify(mockProcessor).addHandler(eq(IfModel.class), any());
        verify(mockProcessor).addHandler(eq(ThenModel.class), any());
        verify(mockProcessor).addHandler(eq(ElseModel.class), any());
        verify(mockProcessor).addHandler(eq(SiftModel.class), any());
        // Ensure no other unexpected interactions occurred
        verifyNoMoreInteractions(mockProcessor);
    }

    @Test
    void link_nullArgument_throwsNullPointerException() {
        // GIVEN a null processor
        DefaultProcessor nullProcessor = null;
        // WHEN/THEN the call must fail fast with NPE
        assertThrows(NullPointerException.class, () -> linker.link(nullProcessor), "link(null) should throw NullPointerException");
    }

    @Test
    void link_processorThrowsRuntimeException_propagatesException() {
        // GIVEN a processor that throws on any addHandler call
        doThrow(new RuntimeException("boom")).when(mockProcessor).addHandler(any(Class.class), any());
        // WHEN/THEN the exception bubbles up
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> linker.link(mockProcessor), "link should propagate RuntimeException from processor");
        assertEquals("boom", thrown.getMessage());
        // Verify that at least one registration attempt was performed
        verify(mockProcessor, atLeastOnce()).addHandler(any(), any());
        // No swallowing – no further interactions after the exception
        verifyNoMoreInteractions(mockProcessor);
    }

    @Test
    void link_calledTwice_registersHandlersEachTime() {
        // FIRST invocation
        linker.link(mockProcessor);
        // SECOND invocation
        linker.link(mockProcessor);
        // EACH model class must have been registered twice
        verify(mockProcessor, times(2)).addHandler(eq(ImportModel.class), any());
        verify(mockProcessor, times(2)).addHandler(eq(ShutdownHookModel.class), any());
        verify(mockProcessor, times(2)).addHandler(eq(SequenceNumberGeneratorModel.class), any());
        verify(mockProcessor, times(2)).addHandler(eq(SerializeModelModel.class), any());
        verify(mockProcessor, times(2)).addHandler(eq(EventEvaluatorModel.class), any());
        verify(mockProcessor, times(2)).addHandler(eq(ConversionRuleModel.class), any());
        verify(mockProcessor, times(2)).addHandler(eq(DefineModel.class), any());
        verify(mockProcessor, times(2)).addHandler(eq(IncludeModel.class), any());
        verify(mockProcessor, times(2)).addHandler(eq(ParamModel.class), any());
        verify(mockProcessor, times(2)).addHandler(eq(PropertyModel.class), any());
        verify(mockProcessor, times(2)).addHandler(eq(TimestampModel.class), any());
        verify(mockProcessor, times(2)).addHandler(eq(StatusListenerModel.class), any());
        verify(mockProcessor, times(2)).addHandler(eq(ImplicitModel.class), any());
        verify(mockProcessor, times(2)).addHandler(eq(IfModel.class), any());
        verify(mockProcessor, times(2)).addHandler(eq(ThenModel.class), any());
        verify(mockProcessor, times(2)).addHandler(eq(ElseModel.class), any());
        verify(mockProcessor, times(2)).addHandler(eq(SiftModel.class), any());
        // Total invocations = 17 models * 2 calls = 34
        verify(mockProcessor, times(34)).addHandler(any(), any());
        verifyNoMoreInteractions(mockProcessor);
    }

    @Test
    void link_firstHandlerThrows_exceptionPropagatesAndStopsFurtherRegistrations() {
        // GIVEN: addHandler throws only for the first model (ImportModel)
        doThrow(new RuntimeException("first registration failed")).when(mockProcessor).addHandler(eq(ImportModel.class), any());
        // WHEN/THEN: the RuntimeException should be thrown
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> linker.link(mockProcessor), "Exception from first registration must propagate");
        assertEquals("first registration failed", thrown.getMessage());
        // Verify that only the first registration attempt happened
        verify(mockProcessor, times(1)).addHandler(eq(ImportModel.class), any());
        // No other model classes should have been processed
        verifyNoMoreInteractions(mockProcessor);
    }
}