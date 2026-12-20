import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.ModelClassToModelHandlerLinkerBase;
import ch.qos.logback.core.model.*;
import ch.qos.logback.core.model.processor.*;

@ExtendWith(MockitoExtension.class)
class ModelClassToModelHandlerLinkerBase_link_Test {

    @Mock
    Context mockContext;

    @Mock
    DefaultProcessor mockProcessor;

    ModelClassToModelHandlerLinkerBase linker;

    class LocalTestLinker extends ModelClassToModelHandlerLinkerBase {

        boolean sealCalled = false;

        LocalTestLinker(Context ctx) {
            super(ctx);
        }

        @Override
        protected void sealModelFilters(DefaultProcessor defaultProcessor) {
            sealCalled = true;
        }
    }

    /**
     * Simple subclass that allows us to observe {@code sealModelFilters}.
     */
//     class LocalTestLinker extends ModelClassToModelHandlerLinkerBase {

        boolean sealCalled = false;

        LocalTestLinker(Context ctx) {
            super(ctx);
        }

        @Override
        protected void sealModelFilters(DefaultProcessor defaultProcessor) {
            sealCalled = true;
        }
    }

    /**
     * Simple subclass that allows us to observe {@code sealModelFilters}.
     */
    class TestLinker extends ModelClassToModelHandlerLinkerBase {

        boolean sealCalled = false;

        TestLinker(Context ctx) {
            super(ctx);
        }

        @Override
        protected void sealModelFilters(DefaultProcessor defaultProcessor) {
            sealCalled = true;
        }
    }

//     class LocalTestLinker extends ModelClassToModelHandlerLinkerBase {

        boolean sealCalled = false;

        LocalTestLinker(Context ctx) {
            super(ctx);
        }

        @Override
        protected void sealModelFilters(DefaultProcessor defaultProcessor) {
            sealCalled = true;
        }
    }

    /**
     * Simple subclass that allows us to observe {@code sealModelFilters}.
     */
    @BeforeEach
    void setupBeforeEach() {
        // The class under test has a constructor that receives a Context (as used in the original framework)
        linker = new ModelClassToModelHandlerLinkerBase(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that the mockProcessor has no unexpected interactions after each test
        verifyNoMoreInteractions(mockProcessor);
    }

//     @Test
//     void shouldLinkAllModelHandlers() {
//         // WHEN
//         linker.link(mockProcessor);
//         // THEN – verify that addHandler was called for each expected Model class
//         List<Class<?>> expectedModelClasses = List.of(ImportModel.class, ShutdownHookModel.class, SequenceNumberGeneratorModel.class, SerializeModelModel.class, EventEvaluatorModel.class, DefineModel.class, IncludeModel.class, ParamModel.class, PropertyModel.class, TimestampModel.class, StatusListenerModel.class, ImplicitModel.class, IfModel.class, ThenModel.class, ElseModel.class, SiftModel.class);
//         // Verify each call (any factory – we check correctness in a dedicated test)
//         for (Class<?> modelClass : expectedModelClasses) {
//             verify(mockProcessor, times(1)).addHandler(eq(modelClass), any());
//         }
//         // Ensure the total number of invocations matches the expected count
//         verify(mockProcessor, times(expectedModelClasses.size())).addHandler(any(Class.class), any());
//     }

    /**
     * -----------------------------------------------------------------------
     *  Passing a null DefaultProcessor must result in NPE.
     *  -----------------------------------------------------------------------
     */
    @Test
    void shouldThrowNPEWhenProcessorIsNull() {
        assertThrows(NullPointerException.class, () -> linker.link(null));
    }

    /**
     * -----------------------------------------------------------------------
     *  Propagation of a RuntimeException thrown by DefaultProcessor.addHandler.
     *  -----------------------------------------------------------------------
     */
    @Test
    void shouldPropagateRuntimeExceptionFromProcessor() {
        // Simulate RuntimeException for the first registration (ImportModel)
        doThrow(new RuntimeException("boom")).when(mockProcessor).addHandler(eq(ImportModel.class), any());
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> linker.link(mockProcessor));
        assertEquals("boom", thrown.getMessage());
        // Verify that the processor was called only for the failing model
        verify(mockProcessor, times(1)).addHandler(eq(ImportModel.class), any());
    }

    /**
     * -----------------------------------------------------------------------
     *  Verify the exact order of addHandler invocations.
     *  -----------------------------------------------------------------------
     */
//     @Test
//     void shouldInvokeHandlersInDeclaredOrder() {
//         // Use a spy to keep the real interaction order
//         DefaultProcessor spyProcessor = spy(mockProcessor);
//         linker.link(spyProcessor);
//         InOrder inOrder = inOrder(spyProcessor);
//         Class<?>[] orderedClasses = new Class<?>[] { ImportModel.class, ShutdownHookModel.class, SequenceNumberGeneratorModel.class, SerializeModelModel.class, EventEvaluatorModel.class, DefineModel.class, IncludeModel.class, ParamModel.class, PropertyModel.class, TimestampModel.class, StatusListenerModel.class, ImplicitModel.class, IfModel.class, ThenModel.class, ElseModel.class, SiftModel.class };
//         for (Class<?> cls : orderedClasses) {
//             inOrder.verify(spyProcessor).addHandler(eq(cls), any());
//         }
//         // No more interactions should be recorded
//         inOrder.verifyNoMoreInteractions();
//     }

    /**
     * -----------------------------------------------------------------------
     *  Verify that the supplied factory method reference matches the expected one.
     *  -----------------------------------------------------------------------
     */
//     @Test
//     void shouldSupplyCorrectFactoryMethodReferences() {
//         // Capture the second argument for each registration
//         ArgumentCaptor<Object> factoryCaptor = ArgumentCaptor.forClass(Object.class);
//         linker.link(mockProcessor);
//         // Verify the number of captured factories matches the number of model classes
//         verify(mockProcessor, times(16)).addHandler(any(Class.class), factoryCaptor.capture());
//         List<Object> capturedFactories = factoryCaptor.getAllValues();
//         // Expected factory references in the same order as the registration list
//         Object[] expectedFactories = new Object[] { ImportModelHandler::makeInstance, ShutdownHookModelHandler::makeInstance, SequenceNumberGeneratorModelHandler::makeInstance, SerializeModelModelHandler::makeInstance, EventEvaluatorModelHandler::makeInstance, DefineModelHandler::makeInstance, NOPModelHandler::makeInstance, ParamModelHandler::makeInstance, PropertyModelHandler::makeInstance, TimestampModelHandler::makeInstance, StatusListenerModelHandler::makeInstance, ImplicitModelHandler::makeInstance, IfModelHandler::makeInstance, ThenModelHandler::makeInstance, ElseModelHandler::makeInstance, SiftModelHandler::makeInstance };
//         for (int i = 0; i < expectedFactories.length; i++) {
//             assertSame(expectedFactories[i], capturedFactories.get(i), ("Factory for index " + i) + " does not match the expected method reference");
//         }
//     }

    /**
     * -----------------------------------------------------------------------
     *  Ensure that linking does not modify the protected `context` field.
     *  -----------------------------------------------------------------------
     */
    @Test
    void shouldNotAlterContextField() throws Exception {
        // Record original reference
        Field contextField = ModelClassToModelHandlerLinkerBase.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object original = contextField.get(linker);
        linker.link(mockProcessor);
        Object after = contextField.get(linker);
        assertSame(original, after, "Context field should remain unchanged after linking");
    }

    /**
     * -----------------------------------------------------------------------
     *  Verify that sealModelFilters is NOT invoked by link().
     *  -----------------------------------------------------------------------
     */
    @Test
    void shouldNotCallSealModelFilters() throws Exception {
        // Create a subclass that overrides sealModelFilters to set a flag
        class LocalTestLinker extends ModelClassToModelHandlerLinkerBase {

            boolean sealCalled = false;

            LocalTestLinker(Context ctx) {
                super(ctx);
            }

            @Override
            protected void sealModelFilters(DefaultProcessor defaultProcessor) {
                sealCalled = true;
            }
        }
        LocalTestLinker testLinker = spy(new LocalTestLinker(mockContext));
        testLinker.link(mockProcessor);
        // Verify that the overridden method was never called
        assertFalse(testLinker.sealCalled, "sealModelFilters must not be invoked by link()");
        // Also verify via Mockito that the protected method was never invoked
        verify(testLinker, never()).sealModelFilters(any());
    }

    /**
     * -----------------------------------------------------------------------
     *  Partial registration – exception occurs on ThenModel, later models are not registered.
     *  -----------------------------------------------------------------------
     */
//     @Test
//     void shouldStopRegistrationWhenExceptionOccurs() {
//         // Throw on ThenModel registration
//         doThrow(new RuntimeException("fail on ThenModel")).when(mockProcessor).addHandler(eq(ThenModel.class), any());
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> linker.link(mockProcessor));
//         assertEquals("fail on ThenModel", thrown.getMessage());
//         // Verify that calls were made up to ThenModel (inclusive)
//         Class<?>[] calledBeforeFailure = new Class<?>[] { ImportModel.class, ShutdownHookModel.class, SequenceNumberGeneratorModel.class, SerializeModelModel.class, EventEvaluatorModel.class, DefineModel.class, IncludeModel.class, ParamModel.class, PropertyModel.class, TimestampModel.class, StatusListenerModel.class, ImplicitModel.class, IfModel.class, ThenModel.class };
//         for (Class<?> cls : calledBeforeFailure) {
//             verify(mockProcessor, atLeastOnce()).addHandler(eq(cls), any());
//         }
//         // Verify that ElseModel and SiftModel are never invoked
//         verify(mockProcessor, never()).addHandler(eq(ElseModel.class), any());
//         verify(mockProcessor, never()).addHandler(eq(SiftModel.class), any());
//     }

    /**
     * -----------------------------------------------------------------------
     *  Duplicate registration – IllegalArgumentException should propagate.
     *  -----------------------------------------------------------------------
     */
    @Test
    void shouldPropagateIllegalArgumentExceptionOnDuplicate() {
        // Simulate duplicate registration for ImportModel
        doThrow(new IllegalArgumentException("duplicate ImportModel")).when(mockProcessor).addHandler(eq(ImportModel.class), any());
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> linker.link(mockProcessor));
        assertEquals("duplicate ImportModel", thrown.getMessage());
        // Only the first call should have been attempted
        verify(mockProcessor, times(1)).addHandler(eq(ImportModel.class), any());
    }

    /**
     * -----------------------------------------------------------------------
     *  Null factory safety – if processor rejects a null factory, NPE propagates.
     *  -----------------------------------------------------------------------
     */
    @Test
    void shouldPropagateNullPointerExceptionWhenFactoryIsNull() {
        // Simulate that the processor throws NPE when a null factory is supplied for IncludeModel
        doThrow(new NullPointerException("factory is null")).when(mockProcessor).addHandler(eq(IncludeModel.class), any());
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> linker.link(mockProcessor));
        assertEquals("factory is null", thrown.getMessage());
        // Verify that the call was attempted for IncludeModel (the point of failure)
        verify(mockProcessor, times(1)).addHandler(eq(IncludeModel.class), any());
    }
}