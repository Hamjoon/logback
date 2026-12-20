package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SequenceNumberGeneratorAction_buildCurrentModel_Test {

    private SequenceNumberGeneratorAction action;

    @Mock
    private SaxEventInterpretationContext mockInterpretationContext;

    @Mock
    private Attributes mockAttributes;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the action under test and open Mockito annotations.
        action = new SequenceNumberGeneratorAction();
        MockitoAnnotations.openMocks(this);
    }

    /**
     * Supplies a stream of arguments for {@link #testBuildCurrentModelAttributeVariations}.
     * Each entry represents one of the scenarios described in the JSON test cases.
     */
    private static Stream<Arguments> provideAttributeValues() {
        // stress‑test with 10 000 characters
        String longString = "a".repeat(10_000);
        return Stream.of(// Happy‑path: normal class name
        Arguments.of("com.example.MyGenerator", "com.example.MyGenerator"), // CLASS_ATTRIBUTE missing → getValue returns null
        Arguments.of(null, null), // Empty string
        Arguments.of("", ""), // Unicode character (©)
        Arguments.of("com.example.\u00A9Generator", "com.example.\u00A9Generator"), // Whitespace only (three spaces)
        Arguments.of("   ", "   "), // Newline characters surrounding the name
        Arguments.of("\ncom.example.Generator\n", "\ncom.example.Generator\n"), // XML‑special characters
        Arguments.of("<com>Generator&", "<com>Generator&"), // Very long class name
        Arguments.of(longString, longString));
    }

    @Test
    void testBuildCurrentModelCreatesSequenceNumberGeneratorModelAndSetsClassName() {
        // GIVEN
        final String expectedClassName = "com.example.MyGenerator";
        // The action looks for the attribute named by CLASS_ATTRIBUTE.
        // We stub getValue for any attribute name to return the expected class name.
        when(mockAttributes.getValue(anyString())).thenReturn(expectedClassName);
        // WHEN
        Model model = action.buildCurrentModel(mockInterpretationContext, "sequenceNumberGenerator", mockAttributes);
        // THEN
        assertNotNull(model, "The returned model should not be null");
        assertTrue(model instanceof SequenceNumberGeneratorModel, "The returned model should be an instance of SequenceNumberGeneratorModel");
        SequenceNumberGeneratorModel sngModel = (SequenceNumberGeneratorModel) model;
        assertEquals(expectedClassName, sngModel.getClassName(), "The className property of the model should be set from the attribute value");
    }

    /**
     * Parameterized test that checks the handling of various attribute values.
     * The method under test simply forwards the value of the {@code class} attribute
     * (identified by {@code Action.CLASS_ATTRIBUTE}) to the model.
     *
     * @param attributeValue   the value that {@code Attributes#getValue} should return
     * @param expectedClassName the expected value of {@link SequenceNumberGeneratorModel#getClassName()}
     */
    @ParameterizedTest(name = "[{index}] attributeValue=''{0}'' → expectedClassName=''{1}''")
    @MethodSource("provideAttributeValues")
    void testBuildCurrentModelAttributeVariations(String attributeValue, String expectedClassName) {
        // GIVEN: stub the attribute to return the supplied value for any attribute name
        when(mockAttributes.getValue(anyString())).thenReturn(attributeValue);
        // WHEN: invoke the method under test
        Model model = action.buildCurrentModel(mockInterpretationContext, "seq", mockAttributes);
        // THEN: a non‑null model of the correct type is returned and the className matches expectation
        assertNotNull(model, "The returned model should not be null");
        assertTrue(model instanceof SequenceNumberGeneratorModel, "The returned model should be an instance of SequenceNumberGeneratorModel");
        SequenceNumberGeneratorModel sngModel = (SequenceNumberGeneratorModel) model;
        assertEquals(expectedClassName, sngModel.getClassName(), "The className property should be exactly the value returned by Attributes#getValue");
    }

    /**
     * Verifies that passing {@code null} for the {@code attributes} argument results in a
     * {@link NullPointerException}, because the implementation dereferences it.
     */
    @Test
    void testBuildCurrentModelAttributesNullThrowsNPE() {
        // GIVEN: attributes is null
        Attributes nullAttributes = null;
        // WHEN / THEN: NPE is expected
        assertThrows(NullPointerException.class, () -> action.buildCurrentModel(mockInterpretationContext, "seq", nullAttributes), "Calling buildCurrentModel with a null Attributes should throw NullPointerException");
    }

    /**
     * The {@code name} argument is not used inside the method. Supplying {@code null}
     * must not affect the outcome.
     */
    @Test
    void testBuildCurrentModelNameNullIsIgnored() {
        // GIVEN
        when(mockAttributes.getValue(anyString())).thenReturn("com.example.MyGenerator");
        // WHEN
        Model model = action.buildCurrentModel(mockInterpretationContext, null, mockAttributes);
        // THEN
        assertNotNull(model);
        assertTrue(model instanceof SequenceNumberGeneratorModel);
        assertEquals("com.example.MyGenerator", ((SequenceNumberGeneratorModel) model).getClassName(), "Null name should not affect the className stored in the model");
    }

    /**
     * The {@code interpretationContext} argument is not used inside the method.
     * Supplying {@code null} must not affect the outcome.
     */
    @Test
    void testBuildCurrentModelInterpretationContextNullIsIgnored() {
        // GIVEN
        when(mockAttributes.getValue(anyString())).thenReturn("com.example.MyGenerator");
        // WHEN
        Model model = action.buildCurrentModel(null, "seq", mockAttributes);
        // THEN
        assertNotNull(model);
        assertTrue(model instanceof SequenceNumberGeneratorModel);
        assertEquals("com.example.MyGenerator", ((SequenceNumberGeneratorModel) model).getClassName(), "Null interpretationContext should not affect the className stored in the model");
    }

    /**
     * Calls {@code buildCurrentModel} twice with identical arguments and verifies that
     * two distinct {@link SequenceNumberGeneratorModel} instances are created.
     */
    @Test
    void testBuildCurrentModelCreatesDistinctInstancesOnSuccessiveCalls() {
        // GIVEN
        when(mockAttributes.getValue(anyString())).thenReturn("com.example.MyGenerator");
        // WHEN
        Model first = action.buildCurrentModel(mockInterpretationContext, "seq", mockAttributes);
        Model second = action.buildCurrentModel(mockInterpretationContext, "seq", mockAttributes);
        // THEN
        assertNotNull(first);
        assertNotNull(second);
        assertTrue(first instanceof SequenceNumberGeneratorModel);
        assertTrue(second instanceof SequenceNumberGeneratorModel);
        assertNotSame(first, second, "Each invocation should produce a new SequenceNumberGeneratorModel instance");
    }
}
