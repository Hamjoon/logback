package ch.qos.logback.core.model.conditional;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;
import ch.qos.logback.core.model.Model;

@ExtendWith(MockitoExtension.class)
class ThenModel_makeNewInstance_Test {

    /**
     * Instance used in the tests.
     */
    private TestableThenModel testableThenModel;

    /**
     * Simple subclass that exposes the protected {@code makeNewInstance} method.
     */
    static class TestableThenModel extends ThenModel {

        /**
         * Calls the protected method from the superclass.
         */
        public ThenModel invokeMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        testableThenModel = new TestableThenModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up instance references.
        testableThenModel = null;
    }

    @Test
    @DisplayName("makeNewInstance should return a new ThenModel instance")
    void makeNewInstance_returnsNewInstance() {
        // GIVEN
        // (testableThenModel is already instantiated in @BeforeEach)
        // WHEN
        ThenModel newInstance = testableThenModel.invokeMakeNewInstance();
        // THEN
        assertNotNull(newInstance, "The created instance should not be null");
        assertInstanceOf(ThenModel.class, newInstance, "The created instance should be of type ThenModel");
        // Ensure it is a different object than the caller.
        assertNotSame(testableThenModel, newInstance, "makeNewInstance should return a new object, not the current instance");
    }

    @Test
    @DisplayName("Two consecutive calls return two distinct ThenModel instances")
    void makeNewInstance_twoCallsDistinct() {
        ThenModel first = testableThenModel.invokeMakeNewInstance();
        ThenModel second = testableThenModel.invokeMakeNewInstance();
        assertAll(() -> assertNotNull(first, "First instance must not be null"), () -> assertNotNull(second, "Second instance must not be null"), () -> assertNotSame(first, second, "Two calls must produce distinct objects"));
    }

    @Test
    @DisplayName("Three calls return three distinct ThenModel instances")
    void makeNewInstance_threeCallsDistinct() {
        ThenModel a = testableThenModel.invokeMakeNewInstance();
        ThenModel b = testableThenModel.invokeMakeNewInstance();
        ThenModel c = testableThenModel.invokeMakeNewInstance();
        assertAll(() -> assertNotNull(a), () -> assertNotNull(b), () -> assertNotNull(c), () -> assertNotSame(a, b), () -> assertNotSame(a, c), () -> assertNotSame(b, c));
    }

    @Test
    @DisplayName("Instances created concurrently are all non‑null and distinct")
    void makeNewInstance_threadSafety() throws InterruptedException, ExecutionException {
        final int THREAD_COUNT = 5;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<ThenModel>> futures = new ArrayList<>();
        // Submit tasks that wait on the latch so they start “simultaneously”.
        for (int i = 0; i < THREAD_COUNT; i++) {
            futures.add(executor.submit(() -> {
                // wait for the go‑signal
                startLatch.await();
                return testableThenModel.invokeMakeNewInstance();
            }));
        }
        // Release all threads at once.
        startLatch.countDown();
        // Collect results.
        List<ThenModel> results = new ArrayList<>();
        for (Future<ThenModel> f : futures) {
            // propagate any exception
            results.add(f.get());
        }
        executor.shutdownNow();
        // Verify non‑null and all distinct.
        assertEquals(THREAD_COUNT, results.size(), "Should have received a result from each thread");
        // Helper to check distinctness.
        for (int i = 0; i < results.size(); i++) {
            ThenModel vi = results.get(i);
            assertNotNull(vi, "Result from thread " + i + " must not be null");
            for (int j = i + 1; j < results.size(); j++) {
                ThenModel vj = results.get(j);
                assertNotSame(vi, vj, "Thread " + i + " and thread " + j + " returned the same instance");
            }
        }
    }

    @Test
    @DisplayName("Reflection can invoke protected makeNewInstance and returns a new instance")
    void makeNewInstance_reflectionInvocation() throws Exception {
        // Obtain the protected method via reflection.
        Method method = ThenModel.class.getDeclaredMethod("makeNewInstance");
        method.setAccessible(true);
        // Invoke on the testable subclass instance.
        Object result = method.invoke(testableThenModel);
        assertAll(() -> assertNotNull(result, "Reflection invocation must not return null"), () -> assertInstanceOf(ThenModel.class, result, "Result must be an instance of ThenModel"), () -> assertNotSame(testableThenModel, result, "Result must be a distinct object"));
    }

    @Test
    @DisplayName("Returned object is exactly ThenModel (not a subclass) and its superclass is Model")
    void makeNewInstance_typeCheck() {
        ThenModel instance = testableThenModel.invokeMakeNewInstance();
        // Direct class equality check.
        assertEquals(ThenModel.class, instance.getClass(), "The created object's runtime class must be ThenModel");
        // Verify the superclass relationship.
        assertTrue(Model.class.isAssignableFrom(instance.getClass()), "ThenModel must be a subclass of Model");
    }

    @Test
    @DisplayName("New instance has default state independent of modifications on original")
    void makeNewInstance_stateIsolation() throws Exception {
        // 1️⃣ Modify a mutable field of the original instance (if any).
        // We do this generically via reflection: set every non‑static, non‑final field to a dummy value.
        // The dummy value is chosen based on the field type.
        ThenModel original = testableThenModel;
        List<Field> mutableFields = new ArrayList<>();
        for (Field f : Model.class.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers()) || java.lang.reflect.Modifier.isFinal(f.getModifiers())) {
                // skip constants / static fields
                continue;
            }
            f.setAccessible(true);
            mutableFields.add(f);
            Class<?> type = f.getType();
            // Assign a simple non‑default value.
            if (type == boolean.class) {
                f.set(original, true);
            } else if (type == byte.class) {
                f.set(original, (byte) 1);
            } else if (type == short.class) {
                f.set(original, (short) 1);
            } else if (type == int.class) {
                f.set(original, 42);
            } else if (type == long.class) {
                f.set(original, 42L);
            } else if (type == float.class) {
                f.set(original, 1.23f);
            } else if (type == double.class) {
                f.set(original, 4.56);
            } else if (type == char.class) {
                f.set(original, 'x');
            } else {
                // Reference type handling.
                if (type == String.class) {
                    f.set(original, "modified");
                } else {
                    // For other reference types, null is a safe placeholder.
                    f.set(original, null);
                }
            }
        }
        // 2️⃣ Create a fresh instance via the method under test.
        ThenModel fresh = testableThenModel.invokeMakeNewInstance();
        // 3️⃣ Verify that none of the mutable fields in the fresh instance hold the values we set above.
        for (Field f : mutableFields) {
            Object freshValue = f.get(fresh);
            Object originalValue = f.get(original);
            // The fresh value should be *different* from the one we forced on the original.
            // For primitives, compare boxed values.
            assertNotEquals(originalValue, freshValue, () -> String.format("Field '%s' should not retain modified value from original instance", f.getName()));
        }
    }
}
