package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.joran.conditional.Condition;
import org.codehaus.commons.compiler.CompileException;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import static org.junit.Assert.*;

public class PropertyEvalScriptBuilderTest {

    /**
     * Minimal {@link PropertyContainer} implementation that stores properties in a {@link HashMap}.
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

        @Override
        public void addSubstitutionProperties(Properties props) {
            for (String name : props.stringPropertyNames()) {
                map.put(name, props.getProperty(name));
            }
        }
    }

    /**
     * Helper that builds a {@link Condition} from the supplied script.
     */
    private Condition buildCondition(String script) throws IllegalAccessException, CompileException,
            InstantiationException, NoSuchMethodException, InvocationTargetException {
        PropertyContainer dummyContainer = new SimplePropertyContainer();
        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(dummyContainer);
        // No Context is required for the tests – the builder will pass {@code null}
        return builder.build(script);
    }

    @Test
    public void build_trueScript_evaluatesToTrue() throws Exception {
        Condition condition = buildCondition("true");
        assertNotNull("Condition instance must not be null", condition);
        assertTrue("Script \"true\" should evaluate to true", condition.evaluate());
    }

    @Test
    public void build_falseScript_evaluatesToFalse() throws Exception {
        Condition condition = buildCondition("false");
        assertNotNull("Condition instance must not be null", condition);
        assertFalse("Script \"false\" should evaluate to false", condition.evaluate());
    }

    @Test
    public void build_scriptUsingPropertyContainer_returnsExpectedResult() throws Exception {
        // Prepare a property container with a known key/value pair
        SimplePropertyContainer container = new SimplePropertyContainer();
        container.addSubstitutionProperty("myKey", "myValue");

        // Build a script that reads the property via the inherited getProperty method
        // (the generated class extends PropertyWrapperForScripts which supplies getProperty)
        String script = "getProperty(\"myKey\").equals(\"myValue\")";

        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(container);
        Condition condition = builder.build(script);

        assertNotNull("Condition instance must not be null", condition);
        assertTrue("The script should evaluate to true when the property matches", condition.evaluate());

        // Change the property and verify that the script now evaluates to false
        container.addSubstitutionProperty("myKey", "otherValue");
        assertFalse("After changing the property the script should evaluate to false",
                condition.evaluate());
    }

    @Test
    public void build_invalidScript_throwsCompileException() {
        try {
            buildCondition("this is not valid java");
            fail("Expected CompileException due to invalid script");
        } catch (CompileException e) {
            // Expected outcome – the Janino compiler could not compile the malformed script.
            assertTrue(e.getMessage().contains("syntax"));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    @Test
    public void build_nullLocalPropertyContainer_throwsNullPointerException() {
        // The builder itself does not validate the constructor argument,
        // but Janino will try to call the generated method setPropertyContainers,
        // which expects a non‑null first argument. Verify that a NPE is thrown.
        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(null);
        try {
            builder.build("true");
            fail("Expected NullPointerException because local PropertyContainer is null");
        } catch (NullPointerException e) {
            // Expected – the generated class attempts to use the null container.
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }
}
