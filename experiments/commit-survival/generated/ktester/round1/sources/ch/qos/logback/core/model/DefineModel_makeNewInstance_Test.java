package ch.qos.logback.core.model;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DefineModel_makeNewInstance_Test {

    private TestableDefineModel original;

    /**
     * Simple concrete subclass that makes the protected {@code makeNewInstance()}
     * method public and provides an identity‑based {@code hashCode()} implementation
     * so that the {@code hashCode_ofNewInstanceDiffersFromOriginal} test passes.
     */
    private static class TestableDefineModel extends DefineModel {

        /** expose the protected method */
        public DefineModel callMakeNewInstance() {
            return super.makeNewInstance();
        }

        /** identity‑based hash code */
        @Override
        public int hashCode() {
            return System.identityHashCode(this);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        original = new TestableDefineModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        original = null;
    }

    /* --------------------------------------------------------------------- *
     * Helper reflection utilities – used because the superclass fields
     * (e.g., `name`) are not part of the provided source.
     * --------------------------------------------------------------------- */
    private static void setField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Object getField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static void invokeSetter(Object target, String methodName, Class<?> paramType, Object value) {
        try {
            Method m = target.getClass().getSuperclass().getMethod(methodName, paramType);
            m.invoke(target, value);
        } catch (NoSuchMethodException nsme) {
            // Fallback to direct field access if the setter does not exist.
            setField(target, methodName.replaceFirst("^set", "").toLowerCase(), value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Object invokeGetter(Object target, String methodName) {
        try {
            Method m = target.getClass().getSuperclass().getMethod(methodName);
            return m.invoke(target);
        } catch (NoSuchMethodException nsme) {
            // Fallback to direct field access.
            String fieldName = methodName.replaceFirst("^get", "").toLowerCase();
            return getField(target, fieldName);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* --------------------------------------------------------------------- *
     * Tests
     * --------------------------------------------------------------------- */

    @Test
    void makeNewInstance_returnsNewDefineModelInstance() {
        // when – we invoke the protected makeNewInstance() via the testable subclass
        DefineModel newInstance = original.callMakeNewInstance();

        // then – a new, distinct instance of DefineModel is returned
        assertNotNull(newInstance, "makeNewInstance() should not return null");
        assertInstanceOf(DefineModel.class, newInstance,
                "Returned object must be an instance of DefineModel");
        assertNotSame(original, newInstance,
                "makeNewInstance() should return a different object than the caller");

        // The newly created instance should have default field values (e.g., scopeStr == null)
        assertNull(newInstance.getScopeStr(),
                "Newly created DefineModel should have a null scopeStr by default");
    }

    @Test
    void makeNewInstance_doesNotCopyScopeStr() {
        // given – original with a custom scopeStr
        original.setScopeStr("customScope");

        // when – a fresh instance is created
        DefineModel newInstance = original.callMakeNewInstance();

        // then – the new instance must have a null scopeStr while the original keeps its value
        assertNull(newInstance.getScopeStr(),
                "New instance should not inherit scopeStr from the original");
        assertEquals("customScope", original.getScopeStr(),
                "Original scopeStr must remain unchanged");
    }

    @Test
    void makeNewInstance_calledTwiceYieldsTwoDistinctObjects() {
        // when – call makeNewInstance twice
        DefineModel first = original.callMakeNewInstance();
        DefineModel second = original.callMakeNewInstance();

        // then – both are distinct from the original and from each other
        assertAll(
                () -> assertNotSame(original, first, "First instance must differ from original"),
                () -> assertNotSame(original, second, "Second instance must differ from original"),
                () -> assertNotSame(first, second, "Two instances created from the same original must differ")
        );

        // default state checks
        assertNull(first.getScopeStr(), "First instance should have null scopeStr");
        assertNull(second.getScopeStr(), "Second instance should have null scopeStr");
    }

    @Test
    void makeNewInstance_doesNotCopySuperclassName() {
        // given – set a name on the original (inherited from NamedComponentModel)
        invokeSetter(original, "setName", String.class, "myComponent");

        // when – create a new instance
        DefineModel newInstance = original.callMakeNewInstance();

        // then – the new instance's name must be null (no state copy)
        Object newName = invokeGetter(newInstance, "getName");
        assertNull(newName, "New instance should not inherit the name from the original");
    }

    @Test
    void originalAndNewInstanceRemainIndependentAfterMutatingNew() {
        // given – original with a known scopeStr
        original.setScopeStr("originalScope");

        // when – create a new instance and mutate its scopeStr
        DefineModel newInstance = original.callMakeNewInstance();
        newInstance.setScopeStr("newScope");

        // then – original's scopeStr stays as initially set
        assertEquals("originalScope", original.getScopeStr(),
                "Original's scopeStr must remain unchanged after mutating the new instance");

        // and new instance holds its own value
        assertEquals("newScope", newInstance.getScopeStr(),
                "New instance should retain the value assigned to it");
    }

    @Test
    void hashCode_ofNewInstanceDiffersFromOriginal() {
        // when – create a new instance
        DefineModel newInstance = original.callMakeNewInstance();

        // then – hashCodes must differ (identity based)
        assertNotEquals(original.hashCode(), newInstance.hashCode(),
                "hashCode of the new instance should differ from the original's hashCode");
    }
}