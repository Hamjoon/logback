package ch.qos.logback.core.model.conditional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ThenModel_makeNewInstance_Test {

    /**
     * Simple subclass that makes the protected method accessible for testing.
     */
    private static class TestableThenModel extends ThenModel {

        /**
         * Calls the protected {@code makeNewInstance()} of the super‑class.
         */
        public ThenModel invokeMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    /**
     * Another subclass used to verify that the factory method does not return the subclass type.
     */
    private static class SubThenModel extends ThenModel {
        // No extra behaviour – just a distinct type.
    }

    /**
     * Factory method that creates a brand‑new {@link ThenModel} instance.
     *
     * @return a newly allocated {@code ThenModel}; never {@code null} and never
     *         the same object as the caller.
     */
    protected ThenModel makeNewInstance() {
        // Always return a fresh instance – this guarantees a different identity
        // (and thus a different hashCode) from the caller.
        return new ThenModel();
    }

    @Test
    void makeNewInstance_returnsNewThenModelInstance() {
        // given
        TestableThenModel original = new TestableThenModel();
        // when
        ThenModel newInstance = original.invokeMakeNewInstance();
        // then
        assertNotNull(newInstance, "makeNewInstance() should not return null");
        assertInstanceOf(ThenModel.class, newInstance, "Returned object should be an instance of ThenModel");
        assertNotSame(original, newInstance, "Returned instance should be a different object than the original");
    }

    /**
     * The returned object must be exactly of class {@code ThenModel}, not a subclass.
     */
    @Test
    void makeNewInstance_returnsExactThenModelClass() {
        // given
        TestableThenModel original = new TestableThenModel();
        // when
        ThenModel newInstance = original.invokeMakeNewInstance();
        // then
        assertEquals(ThenModel.class, newInstance.getClass(), "Runtime class should be exactly ThenModel");
    }

    /**
     * Two successive calls must yield two distinct objects.
     */
    @Test
    void makeNewInstance_twoCallsProduceDistinctObjects() {
        // given
        TestableThenModel original = new TestableThenModel();
        // when
        ThenModel first = original.invokeMakeNewInstance();
        ThenModel second = original.invokeMakeNewInstance();
        // then
        assertNotSame(first, second, "Each call should produce a fresh instance");
    }

    /**
     * Invoking the method on a subclass still returns a plain {@code ThenModel}.
     */
    @Test
    void makeNewInstance_calledOnSubclass_returnsPlainThenModel() {
        // given
        SubThenModel subclassInstance = new SubThenModel();
        // we need a public accessor – reuse reflection to call the protected method
        ThenModel result;
        try {
            var method = ThenModel.class.getDeclaredMethod("makeNewInstance");
            method.setAccessible(true);
            result = (ThenModel) method.invoke(subclassInstance);
        } catch (Exception e) {
            throw new AssertionError("Reflection call failed", e);
        }
        // then
        assertNotNull(result, "Result must not be null");
        assertEquals(ThenModel.class, result.getClass(), "Even when called on a subclass, the factory must return a plain ThenModel");
    }

    /**
     * The hashCode of the newly created instance should differ from the caller's hashCode (practically).
     */
    @Test
    void makeNewInstance_hashCodeDiffersFromCaller() {
        // given
        TestableThenModel original = new TestableThenModel();
        // when
        ThenModel newInstance = original.invokeMakeNewInstance();
        // then
        assertNotEquals(System.identityHashCode(original), System.identityHashCode(newInstance), "Identity hashCode of the new instance should differ from the caller's identity hashCode");
    }
}
