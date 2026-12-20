package ch.qos.logback.core.joran;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ParamModelHandler}.
 *
 * The suite exercises:
 * <ul>
 *   <li>the static factory method {@code makeInstance}</li>
 *   <li>the {@code getSupportedModelClass} contract</li>
 *   <li>the {@code handle} method under normal conditions (including variable substitution)</li>
 *   <li>behaviour when the object stack is empty (expected NPE)</li>
 *   <li>handling of a {@code null} value attribute</li>
 * </ul>
 *
 * Only public APIs listed in the prompt are used; no external mocking frameworks are employed.
 */
public class ParamModelHandlerTest {

    /* --------------------------------------------------------------------- *
     *  Simple test doubles for the Context hierarchy
     * --------------------------------------------------------------------- */

    /** Minimal {@link StatusManager} implementation – does nothing. */
    private static class DummyStatusManager implements StatusManager {
        @Override public void add(Status status) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, int i) {}
    }

    /** Very small {@link Context} implementation backed by maps. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final DummyStatusManager statusManager = new DummyStatusManager();
        private String name = "simple";

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return this; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Simple bean used by {@link PropertySetter}. It exposes a single writable property. */
    public static class TestBean {
        private String realName;
        private String nullableProp;

        public void setRealName(String realName) { this.realName = realName; }
        public String getRealName() { return realName; }

        public void setNullableProp(String nullableProp) { this.nullableProp = nullableProp; }
        public String getNullableProp() { return nullableProp; }
    }

    /* --------------------------------------------------------------------- *
     *  Helper methods
     * --------------------------------------------------------------------- */

    private ModelInterpretationContext createMic(Context ctx) {
        return new ModelInterpretationContext(ctx);
    }

    private ParamModel createParamModel(String name, String value) {
        ParamModel pm = new ParamModel();
        pm.setName(name);
        pm.setValue(value);
        return pm;
    }

    /* --------------------------------------------------------------------- *
     *  Test cases
     * --------------------------------------------------------------------- */

    /** Verify that the static factory creates a proper {@link ParamModelHandler}. */
    @Test
    public void testMakeInstanceCreatesHandler() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = createMic(ctx);
        ModelHandlerBase handler = ParamModelHandler.makeInstance(ctx, mic);
        assertNotNull(handler);
        assertTrue(handler instanceof ParamModelHandler);
    }

    /** The handler must report {@link ParamModel} as its supported model class. */
    @Test
    public void testGetSupportedModelClass() {
        Context ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ParamModelHandler handler = new ParamModelHandler(ctx, cache);
        assertEquals(ParamModel.class, handler.getSupportedModelClass());
    }

    /**
     * Normal scenario:
     * <ul>
     *   <li>object stack contains a bean</li>
     *   <li>both name and value contain substitution variables</li>
     *   <li>after {@code handle} the bean receives the substituted value via its setter</li>
     * </ul>
     */
    @Test
    public void testHandleSetsPropertyWithVariableSubstitution() throws Exception {
        // Arrange
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ModelInterpretationContext mic = createMic(ctx);

        TestBean bean = new TestBean();
        mic.pushObject(bean);                 // object stack now contains the bean

        // Define substitution properties
        mic.addSubstitutionProperty("name", "realName");
        mic.addSubstitutionProperty("val", "substitutedValue");

        // ParamModel with placeholders
        ParamModel param = createParamModel("${name}", "${val}");

        ParamModelHandler handler = new ParamModelHandler(ctx, cache);

        // Act
        handler.handle(mic, param);

        // Assert
        assertEquals("substitutedValue", bean.getRealName());
    }

    /**
     * Edge case: the value attribute is {@code null}.
     * The handler should forward the {@code null} to {@link PropertySetter}
     * without throwing an exception.
     */
    @Test
    public void testHandleWithNullValue() throws Exception {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ModelInterpretationContext mic = createMic(ctx);

        TestBean bean = new TestBean();
        mic.pushObject(bean);
        // No substitution needed for this test
        ParamModel param = createParamModel("nullableProp", null);

        ParamModelHandler handler = new ParamModelHandler(ctx, cache);

        // Act – should not throw
        handler.handle(mic, param);

        // The bean's property should now be null (setter called with null)
        assertNull(bean.getNullableProp());
    }

    /**
     * When the object stack is empty {@code handle} attempts to obtain a
     * target object via {@code peekObject()}, which returns {@code null}.
     * The subsequent {@link PropertySetter} usage leads to a {@link NullPointerException}.
     * The test confirms that this situation is not silently ignored.
     */
    @Test(expected = NullPointerException.class)
    public void testHandleWithEmptyObjectStackThrows() throws Exception {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ModelInterpretationContext mic = createMic(ctx); // no object pushed

        ParamModel param = createParamModel("anyProp", "anyValue");
        ParamModelHandler handler = new ParamModelHandler(ctx, cache);

        // This call must raise NPE because there is no object to set a property on
        handler.handle(mic, param);
    }
}
