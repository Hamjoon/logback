package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class ImplicitModel_makeNewInstance_Test {

    private TestableImplicitModel subject;

    /**
     * Simple concrete subclass that makes the protected method publicly accessible.
     */
    private static class TestableImplicitModel extends ImplicitModel {

        ImplicitModel invokeMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        subject = new TestableImplicitModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        subject = null;
    }

    /**
     * Captures a snapshot of all non‑static fields (including private) of the given object.
     *
     * @param obj the instance to snapshot
     * @return a map from field name to its current value
     */
    private static Map<String, Object> snapshotInstanceFields(Object obj) throws Exception {
        Map<String, Object> map = new HashMap<>();
        Class<?> cls = obj.getClass();
        while (cls != null) {
            for (Field f : cls.getDeclaredFields()) {
                if (!java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                    f.setAccessible(true);
                    map.put(f.getName(), f.get(obj));
                }
            }
            cls = cls.getSuperclass();
        }
        return map;
    }

    /**
     * Captures a snapshot of all static fields (including private) of the given class.
     *
     * @param cls the class to inspect
     * @return a map from field name to its current static value
     */
    private static Map<String, Object> snapshotStaticFields(Class<?> cls) throws Exception {
        Map<String, Object> map = new HashMap<>();
        while (cls != null) {
            for (Field f : cls.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                    f.setAccessible(true);
                    map.put(cls.getName() + "#" + f.getName(), f.get(null));
                }
            }
            cls = cls.getSuperclass();
        }
        return map;
    }

    @Test
    void makeNewInstance_returnsNewImplicitModelInstance() {
        // given
        // (subject is already created in @BeforeEach)
        // when
        ImplicitModel newInstance = subject.invokeMakeNewInstance();
        // then
        assertNotNull(newInstance, "makeNewInstance() should not return null");
        assertInstanceOf(ImplicitModel.class, newInstance, "Returned object should be an instance of ImplicitModel");
        assertNotSame(subject, newInstance, "Returned instance should be a different object than the caller");
    }

    @Test
    void makeNewInstance_returnsNonNullInstanceOfImplicitModel() {
        // when
        ImplicitModel newInstance = subject.invokeMakeNewInstance();
        // then
        assertNotNull(newInstance, "makeNewInstance() should not return null");
        assertInstanceOf(ImplicitModel.class, newInstance, "Returned object should be an instance of ImplicitModel");
        assertNotSame(subject, newInstance, "Returned instance should be a different object than the caller");
    }

    @Test
    void makeNewInstance_twoSuccessiveCallsReturnDistinctObjects() {
        ImplicitModel first = subject.invokeMakeNewInstance();
        ImplicitModel second = subject.invokeMakeNewInstance();
        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(first, second, "Two successive calls must produce distinct instances");
    }

    @Test
    void makeNewInstance_returnsInstanceThatIsAlsoComponentModel() {
        ImplicitModel newInstance = subject.invokeMakeNewInstance();
        // The returned object should be assignable to ComponentModel
        assertTrue(newInstance instanceof ComponentModel, "Returned object must also be an instance of ComponentModel");
    }

    @Test
    void makeNewInstance_hasNoSideEffectsOnOriginalInstance() throws Exception {
        // Capture a snapshot of all (non‑static) fields before the call
        Map<String, Object> before = snapshotInstanceFields(subject);
        // invoke the method
        subject.invokeMakeNewInstance();
        // Capture after‑snapshot
        Map<String, Object> after = snapshotInstanceFields(subject);
        assertEquals(before, after, "Original ImplicitModel's fields must remain unchanged after makeNewInstance()");
    }

    @Test
    void makeNewInstance_directSuperclassIsComponentModel() {
        ImplicitModel newInstance = subject.invokeMakeNewInstance();
        Class<?> superClass = newInstance.getClass().getSuperclass();
        assertEquals(ComponentModel.class, superClass, "The direct superclass of the returned object must be ComponentModel");
    }

    @Test
    void makeNewInstance_viaReflectionReturnsImplicitModel() throws Exception {
        Method m = ImplicitModel.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        Object result = m.invoke(subject);
        assertNotNull(result);
        assertInstanceOf(ImplicitModel.class, result, "Reflection invocation should return a non‑null ImplicitModel");
    }

    @Test
    void makeNewInstance_concurrentInvocationsYieldDistinctInstances() throws Exception {
        final int THREAD_COUNT = 10;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        try {
            List<Callable<ImplicitModel>> tasks = Collections.nCopies(THREAD_COUNT, () -> subject.invokeMakeNewInstance());
            List<Future<ImplicitModel>> futures = executor.invokeAll(tasks);
            Set<ImplicitModel> instances = new HashSet<>();
            for (Future<ImplicitModel> f : futures) {
                // propagate possible exceptions
                ImplicitModel im = f.get();
                assertNotNull(im);
                assertInstanceOf(ImplicitModel.class, im);
                assertTrue(instances.add(im), "Each thread must receive a distinct ImplicitModel instance");
            }
            assertEquals(THREAD_COUNT, instances.size(), "All concurrent invocations should produce unique instances");
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void makeNewInstance_doesNotModifyStaticFields() throws Exception {
        // Snapshot static fields of both classes before invocation
        Map<String, Object> before = snapshotStaticFields(ImplicitModel.class);
        before.putAll(snapshotStaticFields(ComponentModel.class));
        // invoke method
        subject.invokeMakeNewInstance();
        // Snapshot after
        Map<String, Object> after = snapshotStaticFields(ImplicitModel.class);
        after.putAll(snapshotStaticFields(ComponentModel.class));
        assertEquals(before, after, "Static fields of ImplicitModel and ComponentModel must remain unchanged");
    }

    @Test
    void makeNewInstance_invokedOnNullReference_throwsNullPointerException() throws Exception {
        Method m = ImplicitModel.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        assertThrows(NullPointerException.class, () -> m.invoke(null), "Invoking makeNewInstance() on a null reference must throw NullPointerException");
    }

    @Test
    void makeNewInstance_reflectionWithoutSetAccessible_throwsIllegalAccessException() throws Exception {
        Method m = ImplicitModel.class.getDeclaredMethod("makeNewInstance");
        // deliberately do NOT call setAccessible(true)
        assertThrows(IllegalAccessException.class, () -> m.invoke(subject), "Reflection call without setAccessible(true) must throw IllegalAccessException");
    }

    @Test
    void makeNewInstance_outOfMemorySimulation_throwsOutOfMemoryError() {
        // Attempt to exhaust heap memory; the exact size needed varies per JVM.
        // We deliberately ignore the result – we only care that an OOM occurs.
        assertThrows(OutOfMemoryError.class, () -> {
            // The following allocation is expected to fail on modest JVMs.
            // Using a loop to increase the chance of OOM without relying on a single huge array.
            List<byte[]> allocations = new ArrayList<>();
            while (true) {
                // may throw OOM
                allocations.add(new byte[Integer.MAX_VALUE / 2]);
            }
        }, "Simulated OOM should occur before makeNewInstance()");
        // After OOM, the JVM may be unstable; however, we still assert that a subsequent
        // call to makeNewInstance() also results in an OutOfMemoryError.
        assertThrows(OutOfMemoryError.class, () -> subject.invokeMakeNewInstance(), "Calling makeNewInstance() after memory exhaustion should propagate OutOfMemoryError");
    }
}
