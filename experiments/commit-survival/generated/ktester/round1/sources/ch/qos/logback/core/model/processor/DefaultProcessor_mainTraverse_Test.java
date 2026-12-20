package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.function.Supplier;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DefaultProcessor_mainTraverse_Test {

    // -------------------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    ModelFilter // the ModelFilter used by mainTraverse
    mockFilter;

    @Mock
    Model // root model for the tests
    mockModel;

    @Mock
    ModelHandlerBase // a stub handler returned by the factory
    mockHandler;

    // class under test
    DefaultProcessor processor;

    @BeforeEach
    void setupBeforeEach() {
        // Build a real Mic – it does not talk to external resources
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        processor = new DefaultProcessor(mockContext, mic);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test contamination
        reset(mockContext, mockFilter, mockModel, mockHandler);
    }

    /**
     * Registers a handler for the supplied model class. The factory method simply
     * returns the {@code mockHandler} that the test controls.
     */
    private void registerHandlerFor(Class<? extends Model> modelClass) {
        // ModelHandlerFactoryMethod is a functional interface – its exact
        // signature is not public, but the lambda that returns a handler works
        // for the current implementation.
        processor.addHandler(modelClass, (mic, model) -> mockHandler);
    }

    /**
     * Registers a factory that throws the supplied exception when invoked.
     */
    private void registerThrowingFactory(Class<? extends Model> modelClass, ModelHandlerException exception) throws Exception {
        processor.addHandler(modelClass, (mic, model) -> {
            // Wrap the checked exception in an unchecked one so the lambda
            // compiles; DefaultProcessor is expected to treat this as a failure.
            throw new RuntimeException(exception);
        });
    }

    @Test
    void whenFilterDenies_thenReturnsDeniedConstant() {
        // GIVEN
        when(mockFilter.decide(mockModel)).thenReturn(FilterReply.DENY);
        // WHEN
        int result = processor.mainTraverse(mockModel, mockFilter);
        // THEN
        assertEquals(-1, result, "DENIED constant should be returned when filter denies");
        verifyNoInteractions(mockModel, mockHandler);
    }

    @Test
    void whenModelIsUnhandled_andHandlerExists_thenHandlerInvokedAndCountIsOne() throws Exception {
        // GIVEN
        when(mockFilter.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        when(mockModel.isUnhandled()).thenReturn(true);
        when(mockModel.isSkipped()).thenReturn(false);
        when(mockModel.getSubModels()).thenReturn(Collections.emptyList());
        // Register a handler for the concrete class of the mock model
        registerHandlerFor(mockModel.getClass());
        // WHEN
        int count = processor.mainTraverse(mockModel, mockFilter);
        // THEN
        assertEquals(1, count, "A single handled model should contribute count 1");
        InOrder inOrder = inOrder(mockHandler, mockModel);
        inOrder.verify(mockHandler).handle(any(ModelInterpretationContext.class), eq(mockModel));
        inOrder.verify(mockModel).markAsHandled();
        inOrder.verify(mockHandler).postHandle(any(ModelInterpretationContext.class), eq(mockModel));
    }

    @Test
    void whenModelHasTwoSubModels_thenCountsAreAggregated() throws Exception {
        // GIVEN
        Model subModel1 = mock(Model.class);
        Model subModel2 = mock(Model.class);
        List<Model> subModels = List.of(subModel1, subModel2);
        when(mockFilter.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        // root model has no handler
        when(mockModel.isUnhandled()).thenReturn(false);
        when(mockModel.isSkipped()).thenReturn(false);
        when(mockModel.getSubModels()).thenReturn(subModels);
        // subModel1 – handled
        when(mockFilter.decide(subModel1)).thenReturn(FilterReply.NEUTRAL);
        when(subModel1.isUnhandled()).thenReturn(true);
        when(subModel1.isSkipped()).thenReturn(false);
        when(subModel1.getSubModels()).thenReturn(Collections.emptyList());
        registerHandlerFor(subModel1.getClass());
        // subModel2 – not handled
        when(mockFilter.decide(subModel2)).thenReturn(FilterReply.NEUTRAL);
        when(subModel2.isUnhandled()).thenReturn(false);
        when(subModel2.isSkipped()).thenReturn(false);
        when(subModel2.getSubModels()).thenReturn(Collections.emptyList());
        // WHEN
        int total = processor.mainTraverse(mockModel, mockFilter);
        // THEN
        // root contributes 0, subModel1 contributes 1, subModel2 contributes 0
        assertEquals(1, total, "Total count should be the sum of handled sub‑models");
        verify(mockHandler, times(1)).handle(any(ModelInterpretationContext.class), eq(subModel1));
        verify(mockHandler, times(1)).postHandle(any(ModelInterpretationContext.class), eq(subModel1));
    }

    @Test
    void whenModelIsSkipped_thenSubModelsAreNotVisited() {
        // GIVEN
        Model subModel = mock(Model.class);
        when(mockFilter.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        when(mockModel.isUnhandled()).thenReturn(false);
        // root is skipped
        when(mockModel.isSkipped()).thenReturn(true);
        when(mockModel.getSubModels()).thenReturn(List.of(subModel));
        // WHEN
        int count = processor.mainTraverse(mockModel, mockFilter);
        // THEN
        assertEquals(0, count, "Skipped model should not contribute to count nor recurse");
        verifyNoInteractions(subModel);
    }

    @Test
    void whenHandlerFactoryReturnsNull_thenCountIsZero() {
        // GIVEN
        when(mockFilter.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        when(mockModel.isUnhandled()).thenReturn(true);
        when(mockModel.isSkipped()).thenReturn(false);
        when(mockModel.getSubModels()).thenReturn(Collections.emptyList());
        // No handler registration → factory returns null
        // WHEN
        int count = processor.mainTraverse(mockModel, mockFilter);
        // THEN
        assertEquals(0, count, "Factory returning null should result in no handling");
        verify(mockModel, never()).markAsHandled();
        verifyNoInteractions(mockHandler);
    }

    @Test
    void whenModelAlreadyHandled_thenCountIsZero() {
        // GIVEN
        when(mockFilter.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        // already handled
        when(mockModel.isUnhandled()).thenReturn(false);
        when(mockModel.isSkipped()).thenReturn(false);
        when(mockModel.getSubModels()).thenReturn(Collections.emptyList());
        // WHEN
        int count = processor.mainTraverse(mockModel, mockFilter);
        // THEN
        assertEquals(0, count, "Already handled model should not invoke a handler");
        verifyNoInteractions(mockHandler);
    }

    @Test
    void whenModelUnhandledAndSkipped_thenHandlerInvokedAndCountIsOne() throws Exception {
        // GIVEN
        when(mockFilter.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        when(mockModel.isUnhandled()).thenReturn(true);
        // skip recursion
        when(mockModel.isSkipped()).thenReturn(true);
        when(mockModel.getSubModels()).thenReturn(Collections.emptyList());
        registerHandlerFor(mockModel.getClass());
        // WHEN
        int count = processor.mainTraverse(mockModel, mockFilter);
        // THEN
        assertEquals(1, count, "Handler should run even if model is skipped; recursion is suppressed");
        verify(mockHandler).handle(any(ModelInterpretationContext.class), eq(mockModel));
        verify(mockHandler).postHandle(any(ModelInterpretationContext.class), eq(mockModel));
    }

    @Test
    void whenParentAndTwoChildrenHandled_thenCountIsThree() throws Exception {
        // GIVEN
        Model child1 = mock(Model.class);
        Model child2 = mock(Model.class);
        when(mockFilter.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        when(mockModel.isUnhandled()).thenReturn(true);
        when(mockModel.isSkipped()).thenReturn(false);
        when(mockModel.getSubModels()).thenReturn(List.of(child1, child2));
        registerHandlerFor(mockModel.getClass());
        // child1
        when(mockFilter.decide(child1)).thenReturn(FilterReply.NEUTRAL);
        when(child1.isUnhandled()).thenReturn(true);
        when(child1.isSkipped()).thenReturn(false);
        when(child1.getSubModels()).thenReturn(Collections.emptyList());
        registerHandlerFor(child1.getClass());
        // child2
        when(mockFilter.decide(child2)).thenReturn(FilterReply.NEUTRAL);
        when(child2.isUnhandled()).thenReturn(true);
        when(child2.isSkipped()).thenReturn(false);
        when(child2.getSubModels()).thenReturn(Collections.emptyList());
        registerHandlerFor(child2.getClass());
        // WHEN
        int total = processor.mainTraverse(mockModel, mockFilter);
        // THEN
        assertEquals(3, total, "Parent + two children each handled should yield count 3");
        verify(mockHandler, times(1)).handle(any(ModelInterpretationContext.class), eq(mockModel));
        verify(mockHandler, times(1)).postHandle(any(ModelInterpretationContext.class), eq(mockModel));
        verify(mockHandler, times(1)).handle(any(ModelInterpretationContext.class), eq(child1));
        verify(mockHandler, times(1)).postHandle(any(ModelInterpretationContext.class), eq(child1));
        verify(mockHandler, times(1)).handle(any(ModelInterpretationContext.class), eq(child2));
        verify(mockHandler, times(1)).postHandle(any(ModelInterpretationContext.class), eq(child2));
    }

    @Test
    void whenHandlerHandleThrowsModelHandlerException_thenCountIsZero() throws Exception {
        // GIVEN
        when(mockFilter.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        when(mockModel.isUnhandled()).thenReturn(true);
        when(mockModel.isSkipped()).thenReturn(false);
        when(mockModel.getSubModels()).thenReturn(Collections.emptyList());
        registerHandlerFor(mockModel.getClass());
        // make handle() throw ModelHandlerException
        doThrow(new ModelHandlerException(new RuntimeException("handler failure"))).when(mockHandler).handle(any(), eq(mockModel));
        // WHEN
        int count = processor.mainTraverse(mockModel, mockFilter);
        // THEN
        assertEquals(0, count, "Exception during handle() should be caught and result in count 0");
        verify(mockHandler).handle(any(ModelInterpretationContext.class), eq(mockModel));
        // postHandle should not be called because handle failed
        verify(mockHandler, never()).postHandle(any(), any());
    }

    @Test
    void whenHandlerPostHandleThrowsModelHandlerException_thenCountIsOne() throws Exception {
        // GIVEN
        when(mockFilter.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        when(mockModel.isUnhandled()).thenReturn(true);
        when(mockModel.isSkipped()).thenReturn(false);
        when(mockModel.getSubModels()).thenReturn(Collections.emptyList());
        registerHandlerFor(mockModel.getClass());
        // handle succeeds, postHandle throws
        doNothing().when(mockHandler).handle(any(), eq(mockModel));
        doThrow(new ModelHandlerException(new RuntimeException("postHandle failure"))).when(mockHandler).postHandle(any(), eq(mockModel));
        // WHEN
        int count = processor.mainTraverse(mockModel, mockFilter);
        // THEN
        assertEquals(1, count, "Count is incremented before postHandle; exception is logged but count stays 1");
        verify(mockHandler).handle(any(ModelInterpretationContext.class), eq(mockModel));
        verify(mockHandler).postHandle(any(ModelInterpretationContext.class), eq(mockModel));
    }

    @Test
    void whenModelIsNull_thenThrowsNullPointerException() {
        // GIVEN
        when(mockFilter.decide(any())).thenReturn(FilterReply.NEUTRAL);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> processor.mainTraverse(null, mockFilter), "Passing null model should result in NPE");
    }

    @Test
    void whenFilterIsNull_thenThrowsNullPointerException() {
        // GIVEN
        when(mockModel.isUnhandled()).thenReturn(false);
        when(mockModel.isSkipped()).thenReturn(false);
        when(mockModel.getSubModels()).thenReturn(Collections.emptyList());
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> processor.mainTraverse(mockModel, null), "Passing null filter should result in NPE");
    }

    @Test
    void whenFilterThrowsRuntimeException_thenPropagates() {
        // GIVEN
        RuntimeException failure = new IllegalStateException("filter failure");
        when(mockFilter.decide(mockModel)).thenThrow(failure);
        when(mockModel.isUnhandled()).thenReturn(false);
        when(mockModel.isSkipped()).thenReturn(false);
        when(mockModel.getSubModels()).thenReturn(Collections.emptyList());
        // WHEN / THEN
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> processor.mainTraverse(mockModel, mockFilter));
        assertSame(failure, thrown, "Filter exception should propagate unchanged");
    }

    @Test
    void whenSubModelsAreNull_thenThrowsNullPointerException() {
        // GIVEN
        when(mockFilter.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        when(mockModel.isUnhandled()).thenReturn(false);
        when(mockModel.isSkipped()).thenReturn(false);
        // <-- null collection
        when(mockModel.getSubModels()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> processor.mainTraverse(mockModel, mockFilter), "Null sub‑model collection should cause NPE during iteration");
    }

//     @Test
//     void whenCreateHandlerFactoryThrowsModelHandlerException_thenCountZero() {
//         // GIVEN
//         when(mockFilter.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
//         when(mockModel.isUnhandled()).thenReturn(true);
//         when(mockModel.isSkipped()).thenReturn(false);
//         when(mockModel.getSubModels()).thenReturn(Collections.emptyList());
//         // Register a factory that throws ModelHandlerException (wrapped in RuntimeException)
//         registerThrowingFactory(mockModel.getClass(), new ModelHandlerException(new RuntimeException("factory failure")));
//         // WHEN
//         int count = processor.mainTraverse(mockModel, mockFilter);
//         // THEN
//         assertEquals(0, count, "Exception from factory should be caught and result in count 0");
//         verifyNoInteractions(mockHandler);
//     }

    @Test
    void whenHandlerHandleThrowsRuntimeException_thenPropagates() throws Exception {
        // GIVEN
        RuntimeException boom = new RuntimeException("boom");
        when(mockFilter.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        when(mockModel.isUnhandled()).thenReturn(true);
        when(mockModel.isSkipped()).thenReturn(false);
        when(mockModel.getSubModels()).thenReturn(Collections.emptyList());
        registerHandlerFor(mockModel.getClass());
        doThrow(boom).when(mockHandler).handle(any(), eq(mockModel));
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> processor.mainTraverse(mockModel, mockFilter));
        assertSame(boom, thrown, "Unchecked exception from handle() should propagate");
    }

    @Test
    void whenHandlerPostHandleThrowsRuntimeException_thenPropagates() throws Exception {
        // GIVEN
        RuntimeException postFail = new RuntimeException("postFail");
        when(mockFilter.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        when(mockModel.isUnhandled()).thenReturn(true);
        when(mockModel.isSkipped()).thenReturn(false);
        when(mockModel.getSubModels()).thenReturn(Collections.emptyList());
        registerHandlerFor(mockModel.getClass());
        // handle succeeds, postHandle throws
        doNothing().when(mockHandler).handle(any(), eq(mockModel));
        doThrow(postFail).when(mockHandler).postHandle(any(), eq(mockModel));
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> processor.mainTraverse(mockModel, mockFilter));
        assertSame(postFail, thrown, "Unchecked exception from postHandle() should propagate");
    }

    @Test
    void recursion_parentHandled_childAlreadyHandled() throws Exception {
        // Parent: unhandled, not skipped → handler runs (count 1)
        // Child: already handled (unhandled=false) → no handler
        Model child = mock(Model.class);
        when(mockFilter.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        when(mockModel.isUnhandled()).thenReturn(true);
        when(mockModel.isSkipped()).thenReturn(false);
        when(mockModel.getSubModels()).thenReturn(List.of(child));
        registerHandlerFor(mockModel.getClass());
        // child setup
        when(mockFilter.decide(child)).thenReturn(FilterReply.NEUTRAL);
        when(child.isUnhandled()).thenReturn(false);
        when(child.isSkipped()).thenReturn(false);
        when(child.getSubModels()).thenReturn(Collections.emptyList());
        int total = processor.mainTraverse(mockModel, mockFilter);
        assertEquals(1, total, "Only parent contributes count 1");
        verify(mockHandler, times(1)).handle(any(), eq(mockModel));
        verify(mockHandler, times(1)).postHandle(any(), eq(mockModel));
        verifyNoMoreInteractions(mockHandler);
    }

    @Test
    void recursion_parentAlreadyHandled_childrenBothUnhandled() throws Exception {
        // Parent: already handled → no handler
        // Children: both unhandled with handlers → each contributes 1
        Model child1 = mock(Model.class);
        Model child2 = mock(Model.class);
        when(mockFilter.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        when(mockModel.isUnhandled()).thenReturn(false);
        when(mockModel.isSkipped()).thenReturn(false);
        when(mockModel.getSubModels()).thenReturn(List.of(child1, child2));
        // child1
        when(mockFilter.decide(child1)).thenReturn(FilterReply.NEUTRAL);
        when(child1.isUnhandled()).thenReturn(true);
        when(child1.isSkipped()).thenReturn(false);
        when(child1.getSubModels()).thenReturn(Collections.emptyList());
        registerHandlerFor(child1.getClass());
        // child2
        when(mockFilter.decide(child2)).thenReturn(FilterReply.NEUTRAL);
        when(child2.isUnhandled()).thenReturn(true);
        when(child2.isSkipped()).thenReturn(false);
        when(child2.getSubModels()).thenReturn(Collections.emptyList());
        registerHandlerFor(child2.getClass());
        int total = processor.mainTraverse(mockModel, mockFilter);
        assertEquals(2, total, "Both children contribute, parent does not");
        verify(mockHandler, times(1)).handle(any(), eq(child1));
        verify(mockHandler, times(1)).postHandle(any(), eq(child1));
        verify(mockHandler, times(1)).handle(any(), eq(child2));
        verify(mockHandler, times(1)).postHandle(any(), eq(child2));
    }

    @Test
    void recursion_parentHandled_childDeniedByFilter() throws Exception {
        // Parent handled (count 1). Child is denied → its traversal returns DENIED,
        // which should not affect the parent's count (expected 1).
        Model child = mock(Model.class);
        when(mockFilter.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        when(mockModel.isUnhandled()).thenReturn(true);
        when(mockModel.isSkipped()).thenReturn(false);
        when(mockModel.getSubModels()).thenReturn(List.of(child));
        registerHandlerFor(mockModel.getClass());
        // child filter denies
        when(mockFilter.decide(child)).thenReturn(FilterReply.DENY);
        // child properties won't be consulted because filter denies first
        when(child.isUnhandled()).thenReturn(true);
        when(child.isSkipped()).thenReturn(false);
        when(child.getSubModels()).thenReturn(Collections.emptyList());
        int total = processor.mainTraverse(mockModel, mockFilter);
        assertEquals(1, total, "Denied child should not reduce parent's count");
        verify(mockHandler, times(1)).handle(any(), eq(mockModel));
        verify(mockHandler, times(1)).postHandle(any(), eq(mockModel));
        // child handler never invoked
        verify(mockHandler, never()).handle(any(), eq(child));
    }

    @Test
    void recursion_parentHandled_childFactoryReturnsNull() throws Exception {
        // Parent handled (count 1). Child unhandled but factory returns null → no count.
        Model child = mock(Model.class);
        when(mockFilter.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        when(mockModel.isUnhandled()).thenReturn(true);
        when(mockModel.isSkipped()).thenReturn(false);
        when(mockModel.getSubModels()).thenReturn(List.of(child));
        registerHandlerFor(mockModel.getClass());
        // child setup
        when(mockFilter.decide(child)).thenReturn(FilterReply.NEUTRAL);
        when(child.isUnhandled()).thenReturn(true);
        when(child.isSkipped()).thenReturn(false);
        when(child.getSubModels()).thenReturn(Collections.emptyList());
        // No handler registration for child → factory returns null
        int total = processor.mainTraverse(mockModel, mockFilter);
        assertEquals(1, total, "Child with null handler should not contribute");
        verify(mockHandler, times(1)).handle(any(), eq(mockModel));
        verify(mockHandler, times(1)).postHandle(any(), eq(mockModel));
        verify(mockHandler, never()).handle(any(), eq(child));
    }

    @Test
    void recursion_parentSkipped_childHandled() throws Exception {
        // Parent unhandled & skipped → handler runs (count 1) but recursion is suppressed.
        // However, the loop iterates over sub‑models before the skip check, so child is still visited.
        Model child = mock(Model.class);
        when(mockFilter.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        when(mockModel.isUnhandled()).thenReturn(true);
        when(mockModel.isSkipped()).thenReturn(true);
        when(mockModel.getSubModels()).thenReturn(List.of(child));
        registerHandlerFor(mockModel.getClass());
        // child setup – unhandled, not skipped, with handler
        when(mockFilter.decide(child)).thenReturn(FilterReply.NEUTRAL);
        when(child.isUnhandled()).thenReturn(true);
        when(child.isSkipped()).thenReturn(false);
        when(child.getSubModels()).thenReturn(Collections.emptyList());
        registerHandlerFor(child.getClass());
        int total = processor.mainTraverse(mockModel, mockFilter);
        assertEquals(2, total, "Both parent and child should be counted despite parent being skipped");
        verify(mockHandler, times(1)).handle(any(), eq(mockModel));
        verify(mockHandler, times(1)).postHandle(any(), eq(mockModel));
        verify(mockHandler, times(1)).handle(any(), eq(child));
        verify(mockHandler, times(1)).postHandle(any(), eq(child));
    }
}