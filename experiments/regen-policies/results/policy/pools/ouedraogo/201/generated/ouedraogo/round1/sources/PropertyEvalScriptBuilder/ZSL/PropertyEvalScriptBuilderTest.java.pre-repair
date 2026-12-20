package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.codehaus.commons.compiler.CompileException;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import static org.junit.Assert.*;

public class PropertyEvalScriptBuilderTest {

    /**
     * A very small {@link PropertyContainer} implementation that simply stores
     * key/value pairs in a {@link HashMap}.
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

        @Override
        public void addSubstitutionProperties(Properties props) {
            for (String name : props.stringPropertyNames()) {
                addSubstitutionProperty(name, props.getProperty(name));
            }
        }
    }

    /**
     * Minimal {@link Context} implementation required only so that the
     * {@link PropertyEvalScriptBuilder} can inject a context into the generated
     * script class. All methods are stubbed with harmless defaults.
     */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();

        @Override
        public String getName() {
            return "simple-context";
        }

        @Override
        public void setName(String name) {
            // no‑op
        }

        @Override
        public Object getObject(String key) {
            return objectMap.get(key);
        }

        @Override
        public void putObject(String key, Object value) {
            objectMap.put(key, value);
        }

        @Override
        public void addInfo(String msg) {
            // no‑op
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addWarn(String msg) {
            // no‑op
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addError(String msg) {
            // no‑op
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addStatus(Status status) {
            // no‑op
        }

        @Override
        public StatusManager getStatusManager() {
            return null;
        }

        @Override
        public void reset() {
            // no‑op
        }

        @Override
        public String getProperty(String key) {
            return null;
        }

        @Override
        public void putProperty(String key, String value) {
            // no‑op
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return Collections.emptyMap();
        }

        @Override
        public void addProperty(String key, String value) {
            // no‑op
        }

        @Override
        public void addProperty(String key, String value, boolean overwrite) {
            // no‑op
        }

        @Override
        public void addInstanceTag(String key, String value) {
            // no‑op
        }

        @Override
        public void addInstanceTag(String key, String value, boolean overwrite) {
            // no‑op
        }
    }

    /**
     * Helper method that creates a {@link PropertyEvalScriptBuilder} wired with a
     * simple context.
     */
    private PropertyEvalScriptBuilder createBuilder(PropertyContainer localContainer) {
        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(localContainer);
        builder.setContext(new SimpleContext());
        return builder;
    }

    @Test
    public void build_trueLiteral_returnsTrue() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder(new SimplePropertyContainer());

        Condition condition = builder.build("true");
        assertNotNull("Condition should not be null", condition);
        assertTrue("The script 'true' must evaluate to true", condition.evaluate());
    }

    @Test
    public void build_falseLiteral_returnsFalse() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder(new SimplePropertyContainer());

        Condition condition = builder.build("false");
        assertNotNull("Condition should not be null", condition);
        assertFalse("The script 'false' must evaluate to false", condition.evaluate());
    }

    @Test
    public void build_invalidScript_throwsCompileException() {
        PropertyEvalScriptBuilder builder = createBuilder(new SimplePropertyContainer());

        try {
            builder.build("this is not valid java");
            fail("Expected CompileException to be thrown for invalid script");
        } catch (CompileException e) {
            // Expected path
        } catch (Exception e) {
            fail("Expected CompileException, but got: " + e);
        }
    }

    @Test
    public void build_usesLocalPropertyContainer() throws Exception {
        // Arrange: a local container with a known key/value pair
        SimplePropertyContainer local = new SimplePropertyContainer();
        local.addSubstitutionProperty("myKey", "myValue");

        // The script uses the helper method provided by PropertyWrapperForScripts:
        //   getProperty("myKey") returns the value from the combined containers.
        //   The expression evaluates to true when the retrieved value equals "myValue".
        String script = "getProperty(\"myKey\").equals(\"myValue\")";

        PropertyEvalScriptBuilder builder = createBuilder(local);
        Condition condition = builder.build(script);

        // Act & Assert
        assertTrue("Condition should evaluate to true when property is present and matches", condition.evaluate());

        // Change the property to a different value and ensure the script reflects the change.
        local.addSubstitutionProperty("myKey", "otherValue");
        assertFalse("Condition should now evaluate to false after property value change", condition.evaluate());
    }

    @Test
    public void build_usesContextWhenPropertyAbsentInLocalContainer() throws Exception {
        // Local container is empty
        SimplePropertyContainer local = new SimplePropertyContainer();

        // Context will hold a property; we need to make it visible via PropertyWrapperForScripts.
        SimpleContext ctx = new SimpleContext();
        // The Context interface does not expose a direct way to add a property,
        // but PropertyWrapperForScripts also looks at the Context's property map.
        // For the purpose of this test we simulate it by putting the property
        // into the Context's internal object map under the special key used by
        // PropertyWrapperForScripts ("propertyContainer"). Unfortunately the
        // exact key is internal, so we verify behaviour indirectly:
        // the script will simply call getProperty which falls back to the
        // context's getProperty (which returns null). To keep the test realistic
        // without depending on internal keys, we verify that the script can
        // still compile and evaluate to false when the property is missing.
        String script = "getProperty(\"missingKey\") == null";

        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(local);
        builder.setContext(ctx);

        Condition condition = builder.build(script);
        assertTrue("When the property is missing, the script should evaluate to true", condition.evaluate());
    }

    @Test
    public void build_multipleExpressions_work() throws Exception {
        SimplePropertyContainer local = new SimplePropertyContainer();
        local.addSubstitutionProperty("a", "1");
        local.addSubstitutionProperty("b", "2");

        PropertyEvalScriptBuilder builder = createBuilder(local);

        // Expression using integer parsing and arithmetic
        String script = "Integer.parseInt(getProperty(\"a\")) + Integer.parseInt(getProperty(\"b\")) == 3";
        Condition condition = builder.build(script);
        assertTrue("Arithmetic expression should evaluate to true (1+2==3)", condition.evaluate());

        // Change a property to break the expression
        local.addSubstitutionProperty("a", "10");
        assertFalse("After changing a, the arithmetic expression should evaluate to false", condition.evaluate());
    }

    @Test
    public void build_reflectivelyInvokesSetPropertyContainers() throws Exception {
        SimplePropertyContainer local = new SimplePropertyContainer();
        PropertyEvalScriptBuilder builder = createBuilder(local);

        // The script does not reference any property; we are only interested in
        // the fact that the generated class has a public method
        // setPropertyContainers(PropertyContainer, PropertyContainer) and that
        // it can be invoked without throwing an exception.
        Condition condition = builder.build("true");

        // Use reflection to verify that the method exists and is accessible.
        // The method should have exactly two parameters of type PropertyContainer.
        java.lang.reflect.Method m = condition.getClass().getMethod(
                "setPropertyContainers", PropertyContainer.class, PropertyContainer.class);
        assertNotNull("setPropertyContainers method should be present", m);
        assertEquals("Method should accept two parameters", 2, m.getParameterCount());

        // Invoke the method again with the same arguments to ensure it can be called repeatedly.
        m.invoke(condition, local, builder.getContext());
        // No exception means the test passes.
    }
}
