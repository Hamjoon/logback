package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
// import ch.qos.logback.core.model.ModelHandlerBase;

@ExtendWith(MockitoExtension.class)
class DefaultProcessor_mainTraverse_Test {

    // --------------------------------------------------------------------- //
    @Mock
    Context // Context is only stored; no behaviour needed
    mockContext;

    @Mock
    ModelFilter // The filter passed to mainTraverse
    mockFilter;

    @Mock
    ModelHandlerBase // Handler that will be returned by the factory
    mockHandler;

    @Mock
//     ModelHandlerFactoryMethod // Factory used with addHandler(...)
    mockFactory;

    // System under test
    DefaultProcessor processor;

    // Real MIC – it does not need to be mocked
    ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // Build a real MIC – it only needs a (mock) Context
        mic = new ModelInterpretationContext(mockContext);
        processor = new DefaultProcessor(mockContext, mic);
    }

    @Test
    void whenFilterDenies_thenReturnsDeniedConstantAndDoesNotInvokeHandler() {
        // GIVEN
        Model anyModel = mock(Model.class);
        when(mockFilter.decide(anyModel)).thenReturn(FilterReply.DENY);
        // WHEN
        int result = processor.mainTraverse(anyModel, mockFilter);
        // THEN
        assertEquals(DefaultProcessor.DENIED, result, "When the filter returns DENY the method must return the DENIED constant");
        verifyNoInteractions(mockHandler, mockFactory);
    }

    @Test
    void whenModelIsUnhandled_andHandlerExists_thenHandlerIsInvoked_andCountIsOne() throws Exception {
        // GIVEN
        Model model = mock(Model.class);
        when(mockFilter.decide(model)).thenReturn(FilterReply.NEUTRAL);
        when(model.isUnhandled()).thenReturn(true);
        when(model.isSkipped()).thenReturn(false);
        when(model.getSubModels()).thenReturn(Collections.emptyList());
        // Register a factory that returns our mock handler for the concrete class of the mock model
        when(mockFactory.createHandler(eq(mic), eq(model))).thenReturn(mockHandler);
        processor.addHandler(model.getClass(), mockFactory);
        // WHEN
        int count = processor.mainTraverse(model, mockFilter);
        // THEN
        assertEquals(1, count, "A single handled model should contribute exactly one to the count");
        InOrder inOrder = inOrder(mockHandler, model);
        inOrder.verify(mockHandler).handle(mic, model);
        inOrder.verify(model).markAsHandled();
        inOrder.verify(mockHandler).postHandle(mic, model);
    }

    @Test
    void whenModelHasSubModels_thenCountIsSumOfAllHandledModels() throws Exception {
        // GIVEN – parent model
        Model parent = mock(Model.class);
        when(mockFilter.decide(parent)).thenReturn(FilterReply.NEUTRAL);
        // parent itself is not handled
        when(parent.isUnhandled()).thenReturn(false);
        when(parent.isSkipped()).thenReturn(false);
        // GIVEN – child model (handled)
        Model child = mock(Model.class);
        when(mockFilter.decide(child)).thenReturn(FilterReply.NEUTRAL);
        when(child.isUnhandled()).thenReturn(true);
        when(child.isSkipped()).thenReturn(false);
        when(child.getSubModels()).thenReturn(Collections.emptyList());
        // parent returns the child as its only sub‑model
        when(parent.getSubModels()).thenReturn(List.of(child));
        // Register handler for the child’s concrete class
        when(mockFactory.createHandler(eq(mic), eq(child))).thenReturn(mockHandler);
        processor.addHandler(child.getClass(), mockFactory);
        // WHEN
        int totalCount = processor.mainTraverse(parent, mockFilter);
        // THEN
        assertEquals(1, totalCount, "Only the child is handled, therefore the total count must be 1");
        verify(mockHandler).handle(mic, child);
        verify(child).markAsHandled();
        verify(mockHandler).postHandle(mic, child);
        verifyNoMoreInteractions(mockHandler);
    }

    @Test
    void whenHandlerThrowsModelHandlerException_thenErrorIsLoggedAndTraversalContinues() throws Exception {
        // GIVEN
        Model model = mock(Model.class);
        when(mockFilter.decide(model)).thenReturn(FilterReply.NEUTRAL);
        when(model.isUnhandled()).thenReturn(true);
        when(model.isSkipped()).thenReturn(false);
        when(model.getSubModels()).thenReturn(Collections.emptyList());
        // Factory returns a handler that throws when handle() is called
        ModelHandlerBase explodingHandler = mock(ModelHandlerBase.class);
        // ModelHandlerException only has a constructor that takes a Throwable, so we wrap the message
        doThrow(new ModelHandlerException(new RuntimeException("boom"))).when(explodingHandler).handle(any(), any());
        when(mockFactory.createHandler(eq(mic), eq(model))).thenReturn(explodingHandler);
        processor.addHandler(model.getClass(), mockFactory);
        // WHEN – should not propagate the exception
        int count = processor.mainTraverse(model, mockFilter);
        // THEN
        assertEquals(0, count, "If handling fails the model should not be counted as handled");
        // The processor logs the error internally – we only verify that no exception escaped
        verify(explodingHandler).handle(mic, model);
        // the separate mockHandler is never used here
        verifyNoInteractions(mockHandler);
    }

    @Test
    void whenFilterAccept_behavesLikeNeutral() {
        // GIVEN
        Model model = mock(Model.class);
        when(mockFilter.decide(model)).thenReturn(FilterReply.ACCEPT);
        when(model.isUnhandled()).thenReturn(false);
        when(model.isSkipped()).thenReturn(false);
        when(model.getSubModels()).thenReturn(Collections.emptyList());
        // WHEN
        int result = processor.mainTraverse(model, mockFilter);
        // THEN
        assertEquals(0, result, "ACCEPT should be treated like NEUTRAL – no handling and no sub‑models => count 0");
        verifyNoInteractions(mockHandler, mockFactory);
    }

    @Test
    void whenUnhandledModelWithHandler_thenHandlerInvokedAndCountIsOne() {
        // GIVEN
        Model model = mock(Model.class);
        when(mockFilter.decide(model)).thenReturn(FilterReply.NEUTRAL);
        when(model.isUnhandled()).thenReturn(true);
        when(model.isSkipped()).thenReturn(false);
        when(model.getSubModels()).thenReturn(Collections.emptyList());
        // Register a factory that returns our mock handler for the concrete class of the mock model
        when(mockFactory.createHandler(eq(mic), eq(model))).thenReturn(mockHandler);
        processor.addHandler(model.getClass(), mockFactory);
        // WHEN
        int count = processor.mainTraverse(model, mockFilter);
        // THEN
        assertEquals(1, count, "Handled unhandled model should contribute exactly one to the count");
        InOrder inOrder = inOrder(mockHandler, model);
        inOrder.verify(mockHandler).handle(mic, model);
        inOrder.verify(model).markAsHandled();
        inOrder.verify(mockHandler).postHandle(mic, model);
    }

    @Test
    void whenUnhandledModelWithoutHandler_thenCountIsZero() {
        // GIVEN
        Model model = mock(Model.class);
        when(mockFilter.decide(model)).thenReturn(FilterReply.NEUTRAL);
        when(model.isUnhandled()).thenReturn(true);
        when(model.isSkipped()).thenReturn(false);
        when(model.getSubModels()).thenReturn(Collections.emptyList());
        // No handler registration for this model class
        // WHEN
        int count = processor.mainTraverse(model, mockFilter);
        // THEN
        assertEquals(0, count, "If createHandler returns null (no handler registered) the count must stay 0");
        verifyNoInteractions(mockHandler);
    }

    @Test
    void whenHandledModelSkipFlagTrue_thenNoRecursionAndCountZero() {
        // GIVEN
        Model child1 = mock(Model.class);
        Model child2 = mock(Model.class);
        Model parent = mock(Model.class);
        when(mockFilter.decide(parent)).thenReturn(FilterReply.NEUTRAL);
        when(parent.isUnhandled()).thenReturn(false);
        when(parent.isSkipped()).thenReturn(true);
        when(parent.getSubModels()).thenReturn(List.of(child1, child2));
        // Children could be anything; they must not be visited
        when(mockFilter.decide(child1)).thenReturn(FilterReply.NEUTRAL);
        when(mockFilter.decide(child2)).thenReturn(FilterReply.NEUTRAL);
        // WHEN
        int count = processor.mainTraverse(parent, mockFilter);
        // THEN
        assertEquals(0, count, "Skipped parent must not recurse into children, resulting in count 0");
        verifyNoInteractions(child1, child2, mockHandler);
    }

    @Test
    void whenHandledModelNotSkipped_thenRecursionOccurs() {
        // GIVEN – parent (already handled)
        Model parent = mock(Model.class);
        when(mockFilter.decide(parent)).thenReturn(FilterReply.NEUTRAL);
        when(parent.isUnhandled()).thenReturn(false);
        when(parent.isSkipped()).thenReturn(false);
        // child1: unhandled with handler -> count 1
        Model child1 = mock(Model.class);
        when(mockFilter.decide(child1)).thenReturn(FilterReply.NEUTRAL);
        when(child1.isUnhandled()).thenReturn(true);
        when(child1.isSkipped()).thenReturn(false);
        when(child1.getSubModels()).thenReturn(Collections.emptyList());
        when(mockFactory.createHandler(eq(mic), eq(child1))).thenReturn(mockHandler);
        processor.addHandler(child1.getClass(), mockFactory);
        // child2: unhandled without handler -> count 0
        Model child2 = mock(Model.class);
        when(mockFilter.decide(child2)).thenReturn(FilterReply.NEUTRAL);
        when(child2.isUnhandled()).thenReturn(true);
        when(child2.isSkipped()).thenReturn(false);
        when(child2.getSubModels()).thenReturn(Collections.emptyList());
        // No handler registration for child2
        when(parent.getSubModels()).thenReturn(List.of(child1, child2));
        // WHEN
        int totalCount = processor.mainTraverse(parent, mockFilter);
        // THEN
        assertEquals(1, totalCount, "Only child1 contributes to the count (handled), child2 has no handler");
        verify(mockHandler).handle(mic, child1);
        verify(mockHandler).postHandle(mic, child1);
        verify(child1).markAsHandled();
        verifyNoMoreInteractions(mockHandler);
    }

    @Test
    void whenRecursiveMixedBranches_thenCountIsSum() {
        // Build the model hierarchy:
        // Root (handled) -> A (unhandled+handler) , B (unhandled+handler) -> C (unhandled+handler)
        // Root
        Model root = mock(Model.class);
        when(mockFilter.decide(root)).thenReturn(FilterReply.NEUTRAL);
        when(root.isUnhandled()).thenReturn(false);
        when(root.isSkipped()).thenReturn(false);
        // A
        Model a = mock(Model.class);
        when(mockFilter.decide(a)).thenReturn(FilterReply.NEUTRAL);
        when(a.isUnhandled()).thenReturn(true);
        when(a.isSkipped()).thenReturn(false);
        when(a.getSubModels()).thenReturn(Collections.emptyList());
        when(mockFactory.createHandler(eq(mic), eq(a))).thenReturn(mockHandler);
        processor.addHandler(a.getClass(), mockFactory);
        // B
        Model b = mock(Model.class);
        when(mockFilter.decide(b)).thenReturn(FilterReply.NEUTRAL);
        when(b.isUnhandled()).thenReturn(true);
        when(b.isSkipped()).thenReturn(false);
        // placeholder, will set later
        when(b.getSubModels()).thenReturn(List.of((Model) null));
        // C
        Model c = mock(Model.class);
        when(mockFilter.decide(c)).thenReturn(FilterReply.NEUTRAL);
        when(c.isUnhandled()).thenReturn(true);
        when(c.isSkipped()).thenReturn(false);
        when(c.getSubModels()).thenReturn(Collections.emptyList());
        when(mockFactory.createHandler(eq(mic), eq(c))).thenReturn(mockHandler);
        processor.addHandler(c.getClass(), mockFactory);
        // Connect B -> C
        when(b.getSubModels()).thenReturn(List.of(c));
        when(mockFactory.createHandler(eq(mic), eq(b))).thenReturn(mockHandler);
        processor.addHandler(b.getClass(), mockFactory);
        // Root children
        when(root.getSubModels()).thenReturn(List.of(a, b));
        // WHEN
        int count = processor.mainTraverse(root, mockFilter);
        // THEN
        assertEquals(3, count, "A(1) + B(1) + C(1) = 3 total handled models");
        // Verify each handler was called correctly
        InOrder inOrder = inOrder(mockHandler, a, b, c);
        inOrder.verify(mockHandler).handle(mic, a);
        inOrder.verify(a).markAsHandled();
        inOrder.verify(mockHandler).postHandle(mic, a);
        inOrder.verify(mockHandler).handle(mic, b);
        inOrder.verify(b).markAsHandled();
        inOrder.verify(mockHandler).postHandle(mic, b);
        inOrder.verify(mockHandler).handle(mic, c);
        inOrder.verify(c).markAsHandled();
        inOrder.verify(mockHandler).postHandle(mic, c);
    }

    @Test
    void whenHandlerThrowsModelHandlerException_thenErrorIsLoggedAndCountIsZero() {
        // GIVEN
        Model model = mock(Model.class);
        when(mockFilter.decide(model)).thenReturn(FilterReply.NEUTRAL);
        when(model.isUnhandled()).thenReturn(true);
        when(model.isSkipped()).thenReturn(false);
        when(model.getSubModels()).thenReturn(Collections.emptyList());
        ModelHandlerBase explodingHandler = mock(ModelHandlerBase.class);
        doThrow(new ModelHandlerException(new RuntimeException("boom"))).when(explodingHandler).handle(any(), any());
        when(mockFactory.createHandler(eq(mic), eq(model))).thenReturn(explodingHandler);
        processor.addHandler(model.getClass(), mockFactory);
        // WHEN
        int count = processor.mainTraverse(model, mockFilter);
        // THEN
        assertEquals(0, count, "If handling fails with ModelHandlerException the model is not counted");
        verify(explodingHandler).handle(mic, model);
        // postHandle should not be called because handle failed
        verify(explodingHandler, never()).postHandle(any(), any());
    }

    @Test
    void whenHandlerPostHandleThrowsModelHandlerException_thenCountIsOneAndExceptionIsLogged() {
        // GIVEN
        Model model = mock(Model.class);
        when(mockFilter.decide(model)).thenReturn(FilterReply.NEUTRAL);
        when(model.isUnhandled()).thenReturn(true);
        when(model.isSkipped()).thenReturn(false);
        when(model.getSubModels()).thenReturn(Collections.emptyList());
        ModelHandlerBase handler = mock(ModelHandlerBase.class);
        // handle succeeds
        doNothing().when(handler).handle(any(), any());
        // postHandle throws
        doThrow(new ModelHandlerException(new RuntimeException("postHandle boom"))).when(handler).postHandle(any(), any());
        when(mockFactory.createHandler(eq(mic), eq(model))).thenReturn(handler);
        processor.addHandler(model.getClass(), mockFactory);
        // WHEN
        int count = processor.mainTraverse(model, mockFilter);
        // THEN
        assertEquals(1, count, "Count should reflect successful handle even if postHandle fails");
        verify(handler).handle(mic, model);
        verify(handler).postHandle(mic, model);
    }

    @Test
    void whenHandlerHandleThrowsRuntimeException_thenExceptionPropagates() {
        // GIVEN
        Model model = mock(Model.class);
        when(mockFilter.decide(model)).thenReturn(FilterReply.NEUTRAL);
        when(model.isUnhandled()).thenReturn(true);
        when(model.isSkipped()).thenReturn(false);
        when(model.getSubModels()).thenReturn(Collections.emptyList());
        ModelHandlerBase handler = mock(ModelHandlerBase.class);
        doThrow(new RuntimeException("runtime")).when(handler).handle(any(), any());
        when(mockFactory.createHandler(eq(mic), eq(model))).thenReturn(handler);
        processor.addHandler(model.getClass(), mockFactory);
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> processor.mainTraverse(model, mockFilter), "RuntimeException from handler.handle should propagate");
        assertEquals("runtime", ex.getMessage());
    }

    @Test
    void whenHandlerPostHandleThrowsRuntimeException_thenExceptionPropagatesAfterCount() {
        // GIVEN
        Model model = mock(Model.class);
        when(mockFilter.decide(model)).thenReturn(FilterReply.NEUTRAL);
        when(model.isUnhandled()).thenReturn(true);
        when(model.isSkipped()).thenReturn(false);
        when(model.getSubModels()).thenReturn(Collections.emptyList());
        ModelHandlerBase handler = mock(ModelHandlerBase.class);
        // handle succeeds
        doNothing().when(handler).handle(any(), any());
        // postHandle throws runtime
        doThrow(new RuntimeException("postHandle runtime")).when(handler).postHandle(any(), any());
        when(mockFactory.createHandler(eq(mic), eq(model))).thenReturn(handler);
        processor.addHandler(model.getClass(), mockFactory);
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> processor.mainTraverse(model, mockFilter), "RuntimeException from postHandle should propagate");
        assertEquals("postHandle runtime", ex.getMessage());
    }

    @Test
    void whenModelIsUnhandledAndSkipped_thenHandlerInvokedButNoRecursion() {
        // GIVEN
        Model child = mock(Model.class);
        Model parent = mock(Model.class);
        when(mockFilter.decide(parent)).thenReturn(FilterReply.NEUTRAL);
        when(parent.isUnhandled()).thenReturn(true);
        when(parent.isSkipped()).thenReturn(true);
        when(parent.getSubModels()).thenReturn(List.of(child));
        when(mockFilter.decide(child)).thenReturn(FilterReply.NEUTRAL);
        // child properties irrelevant because recursion should be suppressed
        when(mockFactory.createHandler(eq(mic), eq(parent))).thenReturn(mockHandler);
        processor.addHandler(parent.getClass(), mockFactory);
        // WHEN
        int count = processor.mainTraverse(parent, mockFilter);
        // THEN
        assertEquals(1, count, "Handler should be invoked for the parent even though it is skipped; children are not visited");
        verify(mockHandler).handle(mic, parent);
        verify(mockHandler).postHandle(mic, parent);
        verify(parent).markAsHandled();
        verifyNoInteractions(child);
    }

    @Test
    void whenHandledModelNoHandlerInvocation_dueToAlreadyHandled() {
        // GIVEN
        Model model = mock(Model.class);
        when(mockFilter.decide(model)).thenReturn(FilterReply.NEUTRAL);
        // already handled
        when(model.isUnhandled()).thenReturn(false);
        when(model.isSkipped()).thenReturn(false);
        when(model.getSubModels()).thenReturn(Collections.emptyList());
        // Register a handler for this class, but it should not be used
        when(mockFactory.createHandler(eq(mic), eq(model))).thenReturn(mockHandler);
        processor.addHandler(model.getClass(), mockFactory);
        // WHEN
        int count = processor.mainTraverse(model, mockFilter);
        // THEN
        assertEquals(0, count, "Already handled model must not trigger handler creation even if one is registered");
        verifyNoInteractions(mockHandler);
    }

    @Test
    void whenChildDenyFilterPropagation_thenParentAggregatesNegativeResult() {
        // GIVEN – root
        Model root = mock(Model.class);
        when(mockFilter.decide(root)).thenReturn(FilterReply.NEUTRAL);
        when(root.isUnhandled()).thenReturn(false);
        when(root.isSkipped()).thenReturn(false);
        // ChildAllow: unhandled with handler
        Model childAllow = mock(Model.class);
        when(mockFilter.decide(childAllow)).thenReturn(FilterReply.NEUTRAL);
        when(childAllow.isUnhandled()).thenReturn(true);
        when(childAllow.isSkipped()).thenReturn(false);
        when(childAllow.getSubModels()).thenReturn(Collections.emptyList());
        when(mockFactory.createHandler(eq(mic), eq(childAllow))).thenReturn(mockHandler);
        processor.addHandler(childAllow.getClass(), mockFactory);
        // ChildDeny: filter returns DENY
        Model childDeny = mock(Model.class);
        when(mockFilter.decide(childDeny)).thenReturn(FilterReply.DENY);
        // The rest of childDeny's methods are irrelevant because traversal stops at filter decision
        when(root.getSubModels()).thenReturn(List.of(childAllow, childDeny));
        // WHEN
        int total = processor.mainTraverse(root, mockFilter);
        // THEN
        // childAllow contributes +1, childDeny contributes -1, root contributes 0 => total 0
        assertEquals(0, total, "Parent should sum child results: 1 (allow) + -1 (deny) = 0");
        verify(mockHandler).handle(mic, childAllow);
        verify(mockHandler).postHandle(mic, childAllow);
        verify(childAllow).markAsHandled();
    }

    @Test
    void whenMixedSkipAndUnhandledDeepRecursion_thenCorrectCount() {
        // Build hierarchy:
        // Root (handled, not skipped) -> A (unhandled, skipped, handler) , B (handled, not skipped) -> C (unhandled, handler)
        // Root
        Model root = mock(Model.class);
        when(mockFilter.decide(root)).thenReturn(FilterReply.NEUTRAL);
        when(root.isUnhandled()).thenReturn(false);
        when(root.isSkipped()).thenReturn(false);
        // A
        Model a = mock(Model.class);
        when(mockFilter.decide(a)).thenReturn(FilterReply.NEUTRAL);
        when(a.isUnhandled()).thenReturn(true);
        when(a.isSkipped()).thenReturn(true);
        when(a.getSubModels()).thenReturn(Collections.emptyList());
        when(mockFactory.createHandler(eq(mic), eq(a))).thenReturn(mockHandler);
        processor.addHandler(a.getClass(), mockFactory);
        // B
        Model b = mock(Model.class);
        when(mockFilter.decide(b)).thenReturn(FilterReply.NEUTRAL);
        // handled
        when(b.isUnhandled()).thenReturn(false);
        when(b.isSkipped()).thenReturn(false);
        // B's children
        Model c = mock(Model.class);
        when(mockFilter.decide(c)).thenReturn(FilterReply.NEUTRAL);
        when(c.isUnhandled()).thenReturn(true);
        when(c.isSkipped()).thenReturn(false);
        when(c.getSubModels()).thenReturn(Collections.emptyList());
        when(mockFactory.createHandler(eq(mic), eq(c))).thenReturn(mockHandler);
        processor.addHandler(c.getClass(), mockFactory);
        when(b.getSubModels()).thenReturn(List.of(c));
        when(root.getSubModels()).thenReturn(List.of(a, b));
        // WHEN
        int total = processor.mainTraverse(root, mockFilter);
        // THEN
        // A contributes 1 (handler invoked, no recursion), B contributes 0, C contributes 1 => total 2
        assertEquals(2, total, "Expected count 2 from A and C");
        // Verify handler calls
        InOrder inOrder = inOrder(mockHandler, a, c);
        inOrder.verify(mockHandler).handle(mic, a);
        inOrder.verify(a).markAsHandled();
        inOrder.verify(mockHandler).postHandle(mic, a);
        inOrder.verify(mockHandler).handle(mic, c);
        inOrder.verify(c).markAsHandled();
        inOrder.verify(mockHandler).postHandle(mic, c);
    }

    @Test
    void whenModelGetSubModelsReturnsNull_thenNullPointerException() {
        // GIVEN
        Model model = mock(Model.class);
        when(mockFilter.decide(model)).thenReturn(FilterReply.NEUTRAL);
        when(model.isUnhandled()).thenReturn(false);
        when(model.isSkipped()).thenReturn(false);
        // illegal per contract
        when(model.getSubModels()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> processor.mainTraverse(model, mockFilter), "Null sub‑model list should cause NullPointerException");
    }

    @Test
    void whenModelArgumentIsNull_thenNullPointerException() {
        // GIVEN
        when(mockFilter.decide(null)).thenThrow(new NullPointerException("model is null"));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> processor.mainTraverse(null, mockFilter), "Passing null model should result in NullPointerException");
    }

    @Test
    void whenModelFilterArgumentIsNull_thenNullPointerException() {
        // GIVEN
        Model model = mock(Model.class);
        // No need to stub filter; it's null
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> processor.mainTraverse(model, null), "Passing null filter should result in NullPointerException");
    }

    @Test
    void whenModelFilterThrowsRuntimeException_thenExceptionPropagates() {
        // GIVEN
        Model model = mock(Model.class);
        when(mockFilter.decide(model)).thenThrow(new IllegalStateException("filter failure"));
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> processor.mainTraverse(model, mockFilter), "RuntimeException from filter.decide should propagate");
        assertEquals("filter failure", ex.getMessage());
    }
}