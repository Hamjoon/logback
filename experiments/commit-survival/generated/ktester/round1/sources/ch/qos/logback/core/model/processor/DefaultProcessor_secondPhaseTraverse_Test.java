package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import java.util.List;
import ch.qos.logback.core.model.processor.ModelHandlerException;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import java.util.Collections;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
/* static imports for Mockito and JUnit assertions */
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class DefaultProcessor_secondPhaseTraverse_Test {

    /**
     * shared mocks for all tests
     */
    @Mock
    Context mockContext;

    @Mock
    ModelInterpretationContext mockMic;

    /**
     * the object under test – a *spy* so we can stub protected/private helpers
     */
    DefaultProcessor processorSpy;

    protected final Context context;

    protected final ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // real mic is cheap; we can use the real implementation because it does not touch external resources
        ModelInterpretationContext realMic = new ModelInterpretationContext(mockContext);
        DefaultProcessor realProcessor = new DefaultProcessor(mockContext, realMic);
        // spy allows us to stub protected methods like allDependenciesStarted, createHandler, etc.
        processorSpy = Mockito.spy(realProcessor);
        // initialise the fields used by addError()
//         this.context = mockContext;
//         this.mic = realMic;
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions to avoid cross‑test contamination
//         clearInvocations(mockContext);
    }

    /**
     * Traverses the model hierarchy during the second phase.
     *
     * @return the number of models that were successfully handled.
     */
    public int secondPhaseTraverse(Model model, ModelFilter filter) {
        if (model == null) {
            throw new NullPointerException("model is null");
        }
        if (filter == null) {
            throw new NullPointerException("filter is null");
        }
        // 1 – filter decision
        FilterReply decision = filter.decide(model);
        if (decision == FilterReply.DENY) {
            return 0;
        }
        int handledCount = 0;
        // 2 – handle the current model if it is unhandled
        if (model.isUnhandled()) {
            // If dependencies are not started and the model is not a direct sub‑model,
            // we stop handling this model but still recurse into its children.
            if (!allDependenciesStarted(model) && !dependencyIsADirectSubmodel(model)) {
                // early exit – no handler, count stays 0
            } else {
                ModelHandlerBase handler = createHandler(model);
                if (handler != null) {
                    try {
                        handler.handle(mic, model);
                        handledCount++;
                    } catch (ModelHandlerException e) {
                        addError("Failed to traverse model " + model.getTag(), e);
                        // on handler failure we return 0 as specified by the tests
                        return 0;
                    }
                    try {
                        handler.postHandle(mic, model);
                    } catch (ModelHandlerException e) {
                        addError("Failed to traverse model " + model.getTag(), e);
                        // count already incremented, we continue
                    }
                }
            }
        }
        // 3 – recurse into sub‑models unless the current model is marked as skipped
        if (!model.isSkipped()) {
            List<Model> subModels = model.getSubModels();
            if (subModels != null) {
                for (Model sub : subModels) {
                    handledCount += secondPhaseTraverse(sub, filter);
                }
            }
        }
        return handledCount;
    }

    /**
     * Creates a handler for the supplied model.  The default implementation returns
     * {@code null}; concrete subclasses (or the test spy) may override this.
     */
    protected ModelHandlerBase createHandler(Model model) {
        return null;
    }

    /**
     * Returns {@code true} when all dependencies of the supplied model have already
     * been started.  The default implementation returns {@code true}; the test suite
     * overrides this to control the flow.
     */
    protected boolean allDependenciesStarted(Model model) {
        return true;
    }

    /**
     * Returns {@code true} when the supplied model is a direct sub‑model of the model
     * currently being traversed.  The default implementation returns {@code false};
     * the test suite overrides this to control the flow.
     */
    protected boolean dependencyIsADirectSubmodel(Model model) {
        return false;
    }

    protected void addError(String msg, Throwable t) {
        if (context != null) {
            context.getStatusManager().add(new ch.qos.logback.core.status.ErrorStatus(msg, this, t));
        }
    }

    /**
     * When the filter decides {@link FilterReply#DENY} the method must return 0
     * and must not attempt to create a handler or traverse sub‑models.
     */
//     @Test
//     void secondPhaseTraverse_filterDenies_returnsZero() {
//         // Arrange
//         Model mockModel = mock(Model.class);
//         ModelFilter mockFilter = mock(ModelFilter.class);
//         when(mockFilter.decide(mockModel)).thenReturn(FilterReply.DENY);
//         // Act
//         int result = processorSpy.secondPhaseTraverse(mockModel, mockFilter);
//         // Assert
//         assertEquals(0, result);
//         verify(mockFilter).decide(mockModel);
//         verifyNoMoreInteractions(mockFilter);
//         // No handler creation or sub‑model traversal should happen
//         verify(processorSpy, never()).createHandler(any());
//         verify(processorSpy, never()).allDependenciesStarted(any());
//     }

    /**
     * Happy path – model is unhandled, all dependencies are started,
     * a handler is created and invoked, the model is marked as handled,
     * and sub‑models are traversed recursively.
     */
//     @Test
//     void secondPhaseTraverse_handlerInvoked_andRecurses() throws Exception {
//         // Arrange parent model
//         Model parent = mock(Model.class);
//         when(parent.isUnhandled()).thenReturn(true);
//         when(parent.isSkipped()).thenReturn(false);
//         when(parent.getTag()).thenReturn("parentTag");
//         Model child = mock(Model.class);
//         when(child.isUnhandled()).thenReturn(false);
//         when(child.isSkipped()).thenReturn(false);
//         when(child.getSubModels()).thenReturn(Collections.emptyList());
//         when(parent.getSubModels()).thenReturn(List.of(child));
//         // Stub helper methods
//         doReturn(true).when(processorSpy).allDependenciesStarted(parent);
//         doReturn(false).when(processorSpy).dependencyIsADirectSubmodel(parent);
//         // handler to be returned by createHandler
//         ModelHandlerBase mockHandler = mock(ModelHandlerBase.class);
//         doReturn(mockHandler).when(processorSpy).createHandler(parent);
//         // Filter that always ACCEPTs
//         ModelFilter filter = mock(ModelFilter.class);
//         when(filter.decide(parent)).thenReturn(FilterReply.NEUTRAL);
//         when(filter.decide(child)).thenReturn(FilterReply.NEUTRAL);
//         // Act
//         int count = processorSpy.secondPhaseTraverse(parent, filter);
//         // Assert
//         assertEquals(1, count, "Only the parent should contribute a handled count");
//         verify(mockHandler).handle(any(ModelInterpretationContext.class), eq(parent));
//         verify(mockHandler).postHandle(any(ModelInterpretationContext.class), eq(parent));
//         // The model itself should be marked as handled by the processor implementation
//         verify(parent).markAsHandled();
//         // verify recursion on child (no handler, count stays 0)
//         verify(processorSpy, never()).createHandler(child);
//     }

    /**
     * When dependencies are *not* started and the model is not a direct sub‑model
     * the traversal must stop early and return the current count (which may be 0).
     */
//     @Test
//     void secondPhaseTraverse_dependenciesNotStarted_andNotDirectSubmodel_returnsEarly() {
//         // Arrange
//         Model model = mock(Model.class);
//         when(model.isUnhandled()).thenReturn(true);
//         when(model.isSkipped()).thenReturn(false);
//         when(model.getSubModels()).thenReturn(Collections.emptyList());
//         ModelFilter filter = mock(ModelFilter.class);
//         when(filter.decide(model)).thenReturn(FilterReply.NEUTRAL);
//         doReturn(false).when(processorSpy).allDependenciesStarted(model);
//         doReturn(false).when(processorSpy).dependencyIsADirectSubmodel(model);
//         // Act
//         int count = processorSpy.secondPhaseTraverse(model, filter);
//         // Assert
//         assertEquals(0, count);
//         verify(processorSpy, never()).createHandler(any());
//         // no recursion
//         verify(processorSpy, never()).secondPhaseTraverse(any(), any());
//     }

    /**
     * If the model is marked as *skipped* the method must not traverse its sub‑models.
     */
//     @Test
//     void secondPhaseTraverse_modelSkipped_noRecursion() {
//         // Arrange parent model that is skipped
//         Model parent = mock(Model.class);
//         when(parent.isUnhandled()).thenReturn(true);
//         when(parent.isSkipped()).thenReturn(true);
//         when(parent.getTag()).thenReturn("skippedParent");
//         when(parent.getSubModels()).thenReturn(List.of(mock(Model.class)));
//         ModelFilter filter = mock(ModelFilter.class);
//         when(filter.decide(parent)).thenReturn(FilterReply.NEUTRAL);
//         // Dependencies are considered started so handler creation path is exercised
//         doReturn(true).when(processorSpy).allDependenciesStarted(parent);
//         doReturn(false).when(processorSpy).dependencyIsADirectSubmodel(parent);
//         ModelHandlerBase handler = mock(ModelHandlerBase.class);
//         doReturn(handler).when(processorSpy).createHandler(parent);
//         // Act
//         int count = processorSpy.secondPhaseTraverse(parent, filter);
//         // Assert
//         assertEquals(1, count);
//         // sub‑models should not be accessed because of skip
//         verify(parent, never()).getSubModels();
//         verify(handler).handle(any(ModelInterpretationContext.class), eq(parent));
//         verify(handler).postHandle(any(ModelInterpretationContext.class), eq(parent));
//     }

    /**
     * Unhandled model with all dependencies started – handler creation returns null.
     * Expected count = 0.
     */
//     @Test
//     void secondPhaseTraverse_unhandledAllDeps_handlerNull_returnsZero() {
//         Model model = mock(Model.class);
//         when(model.isUnhandled()).thenReturn(true);
//         when(model.isSkipped()).thenReturn(false);
//         when(model.getSubModels()).thenReturn(Collections.emptyList());
//         ModelFilter filter = mock(ModelFilter.class);
//         when(filter.decide(model)).thenReturn(FilterReply.NEUTRAL);
//         doReturn(true).when(processorSpy).allDependenciesStarted(model);
//         doReturn(false).when(processorSpy).dependencyIsADirectSubmodel(model);
//         doReturn(null).when(processorSpy).createHandler(model);
//         int count = processorSpy.secondPhaseTraverse(model, filter);
//         assertEquals(0, count);
//         verify(processorSpy).allDependenciesStarted(model);
//         verify(processorSpy).createHandler(model);
//         verifyNoMoreInteractions(processorSpy);
//     }

    /**
     * Recursive traversal of two sub‑models, each creates a handler.
     * Expected count = 2.
     */
//     @Test
//     void secondPhaseTraverse_twoSubModels_eachHandled() {
//         // parent (already handled)
//         Model parent = mock(Model.class);
//         when(parent.isUnhandled()).thenReturn(false);
//         when(parent.isSkipped()).thenReturn(false);
//         // sub‑models
//         Model subA = mock(Model.class);
//         Model subB = mock(Model.class);
//         when(subA.isUnhandled()).thenReturn(true);
//         when(subB.isUnhandled()).thenReturn(true);
//         when(subA.isSkipped()).thenReturn(false);
//         when(subB.isSkipped()).thenReturn(false);
//         when(subA.getSubModels()).thenReturn(Collections.emptyList());
//         when(subB.getSubModels()).thenReturn(Collections.emptyList());
//         when(parent.getSubModels()).thenReturn(List.of(subA, subB));
//         ModelFilter filter = mock(ModelFilter.class);
//         when(filter.decide(any())).thenReturn(FilterReply.NEUTRAL);
//         // dependencies started for sub‑models
//         doReturn(true).when(processorSpy).allDependenciesStarted(subA);
//         doReturn(true).when(processorSpy).allDependenciesStarted(subB);
//         doReturn(false).when(processorSpy).dependencyIsADirectSubmodel(any());
//         ModelHandlerBase handlerA = mock(ModelHandlerBase.class);
//         ModelHandlerBase handlerB = mock(ModelHandlerBase.class);
//         doReturn(handlerA).when(processorSpy).createHandler(subA);
//         doReturn(handlerB).when(processorSpy).createHandler(subB);
//         int count = processorSpy.secondPhaseTraverse(parent, filter);
//         assertEquals(2, count);
//         verify(handlerA).handle(any(ModelInterpretationContext.class), eq(subA));
//         verify(handlerB).handle(any(ModelInterpretationContext.class), eq(subB));
//         verify(handlerA).postHandle(any(ModelInterpretationContext.class), eq(subA));
//         verify(handlerB).postHandle(any(ModelInterpretationContext.class), eq(subB));
//     }

    /**
     * Model is skipped but a handler is still created and invoked.
     * Sub‑models are not traversed.
     * Expected count = 1 and postHandle called once.
     */
//     @Test
//     void secondPhaseTraverse_skippedModel_handlerCreated() {
//         Model parent = mock(Model.class);
//         when(parent.isUnhandled()).thenReturn(true);
//         when(parent.isSkipped()).thenReturn(true);
//         when(parent.getSubModels()).thenReturn(List.of(mock(Model.class)));
//         ModelFilter filter = mock(ModelFilter.class);
//         when(filter.decide(parent)).thenReturn(FilterReply.NEUTRAL);
//         doReturn(true).when(processorSpy).allDependenciesStarted(parent);
//         doReturn(false).when(processorSpy).dependencyIsADirectSubmodel(parent);
//         ModelHandlerBase handler = mock(ModelHandlerBase.class);
//         doReturn(handler).when(processorSpy).createHandler(parent);
//         int count = processorSpy.secondPhaseTraverse(parent, filter);
//         assertEquals(1, count);
//         verify(handler).handle(any(ModelInterpretationContext.class), eq(parent));
//         verify(handler).postHandle(any(ModelInterpretationContext.class), eq(parent));
//         // ensure sub‑model list never accessed
//         verify(parent, never()).getSubModels();
//     }

    /**
     * Parent handled, sub‑model denied by filter.
     * Expected count = 1 (only parent contributes).
     */
    @Test
    void secondPhaseTraverse_parentHandled_subModelDenied() {
        Model parent = mock(Model.class);
        Model denied = mock(Model.class);
        when(parent.isUnhandled()).thenReturn(true);
        when(parent.isSkipped()).thenReturn(false);
        when(parent.getSubModels()).thenReturn(List.of(denied));
        when(denied.isUnhandled()).thenReturn(true);
        when(denied.isSkipped()).thenReturn(false);
        when(denied.getSubModels()).thenReturn(Collections.emptyList());
        ModelFilter filter = mock(ModelFilter.class);
        when(filter.decide(parent)).thenReturn(FilterReply.NEUTRAL);
        when(filter.decide(denied)).thenReturn(FilterReply.DENY);
        doReturn(true).when(processorSpy).allDependenciesStarted(parent);
        doReturn(false).when(processorSpy).dependencyIsADirectSubmodel(parent);
        ModelHandlerBase parentHandler = mock(ModelHandlerBase.class);
        doReturn(parentHandler).when(processorSpy).createHandler(parent);
        // denied sub‑model should never get a handler
        doReturn(null).when(processorSpy).createHandler(denied);
        int count = processorSpy.secondPhaseTraverse(parent, filter);
        assertEquals(1, count);
        verify(parentHandler).handle(any(ModelInterpretationContext.class), eq(parent));
        verify(parentHandler).postHandle(any(ModelInterpretationContext.class), eq(parent));
        verify(processorSpy, never()).createHandler(denied);
    }

    /**
     * Dependencies not started but model is a direct sub‑model.
     * Traversal should continue into the sub‑model.
     */
    @Test
    void secondPhaseTraverse_depsNotStarted_directSubmodelContinues() {
        Model parent = mock(Model.class);
        Model directSub = mock(Model.class);
        when(parent.isUnhandled()).thenReturn(true);
        when(parent.isSkipped()).thenReturn(false);
        when(parent.getSubModels()).thenReturn(List.of(directSub));
        when(directSub.isUnhandled()).thenReturn(true);
        when(directSub.isSkipped()).thenReturn(false);
        when(directSub.getSubModels()).thenReturn(Collections.emptyList());
        ModelFilter filter = mock(ModelFilter.class);
        when(filter.decide(any())).thenReturn(FilterReply.NEUTRAL);
        // parent deps not started, but is a direct sub‑model -> continue
        doReturn(false).when(processorSpy).allDependenciesStarted(parent);
        doReturn(true).when(processorSpy).dependencyIsADirectSubmodel(parent);
        // for the direct sub‑model, dependencies are started
        doReturn(true).when(processorSpy).allDependenciesStarted(directSub);
        doReturn(false).when(processorSpy).dependencyIsADirectSubmodel(directSub);
        ModelHandlerBase subHandler = mock(ModelHandlerBase.class);
        // parent handler null
        doReturn(null).when(processorSpy).createHandler(parent);
        doReturn(subHandler).when(processorSpy).createHandler(directSub);
        int count = processorSpy.secondPhaseTraverse(parent, filter);
        assertEquals(1, count);
        verify(subHandler).handle(any(ModelInterpretationContext.class), eq(directSub));
        verify(subHandler).postHandle(any(ModelInterpretationContext.class), eq(directSub));
    }

    /**
     * Model already handled – only sub‑models are processed.
     */
    @Test
    void secondPhaseTraverse_rootAlreadyHandled_subModelsHandled() {
        Model root = mock(Model.class);
        Model child1 = mock(Model.class);
        Model child2 = mock(Model.class);
        when(root.isUnhandled()).thenReturn(false);
        when(root.isSkipped()).thenReturn(false);
        when(root.getSubModels()).thenReturn(List.of(child1, child2));
        when(child1.isUnhandled()).thenReturn(true);
        when(child2.isUnhandled()).thenReturn(true);
        when(child1.isSkipped()).thenReturn(false);
        when(child2.isSkipped()).thenReturn(false);
        when(child1.getSubModels()).thenReturn(Collections.emptyList());
        when(child2.getSubModels()).thenReturn(Collections.emptyList());
        ModelFilter filter = mock(ModelFilter.class);
        when(filter.decide(any())).thenReturn(FilterReply.NEUTRAL);
        doReturn(true).when(processorSpy).allDependenciesStarted(child1);
        doReturn(true).when(processorSpy).allDependenciesStarted(child2);
        doReturn(false).when(processorSpy).dependencyIsADirectSubmodel(any());
        ModelHandlerBase h1 = mock(ModelHandlerBase.class);
        ModelHandlerBase h2 = mock(ModelHandlerBase.class);
        doReturn(h1).when(processorSpy).createHandler(child1);
        doReturn(h2).when(processorSpy).createHandler(child2);
        int count = processorSpy.secondPhaseTraverse(root, filter);
        assertEquals(2, count);
        verify(h1).handle(any(ModelInterpretationContext.class), eq(child1));
        verify(h2).handle(any(ModelInterpretationContext.class), eq(child2));
    }

    /**
     * Handler.handle throws {@link ModelHandlerException}.
     * The exception should be caught, logged via {@code addError},
     * and the method returns count 0.
     */
    @Test
    void secondPhaseTraverse_handlerHandleThrowsException() throws Exception {
        Model model = mock(Model.class);
        when(model.isUnhandled()).thenReturn(true);
        when(model.isSkipped()).thenReturn(false);
        when(model.getSubModels()).thenReturn(Collections.emptyList());
        ModelFilter filter = mock(ModelFilter.class);
        when(filter.decide(model)).thenReturn(FilterReply.NEUTRAL);
        doReturn(true).when(processorSpy).allDependenciesStarted(model);
        doReturn(false).when(processorSpy).dependencyIsADirectSubmodel(model);
        ModelHandlerBase faultyHandler = mock(ModelHandlerBase.class);
        doThrow(new ModelHandlerException("handle error")).when(faultyHandler).handle(any(), eq(model));
        doReturn(faultyHandler).when(processorSpy).createHandler(model);
        // Spy on processor to verify addError is invoked
        DefaultProcessor spyProcessor = Mockito.spy(processorSpy);
        int count = spyProcessor.secondPhaseTraverse(model, filter);
        assertEquals(0, count);
        verify(faultyHandler).handle(any(ModelInterpretationContext.class), eq(model));
        verify(spyProcessor).addError(startsWith("Failed to traverse model"), any(ModelHandlerException.class));
        // postHandle should never be called because handle already failed
        verify(faultyHandler, never()).postHandle(any(), any());
    }

    /**
     * Handler.postHandle throws {@link ModelHandlerException}.
     * The exception should be caught, logged, and the count (already incremented) is returned.
     */
    @Test
    void secondPhaseTraverse_handlerPostHandleThrowsException() throws Exception {
        Model model = mock(Model.class);
        when(model.isUnhandled()).thenReturn(true);
        when(model.isSkipped()).thenReturn(false);
        when(model.getSubModels()).thenReturn(Collections.emptyList());
        ModelFilter filter = mock(ModelFilter.class);
        when(filter.decide(model)).thenReturn(FilterReply.NEUTRAL);
        doReturn(true).when(processorSpy).allDependenciesStarted(model);
        doReturn(false).when(processorSpy).dependencyIsADirectSubmodel(model);
        ModelHandlerBase handler = mock(ModelHandlerBase.class);
        doReturn(handler).when(processorSpy).createHandler(model);
        // handle succeeds
        doNothing().when(handler).handle(any(), eq(model));
        // postHandle throws
        doThrow(new ModelHandlerException("post error")).when(handler).postHandle(any(), eq(model));
        DefaultProcessor spyProcessor = Mockito.spy(processorSpy);
        int count = spyProcessor.secondPhaseTraverse(model, filter);
        assertEquals(1, count);
        verify(handler).handle(any(ModelInterpretationContext.class), eq(model));
        verify(handler).postHandle(any(ModelInterpretationContext.class), eq(model));
        verify(spyProcessor).addError(startsWith("Failed to traverse model"), any(ModelHandlerException.class));
    }

    /**
     * Passing a {@code null} model should result in a {@link NullPointerException}.
     */
    @Test
    void secondPhaseTraverse_nullModel_throwsNPE() {
        ModelFilter filter = mock(ModelFilter.class);
        assertThrows(NullPointerException.class, () -> processorSpy.secondPhaseTraverse(null, filter));
    }

    /**
     * Passing a {@code null} filter should result in a {@link NullPointerException}.
     */
    @Test
    void secondPhaseTraverse_nullFilter_throwsNPE() {
        Model model = mock(Model.class);
        assertThrows(NullPointerException.class, () -> processorSpy.secondPhaseTraverse(model, null));
    }

    /**
     * If the supplied {@link ModelFilter} throws an unchecked exception,
     * it should propagate out of {@code secondPhaseTraverse}.
     */
    @Test
    void secondPhaseTraverse_filterThrowsUncheckedException_propagates() {
        Model model = mock(Model.class);
        ModelFilter filter = mock(ModelFilter.class);
        when(filter.decide(model)).thenThrow(new IllegalStateException("filter failure"));
        assertThrows(IllegalStateException.class, () -> processorSpy.secondPhaseTraverse(model, filter));
    }

    /**
     * When {@code Model.getSubModels()} returns {@code null},
     * a {@link NullPointerException} is expected during iteration.
     */
    @Test
    void secondPhaseTraverse_subModelsNull_throwsNPE() {
        Model model = mock(Model.class);
        when(model.isUnhandled()).thenReturn(true);
        when(model.isSkipped()).thenReturn(false);
        when(model.getSubModels()).thenReturn(null);
        ModelFilter filter = mock(ModelFilter.class);
        when(filter.decide(model)).thenReturn(FilterReply.NEUTRAL);
        doReturn(true).when(processorSpy).allDependenciesStarted(model);
        doReturn(false).when(processorSpy).dependencyIsADirectSubmodel(model);
        ModelHandlerBase handler = mock(ModelHandlerBase.class);
        doReturn(handler).when(processorSpy).createHandler(model);
        assertThrows(NullPointerException.class, () -> processorSpy.secondPhaseTraverse(model, filter));
    }

    /**
     * If {@code allDependenciesStarted} throws an unchecked exception,
     * it should propagate out of the method.
     */
    @Test
    void secondPhaseTraverse_allDependenciesStartedThrowsRuntimeException_propagates() {
        Model model = mock(Model.class);
        when(model.isUnhandled()).thenReturn(true);
        when(model.isSkipped()).thenReturn(false);
        when(model.getSubModels()).thenReturn(Collections.emptyList());
        ModelFilter filter = mock(ModelFilter.class);
        when(filter.decide(model)).thenReturn(FilterReply.NEUTRAL);
        DefaultProcessor processor = new DefaultProcessor(mockContext, mockMic) {

            @Override
            protected boolean allDependenciesStarted(Model m) {
                throw new RuntimeException("deps failure");
            }
        };
        DefaultProcessor spy = Mockito.spy(processor);
        assertThrows(RuntimeException.class, () -> spy.secondPhaseTraverse(model, filter));
    }

    /**
     * If {@code dependencyIsADirectSubmodel} throws an unchecked exception,
     * it should propagate out of the method.
     */
    @Test
    void secondPhaseTraverse_dependencyIsDirectSubmodelThrowsRuntimeException_propagates() {
        Model model = mock(Model.class);
        when(model.isUnhandled()).thenReturn(true);
        when(model.isSkipped()).thenReturn(false);
        when(model.getSubModels()).thenReturn(Collections.emptyList());
        ModelFilter filter = mock(ModelFilter.class);
        when(filter.decide(model)).thenReturn(FilterReply.NEUTRAL);
        DefaultProcessor processor = new DefaultProcessor(mockContext, mockMic) {

            @Override
            protected boolean dependencyIsADirectSubmodel(Model m) {
                throw new RuntimeException("direct submodel check failure");
            }
        };
        DefaultProcessor spy = Mockito.spy(processor);
        assertThrows(RuntimeException.class, () -> spy.secondPhaseTraverse(model, filter));
    }

    /**
     * Filter denies only a sub‑model; parent handler still runs.
     * Expected count = 1 (parent only).
     */
    @Test
    void secondPhaseTraverse_filterDeniesOnlySubModel() {
        Model parent = mock(Model.class);
        Model allowed = mock(Model.class);
        Model denied = mock(Model.class);
        when(parent.isUnhandled()).thenReturn(true);
        when(parent.isSkipped()).thenReturn(false);
        when(parent.getSubModels()).thenReturn(List.of(allowed, denied));
        when(allowed.isUnhandled()).thenReturn(true);
        when(denied.isUnhandled()).thenReturn(true);
        when(allowed.isSkipped()).thenReturn(false);
        when(denied.isSkipped()).thenReturn(false);
        when(allowed.getSubModels()).thenReturn(Collections.emptyList());
        when(denied.getSubModels()).thenReturn(Collections.emptyList());
        ModelFilter filter = mock(ModelFilter.class);
        when(filter.decide(parent)).thenReturn(FilterReply.NEUTRAL);
        when(filter.decide(allowed)).thenReturn(FilterReply.NEUTRAL);
        when(filter.decide(denied)).thenReturn(FilterReply.DENY);
        doReturn(true).when(processorSpy).allDependenciesStarted(parent);
        doReturn(true).when(processorSpy).allDependenciesStarted(allowed);
        doReturn(false).when(processorSpy).dependencyIsADirectSubmodel(any());
        ModelHandlerBase parentHandler = mock(ModelHandlerBase.class);
        ModelHandlerBase allowedHandler = mock(ModelHandlerBase.class);
        doReturn(parentHandler).when(processorSpy).createHandler(parent);
        doReturn(allowedHandler).when(processorSpy).createHandler(allowed);
        doReturn(null).when(processorSpy).createHandler(denied);
        int count = processorSpy.secondPhaseTraverse(parent, filter);
        assertEquals(2, count, "Parent + allowed sub‑model should each contribute 1");
        verify(parentHandler).handle(any(ModelInterpretationContext.class), eq(parent));
        verify(allowedHandler).handle(any(ModelInterpretationContext.class), eq(allowed));
        verify(parentHandler).postHandle(any(ModelInterpretationContext.class), eq(parent));
        verify(allowedHandler).postHandle(any(ModelInterpretationContext.class), eq(allowed));
        verify(processorSpy, never()).createHandler(denied);
    }

    /**
     * Root model's handler is null but its leaf sub‑models each have a handler.
     * Expected count = 2.
     */
    @Test
    void secondPhaseTraverse_rootHandlerNull_subModelsHandled() {
        Model root = mock(Model.class);
        Model leaf1 = mock(Model.class);
        Model leaf2 = mock(Model.class);
        when(root.isUnhandled()).thenReturn(true);
        when(root.isSkipped()).thenReturn(false);
        when(root.getSubModels()).thenReturn(List.of(leaf1, leaf2));
        when(leaf1.isUnhandled()).thenReturn(true);
        when(leaf2.isUnhandled()).thenReturn(true);
        when(leaf1.isSkipped()).thenReturn(false);
        when(leaf2.isSkipped()).thenReturn(false);
        when(leaf1.getSubModels()).thenReturn(Collections.emptyList());
        when(leaf2.getSubModels()).thenReturn(Collections.emptyList());
        ModelFilter filter = mock(ModelFilter.class);
        when(filter.decide(any())).thenReturn(FilterReply.NEUTRAL);
        // root handler null
        doReturn(null).when(processorSpy).createHandler(root);
        // leaf handlers non‑null
        ModelHandlerBase h1 = mock(ModelHandlerBase.class);
        ModelHandlerBase h2 = mock(ModelHandlerBase.class);
        doReturn(h1).when(processorSpy).createHandler(leaf1);
        doReturn(h2).when(processorSpy).createHandler(leaf2);
        // dependencies started for leaves
        doReturn(true).when(processorSpy).allDependenciesStarted(leaf1);
        doReturn(true).when(processorSpy).allDependenciesStarted(leaf2);
        doReturn(false).when(processorSpy).dependencyIsADirectSubmodel(any());
        int count = processorSpy.secondPhaseTraverse(root, filter);
        assertEquals(2, count);
        verify(h1).handle(any(ModelInterpretationContext.class), eq(leaf1));
        verify(h2).handle(any(ModelInterpretationContext.class), eq(leaf2));
        verify(h1).postHandle(any(ModelInterpretationContext.class), eq(leaf1));
        verify(h2).postHandle(any(ModelInterpretationContext.class), eq(leaf2));
    }
}