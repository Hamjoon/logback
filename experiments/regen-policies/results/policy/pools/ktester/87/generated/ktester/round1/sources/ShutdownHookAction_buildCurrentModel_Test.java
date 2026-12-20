package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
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
class ShutdownHookAction_buildCurrentModel_Test {

    private ShutdownHookAction action;

    @Mock
    private SaxEventInterpretationContext mockInterpretationContext;

    @Mock
    private Attributes mockAttributes;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the class under test before each test
        action = new ShutdownHookAction();
    }

    private static Stream<Arguments> validClassAttributeProvider() {
        return Stream.of(// normal value
        Arguments.of("com.example.MyHook", "com.example.MyHook"), // empty string
        Arguments.of("", ""), // whitespace only (preserved)
        Arguments.of("   ", "   "), // surrounding spaces (preserved)
        Arguments.of(" com.example.MyHook ", " com.example.MyHook "), // literal "null" string (should be stored as literal)
        Arguments.of("null", "null"));
    }

    private static Stream<Arguments> unrelatedParameterProvider() {
        return Stream.of(Arguments.of(null, "shutdownHook", "com.example.MyHook"), Arguments.of(mock(SaxEventInterpretationContext.class), null, "com.example.MyHook"), Arguments.of(mock(SaxEventInterpretationContext.class), "", "com.example.MyHook"), Arguments.of(mock(SaxEventInterpretationContext.class), "someOtherElement", "com.example.MyHook"));
    }

    private static Stream<String> invalidClassNameProvider() {
        return Stream.of(// spaces inside
        "Invalid Class Name", // starts with digit
        "1InvalidClass", // illegal '$' in middle (assuming validator rejects)
        "com.example.My$Hook");
    }

    @Test
    void buildCurrentModel_ShouldCreateShutdownHookModel_WithClassNameFromAttributes() {
        // GIVEN
        final String expectedClassName = "com.example.MyShutdownHook";
        // The constant CLASS_ATTRIBUTE is defined in BaseModelAction; its value is "class"
        // We simply stub getValue for any string to return the expected value.
        when(mockAttributes.getValue(anyString())).thenReturn(expectedClassName);
        // WHEN
        Model model = action.buildCurrentModel(mockInterpretationContext, "shutdownHook", mockAttributes);
        // THEN
        assertNotNull(model, "The returned model should not be null");
        assertTrue(model instanceof ShutdownHookModel, "The returned model should be an instance of ShutdownHookModel");
        ShutdownHookModel shutdownHookModel = (ShutdownHookModel) model;
        assertEquals(expectedClassName, shutdownHookModel.getClassName(), "The className property of the model should match the attribute value");
    }

    @Test
    void buildCurrentModel_ShouldHandleMissingClassAttributeGracefully() {
        // GIVEN
        // Simulate the attribute not being present (getValue returns null)
        when(mockAttributes.getValue(anyString())).thenReturn(null);
        // WHEN
        Model model = action.buildCurrentModel(mockInterpretationContext, "shutdownHook", mockAttributes);
        // THEN
        assertNotNull(model, "The returned model should not be null even when class attribute is missing");
        assertTrue(model instanceof ShutdownHookModel, "The returned model should still be an instance of ShutdownHookModel");
        ShutdownHookModel shutdownHookModel = (ShutdownHookModel) model;
        assertNull(shutdownHookModel.getClassName(), "The className property should be null when the attribute is absent");
    }

    /* -------------------------------------------------------------
     *  Parameterized tests for valid CLASS attribute values
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => classAttr=''{0}'', expected=''{1}''")
    @MethodSource("validClassAttributeProvider")
    void buildCurrentModel_ValidClassAttribute_ReturnsModelWithClassName(String classAttrValue, String expectedClassName) {
        // GIVEN
        when(mockAttributes.getValue(anyString())).thenReturn(classAttrValue);
        // WHEN
        Model model = action.buildCurrentModel(mockInterpretationContext, "shutdownHook", mockAttributes);
        // THEN
        assertNotNull(model, "Model must not be null");
        assertTrue(model instanceof ShutdownHookModel, "Model must be a ShutdownHookModel");
        ShutdownHookModel shutdownHookModel = (ShutdownHookModel) model;
        assertEquals(expectedClassName, shutdownHookModel.getClassName(), "Class name stored in model does not match expected value");
    }

    /* -------------------------------------------------------------
     *  Test for missing CLASS attribute (Attributes#getValue returns null)
     * ------------------------------------------------------------- */
    @Test
    void buildCurrentModel_MissingClassAttribute_ReturnsModelWithNullClassName() {
        // GIVEN
        when(mockAttributes.getValue(anyString())).thenReturn(null);
        // WHEN
        Model model = action.buildCurrentModel(mockInterpretationContext, "shutdownHook", mockAttributes);
        // THEN
        assertNotNull(model);
        assertTrue(model instanceof ShutdownHookModel);
        assertNull(((ShutdownHookModel) model).getClassName(), "Class name should be null when attribute is missing");
    }

    /* -------------------------------------------------------------
     *  Tests that unrelated parameters do not affect the outcome
     * ------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("unrelatedParameterProvider")
    void buildCurrentModel_UnrelatedParameters_DoNotAffectResult(SaxEventInterpretationContext ctx, String name, String classAttrValue) {
        // GIVEN
        when(mockAttributes.getValue(anyString())).thenReturn(classAttrValue);
        // WHEN
        Model model = action.buildCurrentModel(ctx, name, mockAttributes);
        // THEN
        assertNotNull(model);
        assertTrue(model instanceof ShutdownHookModel);
        assertEquals(classAttrValue, ((ShutdownHookModel) model).getClassName());
    }

    /* -------------------------------------------------------------
     *  Null Attributes argument – expect NullPointerException
     * ------------------------------------------------------------- */
    @Test
    void buildCurrentModel_NullAttributes_ThrowsNullPointerException() {
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> action.buildCurrentModel(mockInterpretationContext, "shutdownHook", null));
    }

    /* -------------------------------------------------------------
     *  Attributes#getValue throws unchecked exception – it should propagate
     * ------------------------------------------------------------- */
    @Test
    void buildCurrentModel_AttributesGetValueThrows_PropagatesException() {
        // GIVEN
        RuntimeException boom = new RuntimeException("boom");
        when(mockAttributes.getValue(anyString())).thenThrow(boom);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> action.buildCurrentModel(mockInterpretationContext, "shutdownHook", mockAttributes));
        assertSame(boom, thrown, "The original exception should be propagated unchanged");
    }

    /* -------------------------------------------------------------
     *  Invalid class name formats – expect IllegalArgumentException from model setter
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => invalidClassName=''{0}''")
    @MethodSource("invalidClassNameProvider")
    void buildCurrentModel_InvalidClassName_ThrowsIllegalArgumentException(String invalidClassName) {
        // GIVEN
        when(mockAttributes.getValue(anyString())).thenReturn(invalidClassName);
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> action.buildCurrentModel(mockInterpretationContext, "shutdownHook", mockAttributes));
    }

    /* -------------------------------------------------------------
     *  Ensure each invocation returns a distinct model instance
     * ------------------------------------------------------------- */
    @Test
    void buildCurrentModel_TwoCalls_ReturnDifferentInstances() {
        // GIVEN
        when(mockAttributes.getValue(anyString())).thenReturn("com.example.MyHook");
        // WHEN
        Model first = action.buildCurrentModel(mockInterpretationContext, "shutdownHook", mockAttributes);
        Model second = action.buildCurrentModel(mockInterpretationContext, "shutdownHook", mockAttributes);
        // THEN
        assertNotSame(first, second, "Two calls should produce distinct model objects");
        assertEquals(((ShutdownHookModel) first).getClassName(), ((ShutdownHookModel) second).getClassName(), "Both models should contain the same class name");
    }
}
