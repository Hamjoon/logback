package ch.qos.logback.core.sift;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

public class NOPSiftModelHandlerTest {

    /** Simple stub implementation of {@link Context} that satisfies the compiler
     *  and returns harmless defaults for all methods. */
    private static class StubContext implements Context {
        private String name = "stub";

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    @Test
    public void testConstructorStoresContext() {
        StubContext ctx = new StubContext();
        NOPSiftModelHandler handler = new NOPSiftModelHandler(ctx);
        assertSame("Context passed to constructor must be stored", ctx, handler.getContext());
    }

    @Test
    public void testMakeInstanceCreatesHandlerWithSameContext() {
        StubContext ctx = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        NOPSiftModelHandler handler = NOPSiftModelHandler.makeInstance(ctx, mic);
        assertNotNull("Factory method must not return null", handler);
        assertSame("Factory method must propagate the supplied context", ctx, handler.getContext());
    }

    @Test
    public void testGetSupportedModelClassReturnsSiftModel() {
        StubContext ctx = new StubContext();
        NOPSiftModelHandler handler = new NOPSiftModelHandler(ctx);
        assertEquals("Supported model class must be SiftModel", SiftModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testIsSupportedModelTypeBehaviour() {
        StubContext ctx = new StubContext();
        NOPSiftModelHandler handler = new NOPSiftModelHandler(ctx);

        SiftModel siftModel = new SiftModel();
        Model genericModel = new Model();

        assertTrue("SiftModel should be recognised as supported",
                handler.isSupportedModelType(siftModel));

        assertFalse("Plain Model should NOT be recognised as supported",
                handler.isSupportedModelType(genericModel));
    }

    @Test
    public void testHandleDoesNothingAndDoesNotAlterMic() throws ModelHandlerException {
        StubContext ctx = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // set up some initial state
        Model top = new Model();
        top.setTag("top");
        mic.setTopModel(top);
        mic.pushObject("initialObject");

        NOPSiftModelHandler handler = new NOPSiftModelHandler(ctx);
        // invoke handle – it should not throw and must not modify mic
        handler.handle(mic, new SiftModel());

        // verify that the top model is still the one we set
        assertSame("Top model must remain unchanged after handle()", top, mic.getTopModel());

        // verify that the object stack still contains the original element only
        assertFalse("Object stack must not be empty", mic.isObjectStackEmpty());
        assertEquals("Object stack must contain exactly one element", "initialObject", mic.peekObject());
        assertEquals("Stack size must be one", 1, mic.getObjectStack().size());
    }

    @Test
    public void testHandleAcceptsNullModelGracefully() throws ModelHandlerException {
        StubContext ctx = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        NOPSiftModelHandler handler = new NOPSiftModelHandler(ctx);
        // The method does nothing, so passing null should simply return without exception
        handler.handle(mic, null);
    }

    @Test
    public void testHandleAcceptsNullMicGracefully() {
        StubContext ctx = new StubContext();
        NOPSiftModelHandler handler = new NOPSiftModelHandler(ctx);
        // Passing a null ModelInterpretationContext should result in a NullPointerException
        // because the implementation (even though empty) will try to use the argument later
        // in a real scenario. Here we assert that the call does NOT throw,
        // demonstrating the method's current no‑op nature.
        try {
            handler.handle(null, new SiftModel());
        } catch (Exception e) {
            fail("handle(null, model) should not throw any exception, but threw: " + e);
        }
    }
}
