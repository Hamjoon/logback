package ch.qos.logback.core.sift;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link NOPSiftModelHandler}.
 *
 * <p>The class under test is deliberately minimal – it only provides a factory
 * method, reports the supported model type and implements a no‑op {@code handle}
 * method.  The tests therefore verify:
 *
 * <ul>
 *   <li>that {@code makeInstance} creates a non‑null handler whose context is
 *       correctly set;</li>
 *   <li>that {@code getSupportedModelClass} returns {@link SiftModel}.class;</li>
 *   <li>that the inherited {@code isSupportedModelType} correctly recognises
 *       {@link SiftModel} instances and rejects other {@link Model} types;</li>
 *   <li>that {@code handle} does not throw and does not alter the supplied
 *       {@link Model} or {@link ModelInterpretationContext}.</li>
 * </ul>
 *
 * <p>A minimal {@link Context} implementation is provided as an inner class.
 * Only the methods required for the tests are implemented; the rest return
 * harmless defaults.</p>
 */
public class NOPSiftModelHandlerTest {

    /**
     * Very small concrete {@link Context} implementation sufficient for the
     * tests.  It stores objects and properties in simple {@link HashMap}
     * instances and provides no‑op implementations for lifecycle‑related
     * methods.
     */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name = "simple-context";

        @Override
        public StatusManager getStatusManager() {
            return null; // not needed for the tests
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
        public String getProperty(String key) {
            return propertyMap.get(key);
        }

        @Override
        public void putProperty(String key, String value) {
            propertyMap.put(key, value);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(propertyMap);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public void setName(String name) {
            this.name = name;
        }

        @Override
        public long getBirthTime() {
            return System.currentTimeMillis();
        }

        @Override
        public Object getConfigurationLock() {
            return new Object();
        }

        @Override
        public ScheduledExecutorService getScheduledExecutorService() {
            return null;
        }

        @Override
        public ExecutorService getExecutorService() {
            return null;
        }

        @Override
        public void register(LifeCycle component) {
            // no‑op
        }

        @Override
        public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {
            // no‑op
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            // no‑op
        }
    }

    @Test
    public void testMakeInstanceCreatesHandlerWithContext() {
        Context ctx = new SimpleContext();
        NOPSiftModelHandler handler = NOPSiftModelHandler.makeInstance(ctx, null);

        assertNotNull("Factory method should return a non‑null handler", handler);
        assertSame("Handler must retain the supplied context", ctx, handler.getContext());
    }

    @Test
    public void testGetSupportedModelClassReturnsSiftModel() {
        Context ctx = new SimpleContext();
        NOPSiftModelHandler handler = new NOPSiftModelHandler(ctx);

        assertEquals("Supported model class must be SiftModel.class",
                SiftModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testIsSupportedModelTypeRecognisesSiftModelOnly() {
        Context ctx = new SimpleContext();
        NOPSiftModelHandler handler = new NOPSiftModelHandler(ctx);

        Model sift = new SiftModel();
        Model generic = new Model();

        assertTrue("SiftModel instance should be supported",
                handler.isSupportedModelType(sift));

        assertFalse("Plain Model instance should NOT be supported",
                handler.isSupportedModelType(generic));
    }

    @Test
    public void testHandleDoesNothingAndLeavesModelIntact() throws ModelHandlerException {
        Context ctx = new SimpleContext();
        NOPSiftModelHandler handler = new NOPSiftModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        SiftModel model = new SiftModel();
        model.setTag("originalTag");
        model.setLineNumber(42);
        model.addText("some body text");

        // Capture a snapshot of the model's state before handling
        String beforeTag = model.getTag();
        int beforeLine = model.getLineNumber();
        String beforeBody = model.getBodyText();
        int beforeSubModelCount = model.getSubModels().size();

        // Invoke the no‑op handle method
        handler.handle(mic, model);

        // Verify that none of the model's observable state has changed
        assertEquals("Tag must remain unchanged after handle()", beforeTag, model.getTag());
        assertEquals("Line number must remain unchanged after handle()", beforeLine, model.getLineNumber());
        assertEquals("Body text must remain unchanged after handle()", beforeBody, model.getBodyText());
        assertEquals("Sub‑model collection must remain unchanged after handle()", beforeSubModelCount,
                model.getSubModels().size());
    }

    @Test
    public void testHandleAcceptsNullModelWithoutException() throws ModelHandlerException {
        Context ctx = new SimpleContext();
        NOPSiftModelHandler handler = new NOPSiftModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // The method is deliberately empty; passing null should be a no‑op.
        handler.handle(mic, null);
        // No assertion needed – the test passes if no exception is thrown.
    }

    @Test
    public void testPostHandleIsInheritedAndDoesNotThrow() throws ModelHandlerException {
        Context ctx = new SimpleContext();
        NOPSiftModelHandler handler = new NOPSiftModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model model = new SiftModel();

        // postHandle is defined in the base class and is a no‑op by default.
        handler.postHandle(mic, model);
        // Test succeeds if no exception is thrown.
    }

    @Test
    public void testToStringProvidesNonNullRepresentation() {
        Context ctx = new SimpleContext();
        NOPSiftModelHandler handler = new NOPSiftModelHandler(ctx);
        String representation = handler.toString();
        assertNotNull("toString() should never return null", representation);
        // The exact format is not specified; ensure it contains the class name.
        assertTrue("toString() should contain the simple class name",
                representation.contains(NOPSiftModelHandler.class.getSimpleName()));
    }
}
