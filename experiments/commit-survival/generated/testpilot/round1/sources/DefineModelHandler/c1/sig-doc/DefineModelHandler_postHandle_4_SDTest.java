package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyDefiner;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.Mockito;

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
    public static class MyDefiner extends PropertyDefiner implements LifeCycle {

        private boolean started = false;
        private final Map<String, String> properties = new HashMap<>();

        @Override
        public void setContext(Context context) {
            super.setContext(context);
        }

        @Override
        public void setProperty(String key, String value) {
            properties.put(key, value);
        }

        @Override
        public String getPropertyValue() {
            // For the purpose of the test we simply return the value of the first property
            // (or an empty string if none were set).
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

    @Test
    public void testPostHandle() throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // a real Context implementation
        ContextBase context = new ContextBase();

        // ModelInterpretationContext that wraps the Context
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Mocked DefineModel containing the configuration we want to test
        DefineModel defineModel = Mockito.mock(DefineModel.class);
        Mockito.when(defineModel.getName()).thenReturn("myProperty");
        Mockito.when(defineModel.getClassName()).thenReturn(MyDefiner.class.getName());
        Mockito.when(defineModel.getScope()).thenReturn("local"); // ActionUtil.Scope.LOCAL

        // a simple property map that will be injected into the PropertyDefiner
        Map<String, String> propertyMap = new HashMap<>();
        propertyMap.put("foo", "bar");
        Mockito.when(defineModel.getPropertyMap()).thenReturn(propertyMap);

        // The handler under test
        DefineModelHandler handler = new DefineModelHandler();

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
        //    ModelInterpretationContext's local property map.
        assertEquals("Local property map must contain the same value",
                expectedValue, mic.getLocalPropertyMap().get("myProperty"));
    }
}
