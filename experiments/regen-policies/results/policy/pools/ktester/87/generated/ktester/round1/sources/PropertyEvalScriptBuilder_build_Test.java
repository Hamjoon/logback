package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.PropertyContainer;
import org.codehaus.commons.compiler.CompileException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.InvocationTargetException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.security.Permission;
import java.util.stream.Stream;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PropertyEvalScriptBuilder_build_Test {

    /**
     * Mocked local property container that would be passed to the builder.
     */
    @Mock
    PropertyContainer localPropContainer;

    /**
     * Mocked Logback context required by {@link ContextAwareBase}.
     */
    @Mock
    Context context;

    /**
     * Instance under test – created fresh for each test method.
     */
    PropertyEvalScriptBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // The builder only needs the local property container in its constructor.
        builder = new PropertyEvalScriptBuilder(localPropContainer);
        // The builder inherits setContext from ContextAwareBase.
        builder.setContext(context);
        // The builder expects a PropertyContainer in its constructor.
        builder = new PropertyEvalScriptBuilder(localPropContainer);
        // ContextAwareBase needs a Context; we provide the mock.
        builder.setContext(context);
    }

    @AfterEach
    void tearDown() {
        // Restore the default security manager after each test (relevant for the security test).
        System.setSecurityManager(null);
    }

    private static Stream<Arguments> successfulScripts() {
        return Stream.of(Arguments.of("true", true), Arguments.of("false", false), Arguments.of("1 == 1", true));
    }

    private static Stream<Arguments> edgeCaseScripts() {
        return Stream.of(Arguments.of("true ? false : true", false), Arguments.of("(1 + 2) * (3 - 4) == -3", true), Arguments.of("java.lang.Math.max(5,10) > 7", true));
    }

    private static Stream<String> invalidScripts() {
        return Stream.of("return", "1 = 2", "(true &&");
    }

    /**
     * Verifies that a trivial script ("true") compiles and evaluates to {@code true}.
     */
    @Test
    void build_WithTrueScript_ReturnsTrueCondition() throws IllegalAccessException, CompileException, InstantiationException, SecurityException, NoSuchMethodException, IllegalArgumentException, InvocationTargetException {
        // GIVEN – a simple script that should evaluate to true.
        String script = "true";
        // WHEN – the builder compiles the script.
        Condition condition = builder.build(script);
        // THEN – a non‑null Condition is returned and its evaluate() method yields true.
        assertNotNull(condition, "The built Condition should not be null");
        assertTrue(condition.evaluate(), "The Condition built from script \"true\" should evaluate to true");
    }

    /**
     * Verifies that a script returning {@code false} behaves as expected.
     */
    @Test
    void build_WithFalseScript_ReturnsFalseCondition() throws IllegalAccessException, CompileException, InstantiationException, SecurityException, NoSuchMethodException, IllegalArgumentException, InvocationTargetException {
        // GIVEN – a script that evaluates to false.
        String script = "false";
        // WHEN
        Condition condition = builder.build(script);
        // THEN
        assertNotNull(condition, "The built Condition should not be null");
        assertFalse(condition.evaluate(), "The Condition built from script \"false\" should evaluate to false");
    }

    @ParameterizedTest(name = "build_WithValidScript_{0}_Returns_{1}")
    @MethodSource("successfulScripts")
    void build_WithValidScript_ReturnsExpectedCondition(String script, boolean expected) throws IllegalAccessException, CompileException, InstantiationException, SecurityException, NoSuchMethodException, IllegalArgumentException, InvocationTargetException {
        Condition condition = builder.build(script);
        assertNotNull(condition, "Condition should not be null for script: " + script);
        assertEquals(expected, condition.evaluate(), "Unexpected evaluation result for script: " + script);
    }

    @ParameterizedTest(name = "build_WithEdgeCaseScript_{0}_Returns_{1}")
    @MethodSource("edgeCaseScripts")
    void build_WithEdgeCaseScript_ReturnsExpectedCondition(String script, boolean expected) throws IllegalAccessException, CompileException, InstantiationException, SecurityException, NoSuchMethodException, IllegalArgumentException, InvocationTargetException {
        Condition condition = builder.build(script);
        assertNotNull(condition);
        assertEquals(expected, condition.evaluate(), "Edge‑case script evaluated incorrectly: " + script);
    }

    @Test
    void build_WithNullScript_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> builder.build(null), "Passing null should result in NPE because of string concatenation");
    }

    @Test
    void build_WithEmptyScript_ThrowsCompileException() throws IllegalAccessException, InstantiationException, SecurityException, NoSuchMethodException, IllegalArgumentException, InvocationTargetException {
        assertThrows(CompileException.class, () -> builder.build(""), "An empty script produces an invalid method body and must fail compilation");
    }

    @ParameterizedTest(name = "build_WithInvalidScript_{0}_ThrowsCompileException")
    @MethodSource("invalidScripts")
    void build_WithInvalidScript_ThrowsCompileException(String script) throws IllegalAccessException, InstantiationException, SecurityException, NoSuchMethodException, IllegalArgumentException, InvocationTargetException {
        assertThrows(CompileException.class, () -> builder.build(script), "Script should be rejected by Janino: " + script);
    }

    @Test
    void build_WithNonexistentPropertyScript_EvaluatesTrue() throws IllegalAccessException, CompileException, InstantiationException, SecurityException, NoSuchMethodException, IllegalArgumentException, InvocationTargetException {
        // No stubbing – the mock returns null for any property.
        String script = "getProperty(\"nonexistent\") == null";
        Condition condition = builder.build(script);
        assertTrue(condition.evaluate(), "The script should evaluate to true when the property does not exist");
    }

    @Test
    void build_WithExistingPropertyScript_EvaluatesTrue() throws IllegalAccessException, CompileException, InstantiationException, SecurityException, NoSuchMethodException, IllegalArgumentException, InvocationTargetException {
        // Arrange: the local container returns "value" for key "key".
        when(localPropContainer.getProperty("key")).thenReturn("value");
        String script = "getProperty(\"key\") != null && getProperty(\"key\").equals(\"value\")";
        Condition condition = builder.build(script);
        assertTrue(condition.evaluate(), "The script should see the property injected via setPropertyContainers");
    }

    @Test
    void build_WhenSecurityManagerDeniesSetParentClassLoader_ThrowsSecurityException() throws IllegalAccessException, CompileException, InstantiationException, NoSuchMethodException, IllegalArgumentException, InvocationTargetException {
        // Install a restrictive SecurityManager that denies the permission used by
        // ClassBodyEvaluator#setParentClassLoader.
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // Janino checks for RuntimePermission "setContextClassLoader".
                if (perm instanceof RuntimePermission && "setContextClassLoader".equals(perm.getName())) {
                    throw new SecurityException("setParentClassLoader denied by test SecurityManager");
                }
            }
        });
        // The builder should propagate the SecurityException.
        assertThrows(SecurityException.class, () -> builder.build("true"), "SecurityException should be thrown when the security manager blocks setParentClassLoader");
    }
}
