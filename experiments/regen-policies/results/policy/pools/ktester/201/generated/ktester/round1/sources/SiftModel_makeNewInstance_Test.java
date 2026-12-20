package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Method;
import java.util.stream.Stream;

class SiftModel_makeNewInstance_Test {

    private TestableSiftModel modelUnderTest;

    /**
     * Simple subclass that makes the protected method accessible for testing.
     */
    private static class TestableSiftModel extends SiftModel {

        /**
         * Calls the protected {@code makeNewInstance()} of {@link SiftModel}.
         */
        SiftModel invokeMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        modelUnderTest = new TestableSiftModel();
    }

    @AfterEach
    void teardownAfterEach() {
        modelUnderTest = null;
    }

    /**
     * Supplies arguments for the reflective exception tests.
     *
     * Each {@code Arguments} entry contains:
     * <ul>
     *   <li>target instance (can be {@code null})</li>
     *   <li>whether {@code setAccessible(true)} should be called</li>
     *   <li>optional extra argument array (can be {@code null})</li>
     *   <li>the expected exception class</li>
     * </ul>
     */
    private static Stream<Arguments> reflectionExceptionScenarios() {
        return Stream.of(// No exception expected – same‑package protected method is accessible without setAccessible
        Arguments.of(new SiftModel(), false, null, null), // NullPointerException – invoke on a null target
        Arguments.of(null, true, null, NullPointerException.class), // IllegalArgumentException – extra argument supplied
        Arguments.of(new SiftModel(), true, new Object[] { 42 }, IllegalArgumentException.class));
    }

    @Test
    void makeNewInstance_returnsNewSiftModelInstance() {
        SiftModel newInstance = modelUnderTest.invokeMakeNewInstance();
        assertNotNull(newInstance, "makeNewInstance() should not return null");
        assertInstanceOf(SiftModel.class, newInstance, "Returned object should be an instance of SiftModel");
        assertNotSame(modelUnderTest, newInstance, "Returned instance should be a different object than the original");
    }

    @Test
    void makeNewInstance_twoConsecutiveCallsReturnDistinctInstances() {
        SiftModel first = modelUnderTest.invokeMakeNewInstance();
        SiftModel second = modelUnderTest.invokeMakeNewInstance();
        assertAll(() -> assertNotNull(first, "First instance should not be null"), () -> assertNotNull(second, "Second instance should not be null"), () -> assertNotSame(first, second, "Two consecutive calls must produce distinct instances"));
    }

    @Test
    void makeNewInstance_returnsExactlySiftModelClass() {
        SiftModel instance = modelUnderTest.invokeMakeNewInstance();
        assertEquals(SiftModel.class, instance.getClass(), "Returned object's class should be exactly SiftModel");
    }

    @Test
    void makeNewInstance_reflectionSucceedsWhenAccessible() throws Exception {
        Method method = SiftModel.class.getDeclaredMethod("makeNewInstance");
        method.setAccessible(true);
        Object result = method.invoke(modelUnderTest);
        assertNotNull(result, "Reflective invocation should not return null");
        assertTrue(result instanceof SiftModel, "Reflective result should be an instance of SiftModel");
        assertNotSame(modelUnderTest, result, "Reflective result should be a different object than the caller");
    }

    @ParameterizedTest(name = "[{index}] target={0}, setAccessible={1}, extraArg={2}")
    @MethodSource("reflectionExceptionScenarios")
    void makeNewInstance_reflectionThrowsExpectedException(Object targetInstance, boolean setAccessible, Object[] extraArgs, Class<? extends Throwable> expectedException) throws Exception {
        Method method = SiftModel.class.getDeclaredMethod("makeNewInstance");
        if (setAccessible) {
            method.setAccessible(true);
        }
        if (expectedException == null) {
            // No exception expected – just ensure the call succeeds.
            assertDoesNotThrow(() -> {
                if (extraArgs == null) {
                    method.invoke(targetInstance);
                } else {
                    method.invoke(targetInstance, extraArgs);
                }
            }, "Invocation should not throw any exception");
        } else {
            Throwable thrown = assertThrows(expectedException, () -> {
                if (extraArgs == null) {
                    method.invoke(targetInstance);
                } else {
                    method.invoke(targetInstance, extraArgs);
                }
            });
            assertTrue(expectedException.isInstance(thrown), () -> "Expected exception of type " + expectedException.getName() + " but got " + thrown.getClass().getName());
        }
    }
}
