package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.joran.conditional.Condition;
import org.codehaus.commons.compiler.CompileException;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link PropertyEvalScriptBuilder}.
 *
 * The tests cover:
 * <ul>
 *   <li>Successful compilation of a valid boolean script.</li>
 *   <li>Evaluation of simple literal scripts (true / false).</li>
 *   <li>Evaluation of a comparison expression.</li>
 *   <li>Propagation of a {@link CompileException} when the script cannot be compiled.</li>
 * </ul>
 *
 * A minimal in‑memory {@link PropertyContainer} implementation is provided
 * ( {@code SimplePropertyContainer}) because the library does not expose a
 * public concrete class suitable for the tests.  The builder does not make
 * use of the container for the scripts exercised here, but the constructor
 * requires a non‑null instance.
 */
public class PropertyEvalScriptBuilderTest {

    /**
     * Very small {@link PropertyContainer} implementation backed by a {@link HashMap}.
     * Only the methods required by the interface are implemented; the default
     * {@code addSubstitutionProperties(Properties)} method is not needed for the
     * current test scenarios.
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
     * Helper that builds a {@link Condition} from the supplied script.
     *
     * @param script a Java boolean expression (without the surrounding {@code return ...;}
     * @return a compiled {@link Condition}
     */
    private Condition buildCondition(String script) throws Exception {
        PropertyContainer pc = new SimplePropertyContainer();
        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(pc);
        // No need for a real Context – the builder will pass {@code null} as the second
        // argument to {@code setPropertyContainers}.  This is acceptable for the
        // compilation/evaluation tests.
        return builder.build(script);
    }

    @Test
    public void testBuildAndEvaluate_TrueLiteral() throws Exception {
        Condition condition = buildCondition("true");
        assertNotNull("Condition instance must not be null", condition);
        assertTrue("The script \"true\" should evaluate to true", condition.evaluate());
    }

    @Test
    public void testBuildAndEvaluate_FalseLiteral() throws Exception {
        Condition condition = buildCondition("false");
        assertNotNull(condition);
        assertFalse("The script \"false\" should evaluate to false", condition.evaluate());
    }

    @Test
    public void testBuildAndEvaluate_ComparisonExpression() throws Exception {
        // 1 == 1 evaluates to true, 1 == 2 evaluates to false.
        Condition trueCondition = buildCondition("1 == 1");
        Condition falseCondition = buildCondition("1 == 2");

        assertTrue("Expression \"1 == 1\" should be true", trueCondition.evaluate());
        assertFalse("Expression \"1 == 2\" should be false", falseCondition.evaluate());
    }

    @Test(expected = CompileException.class)
    public void testBuild_InvalidScript_ThrowsCompileException() throws Exception {
        // This script is not a valid Java expression and must trigger a CompileException.
        buildCondition("this_is_not_a_valid_java_expression");
    }

    @Test
    public void testBuild_ComplexBooleanExpression() throws Exception {
        // A more elaborate expression using logical operators.
        Condition condition = buildCondition("(5 > 3) && (2 < 4) || false");
        assertTrue("Complex boolean expression should evaluate to true", condition.evaluate());
    }

    @Test
    public void testBuild_NullScript_ThrowsIllegalArgumentException() {
        // The builder does not guard against null; Janino will throw a NullPointerException
        // wrapped as a CompileException.  The test verifies that an exception is raised.
        try {
            buildCondition(null);
            fail("Expected an exception when script is null");
        } catch (Exception e) {
            // Janino throws a CompileException with a cause of NullPointerException.
            assertTrue("Root cause should be NullPointerException",
                    e instanceof CompileException && e.getCause() instanceof NullPointerException);
        }
    }
}
