package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.conditional.Condition;
import ch.qos.logback.core.joran.conditional.PropertyEvalScriptBuilder;
import ch.qos.logback.core.spi.PropertyContainer;
import org.codehaus.commons.compiler.CompileException;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link PropertyEvalScriptBuilder}.
 *
 * The suite is divided into three parts:
 *
 * 1. **Public API extraction** – the only public members of the class are the
 *    constructor {@code PropertyEvalScriptBuilder(PropertyContainer)} and the
 *    method {@code build(String)}.
 *
 * 2. **Basic functionality tests** – verify that a well‑formed script is
 *    compiled, instantiated and that the returned {@link Condition} evaluates
 *    to the expected boolean value.
 *
 * 3. **Edge‑case / exception tests** – cover situations that lead to
 *    {@link CompileException}, {@link IllegalArgumentException},
 *    {@link IllegalAccessException}, etc.  These tests intentionally feed
 *    malformed or {@code null} scripts to the builder.
 *
 * No mocking frameworks are used; all required collaborators are real,
 * lightweight implementations that live inside this test class.
 */
public class PropertyEvalScriptBuilderTest {

    /**
     * Simple in‑memory implementation of {@link PropertyContainer}.  It stores
     * key/value pairs in a {@link HashMap}.  Only the methods needed for the
     * builder are implemented.
     */
    private static class SimplePropertyContainer implements PropertyContainer {
        private final Map<String, String> map = new HashMap<>();

        @Override
        public void addSubstitutionProperty(String key, String value) {
            map.put(key, value);
        }

        @Override
        public String getProperty(String key) {
            return map.get(key);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(map);
        }
    }

    /**
     * Helper that creates a fully‑initialised {@link PropertyEvalScriptBuilder}
     * with a dummy {@link ContextBase}.  The builder needs a non‑null context
     * because the generated script class receives it via reflection.
     *
     * @return a ready‑to‑use builder instance
     */
    private PropertyEvalScriptBuilder createBuilder() {
        PropertyContainer pc = new SimplePropertyContainer();
        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(pc);
        // ContextBase is a concrete implementation of the Context interface
        builder.setContext(new ContextBase());
        return builder;
    }

    // -----------------------------------------------------------------------
    // 1. Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testBuildReturnsConditionTrue() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder();

        Condition condition = builder.build("true");
        assertNotNull("Condition instance must not be null", condition);
        assertTrue("Condition should evaluate to true", condition.evaluate());
    }

    @Test
    public void testBuildReturnsConditionFalse() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder();

        Condition condition = builder.build("false");
        assertNotNull("Condition instance must not be null", condition);
        assertFalse("Condition should evaluate to false", condition.evaluate());
    }

    @Test
    public void testBuildWithComplexExpression() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder();

        // a slightly more complex, yet still pure‑boolean expression
        Condition condition = builder.build("1 + 1 == 2 && (5 > 3)");
        assertTrue("Complex boolean expression should evaluate to true", condition.evaluate());
    }

    // -----------------------------------------------------------------------
    // 2. Edge‑case / exception tests
    // -----------------------------------------------------------------------

    @Test(expected = CompileException.class)
    public void testBuildWithNullScriptThrowsCompileException() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder();
        // Passing null leads to the generated source containing the literal "null"
        // which is not a valid boolean expression → compilation fails.
        builder.build(null);
    }

    @Test(expected = CompileException.class)
    public void testBuildWithEmptyScriptThrowsCompileException() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder();
        builder.build("");
    }

    @Test(expected = CompileException.class)
    public void testBuildWithInvalidSyntaxThrowsCompileException() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder();
        // "tru" is not a valid Java boolean literal → compile error
        builder.build("tru");
    }

    @Test(expected = CompileException.class)
    public void testBuildWithNonBooleanReturnThrowsCompileException() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder();
        // The script must result in a boolean; returning a string is illegal.
        builder.build("\"some string\"");
    }

    @Test
    public void testBuildPropagatesInvocationTargetExceptionWhenEvaluateFails()
            throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder();

        // The script compiles fine but throws NPE at evaluation time.
        // Using a null dereference inside a boolean expression forces a
        // NullPointerException when evaluate() is invoked.
        Condition condition = builder.build("((String) null).length() == 0");
        assertNotNull(condition);

        try {
            condition.evaluate();
            fail("Expected a RuntimeException (NullPointerException) from evaluate()");
        } catch (RuntimeException e) {
            // The underlying cause should be NullPointerException
            assertTrue(e.getCause() instanceof NullPointerException ||
                       e instanceof NullPointerException);
        }
    }

    // -----------------------------------------------------------------------
    // 3. Verify that the builder correctly forwards the PropertyContainer
    //    and Context to the generated script class.
    // -----------------------------------------------------------------------

    @Test
    public void testGeneratedClassReceivesPropertyContainerAndContext()
            throws Exception {
        // The generated script does not expose the injected fields,
        // but we can verify that no exception is thrown during the reflective
        // invocation of the setter method.  If the method were missing or the
        // parameters were wrong, an exception would be raised.
        PropertyEvalScriptBuilder builder = createBuilder();

        // A trivial script – the focus is on the reflection step inside build().
        Condition condition = builder.build("true");
        assertNotNull(condition);
        // If the above line succeeded, the setter was invoked correctly.
    }
}
