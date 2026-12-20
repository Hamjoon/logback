package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImcplicitActionDataForBasicProperty;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.AggregationType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ImplicitModelHandler#doBasicProperty(ModelInterpretationContext, Model, ImcplicitActionDataForBasicProperty)}.
 */
@ExtendWith(MockitoExtension.class)
class ImplicitModelHandler_doBasicProperty_Test {

    @Mock
    Context mockContext;

    BeanDescriptionCache beanDescriptionCache;

    TestableImplicitModelHandler handler;

    // -----------------------------------------------------------------------
    /**
     * Sub‑class that makes {@code addError} visible for the tests.
     */
    private static class TestableImplicitModelHandler extends ImplicitModelHandler {

        String capturedError;

        TestableImplicitModelHandler(Context context, BeanDescriptionCache cache) {
            super(context, cache);
        }

        @Override
        public void addError(String msg) {
            // made public to match ContextAware contract
            this.capturedError = msg;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // BeanDescriptionCache is cheap to create; it only needs a Context.
        beanDescriptionCache = new BeanDescriptionCache(mockContext);
        handler = new TestableImplicitModelHandler(mockContext, beanDescriptionCache);
    }

    // -----------------------------------------------------------------------
    @Test
    void doBasicProperty_whenAggregationIsBasicProperty_callsSetProperty() {
        // ----- arrange -------------------------------------------------------
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.subst(anyString())).thenReturn("finalValue");
        Model model = mock(Model.class);
        when(model.getBodyText()).thenReturn("raw body");
        PropertySetter parentBean = mock(PropertySetter.class);
        ImcplicitActionDataForBasicProperty actionData =
                new ImcplicitActionDataForBasicProperty(parentBean,
                        AggregationType.AS_BASIC_PROPERTY,
                        "myProp");
        // ----- act -----------------------------------------------------------
        handler.doBasicProperty(mic, model, actionData);
        // ----- assert --------------------------------------------------------
        verify(parentBean).setProperty("myProp", "finalValue");
        verify(parentBean, never()).addBasicProperty(anyString(), anyString());
        assertNull(handler.capturedError, "No error should be recorded");
    }

    // -----------------------------------------------------------------------
    @Test
    void doBasicProperty_whenAggregationIsBasicPropertyCollection_callsAddBasicProperty() {
        // ----- arrange -------------------------------------------------------
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.subst(anyString())).thenReturn("finalValue");
        Model model = mock(Model.class);
        when(model.getBodyText()).thenReturn("raw body");
        PropertySetter parentBean = mock(PropertySetter.class);
        ImcplicitActionDataForBasicProperty actionData =
                new ImcplicitActionDataForBasicProperty(parentBean,
                        AggregationType.AS_BASIC_PROPERTY_COLLECTION,
                        "myList");
        // ----- act -----------------------------------------------------------
        handler.doBasicProperty(mic, model, actionData);
        // ----- assert --------------------------------------------------------
        verify(parentBean).addBasicProperty("myList", "finalValue");
        verify(parentBean, never()).setProperty(anyString(), anyString());
        assertNull(handler.capturedError, "No error should be recorded");
    }

    // -----------------------------------------------------------------------
    @Test
    void doBasicProperty_whenAggregationIsUnexpected_recordsError() {
        // ----- arrange -------------------------------------------------------
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.subst(anyString())).thenReturn("finalValue");
        Model model = mock(Model.class);
        when(model.getBodyText()).thenReturn("raw body");
        PropertySetter parentBean = mock(PropertySetter.class);
        // Use NOT_FOUND as a stand‑in for an unexpected type
        ImcplicitActionDataForBasicProperty actionData =
                new ImcplicitActionDataForBasicProperty(parentBean,
                        AggregationType.NOT_FOUND,
                        "ignored");
        // ----- act -----------------------------------------------------------
        handler.doBasicProperty(mic, model, actionData);
        // ----- assert --------------------------------------------------------
        assertNotNull(handler.capturedError, "An error message must be recorded");
        assertTrue(handler.capturedError.contains("Unexpected aggregationType"),
                "Error message should mention unexpected aggregation type");
        verifyNoInteractions(parentBean);
    }

    // -----------------------------------------------------------------------
    @Test
    void doBasicProperty_whenSubstitutedValueIsEmpty_callsSetPropertyWithEmptyString() {
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.subst(anyString())).thenReturn("");
        Model model = mock(Model.class);
        when(model.getBodyText()).thenReturn("rawEmpty");
        PropertySetter parentBean = mock(PropertySetter.class);
        ImcplicitActionDataForBasicProperty actionData =
                new ImcplicitActionDataForBasicProperty(parentBean,
                        AggregationType.AS_BASIC_PROPERTY,
                        "propEmpty");
        handler.doBasicProperty(mic, model, actionData);
        verify(parentBean).setProperty("propEmpty", "");
        assertNull(handler.capturedError);
    }

    // -----------------------------------------------------------------------
    @Test
    void doBasicProperty_whenSubstitutedValueIsNull_callsAddBasicPropertyWithNull() {
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.subst(anyString())).thenReturn(null);
        Model model = mock(Model.class);
        when(model.getBodyText()).thenReturn("rawNull");
        PropertySetter parentBean = mock(PropertySetter.class);
        ImcplicitActionDataForBasicProperty actionData =
                new ImcplicitActionDataForBasicProperty(parentBean,
                        AggregationType.AS_BASIC_PROPERTY_COLLECTION,
                        "propNull");
        handler.doBasicProperty(mic, model, actionData);
        verify(parentBean).addBasicProperty("propNull", null);
        assertNull(handler.capturedError);
    }

    // -----------------------------------------------------------------------
    @Test
    void doBasicProperty_whenPropertyNameIsNull_callsSetPropertyWithNullName() {
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.subst(anyString())).thenReturn("someValue");
        Model model = mock(Model.class);
        when(model.getBodyText()).thenReturn("rawValue");
        PropertySetter parentBean = mock(PropertySetter.class);
        ImcplicitActionDataForBasicProperty actionData =
                new ImcplicitActionDataForBasicProperty(parentBean,
                        AggregationType.AS_BASIC_PROPERTY,
                        null);
        handler.doBasicProperty(mic, model, actionData);
        verify(parentBean).setProperty(null, "someValue");
        assertNull(handler.capturedError);
    }

    // -----------------------------------------------------------------------
    @Test
    void doBasicProperty_whenParentBeanThrowsRuntimeException_propagatesException() {
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.subst(anyString())).thenReturn("value");
        Model model = mock(Model.class);
        when(model.getBodyText()).thenReturn("raw");
        PropertySetter parentBean = mock(PropertySetter.class);
        doThrow(new RuntimeException("setter failure"))
                .when(parentBean).setProperty(eq("propFail"), anyString());
        ImcplicitActionDataForBasicProperty actionData =
                new ImcplicitActionDataForBasicProperty(parentBean,
                        AggregationType.AS_BASIC_PROPERTY,
                        "propFail");
        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> handler.doBasicProperty(mic, model, actionData));
        assertEquals("setter failure", thrown.getMessage());
        assertNull(handler.capturedError, "addError should not be called on exception");
    }

    // -----------------------------------------------------------------------
    @Test
    void doBasicProperty_whenInterpretationContextIsNull_throwsNPE() {
        ModelInterpretationContext mic = null;
        Model model = mock(Model.class);
        when(model.getBodyText()).thenReturn("any");
        PropertySetter parentBean = mock(PropertySetter.class);
        ImcplicitActionDataForBasicProperty actionData =
                new ImcplicitActionDataForBasicProperty(parentBean,
                        AggregationType.AS_BASIC_PROPERTY,
                        "prop");
        assertThrows(NullPointerException.class,
                () -> handler.doBasicProperty(mic, model, actionData));
    }

    // -----------------------------------------------------------------------
    @Test
    void doBasicProperty_whenModelIsNull_throwsNPE() {
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.subst(anyString())).thenReturn("value");
        Model model = null;
        PropertySetter parentBean = mock(PropertySetter.class);
        ImcplicitActionDataForBasicProperty actionData =
                new ImcplicitActionDataForBasicProperty(parentBean,
                        AggregationType.AS_BASIC_PROPERTY,
                        "prop");
        assertThrows(NullPointerException.class,
                () -> handler.doBasicProperty(mic, model, actionData));
    }

    // -----------------------------------------------------------------------
    @Test
    void doBasicProperty_whenActionDataIsNull_throwsNPE() {
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.subst(anyString())).thenReturn("value");
        Model model = mock(Model.class);
        when(model.getBodyText()).thenReturn("any");
        ImcplicitActionDataForBasicProperty actionData = null;
        assertThrows(NullPointerException.class,
                () -> handler.doBasicProperty(mic, model, actionData));
    }

    // -----------------------------------------------------------------------
    @Test
    void doBasicProperty_whenSubstThrowsException_propagatesException() {
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.subst(anyString())).thenThrow(new IllegalArgumentException("subst failed"));
        Model model = mock(Model.class);
        when(model.getBodyText()).thenReturn("rawValue");
        PropertySetter parentBean = mock(PropertySetter.class);
        ImcplicitActionDataForBasicProperty actionData =
                new ImcplicitActionDataForBasicProperty(parentBean,
                        AggregationType.AS_BASIC_PROPERTY,
                        "prop");
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> handler.doBasicProperty(mic, model, actionData));
        assertEquals("subst failed", thrown.getMessage());
        assertNull(handler.capturedError);
    }

    // -----------------------------------------------------------------------
    @Test
    void doBasicProperty_whenModelGetBodyTextThrowsException_propagatesException() {
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.subst(anyString())).thenReturn("value");
        Model model = mock(Model.class);
        when(model.getBodyText()).thenThrow(new RuntimeException("body fetch failed"));
        PropertySetter parentBean = mock(PropertySetter.class);
        ImcplicitActionDataForBasicProperty actionData =
                new ImcplicitActionDataForBasicProperty(parentBean,
                        AggregationType.AS_BASIC_PROPERTY,
                        "prop");
        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> handler.doBasicProperty(mic, model, actionData));
        assertEquals("body fetch failed", thrown.getMessage());
        assertNull(handler.capturedError);
    }

    // -----------------------------------------------------------------------
    @Test
    void doBasicProperty_whenParentBeanIsNullAndAggregationBasicProperty_throwsNPE() {
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.subst(anyString())).thenReturn("value");
        Model model = mock(Model.class);
        when(model.getBodyText()).thenReturn("raw");
        PropertySetter parentBean = null;
        ImcplicitActionDataForBasicProperty actionData =
                new ImcplicitActionDataForBasicProperty(parentBean,
                        AggregationType.AS_BASIC_PROPERTY,
                        "prop");
        assertThrows(NullPointerException.class,
                () -> handler.doBasicProperty(mic, model, actionData));
    }

    // -----------------------------------------------------------------------
    @Test
    void doBasicProperty_whenParentBeanIsNullAndAggregationCollection_throwsNPE() {
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.subst(anyString())).thenReturn("value");
        Model model = mock(Model.class);
        when(model.getBodyText()).thenReturn("raw");
        PropertySetter parentBean = null;
        ImcplicitActionDataForBasicProperty actionData =
                new ImcplicitActionDataForBasicProperty(parentBean,
                        AggregationType.AS_BASIC_PROPERTY_COLLECTION,
                        "prop");
        assertThrows(NullPointerException.class,
                () -> handler.doBasicProperty(mic, model, actionData));
    }

    // -----------------------------------------------------------------------
    @Test
    void doBasicProperty_whenAggregationTypeIsNull_throwsNPE() {
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.subst(anyString())).thenReturn("value");
        Model model = mock(Model.class);
        when(model.getBodyText()).thenReturn("raw");
        PropertySetter parentBean = mock(PropertySetter.class);
        // Construct actionData with a temporary valid aggregation type
        ImcplicitActionDataForBasicProperty actionData =
                new ImcplicitActionDataForBasicProperty(parentBean,
                        AggregationType.AS_BASIC_PROPERTY,
                        "prop");
        // Overwrite the aggregationType field to null using reflection
        try {
            java.lang.reflect.Field aggField =
                    ImcplicitActionDataForBasicProperty.class.getDeclaredField("aggregationType");
            aggField.setAccessible(true);
            aggField.set(actionData, null);
        } catch (Exception e) {
            fail("Failed to set null aggregationType via reflection", e);
        }
        assertThrows(NullPointerException.class,
                () -> handler.doBasicProperty(mic, model, actionData));
    }
}