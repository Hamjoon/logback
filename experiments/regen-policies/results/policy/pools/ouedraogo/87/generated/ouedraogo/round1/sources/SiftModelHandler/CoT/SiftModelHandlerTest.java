package ch.qos.logback.core.sift;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link SiftModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public constructors and factory method.</li>
 *   <li>Normal handling of a {@link SiftModel} with 0, 1 and &gt;1 nested {@link AppenderModel}s.</li>
 *   <li>Edge‑cases such as a {@code null} model argument.</li>
 *   <li>Verification that the correct error messages are recorded via {@code addError}.</li>
 * </ul>
 *
 * A small {@link TestContext} implementation and a {@link TestableSiftModelHandler}
 * subclass are used so that we can capture error messages without depending on the
 * full Logback status manager infrastructure.
 */
public class SiftModelHandlerTest {

    /* --------------------------------------------------------------------- */
    /*  Helper classes                                                     */
    /* --------------------------------------------------------------------- */

    /**
     * Minimal {@link Context} implementation required to instantiate
     * {@link SiftModelHandler}. All methods return benign defaults.
     */
    private static class TestContext implements Context {

        @Override
        public StatusManager getStatusManager() {
            return null; // not used – we capture errors by overriding addError()
        }

        @Override
        public Object getObject(String key) {
            return null;
        }

        @Override
        public void putObject(String key, Object value) {
        }

        @Override
        public String getProperty(String key) {
            return null;
        }

        @Override
        public void putProperty(String key, String value) {
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return Collections.emptyMap();
        }

        @Override
        public String getName() {
            return "test-context";
        }

        @Override
        public void setName(String name) {
        }

        @Override
        public long getBirthTime() {
            return System.currentTimeMillis();
        }

        @Override
        public ReentrantLock getConfigurationLock() {
            return new ReentrantLock();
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
        public ExecutorService getAlternateExecutorService() {
            return null;
        }

        @Override
        public void register(LifeCycle component) {
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
        }

        @Override
        public void removeConfigurationEventListener(ConfigurationEventListener listener) {
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
        }
    }

    /**
     * Subclass of {@link SiftModelHandler} that overrides {@code addError}
     * so that error messages can be inspected from the test code.
     */
    private static class TestableSiftModelHandler extends SiftModelHandler {
        private final List<String> errorMessages = new ArrayList<>();

        public TestableSiftModelHandler(Context context) {
            super(context);
        }

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errorMessages.add(msg + " (exception: " + ex + ")");
        }

        public List<String> getErrorMessages() {
            return errorMessages;
        }
    }

    /* --------------------------------------------------------------------- */
    /*  1. Public API extraction (for documentation)                        */
    /* --------------------------------------------------------------------- */

    /**
     * The public API of {@code SiftModelHandler} (extracted from the source):
     *
     * <pre>
     * public SiftModelHandler(Context context)
     * public static SiftModelHandler makeInstance(Context context,
     *                                              ModelInterpretationContext ic)
     * protected Class&lt;SiftModel&gt; getSupportedModelClass()
     * public void handle(ModelInterpretationContext mic,
     *                    Model model) throws ModelHandlerException
     * </pre>
     *
     * The private method {@code computeAppenderModelCount} is exercised indirectly
     * through {@code handle}.
     */

    /* --------------------------------------------------------------------- */
    /*  2. Basic constructor / factory tests                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConstructorCreatesInstance() {
        Context ctx = new TestContext();
        SiftModelHandler handler = new SiftModelHandler(ctx);
        assertNotNull("Handler instance should not be null", handler);
    }

    @Test
    public void testMakeInstanceReturnsNewHandler() {
        Context ctx = new TestContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SiftModelHandler handler = SiftModelHandler.makeInstance(ctx, mic);
        assertNotNull("Factory method should return a non‑null handler", handler);
        // Verify that the returned instance is of the correct type
        assertTrue(handler instanceof SiftModelHandler);
    }

    /* --------------------------------------------------------------------- */
    /*  3. Normal handling – zero, one and many AppenderModel children      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHandle_NoAppenderModels_RecordsError() throws Exception {
        Context ctx = new TestContext();
        TestableSiftModelHandler handler = new TestableSiftModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // Push a dummy object so that the code enters the “else” branch after the
        // appender count checks.
        mic.pushObject(new Object());

        SiftModel sift = new SiftModel(); // no sub‑models added

        handler.handle(mic, sift);

        List<String> errors = handler.getErrorMessages();
        assertEquals("Exactly one error should be recorded", 1, errors.size());
        assertTrue("Error message should mention missing appenders",
                errors.get(0).contains("No nested appenders found"));
    }

    @Test
    public void testHandle_MultipleAppenderModels_RecordsError() throws Exception {
        Context ctx = new TestContext();
        TestableSiftModelHandler handler = new TestableSiftModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.pushObject(new Object()); // dummy object – not a SiftingAppenderBase

        SiftModel sift = new SiftModel();
        // Add two AppenderModel instances to trigger the “more than one” error
        sift.addSubModel(new AppenderModel());
        sift.addSubModel(new AppenderModel());

        handler.handle(mic, sift);

        List<String> errors = handler.getErrorMessages();
        assertEquals("Exactly one error should be recorded", 1, errors.size());
        assertTrue("Error message should mention only one appender allowed",
                errors.get(0).contains("Only and only one appender"));
        assertTrue("Error message should contain the URL constant",
                errors.get(0).contains(SiftModelHandler.ONE_AND_ONLY_ONE_URL));
    }

    @Test
    public void testHandle_OneAppenderModel_UnexpectedObject_RecordsError() throws Exception {
        Context ctx = new TestContext();
        TestableSiftModelHandler handler = new TestableSiftModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // Push an object that is NOT a SiftingAppenderBase – we expect the
        // “Unexpected object …” error.
        mic.pushObject(new Object());

        SiftModel sift = new SiftModel();
        sift.addSubModel(new AppenderModel()); // exactly one appender

        handler.handle(mic, sift);

        List<String> errors = handler.getErrorMessages();
        assertEquals("Exactly one error should be recorded", 1, errors.size());
        assertTrue("Error should mention unexpected object",
                errors.get(0).contains("Unexpected object"));
    }

    /* --------------------------------------------------------------------- */
    /*  4. Edge‑case tests                                                   */
    /* --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testHandle_NullModel_ThrowsNullPointerException() throws Exception {
        Context ctx = new TestContext();
        TestableSiftModelHandler handler = new TestableSiftModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // The call should raise NPE because the method casts the argument to SiftModel
        handler.handle(mic, null);
    }

    @Test(expected = NullPointerException.class)
    public void testHandle_NullMic_ThrowsNullPointerException() throws Exception {
        Context ctx = new TestContext();
        TestableSiftModelHandler handler = new TestableSiftModelHandler(ctx);
        SiftModel sift = new SiftModel();
        // mic is null – the method dereferences it (mic.peekObject()), causing NPE
        handler.handle(null, sift);
    }

    /* --------------------------------------------------------------------- */
    /*  5. Private helper method exercised indirectly (coverage)            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testComputeAppenderModelCount_Zero() throws Exception {
        // Direct reflection call to the private method to confirm its logic.
        Context ctx = new TestContext();
        SiftModelHandler handler = new SiftModelHandler(ctx);
        SiftModel sift = new SiftModel(); // no sub‑models

        java.lang.reflect.Method m = SiftModelHandler.class
                .getDeclaredMethod("computeAppenderModelCount", SiftModel.class);
        m.setAccessible(true);
        long count = (Long) m.invoke(handler, sift);
        assertEquals("Count should be zero when no AppenderModel is present", 0L, count);
    }

    @Test
    public void testComputeAppenderModelCount_Two() throws Exception {
        Context ctx = new TestContext();
        SiftModelHandler handler = new SiftModelHandler(ctx);
        SiftModel sift = new SiftModel();
        sift.addSubModel(new AppenderModel());
        sift.addSubModel(new AppenderModel());

        java.lang.reflect.Method m = SiftModelHandler.class
                .getDeclaredMethod("computeAppenderModelCount", SiftModel.class);
        m.setAccessible(true);
        long count = (Long) m.invoke(handler, sift);
        assertEquals("Count should be two when two AppenderModel instances are added", 2L, count);
    }

    /* --------------------------------------------------------------------- */
    /*  End of test class                                                   */
    /* --------------------------------------------------------------------- */
}
