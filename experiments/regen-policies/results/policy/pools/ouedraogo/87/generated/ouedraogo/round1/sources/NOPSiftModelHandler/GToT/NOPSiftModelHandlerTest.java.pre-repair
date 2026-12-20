package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link NOPSiftModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API (constructor, {@code makeInstance}, {@code handle})</li>
 *   <li>Protected behaviour ({@code getSupportedModelClass}, {@code isSupportedModelType}) via a test‑specific subclass</li>
 *   <li>Edge‑cases such as {@code null} arguments</li>
 *   <li>Verification that the handler does not throw unexpected exceptions</li>
 * </ul>
 */
public class NOPSiftModelHandlerTest {

    /**
     * Minimal concrete implementation of {@link Context}.  Only the methods required
     * for the tests are meaningfully implemented; all others return harmless defaults.
     */
    private static class SimpleContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { /* no‑op */ }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { /* no‑op */ }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return ""; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /**
     * Test‑specific subclass that makes the protected methods of {@link NOPSiftModelHandler}
     * visible for verification.
     */
    private static class ExposedNOPSiftModelHandler extends NOPSiftModelHandler {

        ExposedNOPSiftModelHandler(Context context) {
            super(context);
        }

        @Override
        public Class<SiftModel> getSupportedModelClass() {
            return super.getSupportedModelClass();
        }

        public boolean callIsSupportedModelType(Model model) {
            return super.isSupportedModelType(model);
        }
    }

    /*** 1. Constructor & context handling ***/
    @Test
    public void testConstructor_setsContext() {
        Context ctx = new SimpleContext();
        NOPSiftModelHandler handler = new NOPSiftModelHandler(ctx);
        assertSame("Handler should retain the context passed to the constructor", ctx, handler.getContext());
    }

    /*** 2. makeInstance factory method ***/
    @Test
    public void testMakeInstance_returnsNonNullInstance() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        NOPSiftModelHandler handler = NOPSiftModelHandler.makeInstance(ctx, mic);
        assertNotNull("makeInstance must not return null", handler);
        assertSame("Returned handler must hold the same Context", ctx, handler.getContext());
    }

    /*** 3. getSupportedModelClass returns SiftModel.class ***/
    @Test
    public void testGetSupportedModelClass_returnsSiftModelClass() {
        Context ctx = new SimpleContext();
        ExposedNOPSiftModelHandler handler = new ExposedNOPSiftModelHandler(ctx);
        assertEquals("Supported model class should be SiftModel", SiftModel.class, handler.getSupportedModelClass());
    }

    /*** 4. handle does nothing but must not throw ***/
    @Test
    public void testHandle_withValidArgumentsDoesNotThrow() throws ModelHandlerException {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model model = new SiftModel();

        NOPSiftModelHandler handler = new NOPSiftModelHandler(ctx);
        // The method is empty – we only verify that no exception propagates.
        handler.handle(mic, model);
    }

    @Test
    public void testHandle_withNullArgumentsDoesNotThrow() throws ModelHandlerException {
        Context ctx = new SimpleContext();
        NOPSiftModelHandler handler = new NOPSiftModelHandler(ctx);
        // Both parameters are null – the implementation is a no‑op, so NPE must not be thrown.
        handler.handle(null, null);
    }

    /*** 5. isSupportedModelType edge cases ***/
    @Test
    public void testIsSupportedModelType_trueForSiftModel() {
        Context ctx = new SimpleContext();
        ExposedNOPSiftModelHandler handler = new ExposedNOPSiftModelHandler(ctx);
        Model sift = new SiftModel();
        assertTrue("SiftModel should be reported as supported", handler.callIsSupportedModelType(sift));
    }

    @Test
    public void testIsSupportedModelType_falseForOtherModel() {
        Context ctx = new SimpleContext();
        ExposedNOPSiftModelHandler handler = new ExposedNOPSiftModelHandler(ctx);
        Model generic = new Model(); // plain Model, not a SiftModel
        assertFalse("Plain Model should NOT be reported as supported", handler.callIsSupportedModelType(generic));
    }

    /*** 6. postHandle (inherited) should be callable and not throw ***/
    @Test
    public void testPostHandleDoesNotThrow() throws ModelHandlerException {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model model = new SiftModel();

        NOPSiftModelHandler handler = new NOPSiftModelHandler(ctx);
        // postHandle is defined in the superclass; default implementation does nothing.
        handler.postHandle(mic, model);
    }

    /*** 7. toString returns a non‑null string ***/
    @Test
    public void testToStringIsNonNull() {
        Context ctx = new SimpleContext();
        NOPSiftModelHandler handler = new NOPSiftModelHandler(ctx);
        assertNotNull("toString() must not return null", handler.toString());
    }
}
