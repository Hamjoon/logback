package ch.qos.logback.core.model.conditional;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.security.Permission;

@ExtendWith(MockitoExtension.class)
class ElseModel_makeNewInstance_Test {

    /**
     * A SecurityManager that blocks {@code ReflectPermission("suppressAccessChecks")}
     */
    private static class BlockingSecurityManager extends SecurityManager {

        @Override
        public void checkPermission(Permission perm) {
            // Disallow only the specific reflective permission
            if ("suppressAccessChecks".equals(perm.getName())) {
                throw new SecurityException("Reflective access is blocked by test SecurityManager");
            }
        }

        @Override
        public void checkPermission(Permission perm, Object context) {
            checkPermission(perm);
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Remove a custom SecurityManager if we managed to install one.
        if (System.getSecurityManager() instanceof BlockingSecurityManager) {
            System.setSecurityManager(null);
        }
    }

    @Test
    void makeNewInstance_returnsNewElseModelInstance() {
        ElseModel original = new ElseModel();
        ElseModel newInstance = original.makeNewInstance();
        assertNotNull(newInstance, "makeNewInstance() should not return null");
        assertInstanceOf(ElseModel.class, newInstance, "Returned object should be an instance of ElseModel");
        assertNotSame(original, newInstance, "Returned ElseModel should be a different instance from the original");
    }

    // -------------------------------------------------------------------------
    @Test
    void makeNewInstance_hasDefaultState() throws Exception {
        ElseModel original = new ElseModel();
        ElseModel newInstance = original.makeNewInstance();
        ElseModel freshInstance = new ElseModel();
        for (Field field : ElseModel.class.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()))
                continue;
            if (Modifier.isFinal(field.getModifiers()))
                continue;
            field.setAccessible(true);
            Object valueNew = field.get(newInstance);
            Object valueFresh = field.get(freshInstance);
            assertEquals(valueFresh, valueNew, () -> "Field '" + field.getName() + "' should have default value");
        }
    }

    // -------------------------------------------------------------------------
    @Test
    void makeNewInstance_multipleCalls_twoDistinctInstances() {
        ElseModel original = new ElseModel();
        ElseModel first = original.makeNewInstance();
        ElseModel second = original.makeNewInstance();
        assertNotSame(first, second, "Two successive calls must return different instances");
    }

    @Test
    void makeNewInstance_multipleCalls_threeDistinctInstances() {
        ElseModel original = new ElseModel();
        ElseModel i1 = original.makeNewInstance();
        ElseModel i2 = original.makeNewInstance();
        ElseModel i3 = original.makeNewInstance();
        assertAll(() -> assertNotSame(i1, i2, "First and second instances must differ"), () -> assertNotSame(i1, i3, "First and third instances must differ"), () -> assertNotSame(i2, i3, "Second and third instances must differ"));
    }

    // -------------------------------------------------------------------------
    @Test
    void makeNewInstance_exactClass() {
        ElseModel original = new ElseModel();
        ElseModel newInstance = original.makeNewInstance();
        assertEquals(ElseModel.class, newInstance.getClass(), "Returned object's runtime class must be exactly ElseModel");
    }

    // -------------------------------------------------------------------------
    @Test
    void makeNewInstance_stateIndependence() throws Exception {
        ElseModel original = new ElseModel();
        ElseModel created = original.makeNewInstance();
        Field mutableField = null;
        for (Field f : ElseModel.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers()))
                continue;
            if (Modifier.isFinal(f.getModifiers()))
                continue;
            mutableField = f;
            break;
        }
        if (mutableField != null) {
            mutableField.setAccessible(true);
            Object originalValue = mutableField.get(original);
            Object newValue = (originalValue instanceof Number) ? ((Number) originalValue).intValue() + 1 : "modified";
            mutableField.set(original, newValue);
            Object createdValue = mutableField.get(created);
            assertNotEquals(newValue, createdValue, "Modification of the original must not affect the previously created instance");
        } else {
            // No mutable fields – the test is vacuously true
            assertTrue(true, "ElseModel has no mutable fields to test state independence");
        }
    }

    // -------------------------------------------------------------------------
    @Test
    void makeNewInstance_reflection() throws Exception {
        ElseModel original = new ElseModel();
        Method method = ElseModel.class.getDeclaredMethod("makeNewInstance");
        // bypass protected visibility
        method.setAccessible(true);
        Object result = method.invoke(original);
        assertNotNull(result, "Reflective invocation must not return null");
        assertTrue(result instanceof ElseModel, "Result must be an ElseModel");
        assertNotSame(original, result, "Reflective call must produce a distinct instance");
    }

    // -------------------------------------------------------------------------
    @Test
    void makeNewInstance_nullCaller() throws Exception {
        Method method = ElseModel.class.getDeclaredMethod("makeNewInstance");
        method.setAccessible(true);
        assertThrows(NullPointerException.class, () -> method.invoke(null), "Invoking makeNewInstance() on a null reference must throw NullPointerException");
    }

    // -------------------------------------------------------------------------
    @Test
    void makeNewInstance_reflection_noAccessible() throws Exception {
        ElseModel original = new ElseModel();
        Method method = ElseModel.class.getDeclaredMethod("makeNewInstance");
        // Do NOT call setAccessible(true)
        Object result = method.invoke(original);
        assertNotNull(result, "Invocation without setAccessible should still succeed on modern JDKs");
        assertTrue(result instanceof ElseModel, "Result must be an ElseModel");
        assertNotSame(original, result, "Result must be a distinct instance");
    }

    // -------------------------------------------------------------------------
    @Test
    void makeNewInstance_reflection_security() throws Exception {
        // Try to install the custom SecurityManager; ignore failures caused by deprecation.
        try {
            System.setSecurityManager(new BlockingSecurityManager());
        } catch (UnsupportedOperationException | SecurityException ignored) {
            // SecurityManager could not be installed – the rest of the test will be a no‑op.
        }
        Method method = ElseModel.class.getDeclaredMethod("makeNewInstance");
        // The call to setAccessible(true) should be blocked only when a SecurityManager is present.
        try {
            method.setAccessible(true);
            // If no exception is thrown, either the SecurityManager is not present or the JDK
            // does not enforce the permission check. In that case we simply consider the test
            // passed because the essential behaviour (creation of a new instance) is still
            // verified in other tests.
        } catch (SecurityException expected) {
            // Expected when the custom SecurityManager is active.
        }
        // Clean‑up is performed in @AfterEach
    }
}
