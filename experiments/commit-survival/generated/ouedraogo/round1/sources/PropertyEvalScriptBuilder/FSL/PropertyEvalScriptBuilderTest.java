package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import org.codehaus.commons.compiler.CompileException;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class PropertyEvalScriptBuilderTest {

    /**
     * Minimal stub of the class that the generated script extends.
     * The real Logback class supplies a {@code setPropertyContainers} method
     * and a {@code getProperty} helper that the script can call.
     */
    public static class PropertyWrapperForScripts {
        private PropertyContainer local;
        private PropertyContainer context;

        public void setPropertyContainers(PropertyContainer local, PropertyContainer context) {
            this.local = local;
            this.context = context;
        }

        /**
         * Scripts may call {@code getProperty("key")} – we first look into the
         * local container, then the context container.
         */
        protected String getProperty(String key) {
            if (local != null) {
                String v = local.getProperty(key);
                if (v != null) {
                    return v;
                }
            }
            if (context != null) {
                return context.getProperty(key);
            }
            return null;
        }
    }

    /** Simple {@link PropertyContainer} implementation backed by a Map. */
    private static class SimplePropertyContainer implements PropertyContainer {
        private final Map<String, String> map;

        SimplePropertyContainer(Map<String, String> map) {
            this.map = new HashMap<>(map);
        }

        @Override
        public String getProperty(String key) {
            return map.get(key);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return Collections.unmodifiableMap(map);
        }
    }

    /** Dummy {@link Context} – we only need an instance, no behaviour. */
    private static class DummyContext extends Context {
        // No additional behaviour required for the tests.
    }

    /**
     * Helper that builds a {@link PropertyEvalScriptBuilder} with a dummy
     * context already attached.
     */
    private PropertyEvalScriptBuilder builderWithContext(PropertyContainer local) {
        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(local);
        builder.setContext(new DummyContext()); // context may be null but we set it for completeness
        return builder;
    }

    @Test
    public void testBuildSimpleTrueScript() throws Exception {
        PropertyEvalScriptBuilder builder = builderWithContext(new SimplePropertyContainer(Collections.emptyMap()));
        Condition condition = builder.build("true");
        assertTrue("The script 'true' must evaluate to true", condition.evaluate());
    }

    @Test
    public void testBuildSimpleFalseScript() throws Exception {
        PropertyEvalScriptBuilder builder = builderWithContext(new SimplePropertyContainer(Collections.emptyMap()));
        Condition condition = builder.build("false");
        assertFalse("The script 'false' must evaluate to false", condition.evaluate());
    }

    @Test
    public void testBuildUsingLocalPropertyContainer() throws Exception {
        // Prepare a property container that knows the key "myKey" -> "myValue"
        Map<String, String> props = new HashMap<>();
        props.put("myKey", "myValue");
        PropertyContainer local = new SimplePropertyContainer(props);

        PropertyEvalScriptBuilder builder = builderWithContext(local);

        // The generated script calls the protected helper getProperty(...)
        String script = "getProperty(\"myKey\").equals(\"myValue\")";
        Condition condition = builder.build(script);

        assertTrue("The condition should be true when the property matches", condition.evaluate());

        // Change the underlying map to a different value and verify the condition becomes false
        props.put("myKey", "other");
        assertFalse("After changing the property value the condition must become false",
                condition.evaluate());
    }

    @Test
    public void testBuildUsingBothContainers() throws Exception {
        // Local container does NOT contain the key, context container does.
        PropertyContainer local = new SimplePropertyContainer(Collections.emptyMap());

        // Create a second container that will be injected as the *context* container.
        Map<String, String> ctxProps = new HashMap<>();
        ctxProps.put("ctxKey", "ctxValue");
        PropertyContainer ctx = new SimplePropertyContainer(ctxProps);

        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(local);
        builder.setContext(new DummyContext() {
            // Override the getProperty method of ContextAwareBase to return our second container.
            @Override
            public PropertyContainer getPropertyContainer() {
                // This method does not exist in the real API; we expose it only for the test
                // via a custom subclass. The generated script will receive this container
                // through the setPropertyContainers call (second argument).
                return ctx;
            }
        });

        // The script uses getProperty which should resolve via the context container.
        Condition condition = builder.build("getProperty(\"ctxKey\").equals(\"ctxValue\")");
        assertTrue("The condition must read the property from the context container", condition.evaluate());
    }

    @Test
    public void testBuildInvalidScriptThrowsCompileException() {
        PropertyEvalScriptBuilder builder = builderWithContext(new SimplePropertyContainer(Collections.emptyMap()));
        String invalidScript = "this is not a valid java expression";

        try {
            builder.build(invalidScript);
            fail("Expected CompileException because the script is syntactically invalid");
        } catch (CompileException e) {
            // Expected path
            assertTrue(e.getMessage().contains("syntax"));
        } catch (Exception e) {
            fail("Expected CompileException but got: " + e);
        }
    }

    @Test
    public void testBuildNullLocalContainerDoesNotFail() throws Exception {
        // Passing a null local PropertyContainer is legal – the generated script may still work.
        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(null);
        builder.setContext(new DummyContext());

        Condition condition = builder.build("true");
        assertTrue("Even with a null local container the condition must evaluate to true", condition.evaluate());
    }
}
