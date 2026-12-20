package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImcplicitActionDataForBasicProperty;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import ch.qos.logback.core.util.AggregationType;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ImplicitModelHandler_doBasicProperty_Test {

    @Mock
    Context mockContext;

    @Mock
    PropertySetter mockParentBean;

    @Mock
    Model mockModel;

    // The objects that are created once for all tests
    static BeanDescriptionCache beanDescriptionCache;

    static ImplicitModelHandler handler;

    @BeforeAll
    static void setupBeforeAll(@Mock Context mockContext) {
        // BeanDescriptionCache is a concrete class; it needs a real Context instance.
        // Using the mocked Context is sufficient because the cache does not use it in our tests.
        beanDescriptionCache = new BeanDescriptionCache(mockContext);
        handler = new ImplicitModelHandler(mockContext, beanDescriptionCache);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Reset mocks before each test to avoid cross‑test interference.
        reset(mockParentBean, mockModel);
    }

    /**
     * Verify that when the aggregation type is {@code AS_BASIC_PROPERTY},
     * the {@code PropertySetter#setProperty} method is invoked with the
     * substituted body text.
     */
    @Test
    void doBasicProperty_asBasicProperty_callsSetProperty() {
        // Arrange
        ModelInterpretationContext mic = spy(new ModelInterpretationContext(mockContext));
        when(mockModel.getBodyText()).thenReturn("raw body");
        // stub substitution – we want to see the value that reaches the setter
        doReturn("substituted body").when(mic).subst("raw body");
        ImcplicitActionDataForBasicProperty actionData = new ImcplicitActionDataForBasicProperty(mockParentBean, AggregationType.AS_BASIC_PROPERTY, "myProperty");
        // Act
        handler.doBasicProperty(mic, mockModel, actionData);
        // Assert
        verify(mockParentBean, times(1)).setProperty("myProperty", "substituted body");
        verify(mockParentBean, never()).addBasicProperty(anyString(), anyString());
    }

    /**
     * Verify that when the aggregation type is {@code AS_BASIC_PROPERTY_COLLECTION},
     * the {@code PropertySetter#addBasicProperty} method is invoked with the
     * substituted body text.
     */
    @Test
    void doBasicProperty_asBasicPropertyCollection_callsAddBasicProperty() {
        // Arrange
        ModelInterpretationContext mic = spy(new ModelInterpretationContext(mockContext));
        when(mockModel.getBodyText()).thenReturn("another raw body");
        doReturn("another substituted body").when(mic).subst("another raw body");
        ImcplicitActionDataForBasicProperty actionData = new ImcplicitActionDataForBasicProperty(mockParentBean, AggregationType.AS_BASIC_PROPERTY_COLLECTION, "listProperty");
        // Act
        handler.doBasicProperty(mic, mockModel, actionData);
        // Assert
        verify(mockParentBean, times(1)).addBasicProperty("listProperty", "another substituted body");
        verify(mockParentBean, never()).setProperty(anyString(), anyString());
    }

    /**
     * Verify that an unexpected aggregation type results in an error being logged.
     * The {@code addError} method is defined in the superclass {@code ModelHandlerBase};
     * we spy on the handler to capture the call.
     */
    @Test
    void doBasicProperty_unexpectedAggregationType_logsError() {
        // Arrange
        ImplicitModelHandler spyHandler = spy(handler);
        ModelInterpretationContext mic = spy(new ModelInterpretationContext(mockContext));
        when(mockModel.getBodyText()).thenReturn("ignore me");
        doReturn("ignore me").when(mic).subst(anyString());
        ImcplicitActionDataForBasicProperty actionData = new ImcplicitActionDataForBasicProperty(mockParentBean, // an aggregation type not handled by the switch
        AggregationType.NOT_FOUND, "unused");
        // Act
        spyHandler.doBasicProperty(mic, mockModel, actionData);
        // Assert
        verify(spyHandler, times(1)).addError("Unexpected aggregationType " + AggregationType.NOT_FOUND);
        // No interaction with the PropertySetter should happen
        verifyNoInteractions(mockParentBean);
    }

    @Test
    void doBasicProperty_nullBodyText_forwardsNullToSetProperty() {
        ModelInterpretationContext mic = spy(new ModelInterpretationContext(mockContext));
        when(mockModel.getBodyText()).thenReturn(null);
        doReturn(null).when(mic).subst(null);
        ImcplicitActionDataForBasicProperty actionData = new ImcplicitActionDataForBasicProperty(mockParentBean, AggregationType.AS_BASIC_PROPERTY, "level");
        handler.doBasicProperty(mic, mockModel, actionData);
        verify(mockParentBean).setProperty("level", null);
    }

    @Test
    void doBasicProperty_emptyBodyText_forwardsEmptyString() {
        ModelInterpretationContext mic = spy(new ModelInterpretationContext(mockContext));
        when(mockModel.getBodyText()).thenReturn("");
        doReturn("").when(mic).subst("");
        ImcplicitActionDataForBasicProperty actionData = new ImcplicitActionDataForBasicProperty(mockParentBean, AggregationType.AS_BASIC_PROPERTY_COLLECTION, "appender-ref");
        handler.doBasicProperty(mic, mockModel, actionData);
        verify(mockParentBean).addBasicProperty("appender-ref", "");
    }

    @Test
    void doBasicProperty_nullSubstitutionResult_forwardsNull() {
        ModelInterpretationContext mic = spy(new ModelInterpretationContext(mockContext));
        when(mockModel.getBodyText()).thenReturn("raw");
        doReturn(null).when(mic).subst("raw");
        ImcplicitActionDataForBasicProperty actionData = new ImcplicitActionDataForBasicProperty(mockParentBean, AggregationType.AS_BASIC_PROPERTY, "level");
        handler.doBasicProperty(mic, mockModel, actionData);
        verify(mockParentBean).setProperty("level", null);
    }

    @Test
    void doBasicProperty_nullPropertyName_isPassedToSetProperty() {
        ModelInterpretationContext mic = spy(new ModelInterpretationContext(mockContext));
        when(mockModel.getBodyText()).thenReturn("value");
        doReturn("value").when(mic).subst("value");
        ImcplicitActionDataForBasicProperty actionData = new ImcplicitActionDataForBasicProperty(mockParentBean, AggregationType.AS_BASIC_PROPERTY, // property name is null
        null);
        handler.doBasicProperty(mic, mockModel, actionData);
        verify(mockParentBean).setProperty(null, "value");
    }

    @Test
    void doBasicProperty_nullParentBean_throwsNPE() {
        ModelInterpretationContext mic = spy(new ModelInterpretationContext(mockContext));
        when(mockModel.getBodyText()).thenReturn("value");
        doReturn("value").when(mic).subst("value");
        ImcplicitActionDataForBasicProperty actionData = new ImcplicitActionDataForBasicProperty(// parent bean is null
        null, AggregationType.AS_BASIC_PROPERTY_COLLECTION, "appender-ref");
        assertThrows(NullPointerException.class, () -> handler.doBasicProperty(mic, mockModel, actionData));
    }

    @Test
    void doBasicProperty_parentBeanThrowsException_propagates() {
        ModelInterpretationContext mic = spy(new ModelInterpretationContext(mockContext));
        when(mockModel.getBodyText()).thenReturn("bad");
        doReturn("bad").when(mic).subst("bad");
        // Configure the mock to throw when setProperty is called
        doThrow(new IllegalArgumentException("illegal")).when(mockParentBean).setProperty(eq("level"), anyString());
        ImcplicitActionDataForBasicProperty actionData = new ImcplicitActionDataForBasicProperty(mockParentBean, AggregationType.AS_BASIC_PROPERTY, "level");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> handler.doBasicProperty(mic, mockModel, actionData));
        assertEquals("illegal", ex.getMessage());
    }

    @Test
    void doBasicProperty_nullInterpretationContext_throwsNPE() {
        when(mockModel.getBodyText()).thenReturn("any");
        ImcplicitActionDataForBasicProperty actionData = new ImcplicitActionDataForBasicProperty(mockParentBean, AggregationType.AS_BASIC_PROPERTY, "level");
        assertThrows(NullPointerException.class, () -> handler.doBasicProperty(null, mockModel, actionData));
    }

    @Test
    void doBasicProperty_nullModel_throwsNPE() {
        ModelInterpretationContext mic = spy(new ModelInterpretationContext(mockContext));
        ImcplicitActionDataForBasicProperty actionData = new ImcplicitActionDataForBasicProperty(mockParentBean, AggregationType.AS_BASIC_PROPERTY_COLLECTION, "appender-ref");
        assertThrows(NullPointerException.class, () -> handler.doBasicProperty(mic, null, actionData));
    }

    @Test
    void doBasicProperty_nullActionData_throwsNPE() {
        ModelInterpretationContext mic = spy(new ModelInterpretationContext(mockContext));
        when(mockModel.getBodyText()).thenReturn("raw");
        doReturn("substituted").when(mic).subst("raw");
        assertThrows(NullPointerException.class, () -> handler.doBasicProperty(mic, mockModel, null));
    }

    @Test
    void doBasicProperty_nullAggregationType_throwsNPE() {
        ModelInterpretationContext mic = spy(new ModelInterpretationContext(mockContext));
        when(mockModel.getBodyText()).thenReturn("raw");
        doReturn("substituted").when(mic).subst("raw");
        ImcplicitActionDataForBasicProperty actionData = new ImcplicitActionDataForBasicProperty(mockParentBean, // aggregation type is null
        null, "foo");
        assertThrows(NullPointerException.class, () -> handler.doBasicProperty(mic, mockModel, actionData));
    }

    @Test
    void doBasicProperty_substitutionThrowsException_propagates() {
        ModelInterpretationContext mic = spy(new ModelInterpretationContext(mockContext));
        when(mockModel.getBodyText()).thenReturn("bad");
        doThrow(new IllegalArgumentException("bad substitution")).when(mic).subst("bad");
        ImcplicitActionDataForBasicProperty actionData = new ImcplicitActionDataForBasicProperty(mockParentBean, AggregationType.AS_BASIC_PROPERTY, "level");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> handler.doBasicProperty(mic, mockModel, actionData));
        assertEquals("bad substitution", ex.getMessage());
    }

    @Test
    void doBasicProperty_modelGetBodyTextThrowsException_propagates() {
        ModelInterpretationContext mic = spy(new ModelInterpretationContext(mockContext));
        // model.getBodyText() throws
        when(mockModel.getBodyText()).thenThrow(new IllegalStateException("body not available"));
        // The substitution method should never be called, but we stub it just in case.
        doReturn("any").when(mic).subst(anyString());
        ImcplicitActionDataForBasicProperty actionData = new ImcplicitActionDataForBasicProperty(mockParentBean, AggregationType.AS_BASIC_PROPERTY_COLLECTION, "appender-ref");
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> handler.doBasicProperty(mic, mockModel, actionData));
        assertEquals("body not available", ex.getMessage());
    }
}