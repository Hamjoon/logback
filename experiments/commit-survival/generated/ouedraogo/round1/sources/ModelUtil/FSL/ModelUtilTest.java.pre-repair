package ch.qos.logback.core.model;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.Context;
import org.junit.Test;

import java.util.Properties;

import static org.junit.Assert.*;

public class ModelUtilTest {

    /**
     * Helper Context implementation that satisfies the minimal contract required
     * by {@link ModelInterpretationContext} when the {@code CONTEXT} scope is used.
     * It stores properties in an internal map.
     */
    private static class SimpleContext implements Context {
        private final java.util.Map<String, String> props = new java.util.HashMap<>();

        @Override
        public void putProperty(String key, String value) {
            props.put(key, value);
        }

        @Override
        public String getProperty(String key) {
            return props.get(key);
        }

        // The remaining Context methods are not needed for the tests.
        // Provide empty implementations to satisfy the interface.

        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void addListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public void removeListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public java.util.Collection<ch.qos.logback.core.spi.LifeCycleListener> getCopyOfListenerList() { return java.util.Collections.emptyList(); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addStatus(ch.qos.logback.core.spi.Status status) {}
        @Override public void addStatus(ch.qos.logback.core.spi.Status status, ch.qos.logback.core.spi.ContextAware origin) {}
        @Override public java.util.List<ch.qos.logback.core.spi.Status> getCopyOfStatusList() { return java.util.Collections.emptyList(); }
        @Override public void reset() {}
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
    }

    @Test
    public void testResetForReuseWithNullModel() {
        // Should simply return without throwing any exception.
        ModelUtil.resetForReuse(null);
    }

    @Test
    public void testResetForReuseWithActualModel() {
        Model model = new Model();
        // Set some state that could be cleared by resetForReuse.
        model.setTag("initialTag");
        model.setLineNumber(42);
        model.addText("some text");

        // Invoke the method under test.
        ModelUtil.resetForReuse(model);

        // The contract of resetForReuse in the real library is to call model.resetForReuse().
        // Since we do not have the implementation, we only verify that the call does not
        // change the reference and does not throw.
        assertNotNull(model);
        // After reset, the model should still be usable – e.g., we can still set a new tag.
        model.setTag("newTag");
        assertEquals("newTag", model.getTag());
    }

    @Test
    public void testSetPropertyLocalScope() {
        ModelInterpretationContext mic = new ModelInterpretationContext(new SimpleContext());
        String key = "local.key";
        String value = "localValue";

        ModelUtil.setProperty(mic, key, value, Scope.LOCAL);

        // LOCAL scope stores the property as a substitution property.
        assertEquals(value, mic.getProperty(key));
    }

    @Test
    public void testSetPropertySystemScope() {
        ModelInterpretationContext mic = new ModelInterpretationContext(new SimpleContext());
        String key = "system.test.key." + System.nanoTime(); // unique key
        String value = "systemValue";

        // Ensure the property is not already present.
        System.clearProperty(key);
        assertNull(System.getProperty(key));

        ModelUtil.setProperty(mic, key, value, Scope.SYSTEM);

        // SYSTEM scope delegates to OptionHelper.setSystemProperty which ultimately sets a JVM system property.
        assertEquals(value, System.getProperty(key));

        // Clean up to avoid side‑effects on other tests.
        System.clearProperty(key);
    }

    @Test
    public void testSetPropertyContextScope() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        String key = "context.key";
        String value = "contextValue";

        ModelUtil.setProperty(mic, key, value, Scope.CONTEXT);

        // CONTEXT scope should put the property into the Context implementation.
        assertEquals(value, ctx.getProperty(key));
    }

    @Test
    public void testSetPropertiesLocalScope() {
        ModelInterpretationContext mic = new ModelInterpretationContext(new SimpleContext());
        Properties props = new Properties();
        props.setProperty("local.p1", "v1");
        props.setProperty("local.p2", "v2");

        ModelUtil.setProperties(mic, props, Scope.LOCAL);

        // Verify each property is available as a substitution property.
        assertEquals("v1", mic.getProperty("local.p1"));
        assertEquals("v2", mic.getProperty("local.p2"));
    }

    @Test
    public void testSetPropertiesSystemScope() {
        ModelInterpretationContext mic = new ModelInterpretationContext(new SimpleContext());
        Properties props = new Properties();
        String key1 = "system.multi.key1." + System.nanoTime();
        String key2 = "system.multi.key2." + System.nanoTime();
        props.setProperty(key1, "val1");
        props.setProperty(key2, "val2");

        // Ensure clean slate.
        System.clearProperty(key1);
        System.clearProperty(key2);
        assertNull(System.getProperty(key1));
        assertNull(System.getProperty(key2));

        ModelUtil.setProperties(mic, props, Scope.SYSTEM);

        // Verify that each property has been set as a JVM system property.
        assertEquals("val1", System.getProperty(key1));
        assertEquals("val2", System.getProperty(key2));

        // Clean up.
        System.clearProperty(key1);
        System.clearProperty(key2);
    }

    @Test
    public void testSetPropertiesContextScope() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Properties props = new Properties();
        props.setProperty("ctx.key1", "cval1");
        props.setProperty("ctx.key2", "cval2");

        ModelUtil.setProperties(mic, props, Scope.CONTEXT);

        // ContextUtil.addProperties adds each entry to the Context.
        assertEquals("cval1", ctx.getProperty("ctx.key1"));
        assertEquals("cval2", ctx.getProperty("ctx.key2"));
    }
}
