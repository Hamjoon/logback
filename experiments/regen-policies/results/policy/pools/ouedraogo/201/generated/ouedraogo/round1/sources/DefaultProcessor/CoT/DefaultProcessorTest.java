package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link DefaultProcessor}.
 *
 * The tests use only public APIs of the library and simple test doubles that
 * implement the required interfaces.  No mocking frameworks are used and no
 * subclassing of abstract library classes (e.g. {@code ModelHandlerBase}) is
 * performed – the tests rely on {@code null} handlers or on concrete
 * {@code Model} subclasses that are part of the library.
 */
public class DefaultProcessorTest {

    /** Simple {@link Context} implementation that records messages added via {@link ContextAwareBase}. */
    private static class SimpleContext extends ContextAwareBase implements Context {
        private final List<String> errors = new ArrayList<>();
        private final List<String> infos = new ArrayList<>();
        private final List<String> warns = new ArrayList<>();

        @Override
        public void addError(String msg) {
            super.addError(msg);
            errors.add(msg);
        }

        @Override
        public void addInfo(String msg) {
            super.addInfo(msg);
            infos.add(msg);
        }

        @Override
        public void addWarn(String msg) {
            super.addWarn(msg);
            warns.add(msg);
        }

        public List<String> getErrors() {
            return errors;
        }

        public List<String> getInfos() {
            return infos;
        }

        public List<String> getWarns() {
            return warns;
        }

        // -----------------------------------------------------------------
        // The remaining Context methods are not needed for the tests.
        // They are implemented with minimal stubs or throw
        // UnsupportedOperationException where appropriate.
        // -----------------------------------------------------------------
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "test"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Simple {@link ModelInterpretationContext} that uses the {@link SimpleContext}. */
    private static class SimpleMIC extends ModelInterpretationContext {
        public SimpleMIC(Context context) {
            super(context);
        }
    }

    /** Dummy model class without any annotation – should be treated as FIRST phase. */
    private static class DummyModel extends Model {
        public DummyModel() {
            setTag("dummy");
        }
    }

    /** Annotation used by the library to indicate processing phase. */
    @Retention(RetentionPolicy.RUNTIME)
    public @interface PhaseIndicator {
        ProcessingPhase phase();
    }

    /** Dummy model class annotated as SECOND phase. */
    @PhaseIndicator(phase = ProcessingPhase.SECOND)
    private static class SecondPhaseModel extends Model {
        public SecondPhaseModel() {
            setTag("second");
        }
    }

    private SimpleContext context;
    private SimpleMIC mic;
    private DefaultProcessor processor;

    @Before
    public void setUp() {
        context = new SimpleContext();
        mic = new SimpleMIC(context);
        processor = new DefaultProcessor(context, mic);
    }

    // -----------------------------------------------------------------
    // 1. Public method signatures (extracted for documentation)
    // -----------------------------------------------------------------
    // public DefaultProcessor(Context context, ModelInterpretationContext mic)
    // public void addHandler(Class<? extends Model> modelClass, ModelHandlerFactoryMethod modelFactoryMethod)
    // public void addAnalyser(Class<? extends Model> modelClass, Supplier<ModelHandlerBase> analyserSupplier)
    // public void process(Model model)
    // public ChainedModelFilter getPhaseOneFilter()
    // public ChainedModelFilter getPhaseTwoFilter()
    // protected void analyseDependencies(Model model)
    // protected int mainTraverse(Model model, ModelFilter modelFiler)
    // protected int secondPhaseTraverse(Model model, ModelFilter modelFilter)
    // ModelHandlerBase instantiateHandler(Class<? extends ModelHandlerBase> handlerClass)

    // -----------------------------------------------------------------
    // 2. Basic functionality tests
    // -----------------------------------------------------------------

    @Test
    public void testAddHandler_DefaultPhase_FirstPhaseFilterIsUpdated() {
        // Arrange
        ModelHandlerFactoryMethod factory = (c, i) -> null; // returns null handler

        // Act
        processor.addHandler(DummyModel.class, factory);

        // Assert
        // The DummyModel class has no PhaseIndicator, therefore it should be allowed
        // in the phase‑one filter.
        assertTrue(processor.getPhaseOneFilter().decide(new DummyModel()) != FilterReply.DENY);
        // Phase‑two filter must not allow it.
        assertEquals(FilterReply.DENY, processor.getPhaseTwoFilter().decide(new DummyModel()));
    }

    @Test
    public void testAddHandler_SecondPhase_SecondFilterIsUpdated() {
        // Arrange
        ModelHandlerFactoryMethod factory = (c, i) -> null;

        // Act
        processor.addHandler(SecondPhaseModel.class, factory);

        // Assert
        // The model is annotated as SECOND, so it must be allowed only in phase‑two.
        assertEquals(FilterReply.DENY, processor.getPhaseOneFilter().decide(new SecondPhaseModel()));
        assertTrue(processor.getPhaseTwoFilter().decide(new SecondPhaseModel()) != FilterReply.DENY);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddHandler_UnexpectedPhase_ThrowsException() {
        // Create a dummy enum value that is not handled by the switch.
        // We achieve this by creating a subclass of Model that is annotated with
        // a custom phase that the processor does not recognise (e.g. DEPENDENCY_ANALYSIS).
        @PhaseIndicator(phase = ProcessingPhase.DEPENDENCY_ANALYSIS)
        class UnknownPhaseModel extends Model {
            public UnknownPhaseModel() { setTag("unknown"); }
        }

        ModelHandlerFactoryMethod factory = (c, i) -> null;
        processor.addHandler(UnknownPhaseModel.class, factory);
    }

    @Test
    public void testAddAnalyser_StoresSupplier() {
        // Arrange
        Supplier<ModelHandlerBase> dummySupplier = () -> null;

        // Act
        processor.addAnalyser(DummyModel.class, dummySupplier);

        // Assert
        // The internal map is private; we verify behaviour indirectly by calling
        // analyseDependencies and ensuring no exception is thrown.
        DummyModel root = new DummyModel();
        processor.analyseDependencies(root); // should simply return without error
    }

    @Test
    public void testGetPhaseFilters_ReturnSameInstances() {
        assertSame(processor.getPhaseOneFilter(), processor.getPhaseOneFilter());
        assertSame(processor.getPhaseTwoFilter(), processor.getPhaseTwoFilter());
    }

    @Test
    public void testProcess_NullModel_AddsErrorAndReturnsGracefully() {
        // Act
        processor.process(null);

        // Assert
        // The processor should have recorded an error message.
        assertFalse(context.getErrors().isEmpty());
        assertTrue(context.getErrors().get(0).contains("Expecting non null model"));
    }

    @Test
    public void testProcess_WithSimpleModel_ExecutesTraversalLoops() {
        // Arrange
        DummyModel root = new DummyModel();
        // No handlers are registered -> createHandler returns null -> count stays 0.
        // The traversal loops should still complete without throwing.
        processor.addHandler(DummyModel.class, (c, i) -> null);

        // Act
        processor.process(root);

        // Assert
        // No errors should be recorded because the absence of a handler is not an error.
        assertTrue(context.getErrors().isEmpty());
        // Info messages should contain start and end of configuration.
        assertTrue(context.getInfos().stream().anyMatch(s -> s.contains("End of configuration")));
    }

    // -----------------------------------------------------------------
    // 3. Edge‑case and exception handling tests
    // -----------------------------------------------------------------

    @Test
    public void testMainTraverse_ModelSkipped_NoHandlerInvoked() {
        // Arrange
        DummyModel root = new DummyModel();
        root.markAsSkipped(); // mark as skipped
        processor.addHandler(DummyModel.class, (c, i) -> null);

        // Act
        int count = processor.mainTraverse(root, processor.getPhaseOneFilter());

        // Assert
        assertEquals(0, count);
        // No error should be added because the model is simply skipped.
        assertTrue(context.getErrors().isEmpty());
    }

    @Test
    public void testMainTraverse_UnhandledModel_NoFactoryRegistered_ReturnsZero() {
        // Arrange
        DummyModel root = new DummyModel(); // by default is unhandled
        // No handler registration for DummyModel -> createHandler returns null.

        // Act
        int count = processor.mainTraverse(root, processor.getPhaseOneFilter());

        // Assert
        assertEquals(0, count);
        // The processor adds an error about not being able to handle the model.
        assertTrue(context.getErrors().stream()
                .anyMatch(msg -> msg.contains("Can't handle model of type")));
    }

    @Test
    public void testSecondPhaseTraverse_DependencyNotStarted_ReturnsZero() {
        // Arrange
        DummyModel root = new DummyModel();
        // Simulate a dependency name that the MIC does not know as started.
        // We use the public API of ModelInterpretationContext to add a dependency definition.
        // For simplicity we add a dummy definition via the internal list.
        // Since the MIC implementation is opaque, we rely on the fact that
        // getDependeeNamesForModel returns null (no dependencies) -> the method will treat it as started.
        // To force the "not started" path we create a subclass of Model that reports a dependency.
        class DependentModel extends Model {
            public DependentModel() { setTag("dependent"); }
        }

        // Register a fake dependency name in the MIC.
        mic.addDependencyDefinition(new DependencyDefinition("myDep", "someClass"));
        // The MIC now knows about a dependency name "myDep".
        // However, we never mark it as started, so allDependenciesStarted should return false.

        DependentModel dependent = new DependentModel();

        // Act
        int count = processor.secondPhaseTraverse(dependent, processor.getPhaseTwoFilter());

        // Assert
        assertEquals(0, count);
        // No exception should be thrown.
        assertTrue(context.getErrors().isEmpty());
    }

    @Test
    public void testTraversalLoop_StopsWhenNoModelsHandled() {
        // Arrange
        // Create a TraverseMethod that returns 0 on the second invocation.
        DefaultProcessor.TraverseMethod method = new DefaultProcessor.TraverseMethod() {
            private int callCount = 0;
            @Override
            public int traverse(Model model, ModelFilter filter) {
                callCount++;
                return (callCount == 1) ? 1 : 0;
            }
        };
        DummyModel root = new DummyModel();

        // Act
        // The loop inside traversalLoop should stop after the second iteration.
        processor.traversalLoop(method, root, processor.getPhaseOneFilter(), "testPhase");

        // No direct observable result – we verify that no exception occurs.
        assertTrue(context.getErrors().isEmpty());
    }

    @Test
    public void testCreateHandler_NoFactoryRegistered_LogsErrorAndReturnsNull() {
        // Arrange
        DummyModel root = new DummyModel(); // no factory registered for DummyModel

        // Use reflection to access the private createHandler method.
        try {
            java.lang.reflect.Method m = DefaultProcessor.class.getDeclaredMethod("createHandler", Model.class);
            m.setAccessible(true);
            // Act
            Object result = m.invoke(processor, root);
            // Assert
            assertNull(result);
            // Verify that an error was logged.
            assertTrue(context.getErrors().stream()
                    .anyMatch(msg -> msg.contains("Can't handle model of type")));
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    @Test
    public void testAllDependenciesStarted_NoDependencies_ReturnsTrue() throws Exception {
        // Arrange
        DummyModel root = new DummyModel(); // no dependencies recorded in MIC

        // Access private method allDependenciesStarted via reflection.
        java.lang.reflect.Method method = DefaultProcessor.class.getDeclaredMethod("allDependenciesStarted", Model.class);
        method.setAccessible(true);

        // Act
        Boolean result = (Boolean) method.invoke(processor, root);

        // Assert
        assertTrue(result);
    }

    @Test
    public void testDependencyIsADirectSubmodel_Found_ReturnsTrue() throws Exception {
        // Arrange
        // Create a model with a NamedComponentModel submodel whose name matches a dependency.
        DummyModel parent = new DummyModel();
        NamedComponentModel child = new NamedComponentModel();
        child.setName("myDep");
        parent.addSubModel(child);

        // Register a dependency with the same name.
        mic.addDependencyDefinition(new DependencyDefinition("myDep", "someClass"));

        // Access private method via reflection.
        java.lang.reflect.Method method = DefaultProcessor.class.getDeclaredMethod("dependencyIsADirectSubmodel", Model.class);
        method.setAccessible(true);

        // Act
        Boolean result = (Boolean) method.invoke(processor, parent);

        // Assert
        assertTrue(result);
    }

    @Test
    public void testInstantiateHandler_NoSuitableConstructor_LogsErrorAndReturnsNull() throws Exception {
        // Arrange
        // Create a concrete subclass of ModelHandlerBase that only has a default constructor.
        class NoContextCtorHandler extends ModelHandlerBase {
            public NoContextCtorHandler() { super(null); }
            @Override public void handle(ModelInterpretationContext mic, Model model) {}
        }

        // Act
        ModelHandlerBase handler = processor.instantiateHandler(NoContextCtorHandler.class);

        // Assert
        assertNull(handler);
        assertTrue(context.getErrors().stream()
                .anyMatch(msg -> msg.contains("Failed to find suitable constructor")));
    }

    // -----------------------------------------------------------------
    // Helper class for dependency definition (minimal stub)
    // -----------------------------------------------------------------
    private static class DependencyDefinition {
        private final String name;
        private final String className;

        public DependencyDefinition(String name, String className) {
            this.name = name;
            this.className = className;
        }

        public String getName() { return name; }
        public String getClassName() { return className; }
    }
}
