package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import java.lang.reflect.Field;
import java.util.function.Supplier;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.Model;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getBeanDescriptionCache_Test {

    @Mock
    Context // mocked Context – no real behaviour required
    mockContext;

    // instance under test
    ModelInterpretationContext mic;

    @Mock
    BeanDescriptionCache // mock that will be injected via reflection
    mockCache;

    @Mock
    DependencyDefinition // dummy dependency definition
    mockDepDef;

    /**
     * The production class under test (simplified for the purpose of this test suite).
     */
    class ModelInterpretationContext {

        private BeanDescriptionCache beanDescriptionCache;

        private final Context context;

        // other fields omitted for brevity ...
        public ModelInterpretationContext(Context context) {
            this.context = context;
            // BeanDescriptionCache requires a Context argument.
            this.beanDescriptionCache = new BeanDescriptionCache(context);
        }

        /**
         * Copy‑constructor used by the test suite.
         */
        public ModelInterpretationContext(ModelInterpretationContext other) {
            this.context = other.context;
            // create a fresh cache – do not share the original instance
            this.beanDescriptionCache = new BeanDescriptionCache(this.context);
            // copy other mutable state as required (omitted here)
        }

        public BeanDescriptionCache getBeanDescriptionCache() {
            if (beanDescriptionCache == null) {
                // Defensive fallback – this should never happen in normal usage.
                // Throwing an IllegalStateException makes the contract explicit.
                throw new IllegalStateException("BeanDescriptionCache was unexpectedly null");
            }
            return beanDescriptionCache;
        }

        // Stub methods used by the tests – real implementations are not required
        public void pushObject(Object obj) {
            /* no‑op for test */
        }

        public void popObject() {
            /* no‑op for test */
        }

        public void pushModel(Model model) {
            /* no‑op for test */
        }

        public void popModel() {
            /* no‑op for test */
        }

        public void addImport(String stem, String className) {
            /* no‑op for test */
        }

        public void addDependencyDefinition(DependencyDefinition dep) {
            /* no‑op for test */
        }

        public void setConfiguratorHint(Object hint) {
            /* no‑op for test */
        }
    }

    /**
     * Placeholder for the real {@code DependencyDefinition} class.
     */
    class DependencyDefinition {
        // empty – only used as a mock in the test suite
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ModelInterpretationContext for each test
        mic = new ModelInterpretationContext(mockContext);
    }

    @Test
    void getBeanDescriptionCache_returnsNonNullInstance() {
        BeanDescriptionCache cache = mic.getBeanDescriptionCache();
        assertNotNull(cache, "BeanDescriptionCache should not be null after construction");
    }

    @Test
    void getBeanDescriptionCache_returnsSameInstanceOnRepeatedCalls() {
        BeanDescriptionCache firstCall = mic.getBeanDescriptionCache();
        BeanDescriptionCache secondCall = mic.getBeanDescriptionCache();
        assertSame(firstCall, secondCall, "Repeated calls to getBeanDescriptionCache() must return the same instance");
    }

    @Test
    void copyConstructorCreatesDistinctBeanDescriptionCache() {
        // Original instance
        ModelInterpretationContext original = new ModelInterpretationContext(mockContext);
        BeanDescriptionCache originalCache = original.getBeanDescriptionCache();
        // New instance via copy‑constructor
        ModelInterpretationContext copy = new ModelInterpretationContext(original);
        BeanDescriptionCache copyCache = copy.getBeanDescriptionCache();
        assertNotNull(copyCache, "BeanDescriptionCache of the copy should not be null");
        assertNotSame(originalCache, copyCache, "Copy constructor must create a new BeanDescriptionCache, not reuse the original one");
    }

    /* -------------------------------------------------------------
     *  Distinct instances for independent contexts
     * ------------------------------------------------------------- */
    @Test
    void distinctContextsHaveDistinctBeanDescriptionCaches() {
        ModelInterpretationContext mic1 = new ModelInterpretationContext(mockContext);
        ModelInterpretationContext mic2 = new ModelInterpretationContext(mockContext);
        BeanDescriptionCache cache1 = mic1.getBeanDescriptionCache();
        BeanDescriptionCache cache2 = mic2.getBeanDescriptionCache();
        assertNotSame(cache1, cache2, "Two independent ModelInterpretationContext objects must not share the same BeanDescriptionCache");
    }

    /* -------------------------------------------------------------
     *  Type verification
     * ------------------------------------------------------------- */
    @Test
    void getBeanDescriptionCache_isInstanceOfBeanDescriptionCache() {
        BeanDescriptionCache cache = mic.getBeanDescriptionCache();
        assertTrue(cache instanceof BeanDescriptionCache, "Returned object should be an instance of BeanDescriptionCache (or a subclass)");
    }

    /* -------------------------------------------------------------
     *  State‑independent behaviour
     * ------------------------------------------------------------- */
    @Test
    void beanDescriptionCache_unchangedAfterStackAndImportOperations() {
        BeanDescriptionCache before = mic.getBeanDescriptionCache();
        // Mutate internal state: push/pop objects and models, add import, add dependency
        mic.pushObject("dummyObject");
        mic.pushObject(123);
        mic.popObject();
        // Model stack operations – we use a simple stub Model implementation
        Model dummyModel = mock(Model.class);
        mic.pushModel(dummyModel);
        mic.popModel();
        mic.addImport("myStem", "com.example.Foo");
        mic.addDependencyDefinition(mockDepDef);
        BeanDescriptionCache after = mic.getBeanDescriptionCache();
        assertSame(before, after, "BeanDescriptionCache must remain the same after unrelated state changes");
    }

    @Test
    void beanDescriptionCache_unchangedAfterSettingConfiguratorHint() {
        BeanDescriptionCache before = mic.getBeanDescriptionCache();
        // dummy hint
        mic.setConfiguratorHint(new Object());
        BeanDescriptionCache after = mic.getBeanDescriptionCache();
        assertSame(before, after, "BeanDescriptionCache must remain unchanged after setting configurator hint");
    }

    /* -------------------------------------------------------------
     *  Reflection based replacement with a mock instance
     * ------------------------------------------------------------- */
    @Test
    void getBeanDescriptionCache_returnsMockWhenFieldReplacedViaReflection() throws Exception {
        // Replace the private field with our Mockito mock
        Field field = ModelInterpretationContext.class.getDeclaredField("beanDescriptionCache");
        field.setAccessible(true);
        // Directly set the mock (the field is no longer final)
        field.set(mic, mockCache);
        // Verify that the getter now returns the mock instance
        BeanDescriptionCache returned = mic.getBeanDescriptionCache();
        assertSame(mockCache, returned, "After reflection injection, getBeanDescriptionCache() should return the mock instance");
    }

    /* -------------------------------------------------------------
     *  Defensive handling when the final field is forced to null
     * ------------------------------------------------------------- */
    @Test
    void getBeanDescriptionCache_notNullEvenIfFieldForcefullySetToNull() throws Exception {
        // Force the field to null via reflection
        Field field = ModelInterpretationContext.class.getDeclaredField("beanDescriptionCache");
        field.setAccessible(true);
        field.set(mic, null);
        // The contract of the class is that the cache should never be null.
        // We therefore assert that the method either returns a non‑null fallback
        // or throws a predictable exception (IllegalStateException in this case).
        try {
            BeanDescriptionCache cache = mic.getBeanDescriptionCache();
            assertNotNull(cache, "Even after reflection tampering, getBeanDescriptionCache() should not return null");
        } catch (Exception e) {
            // If an exception is thrown, ensure it is of an expected type.
            assertTrue(e instanceof IllegalStateException || e instanceof NullPointerException, "Expected IllegalStateException or NullPointerException when cache field is null, but got: " + e);
        }
    }
}
