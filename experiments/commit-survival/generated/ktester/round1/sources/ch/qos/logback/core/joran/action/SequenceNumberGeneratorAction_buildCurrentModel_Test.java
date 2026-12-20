package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SequenceNumberGeneratorAction_buildCurrentModel_Test {

    /**
     * Action under test
     */
    private SequenceNumberGeneratorAction action;

    /**
     * Mocked SAX attributes
     */
    @Mock
    private Attributes attributes;

    /**
     * Mocked Logback context (required to build {@link SaxEventInterpretationContext})
     */
    @Mock
    private Context logbackContext;

    /**
     * Mocked interpreter – not used directly in this test but required by the constructor
     */
    @Mock
    private SaxEventInterpreter saxEventInterpreter;

    /**
     * Interpretation context passed to the action
     */
    private SaxEventInterpretationContext interpretationContext;

    private static final class AttributeTestCase {

        final String attributeValue;

        final String description;

        AttributeTestCase(String attributeValue, String description) {
            this.attributeValue = attributeValue;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the action – it has a public no‑arg constructor.
        action = new SequenceNumberGeneratorAction();
        // Build a minimal interpretation context using the mocked dependencies.
        interpretationContext = new SaxEventInterpretationContext(logbackContext, saxEventInterpreter);
    }

    private static Stream<AttributeTestCase> attributeValueProvider() {
        return Stream.of(new AttributeTestCase("com.example.MyGenerator", "Standard non‑empty class name"), new AttributeTestCase("", "Empty string should be stored unchanged"), new AttributeTestCase("   com.example.SpaceClass   ", "Leading/trailing whitespace must be preserved"), new AttributeTestCase("com.example.Special$Chars#123", "Special characters must be stored verbatim"));
    }

    /**
     * Verifies that {@code buildCurrentModel} creates a {@link SequenceNumberGeneratorModel}
     * and copies the {@code class} attribute value into the model.
     */
    @Test
    void buildCurrentModel_ShouldCreateModelWithClassName() {
        // GIVEN
        final String expectedClassName = "com.example.MyGenerator";
        // The attribute name used by the action is defined in BaseModelAction as "class".
        // We use the literal here because the constant is package‑private.
        final String CLASS_ATTRIBUTE = "class";
        when(attributes.getValue(CLASS_ATTRIBUTE)).thenReturn(expectedClassName);
        // WHEN
        Model model = action.buildCurrentModel(interpretationContext, "sequenceNumberGenerator", attributes);
        // THEN
        assertNotNull(model, "The returned model must not be null");
        assertTrue(model instanceof SequenceNumberGeneratorModel, "The returned model must be an instance of SequenceNumberGeneratorModel");
        SequenceNumberGeneratorModel sngModel = (SequenceNumberGeneratorModel) model;
        assertEquals(expectedClassName, sngModel.getClassName(), "The class name set on the model must match the attribute value");
    }

    /**
     * Verifies that a missing {@code class} attribute results in a model with a {@code null}
     * class name (the action does not enforce the attribute’s presence).
     */
    @Test
    void buildCurrentModel_WithMissingClassAttribute_ShouldReturnModelWithNullClassName() {
        // GIVEN
        final String CLASS_ATTRIBUTE = "class";
        when(attributes.getValue(CLASS_ATTRIBUTE)).thenReturn(null);
        // WHEN
        Model model = action.buildCurrentModel(interpretationContext, "sequenceNumberGenerator", attributes);
        // THEN
        assertNotNull(model);
        assertTrue(model instanceof SequenceNumberGeneratorModel);
        SequenceNumberGeneratorModel sngModel = (SequenceNumberGeneratorModel) model;
        assertNull(sngModel.getClassName(), "When the 'class' attribute is absent, the model's className should be null");
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("attributeValueProvider")
    void buildCurrentModel_VariousAttributeValues_ShouldSetClassName(AttributeTestCase tc) {
        // GIVEN
        final String CLASS_ATTRIBUTE = "class";
        when(attributes.getValue(CLASS_ATTRIBUTE)).thenReturn(tc.attributeValue);
        // WHEN
        Model model = action.buildCurrentModel(interpretationContext, "anyName", attributes);
        // THEN
        assertNotNull(model, "Model must not be null");
        assertTrue(model instanceof SequenceNumberGeneratorModel, "Model must be an instance of SequenceNumberGeneratorModel");
        SequenceNumberGeneratorModel sngModel = (SequenceNumberGeneratorModel) model;
        assertEquals(tc.attributeValue, sngModel.getClassName(), "Class name on model must match the attribute value");
    }

    @Test
    void buildCurrentModel_MissingClassAttribute_ShouldReturnModelWithNullClassName() {
        // GIVEN
        final String CLASS_ATTRIBUTE = "class";
        when(attributes.getValue(CLASS_ATTRIBUTE)).thenReturn(null);
        // WHEN
        Model model = action.buildCurrentModel(interpretationContext, "sequenceGenerator", attributes);
        // THEN
        assertNotNull(model);
        assertTrue(model instanceof SequenceNumberGeneratorModel);
        SequenceNumberGeneratorModel sngModel = (SequenceNumberGeneratorModel) model;
        assertNull(sngModel.getClassName(), "When the 'class' attribute is absent, the model's className should be null");
    }

    @Test
    void buildCurrentModel_NullAttributes_ShouldThrowNullPointerException() {
        // GIVEN
        Attributes nullAttributes = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> action.buildCurrentModel(interpretationContext, "seqGen", nullAttributes), "Passing a null Attributes reference must cause NPE");
    }

    @Test
    void buildCurrentModel_NullInterpretationContext_ShouldStillCreateModel() {
        // GIVEN
        final String CLASS_ATTRIBUTE = "class";
        when(attributes.getValue(CLASS_ATTRIBUTE)).thenReturn("com.example.MyGenerator");
        // WHEN
        Model model = action.buildCurrentModel(null, "seqGen", attributes);
        // THEN
        assertNotNull(model);
        assertTrue(model instanceof SequenceNumberGeneratorModel);
        SequenceNumberGeneratorModel sngModel = (SequenceNumberGeneratorModel) model;
        assertEquals("com.example.MyGenerator", sngModel.getClassName(), "Null interpretationContext must not affect className handling");
    }

    @Test
    void buildCurrentModel_AttributesThrowsRuntimeException_ShouldPropagate() {
        // GIVEN
        final String CLASS_ATTRIBUTE = "class";
        when(attributes.getValue(CLASS_ATTRIBUTE)).thenThrow(new RuntimeException("boom"));
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> action.buildCurrentModel(interpretationContext, "seqGen", attributes), "RuntimeException from attributes.getValue must propagate");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void buildCurrentModel_AttributesThrowsNullPointerException_ShouldPropagate() {
        // GIVEN
        final String CLASS_ATTRIBUTE = "class";
        when(attributes.getValue(CLASS_ATTRIBUTE)).thenThrow(new NullPointerException("np"));
        // WHEN / THEN
        NullPointerException ex = assertThrows(NullPointerException.class, () -> action.buildCurrentModel(interpretationContext, "seqGen", attributes));
        assertEquals("np", ex.getMessage());
    }

    @Test
    void buildCurrentModel_AttributesThrowsIllegalArgumentException_ShouldPropagate() {
        // GIVEN
        final String CLASS_ATTRIBUTE = "class";
        when(attributes.getValue(CLASS_ATTRIBUTE)).thenThrow(new IllegalArgumentException("bad arg"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> action.buildCurrentModel(interpretationContext, "seqGen", attributes));
        assertEquals("bad arg", ex.getMessage());
    }

    @Test
    void buildCurrentModel_ShouldQueryClassAttributeExactlyOnce() {
        // GIVEN
        final String CLASS_ATTRIBUTE = "class";
        when(attributes.getValue(CLASS_ATTRIBUTE)).thenReturn("com.example.MyGenerator");
        // WHEN
        Model model = action.buildCurrentModel(interpretationContext, "seqGen", attributes);
        // THEN
        assertNotNull(model);
        verify(attributes, times(1)).getValue(CLASS_ATTRIBUTE);
        verifyNoMoreInteractions(attributes);
    }

    @Test
    void buildCurrentModel_TwoSuccessiveCalls_ShouldReturnDistinctModelInstances() {
        // GIVEN
        final String CLASS_ATTRIBUTE = "class";
        when(attributes.getValue(CLASS_ATTRIBUTE)).thenReturn("com.example.First");
        // WHEN
        Model first = action.buildCurrentModel(interpretationContext, "seqGen", attributes);
        Model second = action.buildCurrentModel(interpretationContext, "seqGen", attributes);
        // THEN
        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(first, second, "Each call must produce a new model instance");
        // Verify both models hold the same class name (ensuring no side‑effects)
        assertEquals(((SequenceNumberGeneratorModel) first).getClassName(), ((SequenceNumberGeneratorModel) second).getClassName(), "Both models should contain the same class name value");
    }
}
