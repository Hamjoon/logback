package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import org.codehaus.commons.compiler.CompileException;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import static org.junit.Assert.*;

public class PropertyEvalScriptBuilderTest {

    /**
     * Minimal in‑memory implementation of {@link PropertyContainer}.  It stores
     * key/value pairs in a {@link HashMap} and fulfills the contract required by
     * {@link PropertyEvalScriptBuilder}.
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
            // Return a shallow copy to protect internal state.
            return new HashMap<>(map);
        }

        @Override
        public void addSubstitutionProperties(Properties props) {
            for (String name : props.stringPropertyNames()) {
                addSubstitutionProperty(name, props.getProperty(name));
            }
        }
    }

    /**
     * Helper that creates a builder with a fresh {@link SimplePropertyContainer}
     * and (optionally) a dummy {@link Context}.  The {@link Context} is not
     * required for the script evaluation itself, but the builder passes it to
     * the generated class via reflection, therefore we set it to {@code null}
     * to keep the test lightweight.
     */
    private PropertyEvalScriptBuilder createBuilder() {
        SimplePropertyContainer container = new SimplePropertyContainer();
        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(container);
        // No real Context is needed – the generated script does not use it.
        builder.setContext(null);
        return builder;
    }

    @Test
    public void build_simpleTrueExpression_evaluatesTrue() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder();

        // The script fragment that will be wrapped as "return <script>;"
        String script = "1 == 1";

        Condition condition = builder.build(script);
        assertNotNull("Condition instance must not be null", condition);
        assertTrue("The expression '1 == 1' should evaluate to true", condition.evaluate());
    }

    @Test
    public void build_simpleFalseExpression_evaluatesFalse() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder();

        String script = "1 == 2";

        Condition condition = builder.build(script);
        assertNotNull(condition);
        assertFalse("The expression '1 == 2' should evaluate to false", condition.evaluate());
    }

    @Test
    public void build_booleanLiteralTrue_evaluatesTrue() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder();

        String script = "true";

        Condition condition = builder.build(script);
        assertTrue("Literal 'true' must evaluate to true", condition.evaluate());
    }

    @Test
    public void build_booleanLiteralFalse_evaluatesFalse() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder();

        String script = "false";

        Condition condition = builder.build(script);
        assertFalse("Literal 'false' must evaluate to false", condition.evaluate());
    }

    @Test(expected = CompileException.class)
    public void build_invalidScript_throwsCompileException() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder();

        // This is not a valid Java expression and must cause a compilation failure.
        String invalidScript = "this is not valid java";

        // The call is expected to throw CompileException.
        builder.build(invalidScript);
    }

    @Test
    public void build_withPropertyContainer_canAccessPropertiesInScript() throws Exception {
        // Arrange a property container with a known key/value pair.
        SimplePropertyContainer container = new SimplePropertyContainer();
        container.addSubstitutionProperty("myKey", "myValue");

        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(container);
        builder.setContext(null);

        // The generated subclass of PropertyWrapperForScripts inherits a method
        // named getProperty(String) that delegates to the supplied PropertyContainer.
        // We therefore use that method in the script.
        String script = "getProperty(\"myKey\").equals(\"myValue\")";

        Condition condition = builder.build(script);
        assertTrue("Script should evaluate to true when the property is present", condition.evaluate());
    }

    @Test
    public void build_withNullContext_doesNotThrow() throws Exception {
        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(new SimplePropertyContainer());
        // Explicitly set a null context to verify the reflective call tolerates it.
        builder.setContext(null);

        String script = "true";

        // No exception must be thrown even though the generated class receives a null
        // second argument for the setPropertyContainers method.
        Condition condition = builder.build(script);
        assertTrue(condition.evaluate());
    }

    @Test
    public void mapField_isInitialisedAndMutable() {
        PropertyEvalScriptBuilder builder = createBuilder();

        // The builder exposes its internal map (package‑private) – we can access it
        // directly because the test resides in the same package.
        assertNotNull("Internal map must be initialised", builder.map);
        assertTrue("Map should be empty initially", builder.map.isEmpty());

        // Mutate the map and verify the change is reflected.
        builder.map.put("testKey", "testValue");
        assertEquals("testValue", builder.map.get("testKey"));
    }
}
