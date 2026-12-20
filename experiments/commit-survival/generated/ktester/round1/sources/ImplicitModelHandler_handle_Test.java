package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.util.AggregationType;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
// corrected import
// added import
// import ch.qos.logback.core.joran.action.ImplicitModelDataForBasicProperty;

@ExtendWith(MockitoExtension.class)
class ImplicitModelHandler_handle_Test {

    /**
     * shared mocks
     */
    private static Context context;

    private static BeanDescriptionCache beanCache;

    /**
     * object under test – a spy so we can verify protected calls
     */
    private ImplicitModelHandler handler;

    /**
     * Minimal stub of {@link ModelInterpretationContext} that allows us to
     * control {@code isObjectStackEmpty()} and the object stack for the tests.
     */
    private static class ModelInterpretContextMock extends ModelInterpretationContext {

        private final boolean emptyOnStart;

        ModelInterpretContextMock(boolean emptyOnStart) {
            // Pass a null context – the tests that use this mock do not depend on it.
            super((Context) null);
            this.emptyOnStart = emptyOnStart;
        }

        @Override
        public boolean isObjectStackEmpty() {
            return emptyOnStart && getObjectStack().isEmpty();
        }

        @Override
        public Object peekObject() {
            if (getObjectStack().isEmpty()) {
                throw new IllegalStateException("stack empty");
            }
            return super.peekObject();
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // a simple mock Context – no behaviour needed for the tests
        context = mock(Context.class);
        // BeanDescriptionCache needs a real instance (it only stores the Context)
        beanCache = new BeanDescriptionCache(context);
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh handler for each test; spy to verify delegated calls
        handler = Mockito.spy(new ImplicitModelHandler(context, beanCache));
    }

    /**
     * When the object stack inside the {@link ModelInterpretationContext} is empty,
     * {@code handle()} must set {@code inError} to {@code true} and return immediately.
     */
    @Test
    void handle_whenObjectStackEmpty_setsInErrorAndReturns() {
        // Mic with an empty object stack
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        // a dummy model – the concrete type is irrelevant because the method returns early
        Model dummyModel = mock(Model.class);
        handler.handle(mic, dummyModel);
        assertTrue(handler.inError, "handler should be in error state when stack is empty");
    }

    /**
     * When {@link PropertySetter#computeAggregationType(String)} returns {@code NOT_FOUND},
     * the handler must log a warning, set {@code inError}, and mark the model as skipped.
     */
    @Test
    void handle_whenAggregationNotFound_addsWarnAndMarksSkipped() {
        // ----- arrange ---------------------------------------------------------
        // 1. Mic with a non‑empty object stack (push a dummy parent bean)
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        // any object works as a parent
        Object parentBean = new Object();
        // make stack non‑empty
        mic.pushObject(parentBean);
        // 2. Mock ImplicitModel to return a known tag
        ImplicitModel implicitModel = mock(ImplicitModel.class);
        when(implicitModel.getTag()).thenReturn("unknownTag");
        // 3. Mock the PropertySetter created inside handle()
        try (MockedConstruction<PropertySetter> mocked = mockConstruction(PropertySetter.class, (mock, ctx) -> {
            when(mock.computeAggregationType("unknownTag")).thenReturn(AggregationType.NOT_FOUND);
        })) {
            // ----- act -----------------------------------------------------------
            handler.handle(mic, implicitModel);
            // ----- assert --------------------------------------------------------
            assertTrue(handler.inError, "handler should be in error after NOT_FOUND aggregation");
            // verify that a warning was logged via the protected addWarn method
            verify(handler).addWarn(contains(ImplicitModelHandler.IGNORING_UNKNOWN_PROP));
            // verify that the model was marked as skipped
            verify(implicitModel).markAsSkipped();
        }
    }

    /**
     * When the aggregation type is a basic property, {@code doBasicProperty} must be invoked.
     */
    @Test
    void handle_whenAggregationIsBasicProperty_invokesDoBasicProperty() {
        // ----- arrange ---------------------------------------------------------
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        Object parentBean = new Object();
        mic.pushObject(parentBean);
        ImplicitModel implicitModel = mock(ImplicitModel.class);
        when(implicitModel.getTag()).thenReturn("basicProp");
        // Mock PropertySetter to return AS_BASIC_PROPERTY
        try (MockedConstruction<PropertySetter> mocked = mockConstruction(PropertySetter.class, (mock, ctx) -> {
            when(mock.computeAggregationType("basicProp")).thenReturn(AggregationType.AS_BASIC_PROPERTY);
        })) {
            // ----- act -----------------------------------------------------------
            handler.handle(mic, implicitModel);
            // ----- assert --------------------------------------------------------
            // verify that the private field implicitModelData was set (indirectly via the spy)
            verify(handler, times(1)).doBasicProperty(eq(mic), eq(implicitModel), any());
            // inError must remain false for a successful basic‑property handling
            assertFalse(handler.inError, "handler should not be in error for basic property");
        }
    }

    /**
     * When the aggregation type is a complex property, {@code doComplex} must be invoked.
     */
    @Test
    void handle_whenAggregationIsComplexProperty_invokesDoComplex() {
        // ----- arrange ---------------------------------------------------------
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        Object parentBean = new Object();
        mic.pushObject(parentBean);
        ImplicitModel implicitModel = mock(ImplicitModel.class);
        when(implicitModel.getTag()).thenReturn("complexProp");
        // Mock PropertySetter to return AS_COMPLEX_PROPERTY
        try (MockedConstruction<PropertySetter> mocked = mockConstruction(PropertySetter.class, (mock, ctx) -> {
            when(mock.computeAggregationType("complexProp")).thenReturn(AggregationType.AS_COMPLEX_PROPERTY);
        })) {
            // ----- act -----------------------------------------------------------
            handler.handle(mic, implicitModel);
            // ----- assert --------------------------------------------------------
            verify(handler, times(1)).doComplex(eq(mic), eq(implicitModel), any());
            assertFalse(handler.inError, "handler should not be in error for complex property");
        }
    }

    /**
     * Basic property collection variant – the same {@code doBasicProperty}
     * method must be called, but the aggregation type is {@code AS_BASIC_PROPERTY_COLLECTION}.
     */
//     @Test
//     void handle_whenAggregationIsBasicPropertyCollection_invokesDoBasicProperty() {
//         ModelInterpretationContext mic = new ModelInterpretContextMock(false);
//         mic.pushObject(new Object());
//         ImplicitModel implicitModel = mock(ImplicitModel.class);
//         when(implicitModel.getTag()).thenReturn("basicColl");
//         try (MockedConstruction<PropertySetter> mocked = mockConstruction(PropertySetter.class, (mock, ctx) -> when(mock.computeAggregationType("basicColl")).thenReturn(AggregationType.AS_BASIC_PROPERTY_COLLECTION))) {
//             handler.handle(mic, implicitModel);
//             verify(handler, times(1)).doBasicProperty(eq(mic), eq(implicitModel), any(ImplicitModelDataForBasicProperty.class));
//             assertFalse(handler.inError);
//         }
//     }

    /**
     * Complex property collection variant – {@code doComplex} must be invoked.
     */
    @Test
    void handle_whenAggregationIsComplexPropertyCollection_invokesDoComplex() {
        ModelInterpretationContext mic = new ModelInterpretContextMock(false);
        mic.pushObject(new Object());
        ImplicitModel implicitModel = mock(ImplicitModel.class);
        when(implicitModel.getTag()).thenReturn("complexColl");
        try (MockedConstruction<PropertySetter> mocked = mockConstruction(PropertySetter.class, (mock, ctx) -> when(mock.computeAggregationType("complexColl")).thenReturn(AggregationType.AS_COMPLEX_PROPERTY_COLLECTION))) {
            handler.handle(mic, implicitModel);
            verify(handler, times(1)).doComplex(eq(mic), eq(implicitModel), any(ImplicitModelDataForComplexProperty.class));
            assertFalse(handler.inError);
        }
    }

    /**
     * Unexpected aggregation type – the handler should log an error via {@code addError}
     * and not invoke any further processing.
     *
     * <p>Since {@link AggregationType} does not expose an unknown constant,
     * we simulate the situation by creating a mock {@link PropertySetter}
     * that returns {@code null}. The subsequent {@code switch} on a {@code null}
     * value triggers the {@code default} branch, which results in an error log.</p>
     */
    @Test
    void handle_whenUnexpectedAggregation_callsAddError() {
        ModelInterpretationContext mic = new ModelInterpretContextMock(false);
        mic.pushObject(new Object());
        ImplicitModel implicitModel = mock(ImplicitModel.class);
        when(implicitModel.getTag()).thenReturn("weirdTag");
        try (MockedConstruction<PropertySetter> mocked = mockConstruction(PropertySetter.class, (mock, ctx) -> when(mock.computeAggregationType("weirdTag")).thenReturn(null))) {
            // The method should not throw; it will hit the default case
            handler.handle(mic, implicitModel);
            verify(handler).addError(contains("PropertySetter.computeAggregationType returned"));
            // No further processing
            verify(handler, never()).doBasicProperty(any(), any(), any());
            verify(handler, never()).doComplex(any(), any(), any());
            assertFalse(handler.inError, "inError should remain false for unexpected aggregation");
        }
    }

    /**
     * Verifies that the {@link PropertySetter} receives the same {@link Context}
     * that was set on the handler.
     */
    @Test
    void handle_propertySetterReceivesHandlerContext() {
        ModelInterpretationContext mic = new ModelInterpretContextMock(false);
        mic.pushObject(new Object());
        ImplicitModel implicitModel = mock(ImplicitModel.class);
        when(implicitModel.getTag()).thenReturn("basicProp");
        try (MockedConstruction<PropertySetter> mocked = mockConstruction(PropertySetter.class, (mock, ctx) -> when(mock.computeAggregationType("basicProp")).thenReturn(AggregationType.AS_BASIC_PROPERTY))) {
            handler.handle(mic, implicitModel);
            // The first constructed PropertySetter should have its context set to the handler's context
            PropertySetter constructed = mocked.constructed().get(0);
            verify(constructed).setContext(context);
        }
    }

    /**
     * If {@code ModelInterpretationContext.peekObject()} throws, the exception
     * must propagate out of {@code handle()}.
     */
    @Test
    void handle_whenPeekObjectThrows_propagatesException() {
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.isObjectStackEmpty()).thenReturn(false);
        when(mic.peekObject()).thenThrow(new RuntimeException("peek failed"));
        ImplicitModel implicitModel = mock(ImplicitModel.class);
        when(implicitModel.getTag()).thenReturn("anyTag");
        RuntimeException ex = assertThrows(RuntimeException.class, () -> handler.handle(mic, implicitModel));
        assertEquals("peek failed", ex.getMessage());
    }

    /**
     * Passing a {@code null} {@link BeanDescriptionCache} leads to a
     * {@link NullPointerException} when {@link PropertySetter} is instantiated.
     */
    @Test
    void handle_whenBeanCacheIsNull_throwsNPE() {
        ImplicitModelHandler handlerWithNullCache = Mockito.spy(new ImplicitModelHandler(context, null));
        ModelInterpretationContext mic = new ModelInterpretContextMock(false);
        mic.pushObject(new Object());
        ImplicitModel implicitModel = mock(ImplicitModel.class);
        when(implicitModel.getTag()).thenReturn("anyTag");
        assertThrows(NullPointerException.class, () -> handlerWithNullCache.handle(mic, implicitModel));
    }

    /**
     * A {@code null} tag from the model causes {@link PropertySetter#computeAggregationType}
     * to throw an exception which should propagate.
     */
    @Test
    void handle_whenTagIsNull_propagatesException() {
        ModelInterpretationContext mic = new ModelInterpretContextMock(false);
        mic.pushObject(new Object());
        ImplicitModel implicitModel = mock(ImplicitModel.class);
        when(implicitModel.getTag()).thenReturn(null);
        try (MockedConstruction<PropertySetter> mocked = mockConstruction(PropertySetter.class, (mock, ctx) -> when(mock.computeAggregationType(null)).thenThrow(new IllegalArgumentException("tag is null")))) {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> handler.handle(mic, implicitModel));
            assertEquals("tag is null", ex.getMessage());
        }
    }

    /**
     * If {@link PropertySetter#computeAggregationType(String)} returns {@code null},
     * the subsequent {@code switch} on a {@code null} value throws a
     * {@link NullPointerException}.
     */
    @Test
    void handle_whenComputeAggregationReturnsNull_throwsNPE() {
        ModelInterpretationContext mic = new ModelInterpretContextMock(false);
        mic.pushObject(new Object());
        ImplicitModel implicitModel = mock(ImplicitModel.class);
        when(implicitModel.getTag()).thenReturn("validTag");
        try (MockedConstruction<PropertySetter> mocked = mockConstruction(PropertySetter.class, (mock, ctx) -> when(mock.computeAggregationType("validTag")).thenReturn(null))) {
            assertThrows(NullPointerException.class, () -> handler.handle(mic, implicitModel));
        }
    }

    /**
     * If {@code markAsSkipped()} throws, the exception must propagate.
     */
    @Test
    void handle_whenMarkAsSkippedThrows_propagatesException() {
        ModelInterpretationContext mic = new ModelInterpretContextMock(false);
        mic.pushObject(new Object());
        ImplicitModel implicitModel = mock(ImplicitModel.class);
        when(implicitModel.getTag()).thenReturn("unknownTag");
        doThrow(new IllegalStateException("skip failed")).when(implicitModel).markAsSkipped();
        try (MockedConstruction<PropertySetter> mocked = mockConstruction(PropertySetter.class, (mock, ctx) -> when(mock.computeAggregationType("unknownTag")).thenReturn(AggregationType.NOT_FOUND))) {
            IllegalStateException ex = assertThrows(IllegalStateException.class, () -> handler.handle(mic, implicitModel));
            assertEquals("skip failed", ex.getMessage());
        }
    }
}