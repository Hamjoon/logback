package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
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
import org.mockito.ArgumentCaptor;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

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
        // Create a fresh interpretation context for each test.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // The action under test has a public no‑arg constructor.
        action = new SerializeModelAction();
    }

    private static Stream<Arguments> provideFileAttributeValues() {
        return Stream.of(// Empty string
        Arguments.of("", ""), // Whitespace only
        Arguments.of("   ", "   "), // Unicode characters
        Arguments.of("配置文件.xml", "配置文件.xml"), // Very long string (500 characters)
        Arguments.of(generateLongString(500), generateLongString(500)));
    }

    private static String generateLongString(int length) {
        return "a".repeat(length);
    }

    @Test
    void buildCurrentModel_ShouldReturnSerializeModelModel_WithFileSet() {
        // GIVEN
        final String expectedFile = "test-output.xml";
        // BaseModelAction defines FILE_ATTRIBUTE as "file". We use that literal.
        when(mockAttributes.getValue("file")).thenReturn(expectedFile);
        // WHEN
        Model result = action.buildCurrentModel(interpretationContext, "anyName", mockAttributes);
        // THEN
        assertNotNull(result, "Resulting model must not be null");
        assertTrue(result instanceof SerializeModelModel, "Result should be an instance of SerializeModelModel");
        SerializeModelModel serializeModel = (SerializeModelModel) result;
        assertEquals(expectedFile, serializeModel.getFile(), "The file attribute should be set from the XML attributes");
        // Verify that the attribute lookup was performed exactly once.
        verify(mockAttributes, times(1)).getValue("file");
    }

    @Test
    void buildCurrentModel_ShouldHandleMissingFileAttributeGracefully() {
        // GIVEN
        when(mockAttributes.getValue("file")).thenReturn(null);
        // WHEN
        Model result = action.buildCurrentModel(interpretationContext, "anyName", mockAttributes);
        // THEN
        assertNotNull(result, "Resulting model must not be null even when file attribute is missing");
        assertTrue(result instanceof SerializeModelModel, "Result should still be an instance of SerializeModelModel");
        SerializeModelModel serializeModel = (SerializeModelModel) result;
        assertNull(serializeModel.getFile(), "File property should be null when the attribute is absent");
        verify(mockAttributes, times(1)).getValue("file");
    }

    @Test
    void buildCurrentModel_NullAttributes_ShouldThrowNullPointerException() {
        // GIVEN
        Attributes nullAttributes = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> action.buildCurrentModel(interpretationContext, "serializeModel", nullAttributes), "Passing a null Attributes argument must result in NPE");
    }

    @Test
    void buildCurrentModel_NullInterpretationContextAndName_ShouldIgnoreThem() {
        // GIVEN
        when(mockAttributes.getValue("file")).thenReturn("model.json");
        // WHEN
        Model result = action.buildCurrentModel(null, null, mockAttributes);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof SerializeModelModel);
        SerializeModelModel model = (SerializeModelModel) result;
        assertEquals("model.json", model.getFile(), "File value should be taken from attributes even when other params are null");
        verify(mockAttributes, times(1)).getValue("file");
    }

    @ParameterizedTest(name = "[{index}] file attribute = \"{0}\"")
    @MethodSource("provideFileAttributeValues")
    void buildCurrentModel_VariousFileAttributeValues(String attributeValue, String expected) {
        // GIVEN
        when(mockAttributes.getValue("file")).thenReturn(attributeValue);
        // WHEN
        Model result = action.buildCurrentModel(interpretationContext, "serializeModel", mockAttributes);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof SerializeModelModel);
        SerializeModelModel model = (SerializeModelModel) result;
        assertEquals(expected, model.getFile(), "The model should store the exact attribute value provided");
        verify(mockAttributes, times(1)).getValue("file");
    }

    @Test
    void buildCurrentModel_DistinctModelInstancesOnSuccessiveCalls() {
        // GIVEN
        when(mockAttributes.getValue("file")).thenReturn("file1.xml");
        // WHEN
        Model first = action.buildCurrentModel(interpretationContext, "serializeModel", mockAttributes);
        Model second = action.buildCurrentModel(interpretationContext, "serializeModel", mockAttributes);
        // THEN
        assertNotSame(first, second, "Each invocation must return a new model instance");
        assertTrue(first instanceof SerializeModelModel);
        assertTrue(second instanceof SerializeModelModel);
        assertEquals("file1.xml", ((SerializeModelModel) first).getFile());
        assertEquals("file1.xml", ((SerializeModelModel) second).getFile());
        // Ensure getValue was called once per invocation.
        verify(mockAttributes, times(2)).getValue("file");
    }

    @Test
    void buildCurrentModel_AttributesGetValueCalledWithFileConstantExactlyOnce() {
        // GIVEN
        when(mockAttributes.getValue("file")).thenReturn("test.xml");
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        // WHEN
        Model result = action.buildCurrentModel(interpretationContext, "serializeModel", mockAttributes);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof SerializeModelModel);
        assertEquals("test.xml", ((SerializeModelModel) result).getFile());
        // Capture the argument passed to getValue and verify it.
        verify(mockAttributes, times(1)).getValue(captor.capture());
        assertEquals("file", captor.getValue(), "The method must query the attribute using the FILE_ATTRIBUTE constant (\"file\")");
    }

    @Test
    void buildCurrentModel_AttributesThrowsRuntimeException_ShouldPropagate() {
        // GIVEN
        RuntimeException boom = new RuntimeException("boom");
        when(mockAttributes.getValue("file")).thenThrow(boom);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> action.buildCurrentModel(interpretationContext, "serializeModel", mockAttributes), "Exception from Attributes#getValue must be propagated");
        assertSame(boom, thrown, "The same RuntimeException instance should be re‑thrown");
    }

    @Test
    void buildCurrentModel_NameParameterVariationsDoNotAffectResult() {
        // GIVEN
        when(mockAttributes.getValue("file")).thenReturn("file.txt");
        // WHEN
        Model result = action.buildCurrentModel(interpretationContext, "differentName", mockAttributes);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof SerializeModelModel);
        assertEquals("file.txt", ((SerializeModelModel) result).getFile());
        verify(mockAttributes, times(1)).getValue("file");
    }

    @Test
    void buildCurrentModel_HostileInterpretationContextDoesNotAffectResult() {
        // GIVEN
        SaxEventInterpretationContext hostileContext = mock(SaxEventInterpretationContext.class);
        // No stubbing that would cause an exception; we simply verify that the action never touches this mock.
        when(mockAttributes.getValue("file")).thenReturn("file.txt");
        // WHEN
        Model result = action.buildCurrentModel(hostileContext, "serializeModel", mockAttributes);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof SerializeModelModel);
        assertEquals("file.txt", ((SerializeModelModel) result).getFile());
        // Verify only the expected interaction with Attributes.
        verify(mockAttributes, times(1)).getValue("file");
        // No interaction with hostileContext should have occurred.
        verifyNoInteractions(hostileContext);
    }
}
