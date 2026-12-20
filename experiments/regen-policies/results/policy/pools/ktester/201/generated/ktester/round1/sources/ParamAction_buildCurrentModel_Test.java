package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ParamModel;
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
import static org.mockito.ArgumentMatchers.anyString;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;

@ExtendWith(MockitoExtension.class)
class ParamAction_buildCurrentModel_Test {

    // ----- Mocks ------------------------------------------------------------
    @Mock
    Context // logback's Context
    mockContext;

    @Mock
    SaxEventInterpreter // interpreter used by the context
    mockInterpreter;

    @Mock
    Attributes // XML attributes passed to the action
    mockAttributes;

    // ----- Objects under test ------------------------------------------------
    private SaxEventInterpretationContext interpretationContext;

    private ParamAction paramAction;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the SaxEventInterpretationContext with mocked dependencies.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // Create a fresh instance of the class under test.
        paramAction = new ParamAction();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks so that each test starts with a clean slate.
        reset(mockAttributes);
    }

    /**
     * Supplies combinations of attribute values together with the expected
     * {@link ParamModel} state.
     */
    private static Stream<Arguments> provideAttributeCombinations() {
        return Stream.of(// Standard case – both attributes present
        Arguments.of("host", "localhost", "host", "localhost"), // NAME_ATTRIBUTE missing (null)
        Arguments.of(null, "12345", null, "12345"), // VALUE_ATTRIBUTE missing (null)
        Arguments.of("port", null, "port", null), // Both attributes missing (null)
        Arguments.of(null, null, null, null), // Empty strings – should be propagated unchanged
        Arguments.of("", "", "", ""));
    }

    // ----- Tests ------------------------------------------------------------
    @Test
    void buildCurrentModel_populatesNameAndValue() {
        // given
        when(mockAttributes.getValue("name")).thenReturn("myParamName");
        when(mockAttributes.getValue("value")).thenReturn("myParamValue");
        // when
        Model model = paramAction.buildCurrentModel(interpretationContext, "ignoredElementName", mockAttributes);
        // then
        assertNotNull(model, "The returned model should not be null");
        assertTrue(model instanceof ParamModel, "The model should be an instance of ParamModel");
        ParamModel paramModel = (ParamModel) model;
        assertEquals("myParamName", paramModel.getName(), "ParamModel name should match the attribute value");
        assertEquals("myParamValue", paramModel.getValue(), "ParamModel value should match the attribute value");
    }

    @Test
    void buildCurrentModel_handlesMissingAttributesGracefully() {
        // given – attributes return null for both name and value
        when(mockAttributes.getValue("name")).thenReturn(null);
        when(mockAttributes.getValue("value")).thenReturn(null);
        // when
        Model model = paramAction.buildCurrentModel(interpretationContext, "ignoredElementName", mockAttributes);
        // then
        assertNotNull(model, "The returned model should not be null even when attributes are missing");
        assertTrue(model instanceof ParamModel, "The model should still be a ParamModel");
        ParamModel paramModel = (ParamModel) model;
        assertNull(paramModel.getName(), "ParamModel name should be null when the attribute is missing");
        assertNull(paramModel.getValue(), "ParamModel value should be null when the attribute is missing");
    }

    // -----------------------------------------------------------------------
    @ParameterizedTest(name = "{index} => nameAttr=''{0}'', valueAttr=''{1}''")
    @MethodSource("provideAttributeCombinations")
    void buildCurrentModel_variousAttributeScenarios(String nameAttr, String valueAttr, String expectedName, String expectedValue) {
        // given – configure the mock to return the supplied attribute values
        when(mockAttributes.getValue("name")).thenReturn(nameAttr);
        when(mockAttributes.getValue("value")).thenReturn(valueAttr);
        // when
        Model model = paramAction.buildCurrentModel(interpretationContext, "param", mockAttributes);
        // then
        assertNotNull(model, "The returned model must never be null");
        assertTrue(model instanceof ParamModel, "The model should be an instance of ParamModel");
        ParamModel paramModel = (ParamModel) model;
        assertEquals(expectedName, paramModel.getName(), "ParamModel.name does not match the expected value");
        assertEquals(expectedValue, paramModel.getValue(), "ParamModel.value does not match the expected value");
    }

    // -----------------------------------------------------------------------
    @Test
    void buildCurrentModel_nullAttributes_throwsNPE() {
        // given – attributes argument is null
        Attributes nullAttributes = null;
        // when / then
        assertThrows(NullPointerException.class, () -> paramAction.buildCurrentModel(interpretationContext, "param", nullAttributes), "Passing a null Attributes instance should result in NPE");
    }

    // -----------------------------------------------------------------------
    @Test
    void buildCurrentModel_attributesThrowsIllegalArgumentException_propagates() {
        // given – configure the mock to throw IllegalArgumentException on any getValue call
        doThrow(new IllegalArgumentException("malformed attribute")).when(mockAttributes).getValue(anyString());
        // when / then
        assertThrows(IllegalArgumentException.class, () -> paramAction.buildCurrentModel(interpretationContext, "param", mockAttributes), "IllegalArgumentException should propagate unchanged");
    }

    @Test
    void buildCurrentModel_attributesThrowsRuntimeException_propagates() {
        // given – configure the mock to throw a generic RuntimeException on any getValue call
        doThrow(new RuntimeException("unexpected error")).when(mockAttributes).getValue(anyString());
        // when / then
        assertThrows(RuntimeException.class, () -> paramAction.buildCurrentModel(interpretationContext, "param", mockAttributes), "RuntimeException should propagate unchanged");
    }
}
