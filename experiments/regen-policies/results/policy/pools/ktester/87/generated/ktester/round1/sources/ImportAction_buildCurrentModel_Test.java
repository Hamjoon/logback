package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImportModel;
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
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ImportAction_buildCurrentModel_Test {

    // -------------------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    SaxEventInterpreter mockInterpreter;

    @Mock
    Attributes mockAttributes;

    ImportAction importAction;

    SaxEventInterpretationContext interpretationContext;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ImportAction for each test
        importAction = new ImportAction();
        // Build a fresh interpretation context using the mocked Context and
        // SaxEventInterpreter. The constructor of SaxEventInterpretationContext
        // does not perform any heavy work, so we can safely instantiate it.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    /**
     * Supplies the different combinations of attribute values used by the
     * parameterised test above.
     *
     * @return a stream of arguments: (value returned by {@code Attributes#getValue},
     *         expected result of {@code ImportModel#getClassName})
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> attributeValueProvider() {
        return Stream.of(// normal case
        arguments("com.example.MyClass", "com.example.MyClass"), // empty string case
        arguments("", ""), // missing attribute case
        arguments(null, null));
    }

    @Test
    void buildCurrentModel_shouldCreateImportModelAndSetClassName() {
        // GIVEN
        final String expectedClassName = "com.example.MyClass";
        // The attribute name used by ImportAction is "class".  This matches the
        // constant defined in the superclass (BaseModelAction.CLASS_ATTRIBUTE).
        when(mockAttributes.getValue("class")).thenReturn(expectedClassName);
        // WHEN
        Model model = importAction.buildCurrentModel(interpretationContext, "import", mockAttributes);
        // THEN
        assertNotNull(model, "The returned model must not be null");
        assertTrue(model instanceof ImportModel, "The model should be an instance of ImportModel");
        ImportModel importModel = (ImportModel) model;
        assertEquals(expectedClassName, importModel.getClassName(), "ImportModel should contain the class name supplied via the XML attribute");
    }

    @Test
    void buildCurrentModel_shouldHandleMissingClassAttributeGracefully() {
        // GIVEN
        // Simulate the absence of the "class" attribute – getValue returns null
        when(mockAttributes.getValue("class")).thenReturn(null);
        // WHEN
        Model model = importAction.buildCurrentModel(interpretationContext, "import", mockAttributes);
        // THEN
        assertNotNull(model, "The returned model must not be null even when the attribute is missing");
        assertTrue(model instanceof ImportModel, "The model should still be an ImportModel");
        ImportModel importModel = (ImportModel) model;
        assertNull(importModel.getClassName(), "When the class attribute is missing, ImportModel#getClassName() should return null");
    }

    /**
     * Verifies that {@code buildCurrentModel} creates an {@link ImportModel}
     * and stores the value obtained from the XML {@code class} attribute.
     *
     * The test is parameterised to cover:
     * <ul>
     *   <li>a regular class name</li>
     *   <li>an empty string</li>
     *   <li>a missing attribute (null return)</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] attributeValue=''{0}'' → expectedClassName=''{1}''")
    @MethodSource("attributeValueProvider")
    void buildCurrentModel_setsClassNameAccordingToAttribute(String attributeValue, String expectedClassName) {
        // GIVEN
        when(mockAttributes.getValue("class")).thenReturn(attributeValue);
        // WHEN
        Model model = importAction.buildCurrentModel(interpretationContext, "import", mockAttributes);
        // THEN
        assertNotNull(model, "The returned model must never be null");
        assertTrue(model instanceof ImportModel, "The method must return an ImportModel (subclass of Model)");
        ImportModel importModel = (ImportModel) model;
        assertEquals(expectedClassName, importModel.getClassName(), "ImportModel#getClassName() should reflect the value returned by Attributes#getValue");
    }

    /**
     * The implementation directly invokes {@code attributes.getValue(...)}.
     * Supplying {@code null} for the {@code Attributes} parameter must therefore
     * result in a {@link NullPointerException}.
     */
    @Test
    void buildCurrentModel_nullAttributes_throwsNullPointerException() {
        // GIVEN
        Attributes nullAttributes = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> importAction.buildCurrentModel(interpretationContext, "import", nullAttributes), "Passing a null Attributes reference should cause a NullPointerException");
    }

    /**
     * Confirms that the method returns a concrete {@link ImportModel} rather
     * than a bare {@link Model} instance.
     */
    @Test
    void buildCurrentModel_returnsImportModelInstance() {
        // GIVEN
        when(mockAttributes.getValue("class")).thenReturn("any.ClassName");
        // WHEN
        Model model = importAction.buildCurrentModel(interpretationContext, "import", mockAttributes);
        // THEN
        assertNotNull(model, "Returned model must not be null");
        assertTrue(model instanceof ImportModel, "Returned model should be an instance of ImportModel (subclass of Model)");
    }
}
