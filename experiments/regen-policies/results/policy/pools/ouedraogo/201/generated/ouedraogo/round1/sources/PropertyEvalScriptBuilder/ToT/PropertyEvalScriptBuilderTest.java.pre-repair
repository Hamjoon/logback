package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.conditional.Condition;
import ch.qos.logback.core.joran.conditional.PropertyEvalScriptBuilder;
import org.codehaus.commons.compiler.CompileException;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link PropertyEvalScriptBuilder}.
 *
 * <p>
 * The tests use minimal stub implementations of {@link PropertyContainer} and {@link Context}
 * that are sufficient for exercising the script‑building logic.  A tiny stub of
 * {@code PropertyWrapperForScripts} is also provided because the original class is not
 * part of the supplied source code.  Janino (the runtime compiler used by the builder) is
 * available on the test class‑path, so the scripts are really compiled and executed.
 * </p>
 */
public class PropertyEvalScriptBuilderTest {

    /**
     * Very small {@link PropertyContainer} implementation that stores key/value pairs
     * in a {@link HashMap}.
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
     * Minimal {@link Context} implementation.  In the real Logback library
     * {@code Context} extends {@code PropertyContainer}.  For the purpose of the
     * tests it is enough to implement the same contract by delegating to an internal
     * {@link SimplePropertyContainer}.
     */
    private static class SimpleContext implements Context {
        private final SimplePropertyContainer delegate = new SimplePropertyContainer();

        @Override
        public void addSubstitutionProperty(String key, String value) {
            delegate.addSubstitutionProperty(key, value);
        }

        @Override
        public String getProperty(String key) {
            return delegate.getProperty(key);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return delegate.getCopyOfPropertyMap();
        }
    }

    /**
     * Stub of the class that the generated script extends.  The real Logback class
     * provides a {@code setPropertyContainers} method that stores the two containers
     * for later use in the script.  The generated script only needs access to the
     * {@code localProps} and {@code contextProps} fields, which we expose as
     * {@code protected} so that the script can reference them.
     */
    public static class PropertyWrapperForScripts {
        protected PropertyContainer localProps;
        protected PropertyContainer contextProps;

        public void setPropertyContainers(PropertyContainer local, PropertyContainer context) {
            this.localProps = local;
            this.contextProps = context;
        }
    }

    /**
     * Helper that creates a builder with a fresh local property container and a
     * dummy context (required because {@code PropertyEvalScriptBuilder} inherits
     * {@link ch.qos.logback.core.spi.ContextAwareBase} which holds a {@code Context}
     * reference).
     */
    private PropertyEvalScriptBuilder createBuilder() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(local);
        // the builder is a ContextAwareBase – we must supply a Context instance
        builder.setContext(new SimpleContext());
        return builder;
    }

    @Test
    public void testSimpleTrueScript() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder();
        Condition condition = builder.build("true");
        assertTrue("The script 'true' should evaluate to true", condition.evaluate());
    }

    @Test
    public void testSimpleFalseScript() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder();
        Condition condition = builder.build("false");
        assertFalse("The script 'false' should evaluate to false", condition.evaluate());
    }

    @Test
    public void testPropertyBasedScript() throws Exception {
        // arrange: put a known key/value pair into the local property container
        SimplePropertyContainer local = new SimplePropertyContainer();
        local.addSubstitutionProperty("myKey", "myValue");

        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(local);
        builder.setContext(new SimpleContext());

        // the script reads the property from the injected localProps field
        String script = "localProps.getProperty(\"myKey\").equals(\"myValue\")";
        Condition condition = builder.build(script);

        assertTrue("The script should evaluate to true when the property matches", condition.evaluate());

        // change the property to a different value and re‑evaluate
        local.addSubstitutionProperty("myKey", "otherValue");
        assertFalse("After changing the property the script should evaluate to false",
                condition.evaluate());
    }

    @Test(expected = CompileException.class)
    public void testInvalidScriptThrowsCompileException() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder();
        // this is not valid Java code and must cause a CompileException
        builder.build("this is not valid java code");
    }
}
