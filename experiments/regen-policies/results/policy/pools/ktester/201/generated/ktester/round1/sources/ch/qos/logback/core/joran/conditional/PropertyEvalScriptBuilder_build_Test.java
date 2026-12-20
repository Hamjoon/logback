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
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.MockedConstruction;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import org.codehaus.janino.ClassBodyEvaluator;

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
     * Mocked Logback context that will be injected via {@code setContext}.
     */
    @Mock
    private Context context;

    /**
     * Helper abstract class used to provoke InstantiationException.
     */
    public static abstract class AbstractCondition extends PropertyWrapperForScripts implements Condition {

        public AbstractCondition() {
        }

        public abstract boolean evaluate();
    }

    /**
     * Helper class with a private constructor to provoke IllegalAccessException.
     */
    public static class PrivateCtorCondition extends PropertyWrapperForScripts implements Condition {

        private PrivateCtorCondition() {
        }

        public boolean evaluate() {
            return true;
        }
    }

    /**
     * Helper class without the required setPropertyContainers method (NoSuchMethodException).
     */
    public static class SimpleCondition implements Condition {

        public SimpleCondition() {
        }

        public boolean evaluate() {
            return true;
        }
    }

    /**
     * Helper class whose setPropertyContainers throws a RuntimeException (InvocationTargetException).
     */
    public static class BadSetMethodCondition extends PropertyWrapperForScripts implements Condition {

        public BadSetMethodCondition() {
        }

        @Override
        public void setPropertyContainers(PropertyContainer pc1, PropertyContainer pc2) {
            throw new RuntimeException("boom in setPropertyContainers");
        }

        public boolean evaluate() {
            return true;
        }
    }

    /**
     * Helper class whose constructor throws a RuntimeException (InvocationTargetException).
     */
    public static class CtorThrowsCondition extends PropertyWrapperForScripts implements Condition {

        public CtorThrowsCondition() {
            throw new RuntimeException("ctor failure");
        }

        public boolean evaluate() {
            return true;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the builder with the mocked local property container.
        builder = new PropertyEvalScriptBuilder(localPropContainer);
        // Inject the mocked context – the builder passes this to the compiled script.
        builder.setContext(context);
        // (the second initialisation was redundant but kept for compatibility)
        builder = new PropertyEvalScriptBuilder(localPropContainer);
        builder.setContext(context);
    }

    /**
     * Verifies that a simple script that evaluates to {@code true}
     * results in a {@link Condition} whose {@code evaluate()} method returns {@code true}.
     */
    @Test
    void build_simpleTrueScript_returnsTrueCondition() throws IllegalAccessException, CompileException, InstantiationException, NoSuchMethodException, InvocationTargetException, IllegalArgumentException, SecurityException, NoSuchMethodException, java.lang.reflect.InvocationTargetException {
        // GIVEN – a script that should evaluate to true
        String script = "true";
        // WHEN – the builder compiles and instantiates the script
        Condition condition = builder.build(script);
        // THEN – a non‑null Condition is returned and its evaluate() yields true
        assertNotNull(condition, "The built Condition should not be null");
        assertTrue(condition.evaluate(), "The evaluate() method of the generated Condition should return true for script \"true\"");
    }

    /**
     * Verifies that a script that evaluates to {@code false}
     * results in a {@link Condition} whose {@code evaluate()} method returns {@code false}.
     */
    @Test
    void build_simpleFalseScript_returnsFalseCondition() throws IllegalAccessException, CompileException, InstantiationException, NoSuchMethodException, InvocationTargetException, IllegalArgumentException, SecurityException {
        // GIVEN – a script that should evaluate to false
        String script = "false";
        // WHEN – the builder compiles and instantiates the script
        Condition condition = builder.build(script);
        // THEN – a non‑null Condition is returned and its evaluate() yields false
        assertNotNull(condition, "The built Condition should not be null");
        assertFalse(condition.evaluate(), "The evaluate() method of the generated Condition should return false for script \"false\"");
    }

    /**
     * Ensures that the builder correctly forwards the {@code PropertyContainer}
     * arguments to the generated script via reflection.
     *
     * <p>We cannot directly observe the reflective call, but we can verify that
     * the generated class is a subclass of {@link PropertyWrapperForScripts},
     * which defines the {@code setPropertyContainers} method. If the method were
     * missing, the build process would fail with a {@link NoSuchMethodException}.</p>
     */
    @Test
    void build_generatedClassHasSetPropertyContainersMethod() throws Exception {
        // GIVEN
        String script = "true";
        // WHEN
        Condition condition = builder.build(script);
        // THEN – the runtime class must declare the expected method
        Class<?> generatedClass = condition.getClass();
        assertDoesNotThrow(() -> generatedClass.getMethod("setPropertyContainers", PropertyContainer.class, PropertyContainer.class), "Generated class should have a method setPropertyContainers(PropertyContainer, PropertyContainer)");
    }

    @ParameterizedTest(name = "[{index}] script=\"{0}\" → evaluate()={1}")
    @CsvSource({ "true, true", "false, false", "'1 == 1', true", "'1 != 2', true", "'3 > 2', true" })
    void build_validScript_returnsConditionWithExpectedResult(String script, boolean expected) throws Exception {
        // WHEN
        Condition condition = builder.build(script);
        // THEN
        assertNotNull(condition, "Condition must not be null");
        assertEquals(expected, condition.evaluate(), () -> "evaluate() should return " + expected + " for script \"" + script + "\"");
    }

    @ParameterizedTest(name = "[{index}] invalid script=\"{0}\"")
    @CsvSource({ "'this is not java'", "'1 +'" })
    void build_invalidScript_throwsCompileException(String script) {
        // Mock ClassBodyEvaluator so that cook(...) throws CompileException
        try (MockedConstruction<ClassBodyEvaluator> mocked = mockConstruction(ClassBodyEvaluator.class, (mock, ctx) -> {
            try {
                doThrow(new CompileException("syntactic error", null)).when(mock).cook(anyString());
            } catch (CompileException e) {
                // unreachable – just satisfying the compiler
            }
        })) {
            assertThrows(CompileException.class, () -> builder.build(script), "A syntactically invalid script must cause CompileException");
        }
    }

    @Test
    void build_nullScript_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> builder.build(null), "Passing a null script should result in IllegalArgumentException");
    }

    @Test
    void build_emptyScript_throwsCompileException() {
        // An empty script results in "return ;" which Janino cannot compile.
        assertThrows(CompileException.class, () -> builder.build(""), "Empty script should cause CompileException");
    }

    @Test
    void build_generatedClassIsAbstract_throwsInstantiationException() {
        try (MockedConstruction<ClassBodyEvaluator> mocked = mockConstruction(ClassBodyEvaluator.class, (mock, ctx) -> {
            when(mock.getClazz()).thenReturn((Class) AbstractCondition.class);
        })) {
            assertThrows(InstantiationException.class, () -> builder.build("true"), "An abstract generated class should cause InstantiationException");
        }
    }

    @Test
    void build_generatedClassHasPrivateConstructor_throwsIllegalAccessException() {
        try (MockedConstruction<ClassBodyEvaluator> mocked = mockConstruction(ClassBodyEvaluator.class, (mock, ctx) -> {
            when(mock.getClazz()).thenReturn((Class) PrivateCtorCondition.class);
        })) {
            assertThrows(IllegalAccessException.class, () -> builder.build("true"), "A generated class with a private default constructor should cause IllegalAccessException");
        }
    }

    @Test
    void build_generatedClassMissingSetPropertyContainers_throwsNoSuchMethodException() {
        try (MockedConstruction<ClassBodyEvaluator> mocked = mockConstruction(ClassBodyEvaluator.class, (mock, ctx) -> {
            when(mock.getClazz()).thenReturn((Class) SimpleCondition.class);
        })) {
            assertThrows(NoSuchMethodException.class, () -> builder.build("true"), "If the generated class does not have setPropertyContainers, NoSuchMethodException is expected");
        }
    }

    @Test
    void build_setPropertyContainersThrows_throwsInvocationTargetException() {
        try (MockedConstruction<ClassBodyEvaluator> mocked = mockConstruction(ClassBodyEvaluator.class, (mock, ctx) -> {
            when(mock.getClazz()).thenReturn((Class) BadSetMethodCondition.class);
        })) {
            assertThrows(InvocationTargetException.class, () -> builder.build("true"), "Exception inside setPropertyContainers should be wrapped in InvocationTargetException");
        }
    }

    @Test
    void build_constructorThrows_throwsInvocationTargetException() {
        try (MockedConstruction<ClassBodyEvaluator> mocked = mockConstruction(ClassBodyEvaluator.class, (mock, ctx) -> {
            when(mock.getClazz()).thenReturn((Class) CtorThrowsCondition.class);
        })) {
            assertThrows(InvocationTargetException.class, () -> builder.build("true"), "Exception thrown by the generated class constructor should be wrapped in InvocationTargetException");
        }
    }
}
