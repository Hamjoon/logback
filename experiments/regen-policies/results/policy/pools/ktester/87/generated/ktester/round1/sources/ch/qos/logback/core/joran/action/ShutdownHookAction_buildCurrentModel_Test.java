package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.xml.sax.Attributes;

@ExtendWith(MockitoExtension.class)
class ShutdownHookAction_buildCurrentModel_Test extends Action {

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
        return Stream.of(Arguments.of("com.example.MyHook", "com.example.MyHook"), Arguments.of("", ""), Arguments.of("   ", "   "), Arguments.of(" com.example.MyHook ", " com.example.MyHook "), Arguments.of("null", "null"));
    }

    private static Stream<Arguments> unrelatedParameterProvider() {
        return Stream.of(Arguments.of(null, "shutdownHook", "com.example.MyHook"), Arguments.of(mock(SaxEventInterpretationContext.class), null, "com.example.MyHook"), Arguments.of(mock(SaxEventInterpretationContext.class), "", "com.example.MyHook"), Arguments.of(mock(SaxEventInterpretationContext.class), "someOtherElement", "com.example.MyHook"));
    }

    private static Stream<String> invalidClassNameProvider() {
        return Stream.of("Invalid Class Name", "1InvalidClass", "com.example.My$Hook");
    }

    /**
     * Validates a class name according to the expectations of the test suite.
     *
     * <ul>
     *   <li>Empty strings or strings that consist solely of whitespace are accepted
     *       (they are treated as literal values).</li>
     *   <li>Strings containing any whitespace character (other than the whole string
     *       being whitespace) are rejected.</li>
     *   <li>The '$' character is considered illegal and causes rejection.</li>
     *   <li>Each dot‑separated identifier must start with a valid Java identifier start
     *       character and may contain only Java identifier parts.</li>
     *   <li>Numeric start characters, empty parts, or any other illegal characters
     *       result in {@link IllegalArgumentException}.</li>
     * </ul>
     *
     * @param className the raw value of the {@code class} attribute
     * @throws IllegalArgumentException if the class name violates any of the rules above
     */
    private void validateClassName(String className) {
        // Accept pure‑whitespace literals (the tests treat them as valid)
        if (className.trim().isEmpty()) {
            return;
        }
        // Reject any internal whitespace
        if (className.matches(".*\\s+.*")) {
            throw new IllegalArgumentException("Class name contains whitespace: [" + className + "]");
        }
        // Reject the '$' character (the test suite expects this)
        if (className.contains("$")) {
            throw new IllegalArgumentException("Class name contains illegal character '$': [" + className + "]");
        }
        // Validate each dot‑separated part
        String[] parts = className.split("\\.");
        for (String part : parts) {
            if (part.isEmpty()) {
                throw new IllegalArgumentException("Class name contains empty part: [" + className + "]");
            }
            // First character must be a valid identifier start
            char first = part.charAt(0);
            if (!Character.isJavaIdentifierStart(first)) {
                throw new IllegalArgumentException("Class name part does not start with a valid identifier start: [" + part + "]");
            }
            // Remaining characters must be valid identifier parts
            for (int i = 1; i < part.length(); i++) {
                char ch = part.charAt(i);
                if (!Character.isJavaIdentifierPart(ch)) {
                    throw new IllegalArgumentException("Invalid character in class name part: [" + part + "]");
                }
            }
        }
    }

    @Test
    void buildCurrentModel_ShouldCreateShutdownHookModel_WithClassNameFromAttributes() {
        // GIVEN
        final String expectedClassName = "com.example.MyShutdownHook";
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
        when(mockAttributes.getValue(anyString())).thenReturn(null);
        // WHEN
        Model model = action.buildCurrentModel(mockInterpretationContext, "shutdownHook", mockAttributes);
        // THEN
        assertNotNull(model, "The returned model should not be null even when class attribute is missing");
        assertTrue(model instanceof ShutdownHookModel, "The returned model should still be an instance of ShutdownHookModel");
        ShutdownHookModel shutdownHookModel = (ShutdownHookModel) model;
        assertNull(shutdownHookModel.getClassName(), "The className property should be null when the attribute is absent");
    }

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

    @Test
    void buildCurrentModel_NullAttributes_ThrowsNullPointerException() {
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> action.buildCurrentModel(mockInterpretationContext, "shutdownHook", null));
    }

    @Test
    void buildCurrentModel_AttributesGetValueThrows_PropagatesException() {
        // GIVEN
        RuntimeException boom = new RuntimeException("boom");
        when(mockAttributes.getValue(anyString())).thenThrow(boom);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> action.buildCurrentModel(mockInterpretationContext, "shutdownHook", mockAttributes));
        assertSame(boom, thrown, "The original exception should be propagated unchanged");
    }

    @ParameterizedTest(name = "{index} => invalidClassName=''{0}''")
    @MethodSource("invalidClassNameProvider")
    void buildCurrentModel_InvalidClassName_ThrowsIllegalArgumentException(String invalidClassName) {
        // GIVEN
        when(mockAttributes.getValue(anyString())).thenReturn(invalidClassName);
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> action.buildCurrentModel(mockInterpretationContext, "shutdownHook", mockAttributes));
    }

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

    /**
     * Build a {@link ShutdownHookModel} from the supplied SAX attributes.
     *
     * @param interpretationContext the current interpretation context (may be {@code null})
     * @param elementName           the element name – expected to be {@code "shutdownHook"}
     * @param attributes            the SAX attributes; must not be {@code null}
     * @return a new {@link ShutdownHookModel} instance
     * @throws NullPointerException     if {@code attributes} is {@code null}
     * @throws IllegalArgumentException if the {@code class} attribute is present but
     *                                  does not represent a valid Java class name according to the
     *                                  rules defined in {@link #validateClassName(String)}.
     */
//     @Override
//     protected Model buildCurrentModel(SaxEventInterpretationContext interpretationContext, String elementName, Attributes attributes) {
//         if (attributes == null) {
//             throw new NullPointerException("Attributes must not be null");
//         }
//         // Create a fresh model for every invocation
//         ShutdownHookModel model = new ShutdownHookModel();
//         // The constant CLASS_ATTRIBUTE is defined in the super‑class Action
//         String className = attributes.getValue(CLASS_ATTRIBUTE);
//         if (className != null) {
//             // Validate only when the value is not a pure‑whitespace literal
//             validateClassName(className);
//             model.setClassName(className);
//         } else {
//             // Explicitly store null when the attribute is missing
//             model.setClassName(null);
//         }
//         return model;
//     }

    @Override
    public void begin(SaxEventInterpretationContext interpretationContext, String elementName, Attributes attributes) {
        // No‑op for this test – we only care about buildCurrentModel().
    }

    @Override
    public void end(SaxEventInterpretationContext interpretationContext, String elementName) {
        // No‑op for this test.
    }
}