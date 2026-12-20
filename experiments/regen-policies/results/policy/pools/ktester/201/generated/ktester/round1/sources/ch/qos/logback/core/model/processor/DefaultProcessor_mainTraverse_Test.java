package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.*;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;

@ExtendWith(MockitoExtension.class)
class DefaultProcessor_mainTraverse_Test {

    // System under test
    private DefaultProcessor processor;

    // Common collaborators
    @Mock
    private Context mockContext;

    @Mock
    private ModelFilter mockFilter;

    @BeforeEach
    void setupBeforeEach() {
        // Use a real ModelInterpretationContext – it does not talk to external resources
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        processor = new DefaultProcessor(mockContext, mic);
    }

    /**
     * When the supplied {@link ModelFilter} returns {@link FilterReply#DENY},
     * {@code mainTraverse} must return {@link DefaultProcessor#DENIED}.
     */
    @Test
    void whenFilterDenies_thenReturnsDenied() {
        // arrange
        Model mockModel = mock(Model.class);
        when(mockFilter.decide(mockModel)).thenReturn(FilterReply.DENY);
        // act
        int result = processor.mainTraverse(mockModel, mockFilter);
        // assert
        assertEquals(DefaultProcessor.DENIED, result, "mainTraverse should return DENIED when filter replies DENY");
        // verify that no further interaction with the model occurs
        verifyNoMoreInteractions(mockModel);
    }

    /**
     * Verify that an unhandled model gets a handler created, its {@code handle}
     * and {@code postHandle} methods are invoked exactly once and that the
     * traversal count reflects handled models only.
     */
//     @Test
//     void whenModelIsUnhandled_andHandlerExists_thenHandledAndCounted() throws ModelHandlerException {
//         // arrange
//         Model mockModel = mock(Model.class);
//         ModelHandlerBase mockHandler = mock(ModelHandlerBase.class);
//         // Model contract
//         when(mockModel.isUnhandled()).thenReturn(true);
//         when(mockModel.isSkipped()).thenReturn(false);
//         when(mockModel.getSubModels()).thenReturn(Collections.emptyList());
//         when(mockModel.getTag()).thenReturn("test-tag");
//         // Filter allows processing
//         when(mockFilter.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
//         // Register a factory that returns our mock handler for the concrete class of the mock
//         processor.addHandler(mockModel.getClass(), new ModelHandlerFactoryMethod() {
// 
//             @Override
//             public ModelHandlerBase create(ModelInterpretationContext mic) {
//                 return mockHandler;
//             }
//         });
//         // act
//         int count = processor.mainTraverse(mockModel, mockFilter);
//         // assert
//         assertEquals(1, count, "One handled model should be counted");
//         // verify handler lifecycle
//         InOrder inOrder = inOrder(mockHandler);
//         inOrder.verify(mockHandler).handle(any(ModelInterpretationContext.class), eq(mockModel));
//         inOrder.verify(mockHandler).postHandle(any(ModelInterpretationContext.class), eq(mockModel));
//         // verify model state changes
//         verify(mockModel).markAsHandled();
//     }

    /**
     * Verify recursive traversal: a parent model with two child models,
     * all unhandled and with a registered handler, should result in a count
     * equal to the total number of handled models.
     */
//     @Test
//     void whenModelHasSubModels_thenRecursivelyCountsHandledModels() throws ModelHandlerException {
//         // arrange parent
//         Model parent = mock(Model.class);
//         when(parent.isUnhandled()).thenReturn(true);
//         when(parent.isSkipped()).thenReturn(false);
//         when(parent.getTag()).thenReturn("parent");
//         // arrange children
//         Model child1 = mock(Model.class);
//         Model child2 = mock(Model.class);
//         when(child1.isUnhandled()).thenReturn(true);
//         when(child1.isSkipped()).thenReturn(false);
//         when(child1.getTag()).thenReturn("child1");
//         when(child2.isUnhandled()).thenReturn(true);
//         when(child2.isSkipped()).thenReturn(false);
//         when(child2.getTag()).thenReturn("child2");
//         List<Model> children = new ArrayList<>();
//         children.add(child1);
//         children.add(child2);
//         when(parent.getSubModels()).thenReturn(children);
//         when(child1.getSubModels()).thenReturn(Collections.emptyList());
//         when(child2.getSubModels()).thenReturn(Collections.emptyList());
//         // filter always neutral
//         when(mockFilter.decide(any(Model.class))).thenReturn(FilterReply.NEUTRAL);
//         // shared mock handler for all models
//         ModelHandlerBase mockHandler = mock(ModelHandlerBase.class);
//         processor.addHandler(Model.class, new ModelHandlerFactoryMethod() {
// 
//             @Override
//             public ModelHandlerBase create(ModelInterpretationContext mic) {
//                 return mockHandler;
//             }
//         });
//         // act
//         int count = processor.mainTraverse(parent, mockFilter);
//         // assert
//         assertEquals(3, count, "Parent + two children should be handled, total count = 3");
//         // each model should have been handled and postHandled exactly once
//         verify(mockHandler, times(3)).handle(any(ModelInterpretationContext.class), any(Model.class));
//         verify(mockHandler, times(3)).postHandle(any(ModelInterpretationContext.class), any(Model.class));
//         // each model should have been marked as handled
//         verify(parent).markAsHandled();
//         verify(child1).markAsHandled();
//         verify(child2).markAsHandled();
//     }

    /**
     * Ensure that when a model is marked as {@code skipped}, its sub‑models are
     * still traversed but the skipped model itself does not contribute to the
     * count.
     */
//     @Test
//     void whenModelIsSkipped_thenOnlySubModelsAreCounted() throws ModelHandlerException {
//         // arrange skipped parent
//         Model parent = mock(Model.class);
//         // unhandled but will be skipped
//         when(parent.isUnhandled()).thenReturn(true);
//         when(parent.isSkipped()).thenReturn(true);
//         when(parent.getTag()).thenReturn("skipped-parent");
//         // child that will be handled
//         Model child = mock(Model.class);
//         when(child.isUnhandled()).thenReturn(true);
//         when(child.isSkipped()).thenReturn(false);
//         when(child.getTag()).thenReturn("child");
//         when(child.getSubModels()).thenReturn(Collections.emptyList());
//         // replace parent's sub‑model list with the child
//         when(parent.getSubModels()).thenReturn(Collections.singletonList(child));
//         // filter neutral
//         when(mockFilter.decide(any(Model.class))).thenReturn(FilterReply.NEUTRAL);
//         // handler
//         ModelHandlerBase mockHandler = mock(ModelHandlerBase.class);
//         processor.addHandler(Model.class, new ModelHandlerFactoryMethod() {
// 
//             @Override
//             public ModelHandlerBase create(ModelInterpretationContext mic) {
//                 return mockHandler;
//             }
//         });
//         // act
//         int count = processor.mainTraverse(parent, mockFilter);
//         // assert
//         assertEquals(1, count, "Skipped parent should not be counted, only child is counted");
//         // verify handler invoked only for child
//         verify(mockHandler, times(1)).handle(any(ModelInterpretationContext.class), eq(child));
//         verify(mockHandler, times(1)).postHandle(any(ModelInterpretationContext.class), eq(child));
//         verify(child).markAsHandled();
//         // parent is skipped, never marked
//         verify(parent, never()).markAsHandled();
//     }

    /**
     * Unhandled model but no handler is registered → count stays 0.
     */
    @Test
    void whenUnhandledModelWithoutHandler_thenCountZero() {
        Model mockModel = mock(Model.class);
        when(mockModel.isUnhandled()).thenReturn(true);
        when(mockModel.isSkipped()).thenReturn(false);
        when(mockModel.getSubModels()).thenReturn(Collections.emptyList());
        when(mockFilter.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        // No handler registration for this model class
        int count = processor.mainTraverse(mockModel, mockFilter);
        assertEquals(0, count, "Model without a handler must not be counted");
        verify(mockModel, never()).markAsHandled();
    }

    /**
     * Handler.handle throws ModelHandlerException → exception is caught,
     * error is logged and count remains 0.
     */
//     @Test
//     void whenHandlerThrowsModelHandlerException_thenCountZeroAndErrorLogged() throws ModelHandlerException {
//         Model mockModel = mock(Model.class);
//         ModelHandlerBase mockHandler = mock(ModelHandlerBase.class);
//         when(mockModel.isUnhandled()).thenReturn(true);
//         when(mockModel.isSkipped()).thenReturn(false);
//         when(mockModel.getSubModels()).thenReturn(Collections.emptyList());
//         when(mockModel.getTag()).thenReturn("faulty-model");
//         when(mockFilter.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
//         doThrow(new ModelHandlerException(new RuntimeException("handle failure"))).when(mockHandler).handle(any(), eq(mockModel));
//         processor.addHandler(mockModel.getClass(), new ModelHandlerFactoryMethod() {
// 
//             @Override
//             public ModelHandlerBase create(ModelInterpretationContext mic) {
//                 return mockHandler;
//             }
//         });
//         int count = processor.mainTraverse(mockModel, mockFilter);
//         assertEquals(0, count, "When handle throws, count should stay 0");
//         // verify that postHandle is never called
//         verify(mockHandler, never()).postHandle(any(), any());
//     }

    /**
     * postHandle throws ModelHandlerException → exception is caught,
     * count already incremented (1) is returned.
     */
//     @Test
//     void whenPostHandleThrowsModelHandlerException_thenCountIncludesHandledModel() throws ModelHandlerException {
//         Model mockModel = mock(Model.class);
//         ModelHandlerBase mockHandler = mock(ModelHandlerBase.class);
//         when(mockModel.isUnhandled()).thenReturn(true);
//         when(mockModel.isSkipped()).thenReturn(false);
//         when(mockModel.getSubModels()).thenReturn(Collections.emptyList());
//         when(mockModel.getTag()).thenReturn("post-fault");
//         when(mockFilter.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
//         // handle succeeds, postHandle fails
//         doNothing().when(mockHandler).handle(any(), eq(mockModel));
//         doThrow(new ModelHandlerException(new RuntimeException("postHandle failure"))).when(mockHandler).postHandle(any(), eq(mockModel));
//         processor.addHandler(mockModel.getClass(), new ModelHandlerFactoryMethod() {
// 
//             @Override
//             public ModelHandlerBase create(ModelInterpretationContext mic) {
//                 return mockHandler;
//             }
//         });
//         int count = processor.mainTraverse(mockModel, mockFilter);
//         assertEquals(1, count, "Count should be 1 even if postHandle fails");
//         verify(mockModel).markAsHandled();
//     }

    /**
     * Filter returns ACCEPT – processing proceeds like NEUTRAL.
     */
//     @Test
//     void whenFilterAccepts_thenHandledAndPostHandled() throws ModelHandlerException {
//         Model mockModel = mock(Model.class);
//         ModelHandlerBase mockHandler = mock(ModelHandlerBase.class);
//         when(mockModel.isUnhandled()).thenReturn(true);
//         when(mockModel.isSkipped()).thenReturn(false);
//         when(mockModel.getSubModels()).thenReturn(Collections.emptyList());
//         when(mockModel.getTag()).thenReturn("accept-model");
//         when(mockFilter.decide(mockModel)).thenReturn(FilterReply.ACCEPT);
//         processor.addHandler(mockModel.getClass(), new ModelHandlerFactoryMethod() {
// 
//             @Override
//             public ModelHandlerBase create(ModelInterpretationContext mic) {
//                 return mockHandler;
//             }
//         });
//         int count = processor.mainTraverse(mockModel, mockFilter);
//         assertEquals(1, count, "ACCEPT should behave like NEUTRAL and count the model");
//         verify(mockHandler).handle(any(ModelInterpretationContext.class), eq(mockModel));
//         verify(mockHandler).postHandle(any(ModelInterpretationContext.class), eq(mockModel));
//         verify(mockModel).markAsHandled();
//     }

    /**
     * Mixed filter decisions in a hierarchy.
     * Root (handled) → children C1 (DENY) and C2 (already handled).
     * Expected result is {@link DefaultProcessor#DENIED} for the denied branch,
     * which is added to the root count, yielding -1.
     */
//     @Test
//     void whenMixedFilterDecisions_thenAggregateAccordingToImplementation() {
//         // Root model – already handled (isUnhandled = false)
//         Model root = mock(Model.class);
//         when(root.isUnhandled()).thenReturn(false);
//         when(root.isSkipped()).thenReturn(false);
//         when(root.getTag()).thenReturn("root");
//         // Child C1 – will be denied
//         Model c1 = mock(Model.class);
//         when(c1.isUnhandled()).thenReturn(true);
//         when(c1.isSkipped()).thenReturn(false);
//         when(c1.getTag()).thenReturn("c1");
//         when(c1.getSubModels()).thenReturn(Collections.emptyList());
//         // Child C2 – already handled
//         Model c2 = mock(Model.class);
//         when(c2.isUnhandled()).thenReturn(false);
//         when(c2.isSkipped()).thenReturn(false);
//         when(c2.getTag()).thenReturn("c2");
//         when(c2.getSubModels()).thenReturn(Collections.emptyList());
//         when(root.getSubModels()).thenReturn(Arrays.asList(c1, c2));
//         // Filter logic: DENY for tag "c1", otherwise NEUTRAL
//         when(mockFilter.decide(argThat(m -> "c1".equals(m.getTag())))).thenReturn(FilterReply.DENY);
//         when(mockFilter.decide(argThat(m -> !"c1".equals(m.getTag())))).thenReturn(FilterReply.NEUTRAL);
//         // Register a handler for C1 (though it will never be used because of DENY)
//         ModelHandlerBase handler = mock(ModelHandlerBase.class);
//         processor.addHandler(c1.getClass(), new ModelHandlerFactoryMethod() {
// 
//             @Override
//             public ModelHandlerBase create(ModelInterpretationContext mic) {
//                 return handler;
//             }
//         });
//         int result = processor.mainTraverse(root, mockFilter);
//         // According to the current implementation, the DENY branch contributes -1,
//         // so the final result should be -1.
//         assertEquals(-1, result, "Mixed decisions should propagate DENY as -1, yielding a total of -1");
//     }

    /**
     * When the filter itself throws a RuntimeException, it propagates out of
     * {@code mainTraverse}.
     */
    @Test
    void whenFilterThrowsRuntimeException_thenPropagates() {
        Model mockModel = mock(Model.class);
        when(mockFilter.decide(mockModel)).thenThrow(new RuntimeException("filter failure"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> processor.mainTraverse(mockModel, mockFilter));
        assertEquals("filter failure", ex.getMessage());
    }

    /**
     * If {@code Model#getSubModels()} returns {@code null}, a
     * {@link NullPointerException} is thrown by the for‑each loop.
     */
    @Test
    void whenGetSubModelsReturnsNull_thenNullPointerException() {
        Model mockModel = mock(Model.class);
        when(mockModel.isUnhandled()).thenReturn(false);
        when(mockModel.isSkipped()).thenReturn(false);
        when(mockModel.getSubModels()).thenReturn(null);
        when(mockFilter.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        assertThrows(NullPointerException.class, () -> processor.mainTraverse(mockModel, mockFilter));
    }

    /**
     * If {@code Model#getTag()} throws while logging an error caused by a
     * handler failure, the original {@link RuntimeException} propagates.
     */
//     @Test
//     void whenGetTagThrowsDuringErrorLogging_thenRuntimeExceptionPropagates() throws ModelHandlerException {
//         Model mockModel = mock(Model.class);
//         ModelHandlerBase mockHandler = mock(ModelHandlerBase.class);
//         when(mockModel.isUnhandled()).thenReturn(true);
//         when(mockModel.isSkipped()).thenReturn(false);
//         when(mockModel.getSubModels()).thenReturn(Collections.emptyList());
//         // getTag throws
//         when(mockModel.getTag()).thenThrow(new RuntimeException("tag failure"));
//         when(mockFilter.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
//         // handler.handle throws ModelHandlerException
//         doThrow(new ModelHandlerException(new RuntimeException("handler failure"))).when(mockHandler).handle(any(), eq(mockModel));
//         processor.addHandler(mockModel.getClass(), new ModelHandlerFactoryMethod() {
// 
//             @Override
//             public ModelHandlerBase create(ModelInterpretationContext mic) {
//                 return mockHandler;
//             }
//         });
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> processor.mainTraverse(mockModel, mockFilter));
//         assertEquals("tag failure", ex.getMessage(), "Exception from getTag should propagate");
//     }
}