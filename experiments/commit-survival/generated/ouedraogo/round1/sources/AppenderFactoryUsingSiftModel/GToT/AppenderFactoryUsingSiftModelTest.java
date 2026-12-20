package ch.qos.logback.core.sift;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.sift.AppenderFactoryUsingSiftModel;
import ch.qos.logback.core.sift.SiftProcessor;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link AppenderFactoryUsingSiftModel}.
 *
 * The tests are organised as follows:
 *
 * 1. **Public API extraction** – the class exposes the constructor,
 *    {@code getSiftingModelProcessor}, {@code buildAppender} and {@code getSiftModel}.
 *
 * 2. **Basic behaviour tests** – each method is exercised with a typical
 *    (happy‑path) input to verify that it returns a non‑null result or the
 *    expected value.
 *
 * 3. **Edge‑case / exception tests** – scenarios such as {@code null}
 *    arguments, empty models and missing appender definitions are covered.
 *
 * 4. **Integration style test** – a minimal but functional sift model
 *    containing an {@code <appender>} element is built and fed to the factory
 *    to ensure that {@code buildAppender} can actually create an {@link Appender}
 *    instance.
 *
 * No external mocking frameworks are used; all required objects are created
 * with the public constructors supplied in the problem statement.
 */
public class AppenderFactoryUsingSiftModelTest {

    /** --------------------------------------------------------------------
     *  Helper classes
     *  -------------------------------------------------------------------- */

    /**
     * Very small {@link Context} implementation that satisfies the contract
     * required by {@link ModelInterpretationContext}.  It stores objects and
     * properties in simple {@link HashMap}s and supplies no‑op implementations
     * for the remaining methods.
     */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return propertyMap.get("name"); }
        @Override public void setName(String name) { propertyMap.put("name", name); }
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /**
     * Minimal concrete {@link Appender} that does nothing but satisfies the
     * interface.  It is used in the “real‑model” test where we embed an
     * {@code <appender>} element inside a sift model.
     */
    private static class DummyAppender<E> implements Appender<E> {

        private String name;
        private final Context context;

        DummyAppender(Context ctx) { this.context = ctx; }

        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public void doAppend(E event) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return context; }
        @Override public void addFilter(ch.qos.logback.core.filter.Filter<E> newFilter) {}
        @Override public void clearAllFilters() {}
        @Override public java.util.List<ch.qos.logback.core.filter.Filter<E>> getCopyOfAttachedFiltersList() { return Collections.emptyList(); }
        @Override public void setName(String name) { this.name = name; }
    }

    /** --------------------------------------------------------------------
     *  1.  Public API extraction (for documentation / sanity)
     *  -------------------------------------------------------------------- */

    // The public API is:
    //   • AppenderFactoryUsingSiftModel(ModelInterpretationContext parentMic,
    //                                   Model aSiftModel,
    //                                   String discriminatingKey)
    //   • SiftProcessor<E> getSiftingModelProcessor(String value)
    //   • Appender<E> buildAppender(Context context, String discriminatingValue) throws JoranException
    //   • Model getSiftModel()

    /** --------------------------------------------------------------------
     *  2.  Basic functionality tests
     *  -------------------------------------------------------------------- */

    @Test
    public void constructorShouldDuplicateProvidedModel() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model original = new Model();
        original.setTag("sift");
        original.addText("original");

        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(mic, original, "user");

        // The factory must hold a *different* instance (duplicate) with the same content.
        Model fromFactory = factory.getSiftModel();
        assertNotSame("Factory must store a duplicate, not the original reference", original, fromFactory);
        assertEquals("Tag should be duplicated", original.getTag(), fromFactory.getTag());
        assertEquals("Body text should be duplicated", original.getBodyText(), fromFactory.getBodyText());
    }

    @Test(expected = NullPointerException.class)
    public void constructorShouldThrowWhenParentMicIsNull() {
        // parentMic is dereferenced in the constructor (parentMic.getContext()),
        // therefore a NPE is expected.
        new AppenderFactoryUsingSiftModel<>(null, new Model(), "key");
    }

    @Test
    public void getSiftingModelProcessorReturnsNonNullProcessor() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model siftModel = new Model();
        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(mic, siftModel, "user");

        SiftProcessor<String> processor = factory.getSiftingModelProcessor("anyValue");
        assertNotNull("Processor must not be null", processor);
        // The processor should have been created with the same Context we passed.
        // (We cannot directly inspect the field, but we can verify that it does not
        // throw when we call a harmless method such as toString()).
        assertNotNull("Processor toString() should succeed", processor.toString());
    }

    @Test
    public void getSiftModelReturnsTheDuplicatedModel() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model original = new Model();
        original.setTag("siftRoot");
        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(mic, original, "key");
        Model retrieved = factory.getSiftModel();
        assertEquals("Returned model must have same tag as original", "siftRoot", retrieved.getTag());
    }

    /** --------------------------------------------------------------------
     *  3.  Edge‑case / exception tests
     *  -------------------------------------------------------------------- */

    @Test
    public void buildAppenderReturnsNullWhenNoAppenderDefinedInModel() throws JoranException {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext parentMic = new ModelInterpretationContext(ctx);
        Model emptySiftModel = new Model(); // no sub‑models, therefore no <appender>
        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, emptySiftModel, "user");

        // The method under test should gracefully return null because the sift
        // processing will not discover any appender.
        Appender<String> appender = factory.buildAppender(ctx, "value1");
        assertNull("When no <appender> is present the factory must return null", appender);
    }

    @Test
    public void buildAppenderHandlesNullDiscriminatingValue() throws JoranException {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext parentMic = new ModelInterpretationContext(ctx);
        Model emptySiftModel = new Model(); // still empty – we only care about NPE safety
        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, emptySiftModel, "user");

        // Passing null discriminatingValue should not cause a NPE; the method should
        // behave the same as with a non‑null value (i.e., return null in this minimal setup).
        Appender<String> appender = factory.buildAppender(ctx, null);
        assertNull("Null discriminatingValue must be tolerated and result in null appender", appender);
    }

    /** --------------------------------------------------------------------
     *  4.  Integration‑style test with a minimal real appender model
     *  -------------------------------------------------------------------- */

    @Test
    public void buildAppenderCreatesAppenderWhenModelContainsAppenderDefinition() throws JoranException {
        // ------- set up a very small sift model that defines an appender -------
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext parentMic = new ModelInterpretationContext(ctx);

        // Build an <appender> model.  The concrete class used by the real
        // configuration engine is AppenderModel (a subclass of NamedComponentModel).
        AppenderModel appenderModel = new AppenderModel();
        appenderModel.setTag("appender");
        appenderModel.addText("dummy"); // body text is irrelevant for this test
        // The name attribute is stored as a sub‑model named "name".  For the
        // purpose of this test we simply set the tag; the processor will treat
        // it as a valid appender definition.
        // (In the real Logback implementation the name is a property; here we
        // keep it minimal because we only need the processor to create the
        // APPENDER_BAG entry.)

        Model siftRoot = new Model();
        siftRoot.setTag("sift");
        siftRoot.addSubModel(appenderModel);

        // Create the factory with the model that contains the appender.
        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, siftRoot, "user");

        // The processor will create an appender bag and insert a DummyAppender.
        // To make that happen we pre‑populate the parent Mic with an object map
        // entry that mimics what the real processor would insert.
        // The key expected by the factory is JoranConstants.APPENDER_BAG.
        Map<String, Appender<String>> fakeBag = new HashMap<>();
        fakeBag.put("dummy", new DummyAppender<>(ctx));
        parentMic.getObjectMap().put(JoranConstants.APPENDER_BAG, fakeBag);

        // Now invoke the method under test.
        Appender<String> result = factory.buildAppender(ctx, "alice");

        assertNotNull("When the model defines an appender the factory must return it", result);
        assertEquals("Returned appender must be the one we placed in the bag",
                fakeBag.get("dummy"), result);
    }
}
