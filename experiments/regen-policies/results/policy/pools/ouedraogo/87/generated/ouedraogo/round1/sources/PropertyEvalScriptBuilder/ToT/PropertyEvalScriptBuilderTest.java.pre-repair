package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.conditional.PropertyEvalScriptBuilder;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.conditional.Condition;
import org.codehaus.commons.compiler.CompileException;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link PropertyEvalScriptBuilder}.
 *
 * <p>Only the public API that is visible in the supplied source code and the
 * signatures of the dependent interfaces/classes may be used.  No mocking
 * frameworks are employed – simple in‑memory stub implementations are provided
 * for the required {@link PropertyContainer} and {@link Context} interfaces.</p>
 */
public class PropertyEvalScriptBuilderTest {

    /**
     * A minimal, mutable {@link PropertyContainer} implementation used in the
     * tests.  It stores the properties in a regular {@link HashMap}.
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
            return Collections.unmodifiableMap(new HashMap<>(map));
        }
    }

    /**
     * In Logback the {@code Context} interface extends {@code PropertyContainer}.
     * For the purpose of these tests a very small implementation that simply
     * re‑uses the {@link SimplePropertyContainer} logic is sufficient.
     */
    private static class SimpleContext extends SimplePropertyContainer implements Context {
        // No additional behaviour required for the current test suite.
    }

    /**
     * Helper that creates a {@link PropertyEvalScriptBuilder} with a fresh
     * {@link SimplePropertyContainer} and a {@link SimpleContext} attached as
     * the builder's context.
     */
    private PropertyEvalScriptBuilder newBuilder() {
        SimplePropertyContainer localContainer = new SimplePropertyContainer();
        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(localContainer);
        SimpleContext ctx = new SimpleContext();
        // ContextAwareBase (the superclass) provides the setContext method.
        builder.setContext(ctx);
        return builder;
    }

    @Test
    public void evaluateTrueScript_returnsTrue() throws Exception {
        PropertyEvalScriptBuilder builder = newBuilder();
        Condition condition = builder.build("true");
        assertTrue("The script \"true\" must evaluate to true", condition.evaluate());
    }

    @Test
    public void evaluateFalseScript_returnsFalse() throws Exception {
        PropertyEvalScriptBuilder builder = newBuilder();
        Condition condition = builder.build("false");
        assertFalse("The script \"false\" must evaluate to false", condition.evaluate());
    }

    @Test
    public void evaluateComplexLogicalExpression_returnsTrue() throws Exception {
        PropertyEvalScriptBuilder builder = newBuilder();
        // A Java expression that mixes relational and logical operators.
        String script = "1 == 1 && (2 > 1 || 3 < 2)";
        Condition condition = builder.build(script);
        assertTrue("The complex logical script should evaluate to true", condition.evaluate());
    }

    @Test(expected = CompileException.class)
    public void buildWithInvalidScript_throwsCompileException() throws Exception {
        PropertyEvalScriptBuilder builder = newBuilder();
        // This is not a valid Java boolean expression and must cause Janino to fail.
        builder.build("this is not valid java code");
    }
}
