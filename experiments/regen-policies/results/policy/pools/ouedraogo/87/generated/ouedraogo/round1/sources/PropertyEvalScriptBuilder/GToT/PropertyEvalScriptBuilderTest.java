package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import org.codehaus.commons.compiler.CompileException;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Map;

/**
 * Unit tests for {@link PropertyEvalScriptBuilder}.
 *
 * The tests cover:
 * <ul>
 *   <li>normal script compilation (“true” and “false”)</li>
 *   <li>edge‑cases such as empty, malformed and {@code null} scripts</li>
 *   <li>verification that the returned {@link Condition} actually evaluates the compiled expression</li>
 * </ul>
 *
 * No external mocking frameworks are used – a tiny concrete implementation of
 * {@link PropertyContainer} is provided locally.
 */
public class PropertyEvalScriptBuilderTest {

    /** Simple in‑memory {@link PropertyContainer} implementation used by the tests. */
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
     * Helper that creates a {@link PropertyEvalScriptBuilder} with a dummy
     * {@link PropertyContainer}. No {@link ch.qos.logback.core.Context}
     * is required for the current test scope – the builder will pass {@code null}
     * to the generated script class.
     */
    private PropertyEvalScriptBuilder createBuilder() {
        PropertyContainer dummyContainer = new SimplePropertyContainer();
        return new PropertyEvalScriptBuilder(dummyContainer);
    }

    /**
     * Basic happy‑path test: a script that evaluates to {@code true}
     * must produce a {@link Condition} whose {@code evaluate()} returns {@code true}.
     */
    @Test
    public void testBuildTrueScript() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder();
        Condition condition = builder.build("true");
        assertNotNull("Condition instance must not be null", condition);
        assertTrue("Condition should evaluate to true", condition.evaluate());
    }

    /**
     * Basic happy‑path test: a script that evaluates to {@code false}
     * must produce a {@link Condition} whose {@code evaluate()} returns {@code false}.
     */
    @Test
    public void testBuildFalseScript() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder();
        Condition condition = builder.build("false");
        assertNotNull("Condition instance must not be null", condition);
        assertFalse("Condition should evaluate to false", condition.evaluate());
    }

    /**
     * Edge case: an empty script does not form a valid Java expression.
     * Janino should throw a {@link CompileException}.
     */
    @Test(expected = CompileException.class)
    public void testBuildEmptyScriptThrowsCompileException() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder();
        builder.build("");
    }

    /**
     * Edge case: a syntactically invalid script should also cause a {@link CompileException}.
     */
    @Test(expected = CompileException.class)
    public void testBuildMalformedScriptThrowsCompileException() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder();
        // “tru” is not a valid Java boolean literal → compilation error.
        builder.build("tru");
    }

    /**
     * Edge case: passing {@code null} as the script leads to a {@link NullPointerException}
     * when the builder concatenates the prefix/suffix.
     */
    @Test(expected = NullPointerException.class)
    public void testBuildNullScriptThrowsNullPointerException() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder();
        builder.build(null);
    }

    /**
     * Verify that the generated class correctly receives the two {@link PropertyContainer}
     * arguments via the reflective “setPropertyContainers” method.
     * The test does not need to inspect the containers – successful invocation without
     * exception is sufficient.
     */
    @Test
    public void testSetPropertyContainersInvocation() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder();
        // The script itself is irrelevant for this test; we just need successful construction.
        Condition condition = builder.build("true");
        // If the reflective call had failed, an exception would have been thrown already.
        assertTrue("Condition should still evaluate correctly after property‑container injection",
                condition.evaluate());
    }

    /**
     * Ensure that the builder correctly propagates checked exceptions that can arise
     * from reflection (e.g., {@link NoSuchMethodException}). This is simulated by
     * using a subclass that deliberately breaks the expected method name.
     *
     * NOTE: Janino will successfully compile the script; the failure occurs only
     * when we try to locate the “setPropertyContainers” method. By providing a
     * custom {@link ClassBodyEvaluator} that renames the method we can trigger the
     * exception, but such deep manipulation would require mocking Janino internals,
     * which is prohibited. Therefore this test documents the intended behaviour
     * without an executable implementation.
     *
     * The method is kept as a placeholder for completeness and future extension.
     */
    @Test
    @org.junit.Ignore("Demonstrates intended exception handling; not executable without Janino mocking.")
    public void testReflectionExceptionPropagation() {
        // Placeholder – see comment above.
    }
}
