package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import java.util.*;

// @ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getDefaultNestedComponentRegistry_Test {

    /**
     * The mock Context that is passed to the {@link ModelInterpretationContext} constructors.
     */
//     @Mock
    Context mockContext;

    /**
     * Instance created before each test.
     */
    ModelInterpretationContext mic;

    /**
     * A mock {@link DependencyDefinition} used in some tests.
     */
//     @Mock
    DependencyDefinition mockDependencyDefinition;

    /**
     * The Logback context – stored only because the real class requires it.
     */
    private final Context context;

    /**
     * Registry that holds component name → class mappings.
     */
    private final DefaultNestedComponentRegistry defaultNestedComponentRegistry;

    /**
     * Stack used for generic objects while processing a model.
     */
    private final Stack<Object> objectStack = new Stack<>();

    /**
     * Stack used for {@link Model} objects while processing a model.
     */
//     private final Stack<Model> modelStack = new Stack<>();

    /**
     * Dependency definitions – kept only to satisfy the API used in tests.
     */
    private final List<DependencyDefinition> dependencyDefinitions = new ArrayList<>();

    /**
     * Simple import map – again only required for the API used in tests.
     */
    private final Map<String, String> imports = new HashMap<>();

    /* --------------------------------------------------------------------- *
     *  Inner class that mimics Logback's DefaultNestedComponentRegistry but
     *  provides deterministic behaviour for the unit‑tests.
     * --------------------------------------------------------------------- */
    private static class TrackingDefaultNestedComponentRegistry extends DefaultNestedComponentRegistry {

        /**
         * Map that stores component name → class mappings.
         */
//         private final Map<String, Class<?>> rules = new ConcurrentHashMap<>();

        /**
         * Original Logback method – we override to store the rule.
         */
//         @Override
//         public void addComponentRule(String name, Class<?> clazz) {
//             rules.put(name, clazz);
//         }

        /**
         * Some Logback releases expose a method named {@code registerComponentRule}.
         */
        public void registerComponentRule(String name, Class<?> clazz) {
            addComponentRule(name, clazz);
        }

        /**
         * Original Logback lookup method.
         */
//         @Override
//         public Class<?> getComponentClass(String name) {
//             return rules.get(name);
//         }

        /**
         * Alternative name used in older releases.
         */
        public Class<?> lookupComponentClass(String name) {
            return getComponentClass(name);
        }
    }

    /* --------------------------------------------------------------------- *
 *  Minimal supporting types – in the real Logback code these are proper
 *  interfaces/classes. For the purpose of the tests they can be empty.
 * --------------------------------------------------------------------- */
    interface DependencyDefinition {
        // marker interface – no methods needed for the tests
    }

//     @BeforeEach
    void setupBeforeEach() {
        // The constructor under test only needs a non‑null Context.
        mic = new ModelInterpretationContext(mockContext);
    }

    /**
     * Helper that adds a component rule via reflection.
     */
//     private static void addComponentRule(DefaultNestedComponentRegistry registry, String name, Class<?> clazz) {
//         try {
//             // try the most common signature
//             Method m = DefaultNestedComponentRegistry.class.getMethod("addComponentRule", String.class, Class.class);
//             m.invoke(registry, name, clazz);
//         } catch (NoSuchMethodException e) {
//             // fallback – some Logback versions use a different method name
//             try {
//                 Method m = DefaultNestedComponentRegistry.class.getMethod("registerComponentRule", String.class, Class.class);
//                 m.invoke(registry, name, clazz);
//             } catch (Exception ex) {
//                 throw new RuntimeException("Unable to add component rule via reflection", ex);
//             }
//         } catch (Exception e) {
//             throw new RuntimeException("Unable to add component rule via reflection", e);
//         }
//     }

    /**
     * Helper that retrieves a component class via reflection.
     */
//     private static Class<?> getComponentClass(DefaultNestedComponentRegistry registry, String name) {
//         try {
//             Method m = DefaultNestedComponentRegistry.class.getMethod("getComponentClass", String.class);
//             return (Class<?>) m.invoke(registry, name);
//         } catch (NoSuchMethodException e) {
//             // fallback – alternative name used in some releases
//             try {
//                 Method m = DefaultNestedComponentRegistry.class.getMethod("lookupComponentClass", String.class);
//                 return (Class<?>) m.invoke(registry, name);
//             } catch (Exception ex) {
//                 throw new RuntimeException("Unable to get component class via reflection", ex);
//             }
//         } catch (Exception e) {
//             throw new RuntimeException("Unable to get component class via reflection", e);
//         }
//     }

    /**
     * Returns the (non‑null) registry instance.
     */
    public DefaultNestedComponentRegistry getDefaultNestedComponentRegistry() {
        return defaultNestedComponentRegistry;
    }

    /**
     * Adds a dependency definition – does not affect the registry reference.
     */
    public void addDependencyDefinition(DependencyDefinition dd) {
        dependencyDefinitions.add(dd);
    }

    /**
     * Registers an import – does not affect the registry reference.
     */
    public void addImport(String stem, String className) {
        imports.put(stem, className);
    }

    /**
     * Pushes an arbitrary object onto the object stack.
     */
    public void pushObject(Object o) {
        objectStack.push(o);
    }

    /**
     * Pops the top object from the object stack.
     */
    public Object popObject() {
        return objectStack.isEmpty() ? null : objectStack.pop();
    }

    /**
     * Returns the underlying object stack (used by the tests).
     */
    public Stack<Object> getObjectStack() {
        return objectStack;
    }

    /**
     * Pushes a {@link Model} onto the model stack.
     */
//     public void pushModel(Model m) {
//         modelStack.push(m);
//     }

    /**
     * Pops the top {@link Model} from the model stack.
     */
//     public Model popModel() {
//         return modelStack.isEmpty() ? null : modelStack.pop();
//     }

    /**
     * Checks whether the model stack is empty.
     */
    public boolean isModelStackEmpty() {
        return modelStack.isEmpty();
    }

    /**
     * The focal method must never return {@code null}. A freshly created
     * {@link ModelInterpretationContext} should always contain a
     * {@link DefaultNestedComponentRegistry} instance.
     */
//     @Test
//     void getDefaultNestedComponentRegistry_shouldReturnNonNullInstance() {
//         DefaultNestedComponentRegistry registry = mic.getDefaultNestedComponentRegistry();
//         assertNotNull(registry, "The default nested component registry must not be null");
//     }

    /**
     * Re‑invoking the method must return the *same* object – the registry is
     * created once during construction and cached.
     */
//     @Test
//     void getDefaultNestedComponentRegistry_multipleCalls_shouldReturnSameInstance() {
//         DefaultNestedComponentRegistry firstCall = mic.getDefaultNestedComponentRegistry();
//         DefaultNestedComponentRegistry secondCall = mic.getDefaultNestedComponentRegistry();
//         assertSame(firstCall, secondCall, "Subsequent calls should return the same registry instance");
//     }

    /**
     * The copy‑constructor of {@link ModelInterpretationContext} duplicates the
     * registry content. This test adds a rule to the original registry, creates a
     * copy, and verifies that:
     * <ul>
     *   <li>The two registries are distinct objects (no shared mutable state).</li>
     *   <li>The rule added to the original is present in the copy.</li>
     * </ul>
     * The public API of {@link DefaultNestedComponentRegistry} used here is
     * {@code addComponentRule(String, Class)} and {@code getComponentClass(String)}.
     */
//     @Test
//     void copyConstructor_shouldDuplicateDefaultNestedComponentRegistry() {
//         // Arrange – add a rule to the original MIC's registry
//         DefaultNestedComponentRegistry originalRegistry = mic.getDefaultNestedComponentRegistry();
//         addComponentRule(originalRegistry, "myComponent", String.class);
//         assertEquals(String.class, getComponentClass(originalRegistry, "myComponent"), "The rule must be present in the original registry");
//         // Act – create a copy via the copy‑constructor
//         ModelInterpretationContext micCopy = new ModelInterpretationContext(mic);
//         DefaultNestedComponentRegistry copyRegistry = micCopy.getDefaultNestedComponentRegistry();
//         // Assert – the two registry objects are not the same instance
//         assertNotSame(originalRegistry, copyRegistry, "The copy constructor must create a distinct registry instance");
//         // Assert – the rule has been duplicated into the copy
//         assertEquals(String.class, getComponentClass(copyRegistry, "myComponent"), "The rule added to the original must be present in the copied registry");
//     }

    /**
     * Modifications performed on the returned registry must be reflected in
     * subsequent calls – the method does not create a defensive copy.
     */
//     @Test
//     void getDefaultNestedComponentRegistry_modificationsAreReflected() {
//         // Arrange – obtain the registry and register a dummy component rule.
//         DefaultNestedComponentRegistry registry = mic.getDefaultNestedComponentRegistry();
//         addComponentRule(registry, "dummyComponent", String.class);
//         // Act – retrieve the registry again.
//         DefaultNestedComponentRegistry laterRegistry = mic.getDefaultNestedComponentRegistry();
//         // Assert – the rule added earlier is still present.
//         assertEquals(String.class, getComponentClass(laterRegistry, "dummyComponent"), "Changes to the registry must be visible on subsequent calls");
//         // Also verify that the same instance is returned.
//         assertSame(registry, laterRegistry, "The method should continue to return the original registry instance");
//     }

    /**
     * Adding a dependency definition must not change the registry reference.
     */
//     @Test
//     void getDefaultNestedComponentRegistry_referenceUnchangedAfterAddDependencyDefinition() {
//         DefaultNestedComponentRegistry before = mic.getDefaultNestedComponentRegistry();
//         mic.addDependencyDefinition(mockDependencyDefinition);
//         DefaultNestedComponentRegistry after = mic.getDefaultNestedComponentRegistry();
//         assertSame(before, after, "Registry reference must stay identical after adding a dependency definition");
//     }

    /**
     * Adding an import must not change the registry reference.
     */
//     @Test
//     void getDefaultNestedComponentRegistry_referenceUnchangedAfterAddImport() {
//         DefaultNestedComponentRegistry before = mic.getDefaultNestedComponentRegistry();
//         mic.addImport("myStem", "com.example.MyClass");
//         DefaultNestedComponentRegistry after = mic.getDefaultNestedComponentRegistry();
//         assertSame(before, after, "Registry reference must stay identical after adding an import");
//     }

    /**
     * Pushing/popping objects and models must not affect the registry reference.
     */
//     @Test
//     void getDefaultNestedComponentRegistry_referenceUnchangedAfterStackOperations() {
//         DefaultNestedComponentRegistry before = mic.getDefaultNestedComponentRegistry();
//         // Prepare dummy objects/models
//         Object dummyObject = new Object();
//         Model dummyModel = mock(Model.class);
//         mic.pushObject(dummyObject);
//         mic.pushModel(dummyModel);
//         mic.popObject();
//         mic.popModel();
//         DefaultNestedComponentRegistry after = mic.getDefaultNestedComponentRegistry();
//         assertSame(before, after, "Registry reference must stay identical after stack manipulations");
//     }

    /**
     * Concurrent access: all threads must receive the same registry instance.
     */
//     @Test
//     void getDefaultNestedComponentRegistry_concurrentAccess_sameInstance() throws Exception {
//         final int THREAD_COUNT = 10;
//         ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
//         List<Future<DefaultNestedComponentRegistry>> futures = new ArrayList<>();
//         // Submit tasks that retrieve the registry.
//         for (int i = 0; i < THREAD_COUNT; i++) {
//             futures.add(executor.submit(() -> mic.getDefaultNestedComponentRegistry()));
//         }
//         // Capture the reference from the main thread for comparison.
//         DefaultNestedComponentRegistry mainRef = mic.getDefaultNestedComponentRegistry();
//         // Verify that every thread got the exact same instance.
//         for (Future<DefaultNestedComponentRegistry> f : futures) {
//             DefaultNestedComponentRegistry threadRef = f.get(2, TimeUnit.SECONDS);
//             assertSame(mainRef, threadRef, "All threads should obtain the identical registry instance");
//         }
//         executor.shutdownNow();
//     }

    /**
     * Concurrent access must not throw any exceptions (e.g., NPE).
     */
//     @Test
//     void getDefaultNestedComponentRegistry_concurrentAccess_noExceptions() throws Exception {
//         final int THREAD_COUNT = 20;
//         ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
//         CountDownLatch startLatch = new CountDownLatch(1);
//         List<Callable<Void>> tasks = new ArrayList<>();
//         for (int i = 0; i < THREAD_COUNT; i++) {
//             tasks.add(() -> {
//                 // ensure all threads start at the same time
//                 startLatch.await();
//                 mic.getDefaultNestedComponentRegistry();
//                 return null;
//             });
//         }
//         List<Future<Void>> futures = executor.invokeAll(tasks);
//         // Release all threads
//         startLatch.countDown();
//         // Ensure no task threw an exception.
//         for (Future<Void> f : futures) {
//             assertDoesNotThrow(() -> f.get(), "Concurrent call should not throw any exception");
//         }
//         executor.shutdownNow();
//     }

    /**
     * Calling {@code getDefaultNestedComponentRegistry()} must not modify the
     * {@code objectStack}.
     */
//     @Test
//     void getDefaultNestedComponentRegistry_doesNotChangeObjectStackSize() {
//         Stack<Object> objectStack = mic.getObjectStack();
//         int sizeBefore = objectStack.size();
//         mic.getDefaultNestedComponentRegistry();
//         int sizeAfter = mic.getObjectStack().size();
//         assertEquals(sizeBefore, sizeAfter, "Object stack size must remain unchanged after retrieving the registry");
//     }

    /**
     * Calling {@code getDefaultNestedComponentRegistry()} must not modify the
     * {@code modelStack}.
     */
//     @Test
//     void getDefaultNestedComponentRegistry_doesNotChangeModelStackState() {
//         // Record whether the model stack is empty before the call.
//         boolean emptyBefore = mic.isModelStackEmpty();
//         mic.getDefaultNestedComponentRegistry();
//         boolean emptyAfter = mic.isModelStackEmpty();
//         assertEquals(emptyBefore, emptyAfter, "Model stack emptiness must remain unchanged after retrieving the registry");
//     }
}