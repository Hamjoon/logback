package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.lang.annotation.*;

import static org.junit.Assert.*;

public class DefaultProcessorTest {

    /* --------------------------------------------------------------------- */
    /* Helper classes / annotations                                           */
    /* --------------------------------------------------------------------- */

    /** Minimal {@link Context} implementation – only the methods used by the
     *  code under test are given a concrete implementation; everything else
     *  returns {@code null} or a harmless default. */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** Minimal {@link StatusManager} – records messages that are added. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<String> messages = new ArrayList<>();

        List<String> getMessages() { return messages; }

        @Override public void add(Status status) { messages.add(status.getMessage()); }
        // The real interface contains many more methods; they are not needed for the tests.
        @Override public void addInfo(String msg) { messages.add(msg); }
        @Override public void addInfo(String msg, Throwable ex) { messages.add(msg + " : " + ex); }
        @Override public void addWarn(String msg) { messages.add(msg); }
        @Override public void addWarn(String msg, Throwable ex) { messages.add(msg + " : " + ex); }
        @Override public void addError(String msg) { messages.add(msg); }
        @Override public void addError(String msg, Throwable ex) { messages.add(msg + " : " + ex); }
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public void reset() { messages.clear(); }
    }

    /** Simple concrete {@link ModelHandlerBase} used throughout the tests. */
    private static class SimpleHandler extends ModelHandlerBase {
        private final AtomicBoolean handleCalled;
        private final AtomicBoolean postHandleCalled;

        SimpleHandler(Context context,
                      AtomicBoolean handleCalled,
                      AtomicBoolean postHandleCalled) {
            super(context);
            this.handleCalled = handleCalled;
            this.postHandleCalled = postHandleCalled;
        }

        @Override
        protected Class<? extends Model> getSupportedModelClass() { return Model.class; }

        @Override
        protected boolean isSupportedModelType(Model model) { return true; }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            handleCalled.set(true);
        }

        @Override
        public void postHandle(ModelInterpretationContext mic, Model model) {
            postHandleCalled.set(true);
        }
    }

    /** Handler that only provides a {@code (Context)} constructor. */
    private static class ContextOnlyHandler extends ModelHandlerBase {
        ContextOnlyHandler(Context context) { super(context); }

        @Override protected Class<? extends Model> getSupportedModelClass() { return Model.class; }
        @Override protected boolean isSupportedModelType(Model model) { return true; }
        @Override public void handle(ModelInterpretationContext mic, Model model) {}
    }

    /** Handler that provides a {@code (Context, BeanDescriptionCache)} constructor. */
    private static class ContextAndBdcHandler extends ModelHandlerBase {
        ContextAndBdcHandler(Context context, BeanDescriptionCache bdc) { super(context); }
        @Override protected Class<? extends Model> getSupportedModelClass() { return Model.class; }
        @Override protected boolean isSupportedModelType(Model model) { return true; }
        @Override public void handle(ModelInterpretationContext mic, Model model) {}
    }

    /** Model subclass used to differentiate handler registration. */
    private static class MyModel extends Model { }

    /** Annotation used by the production code to indicate processing phase. */
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface PhaseIndicator {
        ProcessingPhase phase();
    }

    /** Model annotated with {@link PhaseIndicator} to force SECOND phase. */
    @PhaseIndicator(phase = ProcessingPhase.SECOND)
    private static class SecondPhaseModel extends Model { }

    /** Test‑specific subclass of {@link DefaultProcessor} that captures
     *  messages sent via {@code addError}/{@code addInfo}/{@code addWarn}. */
    private static class TestProcessor extends DefaultProcessor {
        final List<String> errors = new ArrayList<>();
        final List<String> infos = new ArrayList<>();
        final List<String> warns = new ArrayList<>();

        TestProcessor(Context context, ModelInterpretationContext mic) {
            super(context, mic);
        }

        @Override public void addError(String msg) { errors.add(msg); }
        @Override public void addError(String msg, Throwable ex) { errors.add(msg + " : " + ex); }
        @Override public void addInfo(String msg) { infos.add(msg); }
        @Override public void addInfo(String msg, Throwable ex) { infos.add(msg + " : " + ex); }
        @Override public void addWarn(String msg) { warns.add(msg); }
        @Override public void addWarn(String msg, Throwable ex) { warns.add(msg + " : " + ex); }

        /** expose protected method for the test */
        void invokeAnalyseDependencies(Model model) { analyseDependencies(model); }
    }

    /* --------------------------------------------------------------------- */
    /* Test cases                                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddHandlerFirstPhase() {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        TestProcessor processor = new TestProcessor(context, mic);

        final AtomicBoolean handled = new AtomicBoolean(false);
        final AtomicBoolean postHandled = new AtomicBoolean(false);

        ModelHandlerFactoryMethod factory = (c, i) ->
                new SimpleHandler(c, handled, postHandled);

        processor.addHandler(MyModel.class, factory);

        MyModel model = new MyModel(); // unhandled by default
        int count = processor.mainTraverse(model, processor.getPhaseOneFilter());

        assertEquals(1, count);
        assertTrue("handler.handle should have been called", handled.get());
        assertTrue("handler.postHandle should have been called", postHandled.get());
    }

    @Test
    public void testAddHandlerSecondPhase() {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        TestProcessor processor = new TestProcessor(context, mic);

        final AtomicBoolean handled = new AtomicBoolean(false);
        final AtomicBoolean postHandled = new AtomicBoolean(false);

        ModelHandlerFactoryMethod factory = (c, i) ->
                new SimpleHandler(c, handled, postHandled);

        processor.addHandler(SecondPhaseModel.class, factory);

        SecondPhaseModel model = new SecondPhaseModel();

        int count = processor.secondPhaseTraverse(model, processor.getPhaseTwoFilter());

        assertEquals(1, count);
        assertTrue("handler.handle should have been called in second phase", handled.get());
        assertTrue("handler.postHandle should have been called in second phase", postHandled.get());
    }

    @Test
    public void testAnalyseDependencies() {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        TestProcessor processor = new TestProcessor(context, mic);

        final AtomicBoolean handled = new AtomicBoolean(false);
        final AtomicBoolean postHandled = new AtomicBoolean(false);

        // analyser supplier returns a SimpleHandler that records calls
        processor.addAnalyser(MyModel.class,
                () -> new SimpleHandler(context, handled, postHandled));

        MyModel parent = new MyModel();
        MyModel child = new MyModel();
        parent.addSubModel(child);

        processor.invokeAnalyseDependencies(parent);

        assertTrue("analyseDependencies should invoke handle()", handled.get());
        assertTrue("analyseDependencies should invoke postHandle()", postHandled.get());
    }

    @Test
    public void testInstantiateHandlerWithContextConstructor() {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        TestProcessor processor = new TestProcessor(context, mic);

        ModelHandlerBase handler = processor.instantiateHandler(ContextOnlyHandler.class);
        assertNotNull("Handler with (Context) constructor should be instantiated", handler);
        assertTrue(handler instanceof ContextOnlyHandler);
    }

    @Test
    public void testInstantiateHandlerWithContextAndBdcConstructor() {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        TestProcessor processor = new TestProcessor(context, mic);

        ModelHandlerBase handler = processor.instantiateHandler(ContextAndBdcHandler.class);
        assertNotNull("Handler with (Context, BeanDescriptionCache) constructor should be instantiated", handler);
        assertTrue(handler instanceof ContextAndBdcHandler);
    }

    @Test
    public void testCreateHandlerMissingFactory() {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        TestProcessor processor = new TestProcessor(context, mic);

        MyModel model = new MyModel();
        ModelHandlerBase handler = processor.createHandler(model);
        assertNull("createHandler should return null when no factory is registered", handler);
        assertTrue("An error message should be recorded", processor.errors.stream()
                .anyMatch(msg -> msg.contains("Can't handle model of type")));
    }

    @Test
    public void testProcessNullModel() {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        TestProcessor processor = new TestProcessor(context, mic);

        processor.process(null);
        assertTrue("process(null) should record an error", processor.errors.stream()
                .anyMatch(msg -> msg.contains("Expecting non null model to process")));
    }

    @Test
    public void testProcessHappyPath() {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        TestProcessor processor = new TestProcessor(context, mic);

        final AtomicBoolean handled = new AtomicBoolean(false);
        final AtomicBoolean postHandled = new AtomicBoolean(false);

        ModelHandlerFactoryMethod factory = (c, i) ->
                new SimpleHandler(c, handled, postHandled);
        processor.addHandler(MyModel.class, factory);

        MyModel root = new MyModel();
        MyModel child = new MyModel();
        root.addSubModel(child);

        // No dependencies → second phase will also handle the same models
        processor.process(root);

        // main phase should have handled both models (root + child)
        assertEquals(2, processor.infos.size() - 1); // the final "End of configuration." info is also present
        assertTrue("Both models should have been handled in the first phase", handled.get());
        assertTrue("postHandle should have been called for both models", postHandled.get());

        // verify that the final info message is present
        assertTrue(processor.infos.stream().anyMatch(msg -> msg.contains("End of configuration.")));
    }
}
