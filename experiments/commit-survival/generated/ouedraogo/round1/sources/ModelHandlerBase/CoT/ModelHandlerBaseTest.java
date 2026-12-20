package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

public class ModelHandlerBaseTest {

    /** -----------------------------------------------------------------------
     *  Minimal stub implementations required for the tests.
     *  ---------------------------------------------------------------------*/

    /** Simple StatusManager that does nothing (only needed for Context) */
    private static class SimpleStatusManager implements StatusManager {
        @Override public void add(Status status) {}
        @Override public void add(Status status, int i) {}
        @Override public void addCopyOf(Status status) {}
        @Override public void addCopyOf(Status status, int i) {}
        @Override public void addAll(StatusManager statusManager) {}
        @Override public void addAll(StatusManager statusManager, int i) {}
        @Override public void addAllOnLevel(int i) {}
        @Override public void addAllOnLevel(int i, int j) {}
        @Override public void addInfo(String s) {}
        @Override public void addInfo(String s, Throwable throwable) {}
        @Override public void addWarn(String s) {}
        @Override public void addWarn(String s, Throwable throwable) {}
        @Override public void addError(String s) {}
        @Override public void addError(String s, Throwable throwable) {}
        @Override public void addStatusListener(ch.qos.logback.core.spi.StatusListener listener) {}
        @Override public void removeStatusListener(ch.qos.logback.core.spi.StatusListener listener) {}
        @Override public boolean isEmpty() { return true; }
        @Override public boolean hasStatusListener() { return false; }
        @Override public java.util.List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public java.util.List<Status> getCopyOfStatusList(int i) { return Collections.emptyList(); }
        @Override public void clear() {}
        @Override public void reset() {}
        @Override public void addInfo(String s, Throwable throwable, int i) {}
        @Override public void addWarn(String s, Throwable throwable, int i) {}
        @Override public void addError(String s, Throwable throwable, int i) {}
        @Override public void addInfo(String s, int i) {}
        @Override public void addWarn(String s, int i) {}
        @Override public void addError(String s, int i) {}
        @Override public void addInfo(String s, Throwable throwable, int i, int j) {}
        @Override public void addWarn(String s, Throwable throwable, int i, int j) {}
        @Override public void addError(String s, Throwable throwable, int i, int j) {}
    }

    /** Very small Context implementation – only the methods used by the tests are functional. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name = "simple-context";
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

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
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** Simple concrete Model subclass – useful for type‑specific tests. */
    private static class SpecificModel extends Model { }

    /** Another concrete Model subclass – used to generate an unsupported type. */
    private static class OtherModel extends Model { }

    /** -----------------------------------------------------------------------
     *  Concrete handler used for the majority of tests – it simply records whether
     *  handle() was invoked.
     *  ---------------------------------------------------------------------*/
    private static class TestHandler extends ModelHandlerBase {
        boolean handleCalled = false;

        TestHandler(Context context) {
            super(context);
        }

        @Override
        public void handle(ModelInterpretationContext intercon, Model model) throws ModelHandlerException {
            handleCalled = true;
        }

        /** expose the protected method for testing */
        boolean isSupported(Model model) {
            return super.isSupportedModelType(model);
        }
    }

    /** Handler that overrides getSupportedModelClass to enforce a stricter type check. */
    private static class StrictHandler extends ModelHandlerBase {
        StrictHandler(Context context) {
            super(context);
        }

        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            return SpecificModel.class;
        }

        @Override
        public void handle(ModelInterpretationContext intercon, Model model) throws ModelHandlerException {
            // no‑op
        }

        /** expose the protected method for testing */
        boolean isSupported(Model model) {
            return super.isSupportedModelType(model);
        }
    }

    /** Handler whose handle() method deliberately throws an exception. */
    private static class ThrowingHandler extends ModelHandlerBase {
        ThrowingHandler(Context context) {
            super(context);
        }

        @Override
        public void handle(ModelInterpretationContext intercon, Model model) throws ModelHandlerException {
            throw new ModelHandlerException("forced failure");
        }
    }

    /** -----------------------------------------------------------------------
     *  1. Extracted public methods from ModelHandlerBase
     *  ---------------------------------------------------------------------*
     *
     *  public ModelHandlerBase(Context context)
     *  public void postHandle(ModelInterpretationContext intercon, Model model) throws ModelHandlerException
     *  public String toString()
     *
     *  (The abstract method `public void handle(ModelInterpretationContext, Model) throws ModelHandlerException`
     *   is also public and must be implemented by concrete subclasses.)
     */

    /** ------------------- basic functionality tests ------------------- */

    @Test
    public void constructorShouldSetContext() {
        SimpleContext ctx = new SimpleContext();
        TestHandler handler = new TestHandler(ctx);
        assertSame("Context set via constructor must be retrievable via getContext()", ctx, handler.getContext());
    }

    @Test
    public void toStringShouldReturnClassName() {
        SimpleContext ctx = new SimpleContext();
        TestHandler handler = new TestHandler(ctx);
        assertEquals("toString must return the fully qualified class name",
                TestHandler.class.getName(),
                handler.toString());
    }

    @Test
    public void postHandleDefaultDoesNothing() throws Exception {
        SimpleContext ctx = new SimpleContext();
        TestHandler handler = new TestHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model model = new Model();
        // simply ensure no exception is thrown
        handler.postHandle(mic, model);
    }

    @Test
    public void handleIsInvokedWhenCalled() throws Exception {
        SimpleContext ctx = new SimpleContext();
        TestHandler handler = new TestHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model model = new Model();

        assertFalse("handleCalled flag must be false before invocation", handler.handleCalled);
        handler.handle(mic, model);
        assertTrue("handleCalled flag must be true after invocation", handler.handleCalled);
    }

    @Test(expected = ModelHandlerException.class)
    public void handlePropagationOfException() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ThrowingHandler handler = new ThrowingHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model model = new Model();

        // should throw ModelHandlerException
        handler.handle(mic, model);
    }

    /** ------------------- edge‑case & exception tests for isSupportedModelType ------------------- */

    @Test
    public void isSupportedModelTypeReturnsTrueForDefaultSupportedModel() {
        SimpleContext ctx = new SimpleContext();
        TestHandler handler = new TestHandler(ctx);
        Model genericModel = new Model();
        assertTrue("Default implementation supports any Model instance", handler.isSupported(genericModel));
    }

    @Test
    public void isSupportedModelTypeReturnsFalseWhenModelIsOfUnexpectedSubclass() {
        SimpleContext ctx = new SimpleContext();
        StrictHandler handler = new StrictHandler(ctx);
        OtherModel other = new OtherModel();
        assertFalse("Handler should reject models not assignable to SpecificModel", handler.isSupported(other));
    }

    @Test
    public void isSupportedModelTypeReturnsTrueWhenModelMatchesStrictSupportedClass() {
        SimpleContext ctx = new SimpleContext();
        StrictHandler handler = new StrictHandler(ctx);
        SpecificModel specific = new SpecificModel();
        assertTrue("Handler should accept models of the exact supported subclass", handler.isSupported(specific));
    }

    @Test
    public void isSupportedModelTypeHandlesNullGracefully() {
        SimpleContext ctx = new SimpleContext();
        TestHandler handler = new TestHandler(ctx);
        // According to the implementation a null model is not an instance of Model.class
        assertFalse("null model must be reported as unsupported", handler.isSupported(null));
        // No exception should be thrown – the method simply returns false after logging an error.
    }
}
