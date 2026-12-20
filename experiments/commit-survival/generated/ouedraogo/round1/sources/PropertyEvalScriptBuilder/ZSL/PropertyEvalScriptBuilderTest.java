package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.conditional.PropertyEvalScriptBuilder;
import ch.qos.logback.core.joran.conditional.Condition;
import org.codehaus.commons.compiler.CompileException;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class PropertyEvalScriptBuilderTest {

    /**
     * Simple {@link PropertyContainer} implementation used for the tests.
     */
    private static class SimplePropertyContainer implements PropertyContainer {
        private final Map<String, String> map = new HashMap<>();

        SimplePropertyContainer() {
        }

        SimplePropertyContainer put(String key, String value) {
            map.put(key, value);
            return this;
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
     * Minimal {@link Context} implementation that also implements {@link PropertyContainer}.
     * In real Logback the {@code Context} interface already extends {@code PropertyContainer},
     * but for the purpose of the unit‑test we provide a tiny concrete class.
     */
    private static class SimpleContext extends Context implements PropertyContainer {
        private final Map<String, String> map = new HashMap<>();

        SimpleContext put(String key, String value) {
            map.put(key, value);
            return this;
        }

        @Override
        public String getProperty(String key) {
            return map.get(key);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return Collections.unmodifiableMap(new HashMap<>(map));
        }

        // The remaining Context methods are not needed for this test.
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void addTurboFilter(ch.qos.logback.classic.spi.TurboFilter turboFilter) {}
        @Override public void addListener(ch.qos.logback.core.spi.LifeCycle listener) {}
        @Override public void removeListener(ch.qos.logback.core.spi.LifeCycle listener) {}
    }

    /**
     * Helper that builds a {@link PropertyEvalScriptBuilder} with a supplied local
     * {@link PropertyContainer} and a {@link SimpleContext} as the Logback context.
     */
    private PropertyEvalScriptBuilder builderWith(PropertyContainer local) {
        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(local);
        SimpleContext ctx = new SimpleContext();
        builder.setContext(ctx);
        return builder;
    }

    @Test
    public void testBuildConstantTrueScript() throws Exception {
        PropertyEvalScriptBuilder builder = builderWith(new SimplePropertyContainer());
        Condition condition = builder.build("true");
        assertNotNull("Condition must not be null", condition);
        assertTrue("Constant script 'true' should evaluate to true", condition.evaluate());
    }

    @Test
    public void testBuildConstantFalseScript() throws Exception {
        PropertyEvalScriptBuilder builder = builderWith(new SimplePropertyContainer());
        Condition condition = builder.build("false");
        assertNotNull(condition);
        assertFalse("Constant script 'false' should evaluate to false", condition.evaluate());
    }

    @Test
    public void testBuildScriptUsingLocalPropertyContainer() throws Exception {
        // local container returns foo=bar
        SimplePropertyContainer local = new SimplePropertyContainer().put("foo", "bar");
        PropertyEvalScriptBuilder builder = builderWith(local);

        // Script checks that the property "foo" equals "bar"
        String script = "getProperty(\"foo\").equals(\"bar\")";
        Condition condition = builder.build(script);
        assertTrue("Script should evaluate to true when property matches", condition.evaluate());

        // Change the property value and re‑evaluate using a new builder instance
        SimplePropertyContainer local2 = new SimplePropertyContainer().put("foo", "baz");
        Condition condition2 = builderWith(local2).build(script);
        assertFalse("Script should evaluate to false when property does not match", condition2.evaluate());
    }

    @Test
    public void testBuildScriptUsingMissingProperty() throws Exception {
        SimplePropertyContainer local = new SimplePropertyContainer(); // empty
        PropertyEvalScriptBuilder builder = builderWith(local);

        // Script attempts to read a non‑existent property; getProperty returns null,
        // so the expression evaluates to false.
        String script = "getProperty(\"unknown\") != null";
        Condition condition = builder.build(script);
        assertFalse("Expression with missing property should evaluate to false", condition.evaluate());
    }

    @Test
    public void testBuildScriptThatReferencesContextPropertyContainer() throws Exception {
        // local container is empty, context container holds a property
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimpleContext ctx = new SimpleContext().put("ctxKey", "ctxValue");

        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(local);
        builder.setContext(ctx);

        // The generated script can call getProperty which should look into the
        // context container when the key is not present in the local container.
        String script = "getProperty(\"ctxKey\").equals(\"ctxValue\")";
        Condition condition = builder.build(script);
        assertTrue("Script should resolve property from the context container", condition.evaluate());
    }

    @Test
    public void testBuildWithInvalidScriptThrowsCompileException() {
        PropertyEvalScriptBuilder builder = builderWith(new SimplePropertyContainer());
        String invalidScript = "this is not valid java";

        try {
            builder.build(invalidScript);
            fail("Expected CompileException due to invalid script");
        } catch (CompileException e) {
            // Expected path – the script cannot be compiled.
            assertTrue(e.getMessage().contains("invalid"));
        } catch (Exception e) {
            fail("Expected CompileException, but got: " + e);
        }
    }

    @Test
    public void testBuildWithNullScriptThrowsNullPointerException() {
        PropertyEvalScriptBuilder builder = builderWith(new SimplePropertyContainer());

        try {
            builder.build(null);
            fail("Expected NullPointerException when script is null");
        } catch (NullPointerException e) {
            // Expected – the concatenation in build() will NPE.
        } catch (Exception e) {
            fail("Expected NullPointerException, but got: " + e);
        }
    }
}
