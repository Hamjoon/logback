package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StatusListenerAction_buildCurrentModel_Test {

    @Mock
    SaxEventInterpretationContext interpretationContext;

    @Mock
    Attributes attributes;

    private StatusListenerAction action;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the class under test before each test
        action = new StatusListenerAction();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid interaction leakage
        reset(interpretationContext, attributes);
    }

    @Test
    @DisplayName("buildCurrentModel should create a StatusListenerModel with the class name from attributes")
    void shouldCreateModelWithClassName() {
        // given
        String expectedClassName = "com.example.MyStatusListener";
        when(attributes.getValue("class")).thenReturn(expectedClassName);
        // when
        Model model = action.buildCurrentModel(interpretationContext, "statusListener", attributes);
        // then
        assertTrue(model instanceof StatusListenerModel, "The returned model should be an instance of StatusListenerModel");
        StatusListenerModel statusListenerModel = (StatusListenerModel) model;
        assertEquals(expectedClassName, statusListenerModel.getClassName(), "The class name on the model must match the attribute value");
    }

    @Test
    @DisplayName("buildCurrentModel should handle missing class attribute gracefully")
    void shouldHandleMissingClassAttribute() {
        // given
        when(attributes.getValue("class")).thenReturn(null);
        // when
        Model model = action.buildCurrentModel(interpretationContext, "statusListener", attributes);
        // then
        assertTrue(model instanceof StatusListenerModel, "The returned model should still be a StatusListenerModel even if class attribute is missing");
        StatusListenerModel statusListenerModel = (StatusListenerModel) model;
        assertNull(statusListenerModel.getClassName(), "The class name should be null when the attribute is not present");
    }

    @Test
    @DisplayName("Null Attributes argument should result in NullPointerException")
    void shouldThrowNPEWhenAttributesIsNull() {
        assertThrows(NullPointerException.class, () -> action.buildCurrentModel(interpretationContext, "statusListener", null), "Calling buildCurrentModel with a null Attributes should throw NPE");
    }

    @Test
    @DisplayName("Null interpretationContext argument does not affect outcome")
    void shouldIgnoreNullInterpretationContext() {
        // given
        String expectedClassName = "com.example.MyListener";
        when(attributes.getValue("class")).thenReturn(expectedClassName);
        // when
        Model model = action.buildCurrentModel(null, "statusListener", attributes);
        // then
        assertTrue(model instanceof StatusListenerModel);
        assertEquals(expectedClassName, ((StatusListenerModel) model).getClassName());
    }

    @Test
    @DisplayName("Empty name parameter is ignored by the method")
    void shouldIgnoreEmptyNameParameter() {
        // given
        String expectedClassName = "com.example.MyListener";
        when(attributes.getValue("class")).thenReturn(expectedClassName);
        // when
        Model model = action.buildCurrentModel(interpretationContext, "", attributes);
        // then
        assertTrue(model instanceof StatusListenerModel);
        assertEquals(expectedClassName, ((StatusListenerModel) model).getClassName());
    }

    @Test
    @DisplayName("Class attribute present but empty string should be stored unchanged")
    void shouldPreserveEmptyClassAttribute() {
        // given
        when(attributes.getValue("class")).thenReturn("");
        // when
        Model model = action.buildCurrentModel(interpretationContext, "statusListener", attributes);
        // then
        assertTrue(model instanceof StatusListenerModel);
        assertEquals("", ((StatusListenerModel) model).getClassName(), "Empty string value must be preserved");
    }

    @Test
    @DisplayName("Class attribute containing only whitespace is preserved")
    void shouldPreserveWhitespaceClassAttribute() {
        // given
        String whitespace = "   \t\n";
        when(attributes.getValue("class")).thenReturn(whitespace);
        // when
        Model model = action.buildCurrentModel(interpretationContext, "statusListener", attributes);
        // then
        assertTrue(model instanceof StatusListenerModel);
        assertEquals(whitespace, ((StatusListenerModel) model).getClassName(), "Whitespace should be kept as‑is");
    }

    @Test
    @DisplayName("Class attribute with leading/trailing spaces is stored unchanged")
    void shouldPreserveSpacesInClassAttribute() {
        // given
        String spaced = "  com.example.MyListener  ";
        when(attributes.getValue("class")).thenReturn(spaced);
        // when
        Model model = action.buildCurrentModel(interpretationContext, "statusListener", attributes);
        // then
        assertTrue(model instanceof StatusListenerModel);
        assertEquals(spaced, ((StatusListenerModel) model).getClassName(), "Leading/trailing spaces must not be trimmed");
    }

    @Test
    @DisplayName("Attributes throwing RuntimeException should propagate the exception")
    void shouldPropagateRuntimeExceptionFromAttributes() {
        // given
        when(attributes.getValue("class")).thenThrow(new RuntimeException("boom"));
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> action.buildCurrentModel(interpretationContext, "statusListener", attributes));
        assertEquals("boom", ex.getMessage(), "Exception message must be propagated unchanged");
    }

    @Test
    @DisplayName("Unrelated attributes are ignored")
    void shouldIgnoreUnrelatedAttributes() {
        // given
        when(attributes.getValue("class")).thenReturn("com.example.MyListener");
        // stub an unrelated attribute just to prove it is not consulted
        when(attributes.getValue("unused")).thenReturn("value");
        // when
        Model model = action.buildCurrentModel(interpretationContext, "statusListener", attributes);
        // then
        assertTrue(model instanceof StatusListenerModel);
        assertEquals("com.example.MyListener", ((StatusListenerModel) model).getClassName(), "Only the 'class' attribute should affect the model");
    }

    @Test
    @DisplayName("Returned model type must be StatusListenerModel")
    void shouldReturnExactStatusListenerModelType() {
        // given
        when(attributes.getValue("class")).thenReturn("com.example.MyListener");
        // when
        Model model = action.buildCurrentModel(interpretationContext, "statusListener", attributes);
        // then
        assertEquals(StatusListenerModel.class, model.getClass(), "The concrete type returned must be StatusListenerModel");
    }

    @Test
    @DisplayName("Method must not modify internal fields of StatusListenerAction")
    void shouldLeaveActionFieldsUnchanged() {
        // given
        when(attributes.getValue("class")).thenReturn("com.example.MyListener");
        // capture initial state
        boolean beforeInError = action.inError;
        Boolean beforeEffectivelyAdded = action.effectivelyAdded;
        Object beforeStatusListener = action.statusListener;
        // when
        action.buildCurrentModel(interpretationContext, "statusListener", attributes);
        // then
        assertEquals(beforeInError, action.inError, "inError field must remain unchanged");
        assertEquals(beforeEffectivelyAdded, action.effectivelyAdded, "effectivelyAdded field must remain unchanged");
        assertEquals(beforeStatusListener, action.statusListener, "statusListener field must remain unchanged");
    }

    @Test
    @DisplayName("Attribute name lookup is case‑sensitive; 'Class' is ignored")
    void shouldTreatAttributeNameAsCaseSensitive() {
        // given
        // The method looks up the constant Action.CLASS_ATTRIBUTE which equals "class"
        // not present
        when(attributes.getValue("class")).thenReturn(null);
        // wrong case
        when(attributes.getValue("Class")).thenReturn("com.example.MyListener");
        // when
        Model model = action.buildCurrentModel(interpretationContext, "statusListener", attributes);
        // then
        assertTrue(model instanceof StatusListenerModel);
        assertNull(((StatusListenerModel) model).getClassName(), "Case‑sensitive lookup should result in null className");
    }
}
