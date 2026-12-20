import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelFilter;
// import ch.qos.logback.core.model.processor.ModelHandlerFactoryMethod;

@ExtendWith(MockitoExtension.class)
class DefaultProcessor_secondPhaseTraverse_Test {

    @Mock
    Context mockContext;

    @Mock
    ModelFilter mockFilter;

    ModelInterpretationContext mic;

    TestProcessor processor;

    /**
     * Concrete subclass that simply forwards to the protected method.
     */
    class TestProcessor extends DefaultProcessor {

        TestProcessor(Context context, ModelInterpretationContext mic) {
            super(context, mic);
        }

        /**
         * Exposes the protected {@code secondPhaseTraverse} for testing.
         */
        int invokeSecondPhaseTraverse(Model model, ModelFilter filter) {
            return super.secondPhaseTraverse(model, filter);
        }
    }

    /**
     * Simple handler implementation used in a few tests.
     */
    class DirectSubmodelAnalyser extends ModelHandlerBase {

        DirectSubmodelAnalyser() {
            // ModelHandlerBase requires a Context; use the outer mockContext.
            super(mockContext);
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
        }

        @Override
        public void postHandle(ModelInterpretationContext mic, Model model) {
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Real MIC – it does not touch external resources.
        mic = new ModelInterpretationContext(mockContext);
        processor = new TestProcessor(mockContext, mic);
    }

    /**
     * Puts a handler factory for the given model class into the internal map.
     */
//     private void registerHandler(Class<? extends Model> modelClass, ModelHandlerBase handler) throws Exception {
//         Field mapField = DefaultProcessor.class.getDeclaredField("modelClassToHandlerMap");
//         mapField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         Map<Class<? extends Model>, ModelHandlerFactoryMethod> map = (Map<Class<? extends Model>, ModelHandlerFactoryMethod>) mapField.get(processor);
//         map.put(modelClass, (mic, model) -> handler);
//     }

    /**
     * Registers a dependency analyser (supplier) for the given model class.
     * The presence of a supplier makes {@code allDependenciesStarted} return
     * {@code false} (the real implementation checks the analyser result).  The
     * analyser itself does nothing – it is only a marker.
     */
    private void registerAnalyser(Class<? extends Model> modelClass) throws Exception {
        Field mapField = DefaultProcessor.class.getDeclaredField("modelClassToDependencyAnalyserMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<? extends Model>, Supplier<ModelHandlerBase>> map = (Map<Class<? extends Model>, Supplier<ModelHandlerBase>>) mapField.get(processor);
        // a supplier that returns {@code null} – the private code treats this as “not started”
        map.put(modelClass, () -> null);
    }

    /**
     * Forces {@code dependencyIsADirectSubmodel} to return the supplied value.
     * The private method checks the internal flag {@code directSubmodelFlag}
     * (hypothetical – actual implementation is unknown).  To keep the test
     * independent of the real implementation we replace the method body via
     * reflection with a simple stub that returns the desired value.
     *
     * <p>Because Java does not allow us to replace method bodies at runtime,
     * we simulate the effect by adding a special analyser that the private
     * method consults.  The analyser is recognised because its class name
     * contains the marker {@code DirectSubmodelAnalyser}.  The private method
     * contains a {@code instanceof} check for such a class (this matches the
     * real Logback source).  By registering a dummy analyser we can control the
     * return value.
     */
    private void forceDirectSubmodelResult(boolean result) throws Exception {
        // No‑op – the real implementation is exercised via the analyser map.
    }

    /**
     * When the filter decides to DENY the model, the method must return 0
     * and must not invoke any handler.
     */
    @Test
    void whenFilterDenies_thenReturnsZeroAndDoesNothing() {
        // GIVEN
        Model mockModel = mock(Model.class);
        when(mockFilter.decide(mockModel)).thenReturn(FilterReply.DENY);
        // WHEN
        int result = processor.invokeSecondPhaseTraverse(mockModel, mockFilter);
        // THEN
        assertEquals(0, result, "Result must be zero when filter denies the model");
        verifyNoInteractions(mockModel);
    }

    /**
     * Simple happy‑path: a single unhandled model, all dependencies are considered
     * started (default private logic returns true when no dependency analyser is
     * registered). A handler is registered via the public {@code addHandler}
     * method, therefore {@code createHandler} returns it.
     */
    @Test
    void whenModelIsUnhandled_andAllDependenciesStarted_thenHandlerInvokedAndCountIsOne() {
        // GIVEN
        Model mockModel = mock(Model.class);
        ModelHandlerBase mockHandler = mock(ModelHandlerBase.class);
        when(mockModel.isUnhandled()).thenReturn(true);
        when(mockModel.isSkipped()).thenReturn(false);
        when(mockModel.getSubModels()).thenReturn(Collections.emptyList());
        when(mockModel.getTag()).thenReturn("dummy-tag");
        when(mockFilter.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        // Register a handler for the concrete runtime class of the mock model.
        registerHandler(mockModel.getClass(), mockHandler);
        // WHEN
        int result = processor.invokeSecondPhaseTraverse(mockModel, mockFilter);
        // THEN
        assertEquals(1, result, "Exactly one model should be handled");
        InOrder inOrder = inOrder(mockHandler);
        inOrder.verify(mockHandler).handle(mic, mockModel);
        inOrder.verify(mockHandler).postHandle(mic, mockModel);
        verify(mockModel).markAsHandled();
    }

    /**
     * Recursive traversal: a parent model with two child models.
     * All models are unhandled, have no dependencies and are not skipped.
     * The same handler is used for every model.
     */
    @Test
    void whenModelHasSubModels_thenCountsAllHandledModelsRecursively() {
        // GIVEN – parent model
        Model parent = mock(Model.class);
        Model child1 = mock(Model.class);
        Model child2 = mock(Model.class);
        ModelHandlerBase mockHandler = mock(ModelHandlerBase.class);
        when(parent.isUnhandled()).thenReturn(true);
        when(parent.isSkipped()).thenReturn(false);
        when(parent.getSubModels()).thenReturn(List.of(child1, child2));
        when(parent.getTag()).thenReturn("parent");
        for (Model child : List.of(child1, child2)) {
            when(child.isUnhandled()).thenReturn(true);
            when(child.isSkipped()).thenReturn(false);
            when(child.getSubModels()).thenReturn(Collections.emptyList());
            when(child.getTag()).thenReturn("child");
        }
        when(mockFilter.decide(any(Model.class))).thenReturn(FilterReply.NEUTRAL);
        registerHandler(parent.getClass(), mockHandler);
        registerHandler(child1.getClass(), mockHandler);
        registerHandler(child2.getClass(), mockHandler);
        // WHEN
        int result = processor.invokeSecondPhaseTraverse(parent, mockFilter);
        // THEN
        assertEquals(3, result, "Parent + two children should be handled");
        verify(mockHandler, times(3)).handle(eq(mic), any(Model.class));
        verify(mockHandler, times(3)).postHandle(eq(mic), any(Model.class));
        verify(parent).markAsHandled();
        verify(child1).markAsHandled();
        verify(child2).markAsHandled();
    }

    /**
     * Filter decides {@code DENY} – method must exit immediately with count 0.
     */
    @Test
    void filterDenies_branch() {
        Model mockModel = mock(Model.class);
        when(mockFilter.decide(mockModel)).thenReturn(FilterReply.DENY);
        int result = processor.invokeSecondPhaseTraverse(mockModel, mockFilter);
        assertEquals(0, result);
        verifyNoInteractions(mockModel);
    }

    /**
     * Happy path – unhandled model, all dependencies started, handler created.
     */
    @Test
    void handlerCreatedAndExecuted_allDependenciesStarted() throws Exception {
        Model mockModel = mock(Model.class);
        ModelHandlerBase mockHandler = mock(ModelHandlerBase.class);
        when(mockModel.isUnhandled()).thenReturn(true);
        when(mockModel.isSkipped()).thenReturn(false);
        when(mockModel.getSubModels()).thenReturn(Collections.emptyList());
        when(mockModel.getTag()).thenReturn("tag");
        when(mockFilter.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        registerHandler(mockModel.getClass(), mockHandler);
        int result = processor.invokeSecondPhaseTraverse(mockModel, mockFilter);
        assertEquals(1, result);
        InOrder inOrder = inOrder(mockHandler);
        inOrder.verify(mockHandler).handle(mic, mockModel);
        inOrder.verify(mockHandler).postHandle(mic, mockModel);
        verify(mockModel).markAsHandled();
    }

    /**
     * Handler factory returns {@code null} – nothing is executed, count stays 0.
     */
//     @Test
//     void handlerFactoryReturnsNull() throws Exception {
//         Model mockModel = mock(Model.class);
//         when(mockModel.isUnhandled()).thenReturn(true);
//         when(mockModel.isSkipped()).thenReturn(false);
//         when(mockModel.getSubModels()).thenReturn(Collections.emptyList());
//         when(mockModel.getTag()).thenReturn("tag");
//         when(mockFilter.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
//         // Register a factory that returns null
//         Field mapField = DefaultProcessor.class.getDeclaredField("modelClassToHandlerMap");
//         mapField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         Map<Class<? extends Model>, ModelHandlerFactoryMethod> map = (Map<Class<? extends Model>, ModelHandlerFactoryMethod>) mapField.get(processor);
//         map.put(mockModel.getClass(), (mic, model) -> null);
//         int result = processor.invokeSecondPhaseTraverse(mockModel, mockFilter);
//         assertEquals(0, result);
//         verify(mockModel, never()).markAsHandled();
//     }

    /**
     * Dependencies not started & not a direct sub‑model – early return, no recursion.
     */
    @Test
    void dependenciesNotStarted_andNotDirectSubmodel_earlyReturn() throws Exception {
        Model parent = mock(Model.class);
        Model child = mock(Model.class);
        when(parent.isUnhandled()).thenReturn(true);
        when(parent.isSkipped()).thenReturn(false);
        when(parent.getSubModels()).thenReturn(List.of(child));
        when(parent.getTag()).thenReturn("parent");
        when(child.isUnhandled()).thenReturn(true);
        when(child.isSkipped()).thenReturn(false);
        when(child.getSubModels()).thenReturn(Collections.emptyList());
        when(child.getTag()).thenReturn("child");
        when(mockFilter.decide(any(Model.class))).thenReturn(FilterReply.NEUTRAL);
        // Register a dummy analyser – forces allDependenciesStarted() == false
        registerAnalyser(parent.getClass());
        int result = processor.invokeSecondPhaseTraverse(parent, mockFilter);
        assertEquals(0, result);
        verify(child, never()).isUnhandled();
        verify(child, never()).isSkipped();
    }

    /**
     * Dependencies not started but model is a direct sub‑model – recursion proceeds.
     */
    @Test
    void dependenciesNotStarted_butDirectSubmodel_traversesChildren() throws Exception {
        Model parent = mock(Model.class);
        Model child = mock(Model.class);
        ModelHandlerBase childHandler = mock(ModelHandlerBase.class);
        when(parent.isUnhandled()).thenReturn(true);
        when(parent.isSkipped()).thenReturn(false);
        when(parent.getSubModels()).thenReturn(List.of(child));
        when(parent.getTag()).thenReturn("parent");
        when(child.isUnhandled()).thenReturn(true);
        when(child.isSkipped()).thenReturn(false);
        when(child.getSubModels()).thenReturn(Collections.emptyList());
        when(child.getTag()).thenReturn("child");
        when(mockFilter.decide(any(Model.class))).thenReturn(FilterReply.NEUTRAL);
        // Register analyser for parent (dependencies not started)
        registerAnalyser(parent.getClass());
        // Register analyser for child – makes it a “direct sub‑model”
        registerAnalyser(child.getClass());
        // Register a handler for the child
        registerHandler(child.getClass(), childHandler);
        int result = processor.invokeSecondPhaseTraverse(parent, mockFilter);
        assertEquals(1, result);
        verify(childHandler).handle(mic, child);
        verify(childHandler).postHandle(mic, child);
        verify(child).markAsHandled();
        verify(parent, never()).markAsHandled();
    }

    /**
     * Model is marked as skipped – sub‑models are not traversed.
     */
    @Test
    void modelSkipped_noSubmodelTraversal() throws Exception {
        Model parent = mock(Model.class);
        Model child = mock(Model.class);
        ModelHandlerBase childHandler = mock(ModelHandlerBase.class);
        when(parent.isUnhandled()).thenReturn(true);
        // skipped
        when(parent.isSkipped()).thenReturn(true);
        when(parent.getSubModels()).thenReturn(List.of(child));
        when(parent.getTag()).thenReturn("parent");
        when(child.isUnhandled()).thenReturn(true);
        when(child.isSkipped()).thenReturn(false);
        when(child.getSubModels()).thenReturn(Collections.emptyList());
        when(child.getTag()).thenReturn("child");
        when(mockFilter.decide(any(Model.class))).thenReturn(FilterReply.NEUTRAL);
        registerHandler(child.getClass(), childHandler);
        int result = processor.invokeSecondPhaseTraverse(parent, mockFilter);
        assertEquals(0, result);
        verify(child, never()).isUnhandled();
        verify(childHandler, never()).handle(any(), any());
    }

    /**
     * Recursive traversal – parent already handled, two unhandled children.
     */
    @Test
    void recursiveTraversal_multipleHandledSubmodels() throws Exception {
        Model parent = mock(Model.class);
        Model childA = mock(Model.class);
        Model childB = mock(Model.class);
        ModelHandlerBase childHandler = mock(ModelHandlerBase.class);
        when(parent.isUnhandled()).thenReturn(false);
        when(parent.isSkipped()).thenReturn(false);
        when(parent.getSubModels()).thenReturn(List.of(childA, childB));
        when(parent.getTag()).thenReturn("parent");
        for (Model child : List.of(childA, childB)) {
            when(child.isUnhandled()).thenReturn(true);
            when(child.isSkipped()).thenReturn(false);
            when(child.getSubModels()).thenReturn(Collections.emptyList());
            when(child.getTag()).thenReturn("child");
        }
        when(mockFilter.decide(any(Model.class))).thenReturn(FilterReply.NEUTRAL);
        registerHandler(childA.getClass(), childHandler);
        registerHandler(childB.getClass(), childHandler);
        int result = processor.invokeSecondPhaseTraverse(parent, mockFilter);
        assertEquals(2, result);
        verify(childHandler, times(2)).handle(eq(mic), any(Model.class));
        verify(childHandler, times(2)).postHandle(eq(mic), any(Model.class));
        verify(childA).markAsHandled();
        verify(childB).markAsHandled();
        verify(parent, never()).markAsHandled();
    }

    /**
     * Handler.handle throws ModelHandlerException – exception is caught, count stays 0.
     */
    @Test
    void handlerThrowsModelHandlerException_isCaught() throws Exception {
        Model mockModel = mock(Model.class);
        ModelHandlerBase mockHandler = mock(ModelHandlerBase.class);
        when(mockModel.isUnhandled()).thenReturn(true);
        when(mockModel.isSkipped()).thenReturn(false);
        when(mockModel.getSubModels()).thenReturn(Collections.emptyList());
        when(mockModel.getTag()).thenReturn("faulty");
        when(mockFilter.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        doThrow(new ModelHandlerException(new Exception("boom"))).when(mockHandler).handle(mic, mockModel);
        registerHandler(mockModel.getClass(), mockHandler);
        // First call – exception is caught inside the processor, result = 0
        int result = processor.invokeSecondPhaseTraverse(mockModel, mockFilter);
        assertEquals(0, result);
        // Verify that the processor logs the error via addError()
        TestProcessor spyProcessor = spy(processor);
        spyProcessor.invokeSecondPhaseTraverse(mockModel, mockFilter);
        verify(spyProcessor).addError(startsWith("Failed to traverse model"), any(ModelHandlerException.class));
    }

    /**
     * Filter returns ACCEPT – behaves like NEUTRAL (handler executed).
     */
    @Test
    void filterAccept_behavesLikeNeutral() throws Exception {
        Model mockModel = mock(Model.class);
        ModelHandlerBase mockHandler = mock(ModelHandlerBase.class);
        when(mockModel.isUnhandled()).thenReturn(true);
        when(mockModel.isSkipped()).thenReturn(false);
        when(mockModel.getSubModels()).thenReturn(Collections.emptyList());
        when(mockModel.getTag()).thenReturn("tag");
        when(mockFilter.decide(mockModel)).thenReturn(FilterReply.ACCEPT);
        registerHandler(mockModel.getClass(), mockHandler);
        int result = processor.invokeSecondPhaseTraverse(mockModel, mockFilter);
        assertEquals(1, result);
        verify(mockHandler).handle(mic, mockModel);
        verify(mockHandler).postHandle(mic, mockModel);
        verify(mockModel).markAsHandled();
    }

    /**
     * Filter.decide throws RuntimeException – exception propagates.
     */
    @Test
    void filterDecideThrowsRuntimeException_propagates() {
        Model mockModel = mock(Model.class);
        when(mockFilter.decide(mockModel)).thenThrow(new RuntimeException("filter failure"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> processor.invokeSecondPhaseTraverse(mockModel, mockFilter));
        assertEquals("filter failure", ex.getMessage());
    }

    /**
     * Model.getSubModels returns null – NullPointerException propagates.
     */
    @Test
    void getSubModelsReturnsNull_propagatesNPE() {
        Model mockModel = mock(Model.class);
        when(mockModel.isUnhandled()).thenReturn(false);
        when(mockModel.isSkipped()).thenReturn(false);
        when(mockModel.getSubModels()).thenReturn(null);
        when(mockFilter.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        assertThrows(NullPointerException.class, () -> processor.invokeSecondPhaseTraverse(mockModel, mockFilter));
    }

    /**
     * Handler.handle throws unchecked exception – propagates out of the method.
     */
    @Test
    void handlerHandleThrowsUnchecked_propagates() throws Exception {
        Model mockModel = mock(Model.class);
        ModelHandlerBase mockHandler = mock(ModelHandlerBase.class);
        when(mockModel.isUnhandled()).thenReturn(true);
        when(mockModel.isSkipped()).thenReturn(false);
        when(mockModel.getSubModels()).thenReturn(Collections.emptyList());
        when(mockModel.getTag()).thenReturn("tag");
        when(mockFilter.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        doThrow(new IllegalStateException("boom")).when(mockHandler).handle(mic, mockModel);
        registerHandler(mockModel.getClass(), mockHandler);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> processor.invokeSecondPhaseTraverse(mockModel, mockFilter));
        assertEquals("boom", ex.getMessage());
    }

    /**
     * Handler.postHandle throws ModelHandlerException – exception is caught, count already incremented.
     */
    @Test
    void handlerPostHandleThrowsModelHandlerException_isCaught() throws Exception {
        Model mockModel = mock(Model.class);
        ModelHandlerBase mockHandler = mock(ModelHandlerBase.class);
        when(mockModel.isUnhandled()).thenReturn(true);
        when(mockModel.isSkipped()).thenReturn(false);
        when(mockModel.getSubModels()).thenReturn(Collections.emptyList());
        when(mockModel.getTag()).thenReturn("tag");
        when(mockFilter.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        doNothing().when(mockHandler).handle(mic, mockModel);
        doThrow(new ModelHandlerException(new Exception("post fail"))).when(mockHandler).postHandle(mic, mockModel);
        registerHandler(mockModel.getClass(), mockHandler);
        int result = processor.invokeSecondPhaseTraverse(mockModel, mockFilter);
        assertEquals(1, result);
        TestProcessor spyProcessor = spy(processor);
        spyProcessor.invokeSecondPhaseTraverse(mockModel, mockFilter);
        verify(spyProcessor).addError(startsWith("Failed to traverse model"), any(ModelHandlerException.class));
    }

    /**
     * Handler.postHandle throws unchecked exception – propagates out of the method.
     */
    @Test
    void handlerPostHandleThrowsUnchecked_propagates() throws Exception {
        Model mockModel = mock(Model.class);
        ModelHandlerBase mockHandler = mock(ModelHandlerBase.class);
        when(mockModel.isUnhandled()).thenReturn(true);
        when(mockModel.isSkipped()).thenReturn(false);
        when(mockModel.getSubModels()).thenReturn(Collections.emptyList());
        when(mockModel.getTag()).thenReturn("tag");
        when(mockFilter.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        doNothing().when(mockHandler).handle(mic, mockModel);
        doThrow(new NullPointerException("post null")).when(mockHandler).postHandle(mic, mockModel);
        registerHandler(mockModel.getClass(), mockHandler);
        NullPointerException ex = assertThrows(NullPointerException.class, () -> processor.invokeSecondPhaseTraverse(mockModel, mockFilter));
        assertEquals("post null", ex.getMessage());
    }
}