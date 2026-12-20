package ch.qos.logback.core.joran.conditional;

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
import java.util.stream.Stream;
import ch.qos.logback.core.Context;

@ExtendWith(MockitoExtension.class)
class PropertyEvalScriptBuilder_build_Test {

    /**
     * The builder under test.
     */
    private PropertyEvalScriptBuilder builder;

    /**
     * Mocked local property container that is passed to the builder's constructor.
     */
    @Mock
    private PropertyContainer localPropContainer;

    /**
     * Mocked Logback context – required because the builder (via ContextAwareBase) injects it
     * into the generated {@link Condition} instance.
     */
    @Mock
    private Context context;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test and inject the mocked context.
        builder = new PropertyEvalScriptBuilder(localPropContainer);
        builder.setContext(context);
    }

    /**
     * Supplies a stream of valid scripts together with the boolean value they
     * are expected to produce.
     */
    private static Stream<Arguments> validScriptProvider() {
        return Stream.of(// literals
        Arguments.of("true", true), Arguments.of("false", false), // simple equality
        Arguments.of("1 == 1", true), // logical operators
        Arguments.of("true && false", false), Arguments.of("true || false", true), // unary operator
        Arguments.of("!true", false), // null comparison
        Arguments.of("null == null", true), // parentheses
        Arguments.of("((true))", true), // numeric comparisons
        Arguments.of("1 > 2", false), Arguments.of("5 >= 5", true), // ternary operator
        Arguments.of("true ? false : true", false));
    }

    /**
     * Supplies scripts that are malformed, empty, whitespace‑only, or
     * non‑boolean expressions.
     */
    private static Stream<Arguments> invalidScriptProvider() {
        return Stream.of(// completely invalid Java
        Arguments.of("this is not valid java"), // abrupt termination
        Arguments.of("true &&"), // empty / whitespace
        Arguments.of(""), Arguments.of("   "), // non‑boolean literals
        Arguments.of("42"), Arguments.of("\"string\""));
    }

    /**
     * Verify that a simple script that evaluates to {@code true} produces a
     * {@link Condition} whose {@code evaluate()} method returns {@code true}.
     */
    @Test
    void build_trueScript_returnsTrueCondition() throws IllegalAccessException, CompileException, InstantiationException, SecurityException, NoSuchMethodException, IllegalArgumentException, InvocationTargetException {
        // GIVEN – a script that always returns true
        String script = "true";
        // WHEN – the builder compiles the script
        Condition condition = builder.build(script);
        // THEN – the returned instance is not null and evaluates to true
        assertNotNull(condition, "The built Condition should not be null");
        assertTrue(condition.evaluate(), "Condition built from script \"true\" should evaluate to true");
    }

    /**
     * Verify that a script that evaluates to {@code false} yields a {@link Condition}
     * whose {@code evaluate()} method returns {@code false}.
     */
    @Test
    void build_falseScript_returnsFalseCondition() throws IllegalAccessException, CompileException, InstantiationException, SecurityException, NoSuchMethodException, IllegalArgumentException, InvocationTargetException {
        // GIVEN – a script that always returns false
        String script = "false";
        // WHEN
        Condition condition = builder.build(script);
        // THEN
        assertNotNull(condition, "The built Condition should not be null");
        assertFalse(condition.evaluate(), "Condition built from script \"false\" should evaluate to false");
    }

    /**
     * Verify that the generated {@link Condition} receives the two
     * {@link PropertyContainer} arguments (local and context) via the
     * {@code setPropertyContainers} method.  Because the generated class is
     * created at runtime we cannot spy on it directly; instead we check that the
     * method does not throw and that the builder correctly forwards the mocked
     * containers (the absence of an exception is sufficient for this unit test).
     */
    @Test
    void build_invokesSetPropertyContainersWithoutError() throws IllegalAccessException, CompileException, InstantiationException, SecurityException, NoSuchMethodException, IllegalArgumentException, InvocationTargetException {
        // GIVEN – a trivial script
        String script = "true";
        // WHEN – building the condition should succeed and internally call
        // setPropertyContainers(localPropContainer, context). If the method were
        // missing or the arguments were of wrong type, an exception would be
        // thrown, causing the test to fail.
        Condition condition = builder.build(script);
        // THEN – the condition is created; no further assertions are required
        assertNotNull(condition, "Condition should be created successfully");
    }

    /**
     * Parameterized test that verifies a range of valid scripts compile
     * successfully and that the resulting {@link Condition#evaluate()} method
     * returns the expected boolean value.
     */
    @ParameterizedTest(name = "[{index}] script=\"{0}\" → expected={1}")
    @MethodSource("validScriptProvider")
    void build_validScripts_evaluateCorrectly(String script, boolean expectedResult) throws IllegalAccessException, CompileException, InstantiationException, SecurityException, NoSuchMethodException, IllegalArgumentException, InvocationTargetException {
        // WHEN – the builder compiles the script and creates a Condition
        Condition condition = builder.build(script);
        // THEN – the instance is non‑null and evaluates to the expected result
        assertNotNull(condition, "The built Condition should not be null");
        assertEquals(expectedResult, condition.evaluate(), () -> "Condition built from script \"" + script + "\" should evaluate to " + expectedResult);
    }

    /**
     * Parameterized test that ensures a {@link CompileException} is thrown for
     * syntactically invalid scripts.
     */
    @ParameterizedTest(name = "[{index}] invalid script=\"{0}\"")
    @MethodSource("invalidScriptProvider")
    void build_invalidScripts_throwsCompileException(String script) throws IllegalAccessException, InstantiationException, SecurityException, NoSuchMethodException, IllegalArgumentException, InvocationTargetException {
        // WHEN / THEN – building the script must fail with CompileException
        assertThrows(CompileException.class, () -> builder.build(script), () -> "Expected CompileException for script: \"" + script + "\"");
    }

    /**
     * Verifies that a script which compiles but throws an exception when
     * evaluated propagates the original exception (e.g., {@link ArithmeticException}).
     */
    @Test
    void build_scriptCausingArithmeticException_throwsWhenEvaluated() throws IllegalAccessException, CompileException, InstantiationException, SecurityException, NoSuchMethodException, IllegalArgumentException, InvocationTargetException {
        // GIVEN – a script that divides by zero at runtime
        String script = "1/0 == 0";
        // WHEN – the script is compiled successfully
        Condition condition = builder.build(script);
        assertNotNull(condition, "Condition should be created");
        // THEN – invoking evaluate() must throw ArithmeticException
        assertThrows(ArithmeticException.class, condition::evaluate, "Evaluating script \"1/0 == 0\" should raise ArithmeticException");
    }

    /**
     * The generated {@link Condition} receives two {@link PropertyContainer}
     * arguments via {@code setPropertyContainers}. If either argument is {@code null},
     * the reflective invocation is expected to wrap the resulting {@link NullPointerException}
     * in an {@link InvocationTargetException}.
     */
    @Test
    void build_nullPropertyContainers_throwsInvocationTargetException() throws IllegalAccessException, CompileException, InstantiationException, SecurityException, NoSuchMethodException, IllegalArgumentException, InvocationTargetException {
        // Builder with a null local property container and a null context
        PropertyEvalScriptBuilder nullBuilder = new PropertyEvalScriptBuilder(null);
        nullBuilder.setContext(null);
        // WHEN / THEN – building should fail with InvocationTargetException
        assertThrows(InvocationTargetException.class, () -> nullBuilder.build("true"), "When PropertyContainer arguments are null, setPropertyContainers should cause InvocationTargetException");
    }
}
