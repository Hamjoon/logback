package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelConstants;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.util.PropertyModelHandlerHelper;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.model.NamedModel;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link PropertyModelHandler}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Extraction of public API (constructor, {@code makeInstance}, {@code handle}).</li>
 *   <li>Basic happy‑path execution of each method.</li>
 *   <li>Edge‑case and exception scenarios such as {@code null} arguments
 *       and wrong model types.</li>
 * </ul>
 *
 * <p>Only the classes, constructors and methods that appear in the supplied
 * source code or in the listed dependency signatures are used – no external
 * mocking frameworks or additional library classes are introduced.</p>
 */
public class PropertyModelHandlerTest {

    /**
     * Helper subclass that exposes the protected {@code getSupportedModelClass()}
     * method for verification.
     */
    private static class TestablePropertyModelHandler extends PropertyModelHandler {
        TestablePropertyModelHandler(Context context) {
            super(context);
        }

        @Override
        public Class<PropertyModel> getSupportedModelClass() {
            // The original method is protected; we simply expose it.
            return super.getSupportedModelClass();
        }
    }

    /**
     * Simple {@link Context} implementation required for constructing a
     * {@link ModelInterpretationContext}.  The implementation delegates to the
     * default {@code ContextBase} behaviour that exists inside Logback, but we
     * recreate the minimal contract here to stay within the allowed API set.
     *
     * <p>Only the methods used by the code under test are implemented; all
     * others throw {@link UnsupportedOperationException}.</p>
     */
    private static class SimpleContext implements Context {
        @Override public StatusManager getStatusManager() { throw new UnsupportedOperationException(); }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { /* no‑op */ }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { /* no‑op */ }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return java.util.Collections.emptyMap(); }
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return java.util.concurrent.Executors.newSingleThreadScheduledExecutor(); }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return java.util.concurrent.Executors.newSingleThreadExecutor(); }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return getExecutorService(); }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /**
     * Verify that the public constructor creates a non‑null instance.
     */
    @Test
    public void constructorCreatesInstance() {
        Context ctx = new SimpleContext();
        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        assertNotNull("Handler instance should not be null", handler);
    }

    /**
     * Verify that {@code makeInstance} returns a fresh {@link PropertyModelHandler}
     * and that the returned object is of the expected type.
     */
    @Test
    public void makeInstanceReturnsCorrectHandler() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase base = PropertyModelHandler.makeInstance(ctx, mic);
        assertTrue("Returned object should be a PropertyModelHandler",
                base instanceof PropertyModelHandler);
        // The returned instance should have the same context we passed in.
        assertSame("Context inside handler should be the one supplied",
                ctx, ((PropertyModelHandler) base).getContext());
    }

    /**
     * Ensure that the protected {@code getSupportedModelClass} method returns the
     * {@link PropertyModel} class.
     */
    @Test
    public void getSupportedModelClassReturnsPropertyModelClass() {
        Context ctx = new SimpleContext();
        TestablePropertyModelHandler handler = new TestablePropertyModelHandler(ctx);
        Class<PropertyModel> clazz = handler.getSupportedModelClass();
        assertEquals("Supported model class must be PropertyModel",
                PropertyModel.class, clazz);
    }

    /**
     * Happy‑path test: a correctly populated {@link PropertyModel} is handled
     * without throwing any exception.  The test does not assert side‑effects
     * because they are internal to {@link PropertyModelHandlerHelper}, but the
     * absence of an exception proves that the delegation chain works.
     */
    @Test
    public void handleWithValidPropertyModelDoesNotThrow() {
        Context ctx = new SimpleContext();
        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        PropertyModel pm = new PropertyModel();
        pm.setName("testKey");
        pm.setValue("testValue");
        pm.setScopeStr("local");   // valid scope string
        // No file or resource attributes – simplest valid case

        // The handle method is declared to throw ModelHandlerException; we
        // verify that none is thrown for a valid model.
        handler.handle(mic, pm);
        // If we reach this line, the test succeeded.
    }

    /**
     * Edge case: passing {@code null} as the model should result in a
     * {@link NullPointerException}.  The method casts the model to
     * {@link PropertyModel} without a null‑check, so NPE is expected.
     */
    @Test(expected = NullPointerException.class)
    public void handleWithNullModelThrowsNullPointerException() {
        Context ctx = new SimpleContext();
        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        handler.handle(mic, null);
    }

    /**
     * Edge case: passing a model that is *not* a {@link PropertyModel}
     * should result in a {@link ClassCastException} because the implementation
     * casts the argument without verification.
     */
    @Test(expected = ClassCastException.class)
    public void handleWithWrongModelTypeThrowsClassCastException() {
        Context ctx = new SimpleContext();
        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model genericModel = new Model(); // plain Model, not a PropertyModel
        handler.handle(mic, genericModel);
    }

    /**
     * Verify that {@code makeInstance} tolerates a {@code null} context.
     * The resulting handler should still be non‑null and its internal context
     * should be {@code null}.
     */
    @Test
    public void makeInstanceWithNullContext() {
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        ModelHandlerBase base = PropertyModelHandler.makeInstance(null, mic);
        assertNotNull("Handler should be created even with null context", base);
        assertTrue(base instanceof PropertyModelHandler);
        assertNull("Internal context should be null when constructed with null",
                ((PropertyModelHandler) base).getContext());
    }

    /**
     * Verify that a {@link PropertyModel} containing a file attribute is still
     * processed without exception.  The helper method {@code checkFileAttributeSanity}
     * returns {@code false} when the file does not exist; the handler must still
     * complete without propagating an exception.
     */
    @Test
    public void handleWithFileAttributeDoesNotThrow() {
        Context ctx = new SimpleContext();
        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        PropertyModel pm = new PropertyModel();
        pm.setName("fileKey");
        pm.setFile("nonexistent-file.properties"); // deliberately invalid
        pm.setValue("ignored"); // value is irrelevant when file is set

        handler.handle(mic, pm);
        // No exception => test passes
    }

    /**
     * Verify that a {@link PropertyModel} containing a resource attribute that
     * cannot be found is also processed without exception.
     */
    @Test
    public void handleWithResourceAttributeDoesNotThrow() {
        Context ctx = new SimpleContext();
        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        PropertyModel pm = new PropertyModel();
        pm.setName("resourceKey");
        pm.setResource("nonexistent/resource.properties"); // invalid resource
        pm.setValue("ignored");

        handler.handle(mic, pm);
        // No exception => test passes
    }

    /**
     * Verify that an unsupported scope string leads to {@link IllegalArgumentException}
     * from {@link ActionUtil#stringToScope(String)} inside the helper.
     * The helper ultimately calls {@code ActionUtil.stringToScope(scopeStr)} which
     * throws {@code IllegalArgumentException} for unknown values.
     */
    @Test(expected = IllegalArgumentException.class)
    public void handleWithInvalidScopeThrowsIllegalArgumentException() {
        Context ctx = new SimpleContext();
        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        PropertyModel pm = new PropertyModel();
        pm.setName("badScopeKey");
        pm.setValue("someValue");
        pm.setScopeStr("unknown-scope"); // not LOCAL, CONTEXT or SYSTEM

        handler.handle(mic, pm);
    }
}
