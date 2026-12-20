package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SequenceNumberGeneratorAction_buildCurrentModel_Test {

    private TestableSequenceNumberGeneratorAction action;

    @Mock
    private SaxEventInterpretationContext mockInterpretationContext;

    @Mock
    private Attributes mockAttributes;

    /**
     * Helper subclass that makes the protected method accessible for testing.
     */
    private static class TestableSequenceNumberGeneratorAction extends SequenceNumberGeneratorAction {

        Model invokeBuildCurrentModel(SaxEventInterpretationContext ctx, String name, Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        action = new TestableSequenceNumberGeneratorAction();
    }

    private static Stream<Arguments> classAttributeHandlingProvider() {
        return Stream.of(// non‑null value
        Arguments.of("com.example.MyGenerator", "com.example.MyGenerator"), // null value (Attributes returns null)
        Arguments.of(null, null), // empty string
        Arguments.of("", ""));
    }

    private static Stream<Arguments> nameVariationsProvider() {
        return Stream.of(// null name
        Arguments.of(null, "com.example.NameIrrelevant"), // empty name
        Arguments.of("", "com.example.EmptyName"));
    }

    @Test
    void buildCurrentModelCreatesSequenceNumberGeneratorModelWithClassName() {
        // GIVEN
        final String expectedClassName = "com.example.MyGenerator";
        // The constant CLASS_ATTRIBUTE is defined in BaseModelAction as "class".
        // We use the literal value here because it is part of the contract.
        when(mockAttributes.getValue("class")).thenReturn(expectedClassName);
        // WHEN
        Model model = action.invokeBuildCurrentModel(mockInterpretationContext, "sequenceNumberGenerator", mockAttributes);
        // THEN
        assertNotNull(model, "The returned model should not be null");
        assertTrue(model instanceof SequenceNumberGeneratorModel, "The model should be an instance of SequenceNumberGeneratorModel");
        SequenceNumberGeneratorModel sngModel = (SequenceNumberGeneratorModel) model;
        assertEquals(expectedClassName, sngModel.getClassName(), "The className property of the model should be set from the attribute");
    }

    @ParameterizedTest(name = "[{index}] classAttr=''{0}'' → expectedClassName=''{1}''")
    @MethodSource("classAttributeHandlingProvider")
    void classAttributeHandling(String classAttrValue, String expectedClassName) {
        // GIVEN
        when(mockAttributes.getValue("class")).thenReturn(classAttrValue);
        // WHEN
        Model model = action.invokeBuildCurrentModel(mockInterpretationContext, "sequenceGenerator", mockAttributes);
        // THEN
        assertNotNull(model, "Model should never be null");
        assertTrue(model instanceof SequenceNumberGeneratorModel, "Returned model must be a SequenceNumberGeneratorModel");
        SequenceNumberGeneratorModel sng = (SequenceNumberGeneratorModel) model;
        assertEquals(expectedClassName, sng.getClassName(), "className property should reflect the attribute value");
    }

    @Test
    void nullAttributesShouldThrowNullPointerException() {
        // GIVEN
        Attributes nullAttributes = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> action.invokeBuildCurrentModel(mockInterpretationContext, "sequenceGenerator", nullAttributes), "Calling with a null Attributes instance must raise NPE");
    }

    @Test
    void interpretationContextCanBeNull() {
        // GIVEN
        when(mockAttributes.getValue("class")).thenReturn("com.example.SafeGenerator");
        // WHEN
        Model model = action.invokeBuildCurrentModel(null, "sequenceGenerator", mockAttributes);
        // THEN
        assertNotNull(model);
        assertTrue(model instanceof SequenceNumberGeneratorModel);
        SequenceNumberGeneratorModel sng = (SequenceNumberGeneratorModel) model;
        assertEquals("com.example.SafeGenerator", sng.getClassName(), "className should be set even when interpretationContext is null");
    }

    @ParameterizedTest(name = "[{index}] name=''{0}'' with classAttr=''{1}''")
    @MethodSource("nameVariationsProvider")
    void nameParameterVariations(String nameParam, String classAttrValue) {
        // GIVEN
        when(mockAttributes.getValue("class")).thenReturn(classAttrValue);
        // WHEN
        Model model = action.invokeBuildCurrentModel(mockInterpretationContext, nameParam, mockAttributes);
        // THEN
        assertNotNull(model);
        assertTrue(model instanceof SequenceNumberGeneratorModel);
        SequenceNumberGeneratorModel sng = (SequenceNumberGeneratorModel) model;
        assertEquals(classAttrValue, sng.getClassName(), "name argument is ignored; className must come from attribute");
    }

    @Test
    void onlyClassAttributeIsConsideredWhenOtherAttributesExist() {
        // GIVEN
        when(mockAttributes.getValue("class")).thenReturn("com.example.Extra");
        // Any other attribute calls are irrelevant; we don't need to stub them.
        // WHEN
        Model model = action.invokeBuildCurrentModel(mockInterpretationContext, "sequenceGenerator", mockAttributes);
        // THEN
        assertNotNull(model);
        assertTrue(model instanceof SequenceNumberGeneratorModel);
        SequenceNumberGeneratorModel sng = (SequenceNumberGeneratorModel) model;
        assertEquals("com.example.Extra", sng.getClassName(), "Only the 'class' attribute should affect the model");
    }

    @Test
    void eachInvocationCreatesAFreshModelInstance() {
        // FIRST CALL
        when(mockAttributes.getValue("class")).thenReturn("com.example.First");
        Model first = action.invokeBuildCurrentModel(mockInterpretationContext, "sequenceGenerator", mockAttributes);
        assertTrue(first instanceof SequenceNumberGeneratorModel);
        SequenceNumberGeneratorModel firstModel = (SequenceNumberGeneratorModel) first;
        assertEquals("com.example.First", firstModel.getClassName());
        // Reset mock to return a different value for the second call
        reset(mockAttributes);
        when(mockAttributes.getValue("class")).thenReturn("com.example.Second");
        // SECOND CALL
        Model second = action.invokeBuildCurrentModel(mockInterpretationContext, "sequenceGenerator", mockAttributes);
        assertTrue(second instanceof SequenceNumberGeneratorModel);
        SequenceNumberGeneratorModel secondModel = (SequenceNumberGeneratorModel) second;
        assertEquals("com.example.Second", secondModel.getClassName());
        // Verify that the two model objects are distinct
        assertNotSame(first, second, "Each call must return a new model instance");
    }

    @Test
    void whitespaceClassAttributeIsStoredVerbatim() {
        // GIVEN
        when(mockAttributes.getValue("class")).thenReturn("   ");
        // WHEN
        Model model = action.invokeBuildCurrentModel(mockInterpretationContext, "sequenceGenerator", mockAttributes);
        // THEN
        assertNotNull(model);
        assertTrue(model instanceof SequenceNumberGeneratorModel);
        SequenceNumberGeneratorModel sng = (SequenceNumberGeneratorModel) model;
        assertEquals("   ", sng.getClassName(), "Whitespace should be kept as‑is; no trimming is performed");
    }
}
