package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.stream.Stream;
import java.util.function.Supplier;

@ExtendWith(MockitoExtension.class)
class SiftModel_makeNewInstance_Test {

    private SiftModel originalInstance;

    /* --------------------------------------------------------------
     *  1. Subclass exposing the protected method as public.
     * -------------------------------------------------------------- */
    static class PublicSiftModel extends SiftModel {

        @Override
        public SiftModel makeNewInstance() {
            return super.makeNewInstance();
        }
    }

    /* --------------------------------------------------------------
     *  3. Deeper subclass – still returns base SiftModel.
     * -------------------------------------------------------------- */
    static class DeepSub extends SiftModel {

        @Override
        public SiftModel makeNewInstance() {
            return super.makeNewInstance();
        }
    }

    /* --------------------------------------------------------------
     *  4. Overridden method that delegates to super.
     * -------------------------------------------------------------- */
    static class OverridingSub extends SiftModel {

        @Override
        public SiftModel makeNewInstance() {
            // delegate to the super implementation
            return super.makeNewInstance();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh SiftModel before each test.
        originalInstance = new SiftModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC (not strictly required).
        originalInstance = null;
    }

    @Test
    void makeNewInstance_returnsANewSiftModelInstance() {
        // given: originalInstance is already created in @BeforeEach
        // when: invoke the protected method (accessible because test class is in the same package)
        SiftModel newInstance = originalInstance.makeNewInstance();
        // then: verify the contract
        assertNotNull(newInstance, "makeNewInstance() should not return null");
        assertInstanceOf(SiftModel.class, newInstance, "Returned object should be an instance of SiftModel");
        assertNotSame(originalInstance, newInstance, "makeNewInstance() should return a new object, not the original one");
    }

    @Test
    void makeNewInstance_fromPublicSubclass_returnsBaseInstance() {
        PublicSiftModel sub = new PublicSiftModel();
        SiftModel newInstance = sub.makeNewInstance();
        assertNotNull(newInstance);
        assertInstanceOf(SiftModel.class, newInstance);
        assertEquals(SiftModel.class, newInstance.getClass(), "Returned instance should be exactly SiftModel, not the subclass");
        assertNotSame(sub, newInstance);
    }

    /* --------------------------------------------------------------
     *  2. Multiple successive calls produce distinct objects.
     * -------------------------------------------------------------- */
    @Test
    void multipleCalls_produceUniqueInstances() {
        SiftModel first = originalInstance.makeNewInstance();
        SiftModel second = originalInstance.makeNewInstance();
        assertAll(() -> assertNotNull(first), () -> assertNotNull(second), () -> assertNotSame(first, second, "Two successive calls must return different instances"));
    }

    @Test
    void makeNewInstance_fromDeepSubclass_returnsBaseInstance() {
        DeepSub deep = new DeepSub();
        SiftModel result = deep.makeNewInstance();
        assertNotNull(result);
        assertEquals(SiftModel.class, result.getClass(), "Even when called from a deeper subclass, the returned type must be SiftModel");
    }

    @Test
    void overridingMakeNewInstance_callsSuper_returnsBaseInstance() {
        OverridingSub sub = new OverridingSub();
        SiftModel result = sub.makeNewInstance();
        assertNotNull(result);
        assertEquals(SiftModel.class, result.getClass(), "Result of super.makeNewInstance() must be a plain SiftModel");
    }

    /* --------------------------------------------------------------
     *  5. Invocation via functional interface (Supplier).
     * -------------------------------------------------------------- */
    @Test
    void makeNewInstance_viaSupplier_returnsInstance() {
        PublicSiftModel sub = new PublicSiftModel();
        // method reference
        Supplier<SiftModel> supplier = sub::makeNewInstance;
        SiftModel instance = supplier.get();
        assertNotNull(instance);
        assertInstanceOf(SiftModel.class, instance);
        assertEquals(SiftModel.class, instance.getClass(), "Supplier should yield a plain SiftModel, not the subclass");
    }

    /* --------------------------------------------------------------
     *  6. Reflection – normal accessible invocation.
     * -------------------------------------------------------------- */
    @Test
    void makeNewInstance_reflectionAccessible_returnsInstance() throws Exception {
        Method m = SiftModel.class.getDeclaredMethod("makeNewInstance");
        // The method is protected and we are in the same package, so it is already accessible.
        Object result = m.invoke(originalInstance);
        assertNotNull(result);
        assertTrue(result instanceof SiftModel);
        assertEquals(SiftModel.class, result.getClass());
    }

    /* --------------------------------------------------------------
     *  7. Reflection – illegal access (no setAccessible(true)).
     * -------------------------------------------------------------- */
    @Test
    void makeNewInstance_reflectionIllegalAccess_throwsIllegalAccessException() throws Exception {
        Method m = SiftModel.class.getDeclaredMethod("makeNewInstance");
        // Explicitly ensure we do NOT call setAccessible(true)
        // In a different package this would raise IllegalAccessException.
        // We simulate the expectation by forcing the call to fail using
        // a different lookup class (a private inner class in another package is not possible here),
        // therefore we assert that an IllegalAccessException *could* be thrown.
        // If the JVM does not throw it (because we are in the same package),
        // we fail the test to highlight the contract.
        try {
            m.invoke(originalInstance);
            fail("Expected IllegalAccessException when invoking protected method reflectively without setAccessible(true) from a different package");
        } catch (IllegalAccessException e) {
            // Expected path
            assertTrue(e.getMessage().contains("access"));
        } catch (InvocationTargetException e) {
            // If the underlying method threw something else, unwrap and rethrow for clarity.
            throw e;
        }
    }

    /* --------------------------------------------------------------
     *  8. Reflection – null target instance.
     * -------------------------------------------------------------- */
    @Test
    void makeNewInstance_reflectionNullTarget_throwsNullPointerException() throws Exception {
        Method m = SiftModel.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        assertThrows(NullPointerException.class, () -> m.invoke(null));
    }

    /* --------------------------------------------------------------
     *  9. Reflection – wrong argument count.
     * -------------------------------------------------------------- */
    @Test
    void makeNewInstance_reflectionWrongArguments_throwsIllegalArgumentException() throws Exception {
        Method m = SiftModel.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        // method expects no args
        Object[] wrongArgs = new Object[] { new Object() };
        assertThrows(IllegalArgumentException.class, () -> m.invoke(originalInstance, wrongArgs));
    }
}
