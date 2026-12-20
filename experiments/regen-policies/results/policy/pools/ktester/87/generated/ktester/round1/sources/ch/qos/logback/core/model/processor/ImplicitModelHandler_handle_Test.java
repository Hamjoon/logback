import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ImplicitModelHandler;
// import ch.qos.logback.core.joran.action.ImplicitActionDataForBasicProperty;

@ExtendWith(MockitoExtension.class)
class ImplicitModelHandler_handle_Test {

    /**
     * shared mocks for all tests
     */
    @Mock
    static Context mockContext;

    @Mock
    static BeanDescriptionCache mockCache;

    /**
     * System under test – a *spy* so we can verify internal calls
     */
    ImplicitModelHandler handlerSpy;

    /**
     * fresh MIC for each test
     */
    ModelInterpretationContext mic;

    /* --------------------------------------------------------------------- *
     *  Helper bean classes used by the tests
     * --------------------------------------------------------------------- */
    class SimpleBean {

        private String name;

        public void setName(String name) {
            this.name = name;
        }
    }

    class BeanWithList {

        public void addItem(String s) {
        }
    }

    class ComplexParent {

        public void setChild(Object o) {
        }

        public void addChild(Object o) {
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // a real MIC (it creates its own BeanDescriptionCache internally)
        mic = new ModelInterpretationContext(mockContext);
        // spy on a real handler instance (real constructor logic is executed)
        ImplicitModelHandler realHandler = new ImplicitModelHandler(mockContext, mockCache);
//         handlerSpy = Mockito.spy(realHandler);
    }

    @AfterEach
    void teardownAfterEach() {
        // reset interactions – Mockito does this automatically per test,
        // but we clear the spy for safety
        clearInvocations(handlerSpy);
    }

    /**
     * Helper to read the private {@code inError} flag via reflection.
     */
    private static boolean getInErrorFlag(ImplicitModelHandler handler) {
        try {
            Field f = ImplicitModelHandler.class.getDeclaredField("inError");
            f.setAccessible(true);
            return f.getBoolean(handler);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Unable to access inError field", e);
        }
    }

    /**
     * Reads the private {@code implicitModelData} field via reflection.
     */
    private static Object getImplicitModelData(ImplicitModelHandler handler) {
        try {
            Field f = ImplicitModelHandler.class.getDeclaredField("implicitModelData");
            f.setAccessible(true);
            return f.get(handler);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Unable to access implicitModelData field", e);
        }
    }

    /**
     * When the object stack is empty the handler must set {@code inError}
     * and return immediately.
     */
//     @Test
//     void handle_whenObjectStackEmpty_setsInErrorAndReturns() {
//         // GIVEN – MIC with an empty object stack
//         ImplicitModel model = mock(ImplicitModel.class);
//         // WHEN
//         handlerSpy.handle(mic, model);
//         // THEN – the private field `inError` must be true
//         assertTrue(getInErrorFlag(handlerSpy), "inError should be true when stack is empty");
//         // also verify that no further processing (doBasicProperty / doComplex) happened
//         verify(handlerSpy, never()).doBasicProperty(any(), any(), any());
//         verify(handlerSpy, never()).doComplex(any(), any(), any());
//     }

    /**
     * When the aggregation type is NOT_FOUND the handler must warn, set
     * {@code inError} and ask the model to mark itself as skipped.
     */
//     @Test
//     void handle_whenAggregationNotFound_warnsAndMarksSkipped() {
//         // GIVEN – a parent bean on the stack and a model whose tag is unknown
//         Object dummyParent = new Object();
//         mic.pushObject(dummyParent);
//         ImplicitModel model = mock(ImplicitModel.class);
//         when(model.getTag()).thenReturn("unknownProperty");
//         // the model must be able to be marked as skipped
//         doNothing().when(model).markAsSkipped();
//         // mock PropertySetter to return NOT_FOUND
//         try (MockedConstruction<PropertySetter> ignored = mockConstruction(PropertySetter.class, (mock, ctx) -> when(mock.computeAggregationType(anyString())).thenReturn(AggregationType.NOT_FOUND))) {
//             // WHEN
//             handlerSpy.handle(mic, model);
//         }
//         // THEN – verify internal state and interactions
//         assertTrue(getInErrorFlag(handlerSpy), "inError should be true for NOT_FOUND");
//         verify(model, times(1)).markAsSkipped();
//         verify(handlerSpy, never()).doBasicProperty(any(), any(), any());
//         verify(handlerSpy, never()).doComplex(any(), any(), any());
//     }

    /**
     * When the aggregation type resolves to a basic property the handler must
     * create an {@link ImcplicitActionDataForBasicProperty} and delegate to
     * {@code doBasicProperty}.
     */
//     @Test
//     void handle_whenBasicProperty_delegatesToDoBasicProperty() {
//         // GIVEN – a simple bean with a setter for property "name"
//         SimpleBean parentBean = new SimpleBean();
//         mic.pushObject(parentBean);
//         ImplicitModel model = mock(ImplicitModel.class);
//         when(model.getTag()).thenReturn("name");
//         // stub out the real doBasicProperty – we only want to verify that it is called
//         doNothing().when(handlerSpy).doBasicProperty(any(), any(), any());
//         // mock PropertySetter to return AS_BASIC_PROPERTY
//         try (MockedConstruction<PropertySetter> ignored = mockConstruction(PropertySetter.class, (mock, ctx) -> when(mock.computeAggregationType(anyString())).thenReturn(AggregationType.AS_BASIC_PROPERTY))) {
//             // WHEN
//             handlerSpy.handle(mic, model);
//         }
//         // THEN – verify delegation
//         assertFalse(getInErrorFlag(handlerSpy), "inError should be false for a valid basic property");
//         verify(handlerSpy, times(1)).doBasicProperty(eq(mic), eq(model), any(ImplicitActionDataForBasicProperty.class));
//         verify(handlerSpy, never()).doComplex(any(), any(), any());
//         // also verify that implicitModelData is set correctly
//         Object data = getImplicitModelData(handlerSpy);
//         assertTrue(data instanceof ImplicitActionDataForBasicProperty, "implicitModelData should be ImplicitActionDataForBasicProperty");
//     }

    /**
     * AS_BASIC_PROPERTY_COLLECTION should follow the same path as
     * AS_BASIC_PROPERTY – create a basic‑property action data and delegate.
     */
//     @Test
//     void handle_whenBasicPropertyCollection_delegatesToDoBasicProperty() {
//         // GIVEN
//         BeanWithList parent = new BeanWithList();
//         mic.pushObject(parent);
//         ImplicitModel model = mock(ImplicitModel.class);
//         when(model.getTag()).thenReturn("item");
//         doNothing().when(handlerSpy).doBasicProperty(any(), any(), any());
//         try (MockedConstruction<PropertySetter> ignored = mockConstruction(PropertySetter.class, (mock, ctx) -> when(mock.computeAggregationType(anyString())).thenReturn(AggregationType.AS_BASIC_PROPERTY_COLLECTION))) {
//             // WHEN
//             handlerSpy.handle(mic, model);
//         }
//         // THEN
//         assertFalse(getInErrorFlag(handlerSpy));
//         verify(handlerSpy, times(1)).doBasicProperty(eq(mic), eq(model), any(ImplicitActionDataForBasicProperty.class));
//         verify(handlerSpy, never()).doComplex(any(), any(), any());
//         Object data = getImplicitModelData(handlerSpy);
//         assertTrue(data instanceof ImplicitActionDataForBasicProperty, "implicitModelData should be ImplicitActionDataForBasicProperty");
//     }

    /**
     * AS_COMPLEX_PROPERTY should create a complex‑property action data and
     * delegate to {@code doComplex}.
     */
//     @Test
//     void handle_whenComplexProperty_delegatesToDoComplex() {
//         // GIVEN
//         ComplexParent parent = new ComplexParent();
//         mic.pushObject(parent);
//         ImplicitModel model = mock(ImplicitModel.class);
//         when(model.getTag()).thenReturn("child");
//         doNothing().when(handlerSpy).doComplex(any(), any(), any());
//         try (MockedConstruction<PropertySetter> ignored = mockConstruction(PropertySetter.class, (mock, ctx) -> when(mock.computeAggregationType(anyString())).thenReturn(AggregationType.AS_COMPLEX_PROPERTY))) {
//             // WHEN
//             handlerSpy.handle(mic, model);
//         }
//         // THEN
//         assertFalse(getInErrorFlag(handlerSpy));
//         verify(handlerSpy, times(1)).doComplex(eq(mic), eq(model), any(ImplicitModelDataForComplexProperty.class));
//         verify(handlerSpy, never()).doBasicProperty(any(), any(), any());
//         Object data = getImplicitModelData(handlerSpy);
//         assertTrue(data instanceof ImplicitModelDataForComplexProperty, "implicitModelData should be ImplicitModelDataForComplexProperty");
//     }

    /**
     * AS_COMPLEX_PROPERTY_COLLECTION follows the same path as
     * AS_COMPLEX_PROPERTY.
     */
//     @Test
//     void handle_whenComplexPropertyCollection_delegatesToDoComplex() {
//         // GIVEN
//         ComplexParent parent = new ComplexParent();
//         mic.pushObject(parent);
//         ImplicitModel model = mock(ImplicitModel.class);
//         when(model.getTag()).thenReturn("child");
//         doNothing().when(handlerSpy).doComplex(any(), any(), any());
//         try (MockedConstruction<PropertySetter> ignored = mockConstruction(PropertySetter.class, (mock, ctx) -> when(mock.computeAggregationType(anyString())).thenReturn(AggregationType.AS_COMPLEX_PROPERTY_COLLECTION))) {
//             // WHEN
//             handlerSpy.handle(mic, model);
//         }
//         // THEN
//         assertFalse(getInErrorFlag(handlerSpy));
//         verify(handlerSpy, times(1)).doComplex(eq(mic), eq(model), any(ImplicitModelDataForComplexProperty.class));
//         verify(handlerSpy, never()).doBasicProperty(any(), any(), any());
//         Object data = getImplicitModelData(handlerSpy);
//         assertTrue(data instanceof ImplicitModelDataForComplexProperty, "implicitModelData should be ImplicitModelDataForComplexProperty");
//     }

    /**
     * An unexpected aggregation type (null) should trigger an error log and
     * no further processing.
     */
//     @Test
//     void handle_whenAggregationTypeIsNull_callsAddErrorAndStops() {
//         // GIVEN
//         Object parent = new Object();
//         mic.pushObject(parent);
//         ImplicitModel model = mock(ImplicitModel.class);
//         when(model.getTag()).thenReturn("anyTag");
//         // spy on the handler to capture addError call (protected in ModelHandlerBase)
//         doNothing().when(handlerSpy).addError(anyString());
//         // mock PropertySetter to return null
//         try (MockedConstruction<PropertySetter> ignored = mockConstruction(PropertySetter.class, (mock, ctx) -> when(mock.computeAggregationType(anyString())).thenReturn(null))) {
//             // WHEN / THEN
//             assertThrows(NullPointerException.class, () -> handlerSpy.handle(mic, model), "Switch on null aggregationType should throw NPE");
//         }
//         // verify that addError was invoked with the expected message fragment
//         verify(handlerSpy, times(1)).addError(contains("PropertySetter.computeAggregationType returned"));
//         verify(handlerSpy, never()).doBasicProperty(any(), any(), any());
//         verify(handlerSpy, never()).doComplex(any(), any(), any());
//     }

    /**
     * Constructing the handler with a {@code null} BeanDescriptionCache
     * must cause a {@link NullPointerException} when {@link PropertySetter}
     * is instantiated.
     */
//     @Test
//     void handle_whenBeanDescriptionCacheIsNull_throwsNPE() {
//         // GIVEN – handler with null cache
//         ImplicitModelHandler handlerWithNullCache = new ImplicitModelHandler(mockContext, null);
//         ImplicitModelHandler spy = Mockito.spy(handlerWithNullCache);
//         Object parent = new Object();
//         mic.pushObject(parent);
//         ImplicitModel model = mock(ImplicitModel.class);
//         when(model.getTag()).thenReturn("anyTag");
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> spy.handle(mic, model), "PropertySetter construction should NPE when cache is null");
//     }

    /**
     * If {@code peekObject()} returns {@code null}, {@link PropertySetter}
     * receives a {@code null} target bean and throws {@link NullPointerException}
     * during aggregation type computation.
     */
//     @Test
//     void handle_whenPeekObjectIsNull_throwsNPE() {
//         // GIVEN – push a null onto the stack
//         mic.pushObject(null);
//         ImplicitModel model = mock(ImplicitModel.class);
//         when(model.getTag()).thenReturn("anyTag");
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> handlerSpy.handle(mic, model), "PropertySetter.computeAggregationType should NPE when target bean is null");
//     }

    /**
     * A {@code null} tag from the model leads to an exception inside
     * {@link PropertySetter#computeAggregationType}.
     */
//     @Test
//     void handle_whenModelTagIsNull_throwsException() {
//         // GIVEN
//         Object parent = new Object();
//         mic.pushObject(parent);
//         ImplicitModel model = mock(ImplicitModel.class);
//         // null tag
//         when(model.getTag()).thenReturn(null);
//         // WHEN / THEN
//         assertThrows(RuntimeException.class, () -> handlerSpy.handle(mic, model), "Exception expected when tag is null");
//     }

    /**
     * If {@code doBasicProperty} throws a runtime exception, it must propagate
     * out of {@code handle}.
     */
//     @Test
//     void handle_whenDoBasicPropertyThrows_propagatesException() {
//         // GIVEN
//         SimpleBean parent = new SimpleBean();
//         mic.pushObject(parent);
//         ImplicitModel model = mock(ImplicitModel.class);
//         when(model.getTag()).thenReturn("name");
//         // force aggregation type to basic property
//         try (MockedConstruction<PropertySetter> ignored = mockConstruction(PropertySetter.class, (mock, ctx) -> when(mock.computeAggregationType(anyString())).thenReturn(AggregationType.AS_BASIC_PROPERTY))) {
//             // make doBasicProperty throw
//             doThrow(new RuntimeException("basic failure")).when(handlerSpy).doBasicProperty(any(), any(), any());
//             // WHEN / THEN
//             RuntimeException ex = assertThrows(RuntimeException.class, () -> handlerSpy.handle(mic, model), "Exception from doBasicProperty should propagate");
//             assertEquals("basic failure", ex.getMessage());
//         }
//     }

    /**
     * If {@code doComplex} throws a runtime exception, it must propagate
     * out of {@code handle}.
     */
//     @Test
//     void handle_whenDoComplexThrows_propagatesException() {
//         // GIVEN
//         ComplexParent parent = new ComplexParent();
//         mic.pushObject(parent);
//         ImplicitModel model = mock(ImplicitModel.class);
//         when(model.getTag()).thenReturn("child");
//         // force aggregation type to complex property
//         try (MockedConstruction<PropertySetter> ignored = mockConstruction(PropertySetter.class, (mock, ctx) -> when(mock.computeAggregationType(anyString())).thenReturn(AggregationType.AS_COMPLEX_PROPERTY))) {
//             // make doComplex throw
//             doThrow(new RuntimeException("complex failure")).when(handlerSpy).doComplex(any(), any(), any());
//             // WHEN / THEN
//             RuntimeException ex = assertThrows(RuntimeException.class, () -> handlerSpy.handle(mic, model), "Exception from doComplex should propagate");
//             assertEquals("complex failure", ex.getMessage());
//         }
//     }
}