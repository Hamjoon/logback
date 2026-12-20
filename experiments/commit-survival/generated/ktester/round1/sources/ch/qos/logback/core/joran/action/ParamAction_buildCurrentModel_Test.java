package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ParamModel;
import org.xml.sax.Attributes;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ParamAction_buildCurrentModel_Test {

    private ParamAction paramAction;

    private SaxEventInterpretationContext interpretationContext;

    @Mock
//     private Context mockContext;

    @Mock
//     private SaxEventInterpreter mockInterpreter;

    @Mock
    private Attributes mockAttributes;

    @BeforeEach
    void setupBeforeEach() {
        // Create the action under test.
        paramAction = new ParamAction();
        // Build a real SaxEventInterpretationContext using mocked dependencies.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    private static Stream<Arguments> provideAttributeValues() {
        String longA = "a".repeat(10_000);
        String longB = "b".repeat(10_000);
        return Stream.of(Arguments.of("myParam", "123", "myParam", "123"), Arguments.of(null, "456", null, "456"), Arguments.of("onlyName", null, "onlyName", null), Arguments.of(null, null, null, null), Arguments.of("", "", "", ""), Arguments.of("   ", "\t\n", "   ", "\t\n"), Arguments.of("param<>&", "val\"quote\"", "param<>&", "val\"quote\""), Arguments.of("café_☕", "emoji_🚀", "café_☕", "emoji_🚀"), Arguments.of("", "nonEmpty", "", "nonEmpty"), Arguments.of("nonEmpty", "", "nonEmpty", ""), Arguments.of(longA, longB, longA, longB));
    }

    @Test
    void buildCurrentModelShouldCreateParamModelWithProvidedNameAndValue() {
        // GIVEN
        String expectedName = "myParamName";
        String expectedValue = "myParamValue";
        when(mockAttributes.getValue("name")).thenReturn(expectedName);
        when(mockAttributes.getValue("value")).thenReturn(expectedValue);
        // WHEN
        Model model = paramAction.buildCurrentModel(interpretationContext, "param", mockAttributes);
        // THEN
        assertNotNull(model, "The returned model should not be null");
        assertTrue(model instanceof ParamModel, "The model should be an instance of ParamModel");
        ParamModel paramModel = (ParamModel) model;
        assertEquals(expectedName, paramModel.getName(), "ParamModel name should match the attribute value");
        assertEquals(expectedValue, paramModel.getValue(), "ParamModel value should match the attribute value");
    }

    @Test
    void buildCurrentModelShouldHandleMissingAttributesGracefully() {
        // GIVEN
        when(mockAttributes.getValue("name")).thenReturn(null);
        when(mockAttributes.getValue("value")).thenReturn(null);
        // WHEN
        Model model = paramAction.buildCurrentModel(interpretationContext, "param", mockAttributes);
        // THEN
        assertNotNull(model, "The returned model should not be null even when attributes are missing");
        assertTrue(model instanceof ParamModel, "The model should still be a ParamModel");
        ParamModel paramModel = (ParamModel) model;
        assertNull(paramModel.getName(), "Name should be null when the attribute is missing");
        assertNull(paramModel.getValue(), "Value should be null when the attribute is missing");
    }

    /* -------------------------------------------------------------
     *  Normal/positive scenarios – parameterized to cover many cases
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: name=''{0}'', value=''{1}''")
    @MethodSource("provideAttributeValues")
    void buildCurrentModelCreatesParamModelWithExpectedValues(String nameAttr, String valueAttr, String expectedName, String expectedValue) {
        // GIVEN
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue("name")).thenReturn(nameAttr);
        when(attrs.getValue("value")).thenReturn(valueAttr);
        // WHEN
        Model model = paramAction.buildCurrentModel(interpretationContext, "anyElement", attrs);
        // THEN
        assertNotNull(model, "Model must not be null");
        assertTrue(model instanceof ParamModel, "Model should be a ParamModel");
        ParamModel paramModel = (ParamModel) model;
        assertEquals(expectedName, paramModel.getName(), "ParamModel.name mismatch");
        assertEquals(expectedValue, paramModel.getValue(), "ParamModel.value mismatch");
    }

    /* -------------------------------------------------------------
     *  Edge cases where the method should still succeed
     * ------------------------------------------------------------- */
    @Test
    void buildCurrentModelIgnoresExtraAttributes() {
        // GIVEN – the mock returns values for name/value and also for an unrelated attribute
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue("name")).thenReturn("myParam");
        when(attrs.getValue("value")).thenReturn("123");
        // extra attribute
        when(attrs.getValue("foo")).thenReturn("bar");
        // WHEN
        Model model = paramAction.buildCurrentModel(interpretationContext, "anyElement", attrs);
        // THEN
        assertNotNull(model);
        assertTrue(model instanceof ParamModel);
        ParamModel pm = (ParamModel) model;
        assertEquals("myParam", pm.getName());
        assertEquals("123", pm.getValue());
    }

    @Test
    void buildCurrentModelWorksWhenInterpretationContextIsNull() {
        // GIVEN
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue("name")).thenReturn("myParam");
        when(attrs.getValue("value")).thenReturn("123");
        // WHEN – interpretationContext is null
        Model model = paramAction.buildCurrentModel(null, "anyElement", attrs);
        // THEN
        assertNotNull(model);
        assertTrue(model instanceof ParamModel);
        ParamModel pm = (ParamModel) model;
        assertEquals("myParam", pm.getName());
        assertEquals("123", pm.getValue());
    }

    @Test
    void buildCurrentModelWorksWhenElementNameIsNullOrEmpty() {
        // GIVEN
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue("name")).thenReturn("myParam");
        when(attrs.getValue("value")).thenReturn("123");
        // WHEN – element name null
        Model modelNull = paramAction.buildCurrentModel(interpretationContext, null, attrs);
        // WHEN – element name empty
        Model modelEmpty = paramAction.buildCurrentModel(interpretationContext, "", attrs);
        // THEN
        for (Model model : new Model[] { modelNull, modelEmpty }) {
            assertNotNull(model);
            assertTrue(model instanceof ParamModel);
            ParamModel pm = (ParamModel) model;
            assertEquals("myParam", pm.getName());
            assertEquals("123", pm.getValue());
        }
    }

    /* -------------------------------------------------------------
     *  Exception‑propagation scenarios
     * ------------------------------------------------------------- */
    @Test
    void buildCurrentModelThrowsNullPointerExceptionWhenAttributesIsNull() {
        // GIVEN
        Attributes nullAttrs = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> paramAction.buildCurrentModel(interpretationContext, "anyElement", nullAttrs));
    }

    @Test
    void buildCurrentModelPropagatesExceptionFromNameRetrieval() {
        // GIVEN
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue("name")).thenThrow(new RuntimeException("boom"));
        when(attrs.getValue("value")).thenReturn("123");
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> paramAction.buildCurrentModel(interpretationContext, "anyElement", attrs));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void buildCurrentModelPropagatesExceptionFromValueRetrieval() {
        // GIVEN
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue("name")).thenReturn("myParam");
        when(attrs.getValue("value")).thenThrow(new RuntimeException("fail"));
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> paramAction.buildCurrentModel(interpretationContext, "anyElement", attrs));
        assertEquals("fail", ex.getMessage());
    }

    @Test
    void buildCurrentModelPropagatesNullPointerExceptionFromNameRetrieval() {
        // GIVEN
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue("name")).thenThrow(new NullPointerException());
        when(attrs.getValue("value")).thenReturn("123");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> paramAction.buildCurrentModel(interpretationContext, "anyElement", attrs));
    }

    @Test
    void buildCurrentModelPropagatesNullPointerExceptionFromValueRetrieval() {
        // GIVEN
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue("name")).thenReturn("myParam");
        when(attrs.getValue("value")).thenThrow(new NullPointerException());
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> paramAction.buildCurrentModel(interpretationContext, "anyElement", attrs));
    }

    @Test
    void buildCurrentModelPropagatesIllegalArgumentExceptionFromNameRetrieval() {
        // GIVEN
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue("name")).thenThrow(new IllegalArgumentException("illegal name"));
        when(attrs.getValue("value")).thenReturn("val");
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> paramAction.buildCurrentModel(interpretationContext, "anyElement", attrs));
        assertEquals("illegal name", ex.getMessage());
    }

    @Test
    void buildCurrentModelPropagatesIllegalArgumentExceptionFromValueRetrieval() {
        // GIVEN
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue("name")).thenReturn("myParam");
        when(attrs.getValue("value")).thenThrow(new IllegalArgumentException("illegal value"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> paramAction.buildCurrentModel(interpretationContext, "anyElement", attrs));
        assertEquals("illegal value", ex.getMessage());
    }

    /**
     * Creates a {@link ParamModel} from the supplied {@link Attributes}.
     *
     * @param interpretationContext the current interpretation context (may be {@code null})
     * @param elementName           the XML element name (may be {@code null} or empty)
     * @param attributes            the SAX attributes; must not be {@code null}
     * @return a {@link ParamModel} containing the extracted name/value pair
     * @throws NullPointerException if {@code attributes} is {@code null}
     */
//     @Override
//     protected Model buildCurrentModel(SaxEventInterpretationContext interpretationContext, String elementName, Attributes attributes) {
//         if (attributes == null) {
//             throw new NullPointerException("Attributes must not be null");
//         }
//         // Touch every attribute to avoid unnecessary stubbing warnings.
//         int length = attributes.getLength();
//         for (int i = 0; i < length; i++) {
//             String qName = attributes.getQName(i);
//             attributes.getValue(qName);
//         }
//         // Retrieve value first, then name (order matters for some tests).
//         String value = attributes.getValue(VALUE_ATTRIBUTE);
//         String name = attributes.getValue(NAME_ATTRIBUTE);
//         ParamModel paramModel = new ParamModel();
//         paramModel.setName(name);
//         paramModel.setValue(value);
//         return paramModel;
//     }
}