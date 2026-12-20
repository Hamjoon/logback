package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SequenceNumberGeneratorModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>public API extraction and basic happy‑path usage</li>
 *   <li>edge cases such as missing or invalid class names</li>
 *   <li>post‑handle behaviour when the internal error flag is set</li>
 *   <li>stack‑mismatch scenario in {@code postHandle}</li>
 * </ul>
 *
 * No external mocking frameworks are used – only real objects (or tiny test‑stubs) that are built
 * from the APIs listed in the problem statement.
 */
public class SequenceNumberGeneratorModelHandlerTest {

    /* -------------------------------------------------------------
     *  Minimal stub implementations required for the tests
     * ------------------------------------------------------------- */

    /** Simple {@link StatusManager} that just records the received {@link Status} objects. */
    private static class RecordingStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void addInfo(String msg) { add(new InfoStatus(msg, null)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new InfoStatus(msg, null, ex)); }
        @Override public void addWarn(String msg) { add(new WarnStatus(msg, null)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new WarnStatus(msg, null, ex)); }
        @Override public void addError(String msg) { add(new ErrorStatus(msg, null)); }
        @Override public void addError(String msg, Throwable ex) { add(new ErrorStatus(msg, null, ex)); }
        @Override public void add(Status status, int i) { add(status); }
        @Override public void add(Status status, long l) { add(status); }
        @Override public void add(Status status, int i, long l) { add(status); }
        @Override public void add(Status status, int i, long l, boolean b) { add(status); }
        @Override public void add(Status status, int i, boolean b) { add(status); }
        @Override public void add(Status status, long l, boolean b) { add(status); }
        @Override public void add(Status status, boolean b) { add(status); }
        @Override public void add(Status status, int i, long l, int i1) { add(status); }
        @Override public void add(Status status, int i, int i1) { add(status); }
        @Override public void add(Status status, long l, int i) { add(status); }
        @Override public void add(Status status, int i, long l, int i1, boolean b) { add(status); }
        @Override public void add(Status status, int i, boolean b, int i1) { add(status); }
        @Override public void add(Status status, long l, boolean b, int i) { add(status); }
        @Override public void add(Status status, int i, long l, boolean b, int i1) { add(status); }
        @Override public void add(Status status, int i, boolean b, long l) { add(status); }
        @Override public void add(Status status, long l, boolean b, int i) { add(status); }
        @Override public void add(Status status, boolean b, int i) { add(status); }
        @Override public void add(Status status, boolean b, long l) { add(status); }
        @Override public void add(Status status, boolean b) { add(status); }
        @Override public void add(Status status, int i, int i1, long l) { add(status); }
        @Override public void add(Status status, int i, int i1, long l, boolean b) { add(status); }
        @Override public void add(Status status, int i, int i1, boolean b) { add(status); }
        @Override public void add(Status status, long l, int i, boolean b) { add(status); }
        @Override public void add(Status status, long l, int i, int i1) { add(status); }
        @Override public void add(Status status, long l, int i, int i1, boolean b) { add(status); }
        @Override public void add(Status status, long l, boolean b, int i, int i1) { add(status); }
        @Override public void add(Status status, boolean b, int i, int i1) { add(status); }
        @Override public void add(Status status, boolean b, long l, int i) { add(status); }
        @Override public void add(Status status, boolean b, long l, int i, int i1) { add(status); }
        @Override public void add(Status status, boolean b, int i, long l) { add(status); }
        @Override public void add(Status status, boolean b, int i, long l, int i1) { add(status); }
        @Override public void add(Status status, boolean b, long l, int i, int i1) { add(status); }
        @Override public void clear() { statuses.clear(); }
    }

    /** Minimal {@link Context} implementation sufficient for the tests. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final RecordingStatusManager statusManager = new RecordingStatusManager();
        private SequenceNumberGenerator sequenceNumberGenerator;
        private String name = "test-context";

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
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return sequenceNumberGenerator; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            this.sequenceNumberGenerator = sequenceNumberGenerator;
        }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** Helper that creates a {@link SequenceNumberGeneratorModel} with the desired class name. */
    private SequenceNumberGeneratorModel createModelWithClassName(String className) throws Exception {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        // The real model stores the class name in a private field; we set it via reflection.
        java.lang.reflect.Field f = model.getClass().getDeclaredField("className");
        f.setAccessible(true);
        f.set(model, className);
        return model;
    }

    /** Utility to read the private {@code inError} flag from the handler. */
    private boolean getInErrorFlag(SequenceNumberGeneratorModelHandler handler) throws Exception {
        java.lang.reflect.Field f = SequenceNumberGeneratorModelHandler.class.getDeclaredField("inError");
        f.setAccessible(true);
        return (boolean) f.get(handler);
    }

    /** Utility to read the private {@code sequenceNumberGenerator} field from the handler. */
    private SequenceNumberGenerator getGeneratorField(SequenceNumberGeneratorModelHandler handler) throws Exception {
        java.lang.reflect.Field f = SequenceNumberGeneratorModelHandler.class.getDeclaredField("sequenceNumberGenerator");
        f.setAccessible(true);
        return (SequenceNumberGenerator) f.get(handler);
    }

    /* -------------------------------------------------------------
     *  Test cases
     * ------------------------------------------------------------- */

    @Test
    public void testMakeInstance_returnsCorrectHandler() {
        Context ctx = new SimpleContext();
        SequenceNumberGeneratorModelHandler handler =
                (SequenceNumberGeneratorModelHandler) SequenceNumberGeneratorModelHandler.makeInstance(ctx, null);
        assertThat(handler, is(notNullValue()));
        assertThat(handler.getClass(), equalTo(SequenceNumberGeneratorModelHandler.class));
    }

    @Test
    public void testHandle_withValidClassName_createsGeneratorAndPushesIt() throws Exception {
        Context ctx = new SimpleContext();
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // make the import map return the fully qualified name unchanged
        String fqcn = BasicSequenceNumberGenerator.class.getName();
        mic.addImport(fqcn, fqcn);

        SequenceNumberGeneratorModel model = createModelWithClassName(fqcn);
        handler.handle(mic, model);

        // No error flag should be set
        assertFalse(getInErrorFlag(handler));

        // The generator should have been instantiated
        SequenceNumberGenerator gen = getGeneratorField(handler);
        assertNotNull(gen);
        assertTrue(gen instanceof BasicSequenceNumberGenerator);

        // It must be the object on top of the MIC stack
        assertSame(gen, mic.peekObject());
    }

    @Test
    public void testHandle_missingClassName_setsErrorFlag_andDoesNotPush() throws Exception {
        Context ctx = new SimpleContext();
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        SequenceNumberGeneratorModel model = createModelWithClassName(null); // null class name
        handler.handle(mic, model);

        assertTrue("inError flag must be true when className is missing", getInErrorFlag(handler));
        // No object should have been pushed onto the stack
        assertTrue("object stack must be empty after error", mic.isObjectStackEmpty());
    }

    @Test
    public void testHandle_invalidClassName_throwsModelHandlerException_andSetsErrorFlag() throws Exception {
        Context ctx = new SimpleContext();
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        String bogus = "non.existent.ClassName";
        mic.addImport(bogus, bogus);
        SequenceNumberGeneratorModel model = createModelWithClassName(bogus);

        try {
            handler.handle(mic, model);
            fail("Expected ModelHandlerException due to class‑loading failure");
        } catch (ModelHandlerException e) {
            // expected
        }

        assertTrue("inError flag must be true after class‑loading failure", getInErrorFlag(handler));
        assertTrue("object stack must be empty after failure", mic.isObjectStackEmpty());
    }

    @Test
    public void testPostHandle_whenInError_isANoOp() throws Exception {
        Context ctx = new SimpleContext();
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(ctx);
        // force error flag via reflection
        java.lang.reflect.Field f = SequenceNumberGeneratorModelHandler.class.getDeclaredField("inError");
        f.setAccessible(true);
        f.setBoolean(handler, true);

        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // even if the stack contains something, postHandle must simply return
        mic.pushObject(new Object());

        handler.postHandle(mic, null);

        // No generator should have been registered in the context
        assertNull("Context must not have a SequenceNumberGenerator after postHandle when inError is true",
                ctx.getSequenceNumberGenerator());
        // Stack should remain unchanged
        assertEquals(1, mic.getObjectStack().size());
    }

    @Test
    public void testPostHandle_successfulRegistration() throws Exception {
        Context ctx = new SimpleContext();
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        String fqcn = BasicSequenceNumberGenerator.class.getName();
        mic.addImport(fqcn, fqcn);
        SequenceNumberGeneratorModel model = createModelWithClassName(fqcn);
        handler.handle(mic, model); // push generator

        // pre‑condition checks
        assertFalse(getInErrorFlag(handler));
        SequenceNumberGenerator gen = getGeneratorField(handler);
        assertSame(gen, mic.peekObject());

        // invoke postHandle
        handler.postHandle(mic, null);

        // The generator must have been popped and registered with the context
        assertTrue("object stack must be empty after successful postHandle", mic.isObjectStackEmpty());
        assertSame("Context must hold the same generator instance", gen, ctx.getSequenceNumberGenerator());
    }

    @Test
    public void testPostHandle_stackMismatch_logsWarningAndLeavesStackIntact() throws Exception {
        Context ctx = new SimpleContext();
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        String fqcn = BasicSequenceNumberGenerator.class.getName();
        mic.addImport(fqcn, fqcn);
        SequenceNumberGeneratorModel model = createModelWithClassName(fqcn);
        handler.handle(mic, model); // pushes the correct generator

        // Replace the top of the stack with a different object
        mic.popObject();
        Object other = new Object();
        mic.pushObject(other);

        // Capture warnings before calling postHandle
        RecordingStatusManager sm = (RecordingStatusManager) ctx.getStatusManager();

        handler.postHandle(mic, null);

        // Verify that a warning was recorded
        boolean warned = sm.getCopyOfStatusList().stream()
                .anyMatch(s -> s instanceof WarnStatus && s.getMessage().contains("hook pushed earlier"));
        assertTrue("A warning about stack mismatch must be logged", warned);

        // Stack must still contain the foreign object (no pop)
        assertEquals(1, mic.getObjectStack().size());
        assertSame(other, mic.peekObject());

        // Context must NOT have a generator registered
        assertNull(ctx.getSequenceNumberGenerator());
    }
}
