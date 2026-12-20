package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class EventEvaluatorAction_buildCurrentModel_Test {

    // -----------------------------------------------------------------------
    private EventEvaluatorAction action;

    @Mock
    private SaxEventInterpretationContext mockInterpretationContext;

    @Mock
    private Attributes mockAttributes;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test.
        action = new EventEvaluatorAction();
        // The mock objects are injected by the @Mock annotation (handled by
        // MockitoExtension), but we can still define default behaviour here
        // if required for multiple tests.
        // Example defaults (can be overridden in individual tests):
        when(mockAttributes.getValue("class")).thenReturn("com.example.MyEvaluator");
        when(mockAttributes.getValue("name")).thenReturn("myEvaluator");
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        // MockitoExtension already resets @Mock fields, but an explicit reset
        // makes the intent clear.
        reset(mockAttributes, mockInterpretationContext);
    }

    // -----------------------------------------------------------------------
    @Test
    void buildCurrentModel_returnsEventEvaluatorModelWithCorrectProperties() {
        // GIVEN
        // (Attributes behaviour already defined in @BeforeEach)
        // WHEN
        Model model = action.buildCurrentModel(mockInterpretationContext, "ignoredName", mockAttributes);
        // THEN
        assertNotNull(model, "The returned model should not be null");
        assertTrue(model instanceof EventEvaluatorModel, "The returned model should be an instance of EventEvaluatorModel");
        EventEvaluatorModel evaluatorModel = (EventEvaluatorModel) model;
        assertEquals("com.example.MyEvaluator", evaluatorModel.getClassName(), "Class name should be taken from the 'class' attribute");
        assertEquals("myEvaluator", evaluatorModel.getName(), "Name should be taken from the 'name' attribute");
    }

    @Test
    void buildCurrentModel_handlesMissingAttributesGracefully() {
        // GIVEN
        // Simulate missing attributes (null values)
        when(mockAttributes.getValue("class")).thenReturn(null);
        when(mockAttributes.getValue("name")).thenReturn(null);
        // WHEN
        Model model = action.buildCurrentModel(mockInterpretationContext, "ignoredName", mockAttributes);
        // THEN
        assertNotNull(model);
        assertTrue(model instanceof EventEvaluatorModel);
        EventEvaluatorModel evaluatorModel = (EventEvaluatorModel) model;
        assertNull(evaluatorModel.getClassName(), "When the 'class' attribute is missing, className should be null");
        assertNull(evaluatorModel.getName(), "When the 'name' attribute is missing, name should be null");
    }

    @Test
    void buildCurrentModel_missingClassAttribute() {
        // GIVEN – class attribute missing, name present
        when(mockAttributes.getValue("class")).thenReturn(null);
        when(mockAttributes.getValue("name")).thenReturn("onlyName");
        // WHEN
        Model model = action.buildCurrentModel(mockInterpretationContext, "irrelevant", mockAttributes);
        // THEN
        assertNotNull(model);
        assertTrue(model instanceof EventEvaluatorModel);
        EventEvaluatorModel evaluatorModel = (EventEvaluatorModel) model;
        assertNull(evaluatorModel.getClassName(), "Missing CLASS_ATTRIBUTE should result in a null className");
        assertEquals("onlyName", evaluatorModel.getName(), "Name attribute should be set correctly when present");
    }

    @Test
    void buildCurrentModel_missingNameAttribute() {
        // GIVEN – name attribute missing, class present
        when(mockAttributes.getValue("class")).thenReturn("com.example.AnotherEvaluator");
        when(mockAttributes.getValue("name")).thenReturn(null);
        // WHEN
        Model model = action.buildCurrentModel(mockInterpretationContext, "unused", mockAttributes);
        // THEN
        assertNotNull(model);
        assertTrue(model instanceof EventEvaluatorModel);
        EventEvaluatorModel evaluatorModel = (EventEvaluatorModel) model;
        assertEquals("com.example.AnotherEvaluator", evaluatorModel.getClassName(), "Class attribute should be set correctly when present");
        assertNull(evaluatorModel.getName(), "Missing NAME_ATTRIBUTE should result in a null name");
    }

    @Test
    void buildCurrentModel_nullAttributesThrowsNPE() {
        // GIVEN – attributes reference is null
        Attributes nullAttributes = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> action.buildCurrentModel(mockInterpretationContext, "any", nullAttributes), "Passing a null Attributes reference should throw NullPointerException");
    }

    @Test
    void buildCurrentModel_ignoresInterpretationContextAndName() {
        // GIVEN – both context and element name are null, attributes are valid
        when(mockAttributes.getValue("class")).thenReturn("cls");
        when(mockAttributes.getValue("name")).thenReturn("nm");
        // WHEN
        Model model = action.buildCurrentModel(null, null, mockAttributes);
        // THEN
        assertNotNull(model);
        assertTrue(model instanceof EventEvaluatorModel);
        EventEvaluatorModel evaluatorModel = (EventEvaluatorModel) model;
        assertEquals("cls", evaluatorModel.getClassName());
        assertEquals("nm", evaluatorModel.getName());
    }

    @Test
    void buildCurrentModel_bothAttributesMissing() {
        // GIVEN – both class and name attributes return null
        when(mockAttributes.getValue("class")).thenReturn(null);
        when(mockAttributes.getValue("name")).thenReturn(null);
        // WHEN
        Model model = action.buildCurrentModel(mockInterpretationContext, "anyName", mockAttributes);
        // THEN
        assertNotNull(model);
        assertTrue(model instanceof EventEvaluatorModel);
        EventEvaluatorModel evaluatorModel = (EventEvaluatorModel) model;
        assertNull(evaluatorModel.getClassName());
        assertNull(evaluatorModel.getName());
    }

    @Test
    void buildCurrentModel_emptyStringAttributes() {
        // GIVEN – attributes return empty strings
        when(mockAttributes.getValue("class")).thenReturn("");
        when(mockAttributes.getValue("name")).thenReturn("");
        // WHEN
        Model model = action.buildCurrentModel(mockInterpretationContext, "ignored", mockAttributes);
        // THEN
        assertNotNull(model);
        assertTrue(model instanceof EventEvaluatorModel);
        EventEvaluatorModel evaluatorModel = (EventEvaluatorModel) model;
        assertEquals("", evaluatorModel.getClassName(), "Empty string for class attribute should be stored verbatim");
        assertEquals("", evaluatorModel.getName(), "Empty string for name attribute should be stored verbatim");
    }

    @Test
    void buildCurrentModel_whitespaceOnlyAttributes() {
        // GIVEN – attributes contain only whitespace / control characters
        when(mockAttributes.getValue("class")).thenReturn("   ");
        when(mockAttributes.getValue("name")).thenReturn("\t\n");
        // WHEN
        Model model = action.buildCurrentModel(mockInterpretationContext, "doesNotMatter", mockAttributes);
        // THEN
        assertNotNull(model);
        assertTrue(model instanceof EventEvaluatorModel);
        EventEvaluatorModel evaluatorModel = (EventEvaluatorModel) model;
        assertEquals("   ", evaluatorModel.getClassName(), "Whitespace‑only class attribute should be stored unchanged");
        assertEquals("\t\n", evaluatorModel.getName(), "Whitespace‑only name attribute should be stored unchanged");
    }

    @Test
    void buildCurrentModel_caseSensitiveAttributeNames() {
        // GIVEN – attributes are provided with different case; the action looks up
        // the exact constant names ("class" and "name"), so these should be ignored.
        when(mockAttributes.getValue("Class")).thenReturn("com.example.Case");
        when(mockAttributes.getValue("Name")).thenReturn("caseName");
        // Ensure the lower‑case lookups still return null
        when(mockAttributes.getValue("class")).thenReturn(null);
        when(mockAttributes.getValue("name")).thenReturn(null);
        // WHEN
        Model model = action.buildCurrentModel(mockInterpretationContext, "any", mockAttributes);
        // THEN
        assertNotNull(model);
        assertTrue(model instanceof EventEvaluatorModel);
        EventEvaluatorModel evaluatorModel = (EventEvaluatorModel) model;
        assertNull(evaluatorModel.getClassName(), "Attribute lookup should be case‑sensitive; 'Class' is ignored");
        assertNull(evaluatorModel.getName(), "Attribute lookup should be case‑sensitive; 'Name' is ignored");
    }

    @Test
    void buildCurrentModel_extraUnrelatedAttributesAreIgnored() {
        // GIVEN – extra attribute "type" is present but should not affect the model
        when(mockAttributes.getValue("class")).thenReturn("com.example.Extra");
        when(mockAttributes.getValue("name")).thenReturn("extraEval");
        when(mockAttributes.getValue("type")).thenReturn("unused");
        // WHEN
        Model model = action.buildCurrentModel(mockInterpretationContext, "unused", mockAttributes);
        // THEN
        assertNotNull(model);
        assertTrue(model instanceof EventEvaluatorModel);
        EventEvaluatorModel evaluatorModel = (EventEvaluatorModel) model;
        assertEquals("com.example.Extra", evaluatorModel.getClassName());
        assertEquals("extraEval", evaluatorModel.getName());
        // No side‑effects from the unrelated attribute, nothing to assert beyond above.
    }

    @Test
    void buildCurrentModel_distinctInstancesOnRepeatedCalls() {
        // GIVEN – same attribute values for two successive calls
        when(mockAttributes.getValue("class")).thenReturn("com.example.Repeat");
        when(mockAttributes.getValue("name")).thenReturn("repeatEval");
        // WHEN – first call
        Model first = action.buildCurrentModel(mockInterpretationContext, "firstCall", mockAttributes);
        // WHEN – second call
        Model second = action.buildCurrentModel(mockInterpretationContext, "secondCall", mockAttributes);
        // THEN – both are non‑null, correct type, have identical property values,
        // but are distinct object instances.
        assertAll(() -> assertNotNull(first, "First model should not be null"), () -> assertNotNull(second, "Second model should not be null"), () -> assertTrue(first instanceof EventEvaluatorModel, "First model type"), () -> assertTrue(second instanceof EventEvaluatorModel, "Second model type"), () -> assertEquals("com.example.Repeat", ((EventEvaluatorModel) first).getClassName(), "First model className"), () -> assertEquals("com.example.Repeat", ((EventEvaluatorModel) second).getClassName(), "Second model className"), () -> assertEquals("repeatEval", ((EventEvaluatorModel) first).getName(), "First model name"), () -> assertEquals("repeatEval", ((EventEvaluatorModel) second).getName(), "Second model name"), () -> assertNotSame(first, second, "Each invocation should create a new EventEvaluatorModel instance"));
    }
}
