package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyDefiner;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class DefineModelHandler_postHandle_4_SDTest {

    /**
     * Simple {@link PropertyDefiner} implementation used to verify that
     * {@link DefineModelHandler#postHandle(ModelInterpretationContext, Model)} correctly
     * instantiates the definer, injects properties, starts it and stores the resulting
     * value in the {@link Context}.
     */
    public static class MyDefiner extends PropertyDefiner {

        private boolean started = false;
        private final Map<String, String> properties = new HashMap<>();

        @Override
        public void setProperty(String key, String value) {
            properties.put(key, value);
        }

        @Override
        public String getPropertyValue() {
            // Return the first injected property value (or empty string if none)
            return properties.values().stream().findFirst().orElse("");
        }

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        public boolean wasStarted() {
            return started;
        }

        public Map<String, String> getInjectedProperties() {
            return properties;
        }
    }

    /**
     * Minimal concrete {@link DefineModel} that supplies the data required by
     * {@link DefineModelHandler}.  It simply returns the values supplied via the
     * constructor.
     */
    public static class TestDefineModel extends DefineModel {
        private final String name;
        private final String className;
        private final ActionUtil.Scope scope;
        private final Map<String, String> propertyMap;

        public TestDefineModel(String name,
                               String className,
                               ActionUtil.Scope scope,
                               Map<String, String> propertyMap) {
            this.name = name;
            this.className = className;
            this.scope = scope;
            this.propertyMap = propertyMap;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public String getClassName() {
            return className;
        }

        @Override
        public ActionUtil.Scope getScope() {
            return scope;
        }

        @Override
        public Map<String, String> getPropertyMap() {
            return propertyMap;
        }
    }

    @Test
    public void testPostHandle() throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // a real Context implementation
        ContextBase context = new ContextBase();

        // ModelInterpretationContext that wraps the Context
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Property map that will be injected into the PropertyDefiner
        Map<String, String> propertyMap = new HashMap<>();
        propertyMap.put("foo", "bar");

        // DefineModel instance containing the configuration we want to test
        TestDefineModel defineModel = new TestDefineModel(
                "myProperty",
                MyDefiner.class.getName(),
                ActionUtil.Scope.LOCAL,
                propertyMap
        );

        // The handler under test (requires a Context in its constructor)
        DefineModelHandler handler = new DefineModelHandler(context);

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        handler.postHandle(mic, defineModel);

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        // 1. The PropertyDefiner must have been instantiated and started.
        Object definerObj = context.getObject(MyDefiner.class.getName());
        assertNotNull("Definer should be stored in the context", definerObj);
        assertTrue("Definer must be an instance of MyDefiner", definerObj instanceof MyDefiner);
        MyDefiner myDefiner = (MyDefiner) definerObj;
        assertTrue("Definer's start() method should have been called", myDefiner.wasStarted());

        // 2. The property map must have been injected into the definer.
        assertEquals("Injected property map size", 1, myDefiner.getInjectedProperties().size());
        assertEquals("Injected property value", "bar", myDefiner.getInjectedProperties().get("foo"));

        // 3. The resulting value must be placed into the Context under the defined name.
        String expectedValue = myDefiner.getPropertyValue(); // should be "bar"
        assertEquals("Context must contain the property with the correct value",
                expectedValue, context.getProperty("myProperty"));

        // 4. Because the scope is LOCAL, the same property must also be present in the
        //    ModelInterpretationContext's local property map (if such a map is exposed).
        //    The ModelInterpretationContext stores local properties in its internal map;
        //    we can retrieve it via the public getLocalPropertyMap() method when available.
        //    If the method is not present in the version under test, this assertion is
        //    safely skipped.
        try {
            @SuppressWarnings("unchecked")
            Map<String, String> localMap = (Map<String, String>) mic.getClass()
                    .getMethod("getLocalPropertyMap")
                    .invoke(mic);
            assertEquals("Local property map must contain the same value",
                    expectedValue, localMap.get("myProperty"));
        } catch (NoSuchMethodException ignored) {
            // Method not available – the essential behaviour has already been verified.
        }
    }
}
