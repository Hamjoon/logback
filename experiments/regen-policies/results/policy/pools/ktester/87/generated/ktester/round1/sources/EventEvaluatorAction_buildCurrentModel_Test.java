package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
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
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.Context;

@ExtendWith(MockitoExtension.class)
class EventEvaluatorAction_buildCurrentModel_Test {

    // Mocks for dependencies
    @Mock
    Context mockContext;

    @Mock
    SaxEventInterpreter mockInterpreter;

    @Mock
    Attributes mockAttributes;

    // Object under test
    EventEvaluatorAction action;

    // The interpretation context used in the test
    SaxEventInterpretationContext interpretationContext;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the mocks (handled by MockitoExtension) and create the objects needed for each test
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        action = new EventEvaluatorAction();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required but keeps the pattern consistent
        interpretationContext = null;
        action = null;
        // Reset the mock so that previous stubbings do not leak into the next test.
        reset(mockAttributes);
    }

    /**
     * Provides a stream of arguments for the normal and edge‑case attribute scenarios.
     *
     * Each {@link Arguments} contains:
     * <ul>
     *   <li>description – used only for readability in the test name</li>
     *   <li>classAttr   – value to be returned by {@code attributes.getValue("class")}</li>
     *   <li>nameAttr    – value to be returned by {@code attributes.getValue("name")}</li>
     *   <li>expectedClass – the class name we expect in the resulting model (may be {@code null})</li>
     *   <li>expectedName  – the name we expect in the resulting model (may be {@code null})</li>
     * </ul>
     */
    private static Stream<Arguments> attributeScenarios() {
        return Stream.of(// Valid attributes
        Arguments.of("Valid attributes", "com.example.MyEvaluator", "myEvaluator", "com.example.MyEvaluator", "myEvaluator"), // Missing class attribute
        Arguments.of("Missing class attribute", null, "myEvaluator", null, "myEvaluator"), // Missing name attribute
        Arguments.of("Missing name attribute", "com.example.MyEvaluator", null, "com.example.MyEvaluator", null), // Both attributes missing
        Arguments.of("Both attributes missing", null, null, null, null), // Empty string attributes
        Arguments.of("Empty string attributes", "", "", "", ""), // Whitespace string attributes
        Arguments.of("Whitespace string attributes", "   ", "\t\n", "   ", "\t\n"));
    }

    @Test
    void buildCurrentModel_setsClassNameAndNameAccordingToAttributes() {
        // GIVEN – attribute values that the action should read
        final String expectedClassName = "com.example.MyEvaluator";
        final String expectedName = "myEval";
        when(mockAttributes.getValue("class")).thenReturn(expectedClassName);
        when(mockAttributes.getValue("name")).thenReturn(expectedName);
        // WHEN – the method under test is invoked
        Model model = action.buildCurrentModel(interpretationContext, "ignored", mockAttributes);
        // THEN – verify that the returned model is an EventEvaluatorModel with the expected properties
        assertNotNull(model, "The returned model should not be null");
        assertTrue(model instanceof EventEvaluatorModel, "The returned model should be an instance of EventEvaluatorModel");
        EventEvaluatorModel evaluatorModel = (EventEvaluatorModel) model;
        assertEquals(expectedClassName, evaluatorModel.getClassName(), "Class name should be set from the 'class' attribute");
        assertEquals(expectedName, evaluatorModel.getName(), "Name should be set from the 'name' attribute");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("attributeScenarios")
    void buildCurrentModel_variousAttributeCombinations(String description, String classAttr, String nameAttr, String expectedClass, String expectedName) {
        // GIVEN – configure the mock Attributes according to the scenario
        when(mockAttributes.getValue("class")).thenReturn(classAttr);
        when(mockAttributes.getValue("name")).thenReturn(nameAttr);
        // WHEN – invoke the method under test
        Model model = action.buildCurrentModel(interpretationContext, "anyElement", mockAttributes);
        // THEN – verify the returned model
        assertNotNull(model, "Model must not be null");
        assertTrue(model instanceof EventEvaluatorModel, "Model must be an instance of EventEvaluatorModel");
        EventEvaluatorModel evaluatorModel = (EventEvaluatorModel) model;
        assertEquals(expectedClass, evaluatorModel.getClassName(), "Class name should match the attribute value (or null)");
        assertEquals(expectedName, evaluatorModel.getName(), "Name should match the attribute value (or null)");
    }

    @Test
    void buildCurrentModel_nullAttributes_throwsNullPointerException() {
        // GIVEN – a null Attributes reference
        Attributes nullAttributes = null;
        // WHEN / THEN – the method dereferences the argument and therefore throws NPE
        assertThrows(NullPointerException.class, () -> action.buildCurrentModel(interpretationContext, "anyElement", nullAttributes), "Passing null Attributes should result in NullPointerException");
    }

    @Test
    void buildCurrentModel_nullInterpretationContext_ignoresIt() {
        // GIVEN – a null interpretation context but valid attributes
        when(mockAttributes.getValue("class")).thenReturn("com.example.MyEvaluator");
        when(mockAttributes.getValue("name")).thenReturn("myEvaluator");
        // WHEN – the method is called with a null interpretation context
        Model model = action.buildCurrentModel(null, "anyElement", mockAttributes);
        // THEN – the result is still a correctly populated model
        assertNotNull(model);
        assertTrue(model instanceof EventEvaluatorModel);
        EventEvaluatorModel evaluatorModel = (EventEvaluatorModel) model;
        assertEquals("com.example.MyEvaluator", evaluatorModel.getClassName());
        assertEquals("myEvaluator", evaluatorModel.getName());
    }

    @Test
    void buildCurrentModel_nullElementName_ignoresIt() {
        // GIVEN – a null element name but valid attributes
        when(mockAttributes.getValue("class")).thenReturn("com.example.MyEvaluator");
        when(mockAttributes.getValue("name")).thenReturn("myEvaluator");
        // WHEN – the method is called with a null name argument
        Model model = action.buildCurrentModel(interpretationContext, null, mockAttributes);
        // THEN – the model is still correctly built
        assertNotNull(model);
        assertTrue(model instanceof EventEvaluatorModel);
        EventEvaluatorModel evaluatorModel = (EventEvaluatorModel) model;
        assertEquals("com.example.MyEvaluator", evaluatorModel.getClassName());
        assertEquals("myEvaluator", evaluatorModel.getName());
    }

    @Test
    void buildCurrentModel_successiveCalls_returnDistinctInstances() {
        // GIVEN – identical attribute values for both calls
        when(mockAttributes.getValue("class")).thenReturn("com.example.MyEvaluator");
        when(mockAttributes.getValue("name")).thenReturn("myEvaluator");
        // WHEN – invoke the method twice
        Model first = action.buildCurrentModel(interpretationContext, "elem", mockAttributes);
        Model second = action.buildCurrentModel(interpretationContext, "elem", mockAttributes);
        // THEN – both are non‑null, of the correct type, and not the same object reference
        assertNotNull(first);
        assertNotNull(second);
        assertTrue(first instanceof EventEvaluatorModel);
        assertTrue(second instanceof EventEvaluatorModel);
        assertNotSame(first, second, "Each call should create a new EventEvaluatorModel instance");
    }
}
