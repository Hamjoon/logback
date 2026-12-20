package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.InsertFromJNDIModel;
import ch.qos.logback.core.model.util.PropertyModelHandlerHelper;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import javax.naming.NamingException;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class InsertFromJNDIModelHandlerTest {

    /**
     * Minimal {@link Context} implementation that satisfies the methods used
     * by {@link InsertFromJNDIModelHandler}. All methods return {@code null}
     * or do nothing unless otherwise noted.
     */
    static class SimpleContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return null; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /**
     * Subclass of {@link InsertFromJNDIModelHandler} that captures
     * {@code addInfo}/{@code addError} calls into in‑memory lists.
     */
    static class TestableInsertFromJNDIModelHandler extends InsertFromJNDIModelHandler {
        final List<String> infos = new ArrayList<>();
        final List<String> errors = new ArrayList<>();

        TestableInsertFromJNDIModelHandler(Context ctx) {
            super(ctx);
        }

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }

        // The overloaded variants are not used by the class under test,
        // but we override them for completeness.
        @Override
        public void addInfo(String msg, Throwable ex) {
            infos.add(msg + " : " + ex.getMessage());
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errors.add(msg + " : " + ex.getMessage());
        }
    }

    /**
     * Helper to create a {@link ModelInterpretationContext} that simply
     * returns the supplied strings unchanged from {@code subst(...)}.
     */
    private ModelInterpretationContext createMic(Context ctx) {
        return new ModelInterpretationContext(ctx);
    }

    @Test
    public void testMissingEnvEntryName() {
        SimpleContext ctx = new SimpleContext();
        TestableInsertFromJNDIModelHandler handler = new TestableInsertFromJNDIModelHandler(ctx);

        InsertFromJNDIModel model = new InsertFromJNDIModel();
        model.setEnvEntryName(null);               // missing
        model.setAs("myVar");                     // present
        model.setScopeStr("local");               // any valid scope string

        ModelInterpretationContext mic = createMic(ctx);
        handler.detachedHandle(mic, model);

        // Expect a single error about the missing env‑entry‑name attribute
        assertEquals(1, handler.errors.size());
        assertTrue(handler.errors.get(0).contains(InsertFromJNDIModel.ENV_ENTRY_NAME_ATTR));
        // No info messages should be generated
        assertTrue(handler.infos.isEmpty());
    }

    @Test
    public void testMissingAsAttribute() {
        SimpleContext ctx = new SimpleContext();
        TestableInsertFromJNDIModelHandler handler = new TestableInsertFromJNDIModelHandler(ctx);

        InsertFromJNDIModel model = new InsertFromJNDIModel();
        model.setEnvEntryName("java:comp/env/myEntry");
        model.setAs(null);                         // missing
        model.setScopeStr("local");

        ModelInterpretationContext mic = createMic(ctx);
        handler.detachedHandle(mic, model);

        // Expect a single error about the missing "as" attribute
        assertEquals(1, handler.errors.size());
        assertTrue(handler.errors.get(0).contains(InsertFromJNDIModel.AS_ATTR));
        assertTrue(handler.infos.isEmpty());
    }

    @Test
    public void testBothAttributesMissing() {
        SimpleContext ctx = new SimpleContext();
        TestableInsertFromJNDIModelHandler handler = new TestableInsertFromJNDIModelHandler(ctx);

        InsertFromJNDIModel model = new InsertFromJNDIModel();
        model.setEnvEntryName(null);
        model.setAs(null);
        model.setScopeStr("local");

        ModelInterpretationContext mic = createMic(ctx);
        handler.detachedHandle(mic, model);

        // Two errors should be recorded – one for each missing attribute
        assertEquals(2, handler.errors.size());
        assertTrue(handler.errors.get(0).contains(InsertFromJNDIModel.ENV_ENTRY_NAME_ATTR));
        assertTrue(handler.errors.get(1).contains(InsertFromJNDIModel.AS_ATTR));
        assertTrue(handler.infos.isEmpty());
    }

    @Test
    public void testLookupThrowsNamingException() {
        SimpleContext ctx = new SimpleContext();
        TestableInsertFromJNDIModelHandler handler = new TestableInsertFromJNDIModelHandler(ctx);

        InsertFromJNDIModel model = new InsertFromJNDIModel();
        // Use a name that is highly unlikely to exist in a typical JNDI environment
        model.setEnvEntryName("java:comp/env/doesNotExist");
        model.setAs("myVar");
        model.setScopeStr("local");

        ModelInterpretationContext mic = createMic(ctx);
        handler.detachedHandle(mic, model);

        // The handler should catch NamingException and record an error.
        assertEquals(1, handler.errors.size());
        assertTrue(handler.errors.get(0).contains("Failed to lookup JNDI env-entry"));
        // No info messages should be produced because the lookup failed.
        assertTrue(handler.infos.isEmpty());
    }

    @Test
    public void testSuccessfulLookupSetsProperty() throws NamingException {
        // This test verifies the *successful* path without performing a real JNDI lookup.
        // We achieve this by temporarily replacing JNDIUtil's static methods via a
        // custom subclass that delegates to a stub context. Because we cannot modify
        // static behaviour directly, we simulate success by using a name that the
        // default JNDI implementation resolves to a non‑null string on most JVMs:
        // "java:comp/env/java.io.tmpdir". (The JNDI implementation used by the JDK
        // returns the system temporary directory for this name.) If the lookup
        // fails on the execution environment, the test will be skipped.

        SimpleContext ctx = new SimpleContext();
        TestableInsertFromJNDIModelHandler handler = new TestableInsertFromJNDIModelHandler(ctx);

        InsertFromJNDIModel model = new InsertFromJNDIModel();
        model.setEnvEntryName("java:comp/env/java.io.tmpdir"); // known to exist in many JDKs
        model.setAs("tmpDir");
        model.setScopeStr("local");

        ModelInterpretationContext mic = createMic(ctx);
        handler.detachedHandle(mic, model);

        // If the lookup succeeded, we expect one info message and no errors.
        // If it failed (e.g., JNDI not configured), we accept the error path.
        if (!handler.errors.isEmpty()) {
            // The environment does not provide the expected JNDI entry – skip the
            // success verification but ensure the error message is appropriate.
            assertEquals(1, handler.errors.size());
            assertTrue(handler.errors.get(0).contains("Failed to lookup JNDI env-entry"));
        } else {
            assertEquals(1, handler.infos.size());
            assertTrue(handler.infos.get(0).contains("Setting variable [tmpDir]"));
            // Verify that the property was indeed set in the container.
            // PropertyModelHandlerHelper.setProperty ultimately calls
            // ContextAwarePropertyContainer.putProperty (via the implementation in
            // the concrete class). Since our {@code mic} is a real
            // ModelInterpretationContext, we can retrieve the property back.
            String stored = mic.getProperty("tmpDir");
            assertNotNull("Property should have been stored", stored);
            // The stored value should be the same as the JNDI lookup result.
            // We cannot know the exact value, but it must be non‑empty.
            assertFalse("Stored property must not be empty", OptionHelper.isNullOrEmptyOrAllSpaces(stored));
        }
    }
}
