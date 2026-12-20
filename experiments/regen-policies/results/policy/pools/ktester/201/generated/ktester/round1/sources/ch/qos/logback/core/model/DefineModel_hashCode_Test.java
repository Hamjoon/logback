package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import java.util.Objects;

class DefineModel_hashCode_Test {

    private DefineModel model;

    @BeforeEach
    void setupBeforeEach() {
        model = new DefineModel();
        model.setScopeStr("initialScope");
        // If the superclass (NamedComponentModel) defines a name field with a setter,
        // initialise it to a deterministic value so that super.hashCode() is stable.
        // The reflective call is safe even when the method does not exist.
        try {
            Method setName = model.getClass().getSuperclass().getMethod("setName", String.class);
            setName.invoke(model, "testName");
        } catch (NoSuchMethodException ignored) {
            // No setter – nothing to do; super class may use a default name or none.
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        model = null;
    }

    @Test
    void hashCode_isConsistentAcrossCalls() {
        int first = model.hashCode();
        int second = model.hashCode();
        assertEquals(first, second, "hashCode should return the same value when called repeatedly on the same object");
    }

    @Test
    void hashCode_changesWhenScopeStrChanges() {
        int beforeChange = model.hashCode();
        model.setScopeStr("differentScope");
        int afterChange = model.hashCode();
        assertNotEquals(beforeChange, afterChange, "hashCode should change when the scopeStr property is modified");
    }

    @Test
    void hashCode_handlesNullScopeStr() {
        model.setScopeStr(null);
        // The call must not throw and must return a deterministic integer.
        // We simply verify that the method executes without exception.
        assertDoesNotThrow(() -> model.hashCode(), "hashCode should handle a null scopeStr without throwing an exception");
    }

    /**
     * Two distinct {@link DefineModel} objects that have identical super‑class fields
     * and the same {@code scopeStr} must produce identical hash codes.
     */
    @Test
    void hashCode_equalWhenStateIsIdentical() throws Exception {
        // first instance – already prepared by @BeforeEach
        DefineModel first = model;
        // second instance – replicate the exact state of the first
        DefineModel second = new DefineModel();
        second.setScopeStr(first.getScopeStr());
        // copy super‑class state (e.g., name) via reflection if a setter exists
        try {
            Method setName = second.getClass().getSuperclass().getMethod("setName", String.class);
            Method getName = first.getClass().getSuperclass().getMethod("getName");
            Object nameValue = getName.invoke(first);
            setName.invoke(second, nameValue);
        } catch (NoSuchMethodException ignored) {
            // Superclass does not expose a name setter/getter – nothing to copy.
        }
        assertEquals(first.hashCode(), second.hashCode(), "Objects with identical state must have identical hash codes");
    }

    /**
     * Objects that are {@code equal()} according to the overridden {@code equals} method
     * must also have the same {@code hashCode()} value (equals‑hashCode contract).
     */
    @Test
    void hashCode_respectsEqualsContract() throws Exception {
        // Create two objects with the same logical state.
        DefineModel a = new DefineModel();
        DefineModel b = new DefineModel();
        a.setScopeStr("sameScope");
        b.setScopeStr("sameScope");
        // Ensure super‑class state is also identical.
        try {
            Method setName = a.getClass().getSuperclass().getMethod("setName", String.class);
            setName.invoke(a, "sharedName");
            setName.invoke(b, "sharedName");
        } catch (NoSuchMethodException ignored) {
            // No name field – nothing to synchronize.
        }
        // Verify that equals() reports true.
        assertTrue(a.equals(b), "Objects with identical state should be equal");
        // Verify that hash codes are also identical.
        assertEquals(a.hashCode(), b.hashCode(), "Equal objects must have the same hash code");
    }
}
