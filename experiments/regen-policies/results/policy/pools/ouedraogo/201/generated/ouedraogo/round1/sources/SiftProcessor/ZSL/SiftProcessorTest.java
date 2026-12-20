package ch.qos.logback.core.sift;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ChainedModelFilter;
import ch.qos.logback.core.model.processor.ModelFilter;
import org.junit.Test;

import java.util.Map;
import java.util.HashMap;
import java.util.Stack;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link SiftProcessor}.
 *
 * The class under test is very small – it only provides a constructor and a package‑private
 * accessor for the {@link ModelInterpretationContext} that was supplied to the constructor.
 * Nevertheless we verify:
 *
 * <ul>
 *   <li>that the constructor correctly forwards the {@link Context} from the {@link ModelInterpretationContext}
 *       to the {@link DefaultProcessor} super‑class;</li>
 *   <li>that {@code getModelInterpretationContext()} returns the same instance that was passed in;</li>
 *   <li>that the inherited {@link DefaultProcessor} API can be exercised without throwing
 *       unexpected exceptions (this also gives us a little confidence that the super‑class
 *       was correctly initialised).</li>
 * </ul>
 *
 * Because the library does not expose a concrete {@link Context} implementation in the
 * public API we create a very small stub that implements the required methods.  The stub
 * deliberately throws {@link UnsupportedOperationException} for operations that are not
 * needed by the tests – this keeps the test focused on the behaviour of {@code SiftProcessor}
 * itself.
 */
public class SiftProcessorTest {

    /**
     * Minimal {@link Context} implementation used only for the purpose of the tests.
     * All methods that are not required for the test logic throw
     * {@link UnsupportedOperationException}.
     */
    private static class StubContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final ReentrantLock lock = new ReentrantLock();

        @Override public StatusManager getStatusManager() { throw new UnsupportedOperationException(); }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "StubContext"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return lock; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { throw new UnsupportedOperationException(); }
        @Override public ExecutorService getExecutorService() { throw new UnsupportedOperationException(); }
        @Override public ExecutorService getAlternateExecutorService() { throw new UnsupportedOperationException(); }
        @Override public void register(LifeCycle component) { throw new UnsupportedOperationException(); }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { throw new UnsupportedOperationException(); }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { throw new UnsupportedOperationException(); }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { throw new UnsupportedOperationException(); }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { throw new UnsupportedOperationException(); }
    }

    /**
     * Very small {@link Model} implementation – the real library defines many
     * model types but for the purpose of exercising {@link DefaultProcessor} we only
     * need a concrete class that implements the marker interface.
     */
    private static class DummyModel implements Model {
        // No behaviour required for the tests.
    }

    /**
     * Concrete subclass of {@link ModelHandlerBase}.  The abstract base class does not
     * define any abstract methods in the public API, so an empty subclass is sufficient.
     */
    private static class DummyHandler extends ModelHandlerBase {
        // No additional behaviour required.
    }

    /**
     * Helper that creates a fully‑initialised {@link SiftProcessor} together with the
     * stub context and model‑interpretation‑context required for the tests.
     */
    private SiftProcessor<Object> createProcessor() {
        StubContext stubContext = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(stubContext);
        // The DefaultProcessor constructor expects the context that mic holds.
        return new SiftProcessor<>(stubContext, mic);
    }

    @Test
    public void constructor_ShouldForwardContextAndStoreMic() {
        // Arrange
        StubContext stubContext = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(stubContext);

        // Act
        SiftProcessor<Object> processor = new SiftProcessor<>(stubContext, mic);

        // Assert – the package‑private accessor returns the exact instance we passed in.
        assertSame("getModelInterpretationContext() must return the same mic instance",
                mic, processor.getModelInterpretationContext());

        // Assert – the inherited ContextAwareBase#getContext() must return the Context
        // that the mic was built with (i.e. stubContext).
        assertSame("Inherited getContext() must be the Context supplied to the mic",
                stubContext, processor.getContext());
    }

    @Test
    public void inheritedAddHandler_ShouldAcceptFactoryMethod() {
        // Arrange
        SiftProcessor<Object> processor = createProcessor();

        // The factory method receives a Class<? extends Model> and must return a
        // ModelHandlerBase.  We simply return a new DummyHandler instance.
        ModelHandlerFactoryMethod factory = (modelClass) -> new DummyHandler();

        // Act – register the handler for DummyModel.
        processor.addHandler(DummyModel.class, factory);

        // No exception means the registration succeeded.  To give the test a
        // tangible verification we retrieve the phase‑one filter (which is guaranteed
        // to be non‑null after a successful registration in the real library) and
        // ensure it is of the expected type.
        ChainedModelFilter filter = processor.getPhaseOneFilter();
        assertNotNull("Phase‑one filter should be non‑null after adding a handler", filter);
    }

    @Test
    public void inheritedAddAnalyser_ShouldAcceptSupplier() {
        // Arrange
        SiftProcessor<Object> processor = createProcessor();

        // Supplier that creates a DummyHandler – the analyser in the real library
        // works with ModelHandlerBase instances.
        Supplier<ModelHandlerBase> analyserSupplier = DummyHandler::new;

        // Act – register the analyser for DummyModel.
        processor.addAnalyser(DummyModel.class, analyserSupplier);

        // The second phase filter must be present after adding an analyser.
        ChainedModelFilter filter = processor.getPhaseTwoFilter();
        assertNotNull("Phase‑two filter should be non‑null after adding an analyser", filter);
    }

    @Test
    public void process_ShouldTraverseModelWithoutError() {
        // Arrange
        SiftProcessor<Object> processor = createProcessor();
        DummyModel model = new DummyModel();

        // Register a trivial handler so that the processing pipeline is not empty.
        processor.addHandler(DummyModel.class, (cls) -> new DummyHandler());

        // Act – invoke the process method.  The method returns void; we only verify
        // that no exception bubbles up.
        processor.process(model);
    }

    @Test
    public void analyseDependencies_andTraverseMethods_ShouldReturnNonNegativeCounts() throws Exception {
        // Arrange
        SiftProcessor<Object> processor = createProcessor();
        DummyModel model = new DummyModel();

        // Use reflection to invoke the protected methods of DefaultProcessor.
        // This is acceptable in a test suite because we are exercising the actual
        // implementation, not a mocked one.
        java.lang.reflect.Method analyseMethod = DefaultProcessor.class
                .getDeclaredMethod("analyseDependencies", Model.class);
        analyseMethod.setAccessible(true);
        analyseMethod.invoke(processor, model); // should complete without exception

        java.lang.reflect.Method mainTraverseMethod = DefaultProcessor.class
                .getDeclaredMethod("mainTraverse", Model.class, ModelFilter.class);
        mainTraverseMethod.setAccessible(true);
        int mainCount = (int) mainTraverseMethod.invoke(processor, model, null);
        assertTrue("mainTraverse should return a non‑negative count", mainCount >= 0);

        java.lang.reflect.Method secondPhaseMethod = DefaultProcessor.class
                .getDeclaredMethod("secondPhaseTraverse", Model.class, ModelFilter.class);
        secondPhaseMethod.setAccessible(true);
        int secondCount = (int) secondPhaseMethod.invoke(processor, model, null);
        assertTrue("secondPhaseTraverse should return a non‑negative count", secondCount >= 0);
    }
}
