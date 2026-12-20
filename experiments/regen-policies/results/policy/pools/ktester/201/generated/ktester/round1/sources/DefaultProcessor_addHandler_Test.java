package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ChainedModelFilter;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.ParamModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.processor.ProcessingPhase;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DefaultProcessor_addHandler_Test {

    @Mock
    Context // mocked Context – only needed for constructor
    mockContext;

    // real MIC (no heavy behaviour needed)
    ModelInterpretationContext mic;

    // object under test
    DefaultProcessor defaultProcessor;

    @Mock
    ChainedModelFilter // will replace the real filter via reflection
    phaseOneFilterMock;

    @Mock
    ChainedModelFilter // will replace the real filter via reflection
    phaseTwoFilterMock;

    // Dummy model used for the “unknown phase” test – extends Model because Model is a class.
    class DummyModel extends Model {
        /* empty implementation – only marker */
    }

    /**
     * Simulate the (theoretical) situation where {@code determineProcessingPhase}
     * returns {@code null}.  Because the method is {@code private} we cannot mock
     * it directly with Mockito.  Instead we create a thin subclass that
     * overrides a *protected* hook used by {@code addHandler}.  The original
     * source code calls {@code determineProcessingPhase} directly, so we
     * re‑implement {@code addHandler} in the subclass to delegate to a
     * {@code protected} method that we can control in the test.
     *
     * <p>This approach lets us verify that a {@code NullPointerException} is
     * thrown before any filter interaction when the processing phase is {@code null}.
     */
    static class DefaultProcessorWithHook extends DefaultProcessor {

        DefaultProcessorWithHook(Context ctx, ModelInterpretationContext mic) {
            super(ctx, mic);
        }

        /**
         * Hook that can be overridden in tests.
         */
        protected ProcessingPhase hookDetermineProcessingPhase(Class<? extends Model> modelClass) {
            // By default delegate to the real private method via reflection.
            try {
                java.lang.reflect.Method m = DefaultProcessor.class.getDeclaredMethod("determineProcessingPhase", Class.class);
                m.setAccessible(true);
                return (ProcessingPhase) m.invoke(this, modelClass);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /**
         * Re‑implemented addHandler that uses the hook instead of the private method.
         */
        @Override
        public void addHandler(Class<? extends Model> modelClass, ModelHandlerFactoryMethod modelFactoryMethod) {
            modelClassToHandlerMap.put(modelClass, modelFactoryMethod);
            ProcessingPhase phase = hookDetermineProcessingPhase(modelClass);
            switch(phase) {
                case FIRST:
                    getPhaseOneFilter().allow(modelClass);
                    break;
                case SECOND:
                    getPhaseTwoFilter().allow(modelClass);
                    break;
                default:
                    throw new IllegalArgumentException("unexpected value " + phase + " for model class " + modelClass.getName());
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Build a real ModelInterpretationContext – it does not touch external resources
        mic = new ModelInterpretationContext(mockContext);
        defaultProcessor = new DefaultProcessor(mockContext, mic);
        // Replace the internal filter instances with mocks so that we can verify interactions.
        // The fields are package‑private, but we use reflection to be safe if the
        // implementation changes visibility.
        Field f1 = DefaultProcessor.class.getDeclaredField("phaseOneFilter");
        f1.setAccessible(true);
        f1.set(defaultProcessor, phaseOneFilterMock);
        Field f2 = DefaultProcessor.class.getDeclaredField("phaseTwoFilter");
        f2.setAccessible(true);
        f2.set(defaultProcessor, phaseTwoFilterMock);
    }

    /**
     * Verify that a handler added for a model that belongs to the FIRST processing phase
     * is stored in the internal map and the {@code phaseOneFilter} receives an {@code allow}
     * call while the second‑phase filter is untouched.
     */
    @Test
    void addHandler_firstPhase_success() {
        // GIVEN
        ModelHandlerFactoryMethod factoryMethod = mock(ModelHandlerFactoryMethod.class);
        // WHEN
        defaultProcessor.addHandler(ParamModel.class, factoryMethod);
        // THEN – map contains the entry
        assertTrue(defaultProcessor.modelClassToHandlerMap.containsKey(ParamModel.class), "Handler map should contain the ParamModel entry");
        assertEquals(factoryMethod, defaultProcessor.modelClassToHandlerMap.get(ParamModel.class), "Stored factory method must be the one supplied");
        // THEN – correct filter interaction
        verify(phaseOneFilterMock, times(1)).allow(ParamModel.class);
        verifyNoInteractions(phaseTwoFilterMock);
    }

    /**
     * Verify that a handler added for a model that belongs to the SECOND processing phase
     * is stored in the internal map and the {@code phaseTwoFilter} receives an {@code allow}
     * call while the first‑phase filter is untouched.
     */
    @Test
    void addHandler_secondPhase_success() {
        // GIVEN
        ModelHandlerFactoryMethod factoryMethod = mock(ModelHandlerFactoryMethod.class);
        // WHEN
        defaultProcessor.addHandler(ImportModel.class, factoryMethod);
        // THEN – map contains the entry
        assertTrue(defaultProcessor.modelClassToHandlerMap.containsKey(ImportModel.class), "Handler map should contain the ImportModel entry");
        assertEquals(factoryMethod, defaultProcessor.modelClassToHandlerMap.get(ImportModel.class), "Stored factory method must be the one supplied");
        // THEN – correct filter interaction
        verify(phaseTwoFilterMock, times(1)).allow(ImportModel.class);
        verifyNoInteractions(phaseOneFilterMock);
    }

    /**
     * If the processing phase cannot be determined, {@code addHandler} must throw an
     * {@link IllegalArgumentException}. We use a dummy model class that is not part of
     * any known phase in Logback.
     */
    @Test
    void addHandler_unknownPhase_throwsException() {
        // GIVEN
        ModelHandlerFactoryMethod factoryMethod = mock(ModelHandlerFactoryMethod.class);
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> defaultProcessor.addHandler(DummyModel.class, factoryMethod));
        assertTrue(ex.getMessage().contains("unexpected value"), "Exception message should indicate an unexpected processing phase");
    }

    /**
     * Passing {@code null} as the model class must result in an exception
     * before any interaction with the filters occurs.
     */
    @Test
    void addHandler_nullModelClass_throwsException() {
        ModelHandlerFactoryMethod factoryMethod = mock(ModelHandlerFactoryMethod.class);
        // The implementation uses {@code determineProcessingPhase} which will
        // NPE when given a null argument.  We accept either NPE or
        // IllegalArgumentException – both are reasonable contracts.
        assertThrows(RuntimeException.class, () -> defaultProcessor.addHandler(null, factoryMethod));
        // No filter interaction should have happened.
        verifyNoInteractions(phaseOneFilterMock, phaseTwoFilterMock);
    }

    /**
     * The method must accept a {@code null} factory method, still register the
     * model class with the appropriate filter and store the {@code null} value
     * in the internal map.
     */
    @Test
    void addHandler_nullFactoryMethod_storesNullAndAllows() {
        // ParamModel is known to belong to the FIRST phase.
        defaultProcessor.addHandler(ParamModel.class, null);
        assertTrue(defaultProcessor.modelClassToHandlerMap.containsKey(ParamModel.class), "Map must contain the entry even if the factory method is null");
        assertNull(defaultProcessor.modelClassToHandlerMap.get(ParamModel.class), "The stored value should be null");
        verify(phaseOneFilterMock, times(1)).allow(ParamModel.class);
        verifyNoInteractions(phaseTwoFilterMock);
    }

    /**
     * When the hook returns {@code null}, the {@code switch} statement throws a
     * {@link NullPointerException}.  The test verifies that the exception is
     * thrown and that no filter interaction occurs.
     */
    @Test
    void addHandler_determinePhaseReturnsNull_throwsNPE() throws Exception {
        // Create a spy of the subclass so we can force the hook to return null.
        DefaultProcessorWithHook processor = new DefaultProcessorWithHook(mockContext, mic);
        DefaultProcessorWithHook spy = spy(processor);
        // Force the protected hook to return null.
        doReturn(null).when(spy).hookDetermineProcessingPhase(any());
        // Replace the internal filters with the same mocks used in the other tests.
        Field f1 = DefaultProcessor.class.getDeclaredField("phaseOneFilter");
        f1.setAccessible(true);
        f1.set(spy, phaseOneFilterMock);
        Field f2 = DefaultProcessor.class.getDeclaredField("phaseTwoFilter");
        f2.setAccessible(true);
        f2.set(spy, phaseTwoFilterMock);
        ModelHandlerFactoryMethod factoryMethod = mock(ModelHandlerFactoryMethod.class);
        // The call must throw NPE because the switch receives a null enum.
        assertThrows(NullPointerException.class, () -> spy.addHandler(ParamModel.class, factoryMethod));
        // No filter should have been touched.
        verifyNoInteractions(phaseOneFilterMock, phaseTwoFilterMock);
    }
}
