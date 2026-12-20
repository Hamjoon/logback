package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ParamModel;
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

@ExtendWith(MockitoExtension.class)
class ParamAction_buildCurrentModel_Test {

    private ParamAction paramAction;

    @Mock
    private SaxEventInterpretationContext mockInterpretationContext;

    @Mock
    private Attributes mockAttributes;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test before each test method
        paramAction = new ParamAction();
        // Mockito annotations are processed by the @ExtendWith(MockitoExtension.class) runner,
        // so the @Mock fields are already instantiated.
    }

    /**
     * Supplies the arguments for {@link #buildCurrentModel_variousScenarios}.
     *
     * Each {@link Arguments} entry corresponds to one test case from the JSON specification.
     */
    private static Stream<Arguments> provideBuildCurrentModelCases() {
        return Stream.of(// Both NAME and VALUE attributes are present
        Arguments.of("Both NAME and VALUE attributes are present", // element name (irrelevant)
        "param", // attributes.getValue("name")
        "myName", // attributes.getValue("value")
        "myValue", // expected ParamModel.name
        "myName", // expected ParamModel.value
        "myValue", // interpretationContext is not null
        false), // NAME attribute missing (null)
        Arguments.of("NAME attribute is missing (null)", "param", null, "onlyValue", null, "onlyValue", false), // VALUE attribute missing (null)
        Arguments.of("VALUE attribute is missing (null)", "param", "onlyName", null, "onlyName", null, false), // Both attributes missing (null)
        Arguments.of("Both NAME and VALUE attributes are absent (null)", "param", null, null, null, null, false), // Attributes contain empty strings
        Arguments.of("Attributes contain empty strings", "param", // empty name
        "", // empty value
        "", // expected empty name
        "", // expected empty value
        "", false), // interpretationContext is null (should be ignored)
        Arguments.of("interpretationContext is null but attributes are valid", "param", "noContext", "test", "noContext", "test", // contextIsNull = true
        true), // element name is different (irrelevant)
        Arguments.of("Element name parameter is irrelevant", "differentElementName", "name", "val", "name", "val", false));
    }

    @Test
    void buildCurrentModel_populatesNameAndValue_whenAttributesContainThem() {
        // GIVEN
        String expectedName = "myParamName";
        String expectedValue = "myParamValue";
        when(mockAttributes.getValue("name")).thenReturn(expectedName);
        when(mockAttributes.getValue("value")).thenReturn(expectedValue);
        // WHEN
        Model model = paramAction.buildCurrentModel(mockInterpretationContext, "unused", mockAttributes);
        // THEN
        assertTrue(model instanceof ParamModel, "Returned model should be a ParamModel");
        ParamModel paramModel = (ParamModel) model;
        assertEquals(expectedName, paramModel.getName(), "ParamModel name should match attribute value");
        assertEquals(expectedValue, paramModel.getValue(), "ParamModel value should match attribute value");
    }

    @Test
    void buildCurrentModel_handlesMissingAttributesGracefully() {
        // GIVEN
        // Attributes return null for both name and value
        when(mockAttributes.getValue("name")).thenReturn(null);
        when(mockAttributes.getValue("value")).thenReturn(null);
        // WHEN
        Model model = paramAction.buildCurrentModel(mockInterpretationContext, "unused", mockAttributes);
        // THEN
        assertTrue(model instanceof ParamModel, "Returned model should still be a ParamModel");
        ParamModel paramModel = (ParamModel) model;
        assertNull(paramModel.getName(), "ParamModel name should be null when attribute is missing");
        assertNull(paramModel.getValue(), "ParamModel value should be null when attribute is missing");
    }

    /**
     * Parameterised test that exercises the normal execution path of {@code buildCurrentModel}
     * with various combinations of attribute values and with/without a {@code null}
     * interpretation context.
     *
     * @param description      textual description of the test case (used as the display name)
     * @param elementName      XML element name passed to the method (logic ignores it)
     * @param attrNameValue    value returned by {@code attributes.getValue("name")}
     * @param attrValueValue   value returned by {@code attributes.getValue("value")}
     * @param expectedName     expected {@code ParamModel#getName()} result
     * @param expectedValue    expected {@code ParamModel#getValue()} result
     * @param contextIsNull    whether the {@code interpretationContext} argument should be {@code null}
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("provideBuildCurrentModelCases")
    void buildCurrentModel_variousScenarios(String description, String elementName, String attrNameValue, String attrValueValue, String expectedName, String expectedValue, boolean contextIsNull) {
        // Reset mock between parameterised invocations
        reset(mockAttributes);
        // Stub attribute look‑ups
        when(mockAttributes.getValue("name")).thenReturn(attrNameValue);
        when(mockAttributes.getValue("value")).thenReturn(attrValueValue);
        // Choose the appropriate interpretation context (null or the mock)
        SaxEventInterpretationContext ctx = contextIsNull ? null : mockInterpretationContext;
        // Execute the method under test
        Model model = paramAction.buildCurrentModel(ctx, elementName, mockAttributes);
        // Verify result type
        assertTrue(model instanceof ParamModel, "Returned model should be an instance of ParamModel");
        // Verify the populated fields
        ParamModel paramModel = (ParamModel) model;
        assertEquals(expectedName, paramModel.getName(), "ParamModel.name should match the expected value");
        assertEquals(expectedValue, paramModel.getValue(), "ParamModel.value should match the expected value");
    }

    /**
     * Verifies that a {@code NullPointerException} is thrown when the {@code Attributes}
     * argument itself is {@code null}. The method dereferences the argument without a null‑check.
     */
    @Test
    void buildCurrentModel_nullAttributes_throwsNullPointerException() {
        // GIVEN
        // can be null as well
        SaxEventInterpretationContext ctx = mockInterpretationContext;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> paramAction.buildCurrentModel(ctx, "anyElement", null), "Passing a null Attributes argument should result in NullPointerException");
    }
}
