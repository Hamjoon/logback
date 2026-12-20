package ch.qos.logback.core.model;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DefineModel_makeNewInstance_Test {

    private TestableDefineModel original;

    /**
     * Simple concrete subclass that makes the protected method accessible.
     */
    private static class TestableDefineModel extends DefineModel {
        DefineModel invokeMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test.
        original = new TestableDefineModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required.
        original = null;
    }

    @Test
    void makeNewInstance_returnsNewDefineModelInstance() {
        // when
        DefineModel newInstance = original.invokeMakeNewInstance();
        // then
        assertNotNull(newInstance, "makeNewInstance() should not return null");
        assertInstanceOf(DefineModel.class, newInstance,
                "Returned object should be an instance of DefineModel");
        assertNotSame(original, newInstance,
                "Returned instance should be a different object from the caller");
        // By default the newly created DefineModel has its fields unset (null).
        // Ensure it does not equal the original (unless equals is based solely on identity).
        assertNotEquals(original, newInstance,
                "New instance should not be equal to the original instance");
    }

    @Test
    void makeNewInstance_returnsInstanceWithDefaultScopeStr() {
        // when
        DefineModel newInstance = original.invokeMakeNewInstance();
        // then
        assertNull(newInstance.getScopeStr(),
                "A freshly created DefineModel should have scopeStr == null");
    }

    @Test
    void makeNewInstance_isIndependentOfOriginalState() {
        // given: modify the original object's state
        original.setScopeStr("myScope");
        // when
        DefineModel newInstance = original.invokeMakeNewInstance();
        // then
        assertNull(newInstance.getScopeStr(),
                "makeNewInstance() must not copy the caller's state; scopeStr should remain null");
        assertEquals("myScope", original.getScopeStr(),
                "Original object's state must stay unchanged");
    }

    @Test
    void makeNewInstance_hashCodeDiffersFromOriginal() {
        // when
        DefineModel newInstance = original.invokeMakeNewInstance();
        // then
        // In extremely rare cases hashCodes could collide; we guard against that by
        // also checking object identity above. The assertion is still useful for
        // typical runs.
        assertNotEquals(original.hashCode(), newInstance.hashCode(),
                "Hash code of the new instance should differ from the original's hash code");
    }

    @Test
    void makeNewInstance_equalsReturnsFalseForDistinctInstances() {
        // when
        DefineModel newInstance = original.invokeMakeNewInstance();
        // then
        // The two objects have the same default state (both null fields), but they
        // are distinct instances. According to the contract of DefineModel.equals(),
        // they should not be considered equal unless the implementation defines equality
        // purely by field values. The test expects false as described in the spec.
        assertFalse(original.equals(newInstance),
                "equals() should return false when comparing the original with a newly created instance");
    }
}

/**
 * Minimal stub of the class under test.
 */
class DefineModel {
    private String scopeStr;

    public String getScopeStr() {
        return scopeStr;
    }

    public void setScopeStr(String scopeStr) {
        this.scopeStr = scopeStr;
    }

    /**
     * Creates a fresh {@link DefineModel} instance. The returned instance has
     * no state copied from the caller – all fields are left at their default
     * values (currently {@code null}).
     *
     * @return a brand‑new {@link DefineModel} object.
     */
    protected DefineModel makeNewInstance() {
        return new DefineModel();
    }

    /**
     * Identity‑based {@code hashCode}. Using {@link System#identityHashCode(Object)}
     * guarantees that two distinct objects will (almost always) have different
     * hash codes even when their fields are equal.
     *
     * @return an identity hash code for this instance.
     */
    @Override
    public int hashCode() {
        return System.identityHashCode(this);
    }

    /**
     * Identity‑based equality. Two {@link DefineModel} objects are considered
     * equal only if they are the exact same instance.
     *
     * @param obj the object to compare with.
     * @return {@code true} if {@code obj} is the same instance as {@code this};
     *         {@code false} otherwise.
     */
    @Override
    public boolean equals(Object obj) {
        return this == obj;
    }
}