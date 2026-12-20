package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

@ExtendWith(MockitoExtension.class)
class StatusListenerModel_makeNewInstance_Test {

    private StatusListenerModel model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        model = new StatusListenerModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests
        model = null;
    }

    /**
     * Returns a non‑default value for the given type. Used only for the purpose
     * of mutating fields before invoking {@code makeNewInstance()}.
     */
    private Object nonDefaultValueFor(Class<?> type) {
        if (type == boolean.class)
            return true;
        if (type == byte.class)
            return (byte) 1;
        if (type == short.class)
            return (short) 2;
        if (type == int.class)
            return 42;
        if (type == long.class)
            return 123L;
        if (type == float.class)
            return 1.0f;
        if (type == double.class)
            return 3.14;
        if (type == char.class)
            return 'x';
        // For reference types we simply use a distinct string
        return "nonDefaultValue";
    }

    /**
     * Returns the Java default value for the given type (null for reference types,
     * zero/false for primitives).
     */
    private Object defaultValueFor(Class<?> type) {
        if (!type.isPrimitive())
            return null;
        if (type == boolean.class)
            return false;
        if (type == byte.class)
            return (byte) 0;
        if (type == short.class)
            return (short) 0;
        if (type == int.class)
            return 0;
        if (type == long.class)
            return 0L;
        if (type == float.class)
            return 0.0f;
        if (type == double.class)
            return 0.0d;
        if (type == char.class)
            return '\u0000';
        // should never happen
        return null;
    }

    @Test
    void makeNewInstance_shouldReturnNewStatusListenerModelInstance() {
        // given – the model instance is already created in @BeforeEach
        // when
        StatusListenerModel newInstance = model.makeNewInstance();
        // then
        assertNotNull(newInstance, "makeNewInstance should not return null");
        assertInstanceOf(StatusListenerModel.class, newInstance, "Returned object should be an instance of StatusListenerModel");
        assertNotSame(model, newInstance, "makeNewInstance should return a new object, not the same instance");
    }

    /**
     * Verify that two successive invocations on the same source object each produce
     * a distinct instance.
     */
    @Test
    void makeNewInstance_twoSuccessiveCallsProduceDistinctObjects() {
        // first call
        StatusListenerModel first = model.makeNewInstance();
        // second call
        StatusListenerModel second = model.makeNewInstance();
        assertNotNull(first, "First call must not return null");
        assertNotNull(second, "Second call must not return null");
        assertNotSame(first, second, "Each call should return a different instance");
    }

    /**
     * Ensure that the newly created instance does not inherit any mutable state
     * from the original model. We manipulate all *declared* fields of the superclass
     * {@code ComponentModel} via reflection, then verify that the corresponding
     * fields in the new instance hold their default values.
     */
    @Test
    void makeNewInstance_stateIsolation() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – set every non‑static field of ComponentModel to a
        // non‑default value (using a simple heuristic per type)
        // -----------------------------------------------------------------
        // ComponentModel
        Class<?> superClass = model.getClass().getSuperclass();
        Field[] fields = superClass.getDeclaredFields();
        Map<Field, Object> originalValues = new HashMap<>();
        for (Field f : fields) {
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                // ignore static fields
                continue;
            }
            f.setAccessible(true);
            Object nonDefault = nonDefaultValueFor(f.getType());
            f.set(model, nonDefault);
            originalValues.put(f, nonDefault);
        }
        // -----------------------------------------------------------------
        // Act – create a brand‑new instance
        // -----------------------------------------------------------------
        StatusListenerModel fresh = model.makeNewInstance();
        // -----------------------------------------------------------------
        // Assert – each inherited field must be at its Java default value
        // -----------------------------------------------------------------
        for (Field f : fields) {
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                continue;
            }
            f.setAccessible(true);
            Object freshValue = f.get(fresh);
            Object expectedDefault = defaultValueFor(f.getType());
            assertEquals(expectedDefault, freshValue, () -> String.format("Field '%s' should have default value in fresh instance (expected %s, got %s)", f.getName(), expectedDefault, freshValue));
        }
        // Clean‑up – restore original values (good practice, though not required here)
        for (Map.Entry<Field, Object> e : originalValues.entrySet()) {
            e.getKey().set(model, e.getValue());
        }
    }

    /**
     * Simple sanity check that the method does not throw any exception when
     * invoked on a newly constructed object.
     */
    @Test
    void makeNewInstance_doesNotThrowException() {
        assertDoesNotThrow(() -> {
            StatusListenerModel fresh = model.makeNewInstance();
            assertNotNull(fresh);
        }, "makeNewInstance should not throw any exception");
    }
}
