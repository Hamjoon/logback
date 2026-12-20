package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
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
class SerializeModelAction_buildCurrentModel_Test {

    // ----- Mocks ------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    SaxEventInterpreter mockInterpreter;

    @Mock
    Attributes mockAttributes;

    // ----- Objects under test ------------------------------------------------
    SerializeModelAction action;

    SaxEventInterpretationContext interpretationContext;

    @BeforeEach
    void setupBeforeEach() {
        // Create the action instance (no‑arg constructor is sufficient)
        action = new SerializeModelAction();
        // Build the interpretation context using mocked dependencies
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    // Helper that creates a SerializeModelModel from the action and asserts its type.
    private SerializeModelModel invokeAndCast(String name, Attributes attrs) {
        Model result = action.buildCurrentModel(interpretationContext, name, attrs);
        assertNotNull(result, "Resulting model must not be null");
        assertTrue(result instanceof SerializeModelModel, "Result should be an instance of SerializeModelModel");
        return (SerializeModelModel) result;
    }

    /**
     * Supplies combinations of attribute values and the expected file property.
     */
    private static Stream<Arguments> fileAttributeProvider() {
        return Stream.of(// normal non‑empty value
        Arguments.of("/tmp/config.xml", "/tmp/config.xml"), // empty string – should be stored as empty, not null
        Arguments.of("", ""), // whitespace string – should be stored exactly as provided
        Arguments.of("   ", "   "));
    }

    @Test
    void buildCurrentModel_setsFileFromAttributes() {
        // ----- given ---------------------------------------------------------
        final String expectedFile = "test-output.xml";
        // The BaseModelAction (super‑class) defines the attribute name as
        // FILE_ATTRIBUTE = "file".  We stub the attribute lookup accordingly.
        when(mockAttributes.getValue("file")).thenReturn(expectedFile);
        // ----- when ----------------------------------------------------------
        Model result = action.buildCurrentModel(interpretationContext, "anyName", mockAttributes);
        // ----- then ----------------------------------------------------------
        assertNotNull(result, "The returned model should not be null");
        assertTrue(result instanceof SerializeModelModel, "The returned model should be an instance of SerializeModelModel");
        SerializeModelModel serializeModel = (SerializeModelModel) result;
        assertEquals(expectedFile, serializeModel.getFile(), "The file property of the model should match the attribute value");
    }

    /**
     * Test that the 'file' attribute is correctly read and stored.
     */
    @ParameterizedTest(name = "[{index}] file=\"{0}\" → expected=\"{1}\"")
    @MethodSource("fileAttributeProvider")
    void testBuildCurrentModelWithVariousFileAttributes(String attributeValue, String expectedFile) {
        // given
        when(mockAttributes.getValue("file")).thenReturn(attributeValue);
        // when
        SerializeModelModel model = invokeAndCast("serializeModel", mockAttributes);
        // then
        assertEquals(expectedFile, model.getFile(), "The file property should match the value returned by Attributes.getValue(\"file\")");
        // Verify that only the 'file' attribute is queried – other attributes are irrelevant for this method.
        verify(mockAttributes, times(1)).getValue("file");
        verifyNoMoreInteractions(mockAttributes);
    }

    /**
     * When the 'file' attribute is missing, the model's file property should stay {@code null}.
     */
    @Test
    void testBuildCurrentModelWithoutFileAttribute() {
        // given – Attributes returns null for the 'file' key
        when(mockAttributes.getValue("file")).thenReturn(null);
        // when
        SerializeModelModel model = invokeAndCast("serializeModel", mockAttributes);
        // then
        assertNull(model.getFile(), "File property should be null when the attribute is absent");
        verify(mockAttributes, times(1)).getValue("file");
        verifyNoMoreInteractions(mockAttributes);
    }

    /**
     * Ensure that extra attributes do not influence the result.
     */
    @Test
    void testBuildCurrentModelIgnoresOtherAttributes() {
        // given – stub only the 'file' attribute; other attributes are irrelevant.
        when(mockAttributes.getValue("file")).thenReturn("/var/log/app.log");
        // when
        SerializeModelModel model = invokeAndCast("serializeModel", mockAttributes);
        // then
        assertEquals("/var/log/app.log", model.getFile(), "Only the 'file' attribute should be used to set the model's file property");
        // Verify that the method does not attempt to read any other attribute names.
        verify(mockAttributes, times(1)).getValue("file");
        verifyNoMoreInteractions(mockAttributes);
    }

    /**
     * Passing a {@code null} Attributes reference should result in a {@link NullPointerException}
     * because the implementation unconditionally calls {@code attributes.getValue(...)}.
     */
    @Test
    void testBuildCurrentModelAttributesNull() {
        // given
        Attributes nullAttributes = null;
        // when / then
        assertThrows(NullPointerException.class, () -> action.buildCurrentModel(interpretationContext, "serializeModel", nullAttributes), "Calling buildCurrentModel with null Attributes should throw NullPointerException");
    }
}
