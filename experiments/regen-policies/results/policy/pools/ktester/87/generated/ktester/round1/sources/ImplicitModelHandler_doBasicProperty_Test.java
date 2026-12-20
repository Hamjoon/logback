package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImcplicitActionDataForBasicProperty;
import ch.qos.logback.core.joran.spi.NoAutoStartUtil;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.util.AggregationType;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ImplicitModelHandler_doBasicProperty_Test {

    /**
     * collaborators **
     */
    @Mock
    Context // mocked Context – used only as a placeholder
    mockContext;

    @Mock
    ModelInterpretationContext // will be stubbed for substitution
    mic;

    @Mock
    Model // provides body text
    model;

    @Mock
    PropertySetter // verifies setProperty / addBasicProperty calls
    parentBean;

    /**
     * objects under test **
     */
    BeanDescriptionCache beanCache;

    TestableImplicitModelHandler handler;

    /**
     * helper subclass to capture error messages **
     */
    static class TestableImplicitModelHandler extends ImplicitModelHandler {

        String lastError;

        TestableImplicitModelHandler(Context ctx, BeanDescriptionCache cache) {
            super(ctx, cache);
        }

        @Override
        public void addError(String msg) {
            this.lastError = msg;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Real BeanDescriptionCache (it only stores a reference to the context)
        beanCache = new BeanDescriptionCache(mockContext);
        handler = new TestableImplicitModelHandler(mockContext, beanCache);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference
        reset(mockContext, mic, model, parentBean);
    }

    @Test
    void doBasicProperty_setsBasicProperty() {
        // GIVEN
        when(mic.subst("raw body")).thenReturn("substituted body");
        when(model.getBodyText()).thenReturn("raw body");
        ImcplicitActionDataForBasicProperty actionData = new ImcplicitActionDataForBasicProperty(parentBean, AggregationType.AS_BASIC_PROPERTY, "myProp");
        // WHEN
        handler.doBasicProperty(mic, model, actionData);
        // THEN
        verify(parentBean, times(1)).setProperty("myProp", "substituted body");
        verify(parentBean, never()).addBasicProperty(anyString(), anyString());
        assertNull(handler.lastError, "No error should be recorded for a valid aggregation type");
    }

    @Test
    void doBasicProperty_addsToBasicPropertyCollection() {
        // GIVEN
        when(mic.subst("list item")).thenReturn("list item");
        when(model.getBodyText()).thenReturn("list item");
        ImcplicitActionDataForBasicProperty actionData = new ImcplicitActionDataForBasicProperty(parentBean, AggregationType.AS_BASIC_PROPERTY_COLLECTION, "myList");
        // WHEN
        handler.doBasicProperty(mic, model, actionData);
        // THEN
        verify(parentBean, times(1)).addBasicProperty("myList", "list item");
        verify(parentBean, never()).setProperty(anyString(), anyString());
        assertNull(handler.lastError, "No error should be recorded for a valid aggregation type");
    }

    @Test
    void doBasicProperty_unexpectedAggregationType_logsError() {
        // GIVEN – use an aggregation type that is not handled by the switch
        when(mic.subst("ignored")).thenReturn("ignored");
        when(model.getBodyText()).thenReturn("ignored");
        ImcplicitActionDataForBasicProperty actionData = new ImcplicitActionDataForBasicProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "someProp");
        // WHEN
        handler.doBasicProperty(mic, model, actionData);
        // THEN
        assertNotNull(handler.lastError, "An error message must be recorded for unexpected aggregation type");
        assertTrue(handler.lastError.contains("Unexpected aggregationType"), "Error message should mention Unexpected aggregationType");
        // No interaction with the parent bean should happen
        verifyNoInteractions(parentBean);
    }

    @Test
    void doBasicProperty_nullBodyText_propagatesNull() {
        // GIVEN
        when(mic.subst(null)).thenReturn(null);
        when(model.getBodyText()).thenReturn(null);
        ImcplicitActionDataForBasicProperty actionData = new ImcplicitActionDataForBasicProperty(parentBean, AggregationType.AS_BASIC_PROPERTY, "propNullBody");
        // WHEN
        handler.doBasicProperty(mic, model, actionData);
        // THEN
        verify(parentBean, times(1)).setProperty("propNullBody", null);
        verify(parentBean, never()).addBasicProperty(anyString(), anyString());
        assertNull(handler.lastError);
    }

    @Test
    void doBasicProperty_emptyBodyText_addsEmptyString() {
        // GIVEN
        when(mic.subst("")).thenReturn("");
        when(model.getBodyText()).thenReturn("");
        ImcplicitActionDataForBasicProperty actionData = new ImcplicitActionDataForBasicProperty(parentBean, AggregationType.AS_BASIC_PROPERTY_COLLECTION, "emptyList");
        // WHEN
        handler.doBasicProperty(mic, model, actionData);
        // THEN
        verify(parentBean, times(1)).addBasicProperty("emptyList", "");
        verify(parentBean, never()).setProperty(anyString(), anyString());
        assertNull(handler.lastError);
    }

    @Test
    void doBasicProperty_nullParentBean_throwsNPE() {
        // GIVEN
        when(mic.subst("value")).thenReturn("value");
        when(model.getBodyText()).thenReturn("value");
        ImcplicitActionDataForBasicProperty actionData = new ImcplicitActionDataForBasicProperty(null, AggregationType.AS_BASIC_PROPERTY, "anyProp");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> handler.doBasicProperty(mic, model, actionData), "Calling setProperty on a null parentBean should throw NPE");
    }

    @Test
    void doBasicProperty_nullPropertyName_throwsExceptionFromParentBean() {
        // GIVEN
        when(mic.subst("val")).thenReturn("val");
        when(model.getBodyText()).thenReturn("val");
        // Configure the mock to throw when a null property name is supplied
        doThrow(new IllegalArgumentException("propertyName is null")).when(parentBean).addBasicProperty(isNull(), anyString());
        ImcplicitActionDataForBasicProperty actionData = new ImcplicitActionDataForBasicProperty(parentBean, AggregationType.AS_BASIC_PROPERTY_COLLECTION, null);
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> handler.doBasicProperty(mic, model, actionData));
        assertTrue(ex.getMessage().contains("propertyName"));
    }

    @Test
    void doBasicProperty_ensureAddBasicPropertyNotCalledForBasicProperty() {
        // GIVEN
        when(mic.subst("txt")).thenReturn("txt");
        when(model.getBodyText()).thenReturn("txt");
        ImcplicitActionDataForBasicProperty actionData = new ImcplicitActionDataForBasicProperty(parentBean, AggregationType.AS_BASIC_PROPERTY, "prop");
        // WHEN
        handler.doBasicProperty(mic, model, actionData);
        // THEN
        verify(parentBean, times(1)).setProperty("prop", "txt");
        verify(parentBean, never()).addBasicProperty(anyString(), anyString());
        assertNull(handler.lastError);
    }

    @Test
    void doBasicProperty_ensureSetPropertyNotCalledForCollection() {
        // GIVEN
        when(mic.subst("val")).thenReturn("val");
        when(model.getBodyText()).thenReturn("val");
        ImcplicitActionDataForBasicProperty actionData = new ImcplicitActionDataForBasicProperty(parentBean, AggregationType.AS_BASIC_PROPERTY_COLLECTION, "listProp");
        // WHEN
        handler.doBasicProperty(mic, model, actionData);
        // THEN
        verify(parentBean, times(1)).addBasicProperty("listProp", "val");
        verify(parentBean, never()).setProperty(anyString(), anyString());
        assertNull(handler.lastError);
    }

    @Test
    void doBasicProperty_nullInterpretationContext_throwsNPE() {
        // GIVEN
        when(model.getBodyText()).thenReturn("any");
        ImcplicitActionDataForBasicProperty actionData = new ImcplicitActionDataForBasicProperty(parentBean, AggregationType.AS_BASIC_PROPERTY, "prop");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> handler.doBasicProperty(null, model, actionData), "Calling subst on a null interpretationContext should throw NPE");
    }

    @Test
    void doBasicProperty_nullModel_throwsNPE() {
        // GIVEN
        when(mic.subst("any")).thenReturn("any");
        ImcplicitActionDataForBasicProperty actionData = new ImcplicitActionDataForBasicProperty(parentBean, AggregationType.AS_BASIC_PROPERTY, "prop");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> handler.doBasicProperty(mic, null, actionData), "Calling getBodyText on a null model should throw NPE");
    }

    @Test
    void doBasicProperty_substitutionThrowsException_propagates() {
        // GIVEN
        when(mic.subst(anyString())).thenThrow(new IllegalArgumentException("subst failed"));
        when(model.getBodyText()).thenReturn("anyBody");
        ImcplicitActionDataForBasicProperty actionData = new ImcplicitActionDataForBasicProperty(parentBean, AggregationType.AS_BASIC_PROPERTY, "prop");
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> handler.doBasicProperty(mic, model, actionData));
        assertTrue(ex.getMessage().contains("subst failed"));
        verifyNoInteractions(parentBean);
    }

    @Test
    void doBasicProperty_modelGetBodyTextThrowsException_propagates() {
        // GIVEN
        when(mic.subst(anyString())).thenReturn("any");
        when(model.getBodyText()).thenThrow(new IllegalStateException("body unavailable"));
        ImcplicitActionDataForBasicProperty actionData = new ImcplicitActionDataForBasicProperty(parentBean, AggregationType.AS_BASIC_PROPERTY_COLLECTION, "list");
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> handler.doBasicProperty(mic, model, actionData));
        assertTrue(ex.getMessage().contains("body unavailable"));
        verifyNoInteractions(parentBean);
    }

    @Test
    void doBasicProperty_nullActionData_throwsNPE() {
        // GIVEN
        when(mic.subst("x")).thenReturn("x");
        when(model.getBodyText()).thenReturn("x");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> handler.doBasicProperty(mic, model, null), "Accessing fields of a null actionData should throw NPE");
    }

    @Test
    void doBasicProperty_nullAggregationType_throwsNPE() {
        // GIVEN
        when(mic.subst("y")).thenReturn("y");
        when(model.getBodyText()).thenReturn("y");
        ImcplicitActionDataForBasicProperty actionData = new ImcplicitActionDataForBasicProperty(parentBean, null, "prop");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> handler.doBasicProperty(mic, model, actionData), "Switch on a null aggregationType should throw NPE");
    }

    @Test
    void doBasicProperty_parentBeanSetPropertyThrowsException_propagates() {
        // GIVEN
        when(mic.subst("val")).thenReturn("val");
        when(model.getBodyText()).thenReturn("val");
        doThrow(new IllegalArgumentException("invalid value")).when(parentBean).setProperty(anyString(), anyString());
        ImcplicitActionDataForBasicProperty actionData = new ImcplicitActionDataForBasicProperty(parentBean, AggregationType.AS_BASIC_PROPERTY, "prop");
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> handler.doBasicProperty(mic, model, actionData));
        assertTrue(ex.getMessage().contains("invalid value"));
        // The handler must not swallow the exception nor add an error message
        assertNull(handler.lastError);
    }

    @Test
    void doBasicProperty_parentBeanAddBasicPropertyThrowsException_propagates() {
        // GIVEN
        when(mic.subst("val2")).thenReturn("val2");
        when(model.getBodyText()).thenReturn("val2");
        doThrow(new IllegalStateException("cannot add")).when(parentBean).addBasicProperty(anyString(), anyString());
        ImcplicitActionDataForBasicProperty actionData = new ImcplicitActionDataForBasicProperty(parentBean, AggregationType.AS_BASIC_PROPERTY_COLLECTION, "listProp");
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> handler.doBasicProperty(mic, model, actionData));
        assertTrue(ex.getMessage().contains("cannot add"));
        assertNull(handler.lastError);
    }
}
