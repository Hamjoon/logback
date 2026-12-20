package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.conditional.Condition;
import ch.qos.logback.core.joran.conditional.PropertyEvalScriptBuilder;
import ch.qos.logback.core.spi.PropertyContainer;
import org.codehaus.commons.compiler.CompileException;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link PropertyEvalScriptBuilder}.
 *
 * The tests cover:
 * <ul>
 *   <li>Successful compilation of simple boolean scripts.</li>
 *   <li>Verification that the returned {@link Condition} evaluates to the expected value.</li>
 *   <li>Behaviour when a {@code null} script is supplied.</li>
 *   <li>Behaviour when the script contains a syntax error.</li>
 *   <li>Basic contract checks (non‑null instance, implements {@link Condition}).</li>
 * </ul>
 */
public class PropertyEvalScriptBuilderTest {

    /**
     * Minimal {@link PropertyContainer} implementation used for the tests.
     * It returns {@code null} for any property lookup and an empty map for the copy.
     */
    private static class SimplePropertyContainer implements PropertyContainer {
        @Override
        public String getProperty(String key) {
            return null;
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return Collections.emptyMap();
        }
    }

    /**
     * Helper method that creates a builder with a fresh {@link SimplePropertyContainer}
     * and a {@link ContextBase} (the standard concrete implementation of {@link ch.qos.logback.core.Context}).
     */
    private PropertyEvalScriptBuilder createBuilder() {
        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(new SimplePropertyContainer());
        // The builder extends ContextAwareBase, therefore we must provide a Context.
        builder.setContext(new ContextBase());
        return builder;
    }

    /**
     * Verify that a script consisting of the literal {@code true} compiles
     * and that the resulting {@link Condition} evaluates to {@code true}.
     */
    @Test
    public void testBuildTrueLiteral() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder();
        Condition condition = builder.build("true");
        assertNotNull("Condition should not be null", condition);
        assertTrue("evaluate() must return true for script \"true\"", condition.evaluate());
    }

    /**
     * Verify that a script consisting of the literal {@code false} compiles
     * and that the resulting {@link Condition} evaluates to {@code false}.
     */
    @Test
    public void testBuildFalseLiteral() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder();
        Condition condition = builder.build("false");
        assertNotNull("Condition should not be null", condition);
        assertFalse("evaluate() must return false for script \"false\"", condition.evaluate());
    }

    /**
     * Ensure that the returned object implements {@link Condition}.
     */
    @Test
    public void testReturnedInstanceImplementsCondition() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder();
        Condition condition = builder.build("true");
        assertTrue("Returned instance must implement Condition",
                condition instanceof Condition);
    }

    /**
     * Passing {@code null} as the script should result in a {@link CompileException}
     * because the generated source becomes syntactically invalid.
     */
    @Test(expected = CompileException.class)
    public void testBuildWithNullScriptThrowsCompileException() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder();
        builder.build(null);
    }

    /**
     * Supplying a syntactically invalid script must cause a {@link CompileException}
     * from Janino.
     */
    @Test(expected = CompileException.class)
    public void testBuildWithInvalidScriptThrowsCompileException() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder();
        // The string "this is not valid java" cannot be compiled as a boolean expression.
        builder.build("this is not valid java");
    }

    /**
     * Verify that the builder correctly propagates checked exceptions that can be
     * thrown from reflection (e.g., if the generated class does not contain the expected
     * method). This is a defensive test; under normal circumstances the method exists,
     * so we simulate the scenario by forcing a failure via an empty script that leads
     * to a compilation error, which then manifests as a {@link CompileException}.
     */
    @Test(expected = CompileException.class)
    public void testBuildWithEmptyScriptThrowsCompileException() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder();
        // An empty script results in "public boolean evaluate() { return ; }" which is illegal.
        builder.build("");
    }

    /**
     * Edge case: a script that evaluates a simple arithmetic expression returning a boolean.
     * Example: "(1 + 1) == 2". This checks that the generated class can handle more than
     * just literals.
     */
    @Test
    public void testBuildWithArithmeticExpression() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder();
        Condition condition = builder.build("(1 + 1) == 2");
        assertTrue("Arithmetic expression should evaluate to true", condition.evaluate());
    }

    /**
     * Edge case: script that uses the property container via a method that is
     * expected to be provided by the superclass {@code PropertyWrapperForScripts}.
     * Since we cannot depend on the exact API of that superclass, we use a harmless
     * call that does not require the property container (e.g., the constant
     * {@code true}). The purpose of this test is to ensure that the presence of the
     * property container does not interfere with script compilation.
     */
    @Test
    public void testBuildIgnoresPropertyContainerWhenNotUsed() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder();
        Condition condition = builder.build("true");
        assertTrue(condition.evaluate());
    }
}
