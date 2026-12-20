package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ImportAction_buildCurrentModel_Test {

    private ImportAction importAction;

    @Mock
    private SaxEventInterpretationContext mockInterpretationContext;

    @Mock
    private Attributes mockAttributes;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the class under test before each test.
        importAction = new ImportAction();
    }

    /**
     * Supplies the different attribute return values required by the
     * {@code buildCurrentModel_variousAttributeValues} test.
     *
     * <p>Each {@link Arguments} consists of:
     * <ol>
     *   <li>the value that {@code Attributes#getValue(...)} should return</li>
     *   <li>the expected {@code className} stored inside the {@link ImportModel}</li>
     * </ol>
     */
    private static Stream<Arguments> provideAttributeValues() {
        return Stream.of(// Standard case – a fully‑qualified class name
        Arguments.of("com.example.MyClass", "com.example.MyClass"), // Missing attribute – getValue returns null
        Arguments.of(null, null), // Empty string – should be propagated unchanged
        Arguments.of("", ""), // Whitespace preserved
        Arguments.of("   com.example.SpaceClass   ", "   com.example.SpaceClass   "), // Additional unrelated attributes are irrelevant; we only care about the "class" attribute.
        // The stub returns the desired value; other attributes are not queried by the method.
        Arguments.of("com.example.AnotherClass", "com.example.AnotherClass"));
    }

    @Test
    void buildCurrentModel_shouldCreateImportModelWithClassNameFromAttributes() {
        // GIVEN
        final String expectedClassName = "com.example.MyConfig";
        // The constant CLASS_ATTRIBUTE is defined in BaseModelAction; we don't need its value,
        // we just stub getValue for any string that the method will request.
        when(mockAttributes.getValue(anyString())).thenReturn(expectedClassName);
        // WHEN
        Model result = importAction.buildCurrentModel(mockInterpretationContext, "import", mockAttributes);
        // THEN
        assertNotNull(result, "The returned model should not be null");
        assertTrue(result instanceof ImportModel, "The returned model should be an ImportModel");
        ImportModel importModel = (ImportModel) result;
        assertEquals(expectedClassName, importModel.getClassName(), "ImportModel should contain the class name supplied via the XML attribute");
        // Verify that the attribute was queried exactly once (optional, but shows interaction)
        verify(mockAttributes, times(1)).getValue(anyString());
    }

    @Test
    void buildCurrentModel_shouldHandleMissingClassAttributeGracefully() {
        // GIVEN
        // Simulate attribute not present – getValue returns null.
        when(mockAttributes.getValue(anyString())).thenReturn(null);
        // WHEN
        Model result = importAction.buildCurrentModel(mockInterpretationContext, "import", mockAttributes);
        // THEN
        assertNotNull(result, "The returned model should not be null even if attribute is missing");
        assertTrue(result instanceof ImportModel, "The returned model should still be an ImportModel");
        ImportModel importModel = (ImportModel) result;
        assertNull(importModel.getClassName(), "ImportModel className should be null when the XML attribute is absent");
        verify(mockAttributes, times(1)).getValue(anyString());
    }

    /* -------------------------------------------------------------
     *  Parameterised tests for the normal / edge‑case attribute values
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] class attribute = \"{0}\" → expected model className = \"{1}\"")
    @MethodSource("provideAttributeValues")
    void buildCurrentModel_variousAttributeValues(String attributeValue, String expectedClassName) {
        // GIVEN
        when(mockAttributes.getValue(anyString())).thenReturn(attributeValue);
        // WHEN
        Model result = importAction.buildCurrentModel(mockInterpretationContext, "import", mockAttributes);
        // THEN
        assertNotNull(result, "Resulting model must not be null");
        assertTrue(result instanceof ImportModel, "Result should be an ImportModel");
        ImportModel importModel = (ImportModel) result;
        assertEquals(expectedClassName, importModel.getClassName(), "ImportModel#getClassName() should return the exact value supplied by Attributes");
        // Verify that exactly one call to getValue was performed.
        verify(mockAttributes, times(1)).getValue(anyString());
    }

    @Test
    void buildCurrentModel_nullAttributes_throwsNullPointerException() {
        // GIVEN
        Attributes nullAttributes = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> importAction.buildCurrentModel(mockInterpretationContext, "import", nullAttributes), "Passing a null Attributes argument must result in NPE");
    }

    @Test
    void buildCurrentModel_attributesThrowException_propagatesException() {
        // GIVEN
        when(mockAttributes.getValue(anyString())).thenThrow(new IllegalStateException("boom"));
        // WHEN / THEN
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> importAction.buildCurrentModel(mockInterpretationContext, "import", mockAttributes), "Exception from Attributes#getValue should propagate unchanged");
        assertEquals("boom", thrown.getMessage());
    }
}