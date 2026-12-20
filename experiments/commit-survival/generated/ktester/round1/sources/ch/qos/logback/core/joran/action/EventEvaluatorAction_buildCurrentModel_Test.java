package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Map;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class EventEvaluatorAction_buildCurrentModel_Test {

    @Mock
    Context mockContext;

    @Mock
    SaxEventInterpreter mockInterpreter;

    @Mock
    Attributes mockAttributes;

    private EventEvaluatorAction action;

    private SaxEventInterpretationContext interpretationContext;

    private static class ArgumentsHolder {

        final Attributes attributes;

        final String expectedClassName;

        final String expectedName;

        final String description;

        ArgumentsHolder(Attributes attributes, String expectedClassName, String expectedName, String description) {
            this.attributes = attributes;
            this.expectedClassName = expectedClassName;
            this.expectedName = expectedName;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test and the interpretation context.
        action = new EventEvaluatorAction();
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    /**
     * Creates a mock {@link Attributes} that returns the supplied values for
     * {@code getValue(String)}.  For keys not present in the map the mock returns {@code null}.
     */
    private static Attributes mockAttributes(Map<String, String> values) {
        Attributes attrs = mock(Attributes.class);
        // Stub only the keys that are present in the map.
        values.forEach((k, v) -> when(attrs.getValue(k)).thenReturn(v));
        return attrs;
    }

    private static Stream<ArgumentsHolder> typicalAndEdgeCases() {
        return Stream.of(// both attributes present
        new ArgumentsHolder(mockAttributes(Map.of("class", "com.example.MyEvaluator", "name", "myEval")), "com.example.MyEvaluator", "myEval", "Both CLASS_ATTRIBUTE and NAME_ATTRIBUTE are present"), // only class attribute
        new ArgumentsHolder(mockAttributes(Map.of("class", "com.example.MyEvaluator")), "com.example.MyEvaluator", null, "Only CLASS_ATTRIBUTE is provided"), // only name attribute
        new ArgumentsHolder(mockAttributes(Map.of("name", "myEval")), null, "myEval", "Only NAME_ATTRIBUTE is provided"), // no attributes
        new ArgumentsHolder(mockAttributes(Map.of()), null, null, "Neither attribute is present"), // empty strings
        new ArgumentsHolder(mockAttributes(Map.of("class", "", "name", "")), "", "", "Both attributes present but empty"), // whitespace values
        new ArgumentsHolder(mockAttributes(Map.of("class", "   ", "name", " \t\n")), "   ", " \t\n", "Both attributes contain only whitespace"));
    }

    @Test
    void buildCurrentModel_populatesClassNameAndName() {
        // GIVEN – attribute values expected by the method
        String expectedClassName = "com.example.MyEvaluator";
        String expectedName = "myEval";
        when(mockAttributes.getValue("class")).thenReturn(expectedClassName);
        when(mockAttributes.getValue("name")).thenReturn(expectedName);
        // WHEN – invoke the protected method (accessible because test is in the same package)
        Model model = action.buildCurrentModel(interpretationContext, "ignored", mockAttributes);
        // THEN – verify the returned model is correctly populated
        assertNotNull(model, "Model should not be null");
        assertTrue(model instanceof EventEvaluatorModel, "Returned model should be an instance of EventEvaluatorModel");
        EventEvaluatorModel evaluatorModel = (EventEvaluatorModel) model;
        assertEquals(expectedClassName, evaluatorModel.getClassName(), "Class name should be set from the 'class' attribute");
        assertEquals(expectedName, evaluatorModel.getName(), "Name should be set from the 'name' attribute");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("typicalAndEdgeCases")
    void buildCurrentModel_variousAttributeCombinations(ArgumentsHolder holder) {
        // WHEN
        Model model = action.buildCurrentModel(interpretationContext, "ignored", holder.attributes);
        // THEN
        assertNotNull(model, "Model must not be null");
        assertTrue(model instanceof EventEvaluatorModel, "Returned model should be an EventEvaluatorModel");
        EventEvaluatorModel eem = (EventEvaluatorModel) model;
        assertEquals(holder.expectedClassName, eem.getClassName(), "Class name should match the supplied attribute value");
        assertEquals(holder.expectedName, eem.getName(), "Name should match the supplied attribute value");
    }

    @Test
    void buildCurrentModel_nullAttributes_throwsNPE() {
        // GIVEN a null Attributes reference
        Attributes nullAttrs = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> action.buildCurrentModel(interpretationContext, "eventEvaluator", nullAttrs), "Calling the method with a null Attributes argument should throw NPE");
    }

    @Test
    void buildCurrentModel_nullInterpretationContext_ignoresIt() {
        // GIVEN a null interpretationContext – the method does not use this argument
        SaxEventInterpretationContext nullContext = null;
        Attributes attrs = mockAttributes(Map.of("class", "com.example.MyEvaluator", "name", "myEval"));
        // WHEN
        Model model = action.buildCurrentModel(nullContext, "eventEvaluator", attrs);
        // THEN
        assertNotNull(model);
        assertTrue(model instanceof EventEvaluatorModel);
        EventEvaluatorModel eem = (EventEvaluatorModel) model;
        assertEquals("com.example.MyEvaluator", eem.getClassName());
        assertEquals("myEval", eem.getName());
    }

    @Test
    void buildCurrentModel_attributesThrowsRuntimeException_propagates() {
        // GIVEN an Attributes mock that throws when CLASS_ATTRIBUTE is queried
        Attributes explodingAttrs = mock(Attributes.class);
        when(explodingAttrs.getValue("class")).thenThrow(new RuntimeException("boom"));
        // name attribute stub is unnecessary because the method will never reach it;
        // we omit it to avoid UnnecessaryStubbingException.
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> action.buildCurrentModel(interpretationContext, "eventEvaluator", explodingAttrs), "Exception from Attributes#getValue should be propagated");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void buildCurrentModel_nameParameterIsIgnored() {
        // GIVEN attributes only contain the class attribute
        Attributes attrs = mockAttributes(Map.of("class", "com.example.MyEvaluator"));
        // The 'name' argument supplied to the method is deliberately different
        String suppliedName = "differentName";
        // WHEN
        Model model = action.buildCurrentModel(interpretationContext, suppliedName, attrs);
        // THEN
        assertNotNull(model);
        assertTrue(model instanceof EventEvaluatorModel);
        EventEvaluatorModel eem = (EventEvaluatorModel) model;
        assertEquals("com.example.MyEvaluator", eem.getClassName(), "Class name must come from the attribute, not from the method argument");
        assertNull(eem.getName(), "Name must be taken from the attribute map; since no 'name' attribute was provided it should be null");
    }
}
