package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ImplicitModel_makeNewInstance_Test {

    private TestableImplicitModel modelUnderTest;

    /**
     * Simple subclass that makes the protected method publicly accessible.
     */
    private static class TestableImplicitModel extends ImplicitModel {

        /**
         * Exposes the protected {@code makeNewInstance()} for testing.
         */
        public ImplicitModel newInstance() {
            return super.makeNewInstance();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        modelUnderTest = new TestableImplicitModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly necessary.
        modelUnderTest = null;
    }

    /**
     * Provides arguments for {@link #testMakeNewInstanceReflectionExceptions}.
     * Each argument consists of:
     * <ul>
     *   <li>description – for readability in test reports</li>
     *   <li>targetInstance – the object on which {@code Method.invoke} is called</li>
     *   <li>setAccessible – whether {@code setAccessible(true)} is invoked</li>
     *   <li>arguments – the argument array passed to {@code invoke}</li>
     *   <li>expectedException – the class of the exception that should be thrown</li>
     * </ul>
     */
    private static Stream<Arguments> reflectionExceptionProvider() {
        // The IllegalAccessException case has been removed because, in the same package,
        // reflection can access a protected method without needing setAccessible(true).
        return Stream.of(// NullPointerException when target instance is null
        Arguments.of("NullPointerException with null target", null, true, new Object[0], NullPointerException.class), // IllegalArgumentException when a non‑empty argument array is supplied
        Arguments.of("IllegalArgumentException with unexpected argument", new ImplicitModel(), true, new Object[] { "unexpectedArgument" }, IllegalArgumentException.class));
    }

    @Test
    @DisplayName("makeNewInstance() returns a new ImplicitModel instance")
    void testMakeNewInstanceCreatesNewInstance() {
        // GIVEN a model instance (already created in @BeforeEach)
        // WHEN we request a new instance
        ImplicitModel newInstance = modelUnderTest.newInstance();
        // THEN the returned object is a distinct ImplicitModel
        assertNotNull(newInstance, "The new instance should not be null");
        assertTrue(newInstance instanceof ImplicitModel, "The new instance should be of type ImplicitModel");
        assertNotSame(modelUnderTest, newInstance, "The new instance should be a different object from the original");
    }

    @Test
    @DisplayName("Two consecutive calls return different object references")
    void testMakeNewInstanceReturnsDistinctInstances() {
        // WHEN calling the method twice
        ImplicitModel first = modelUnderTest.newInstance();
        ImplicitModel second = modelUnderTest.newInstance();
        // THEN each call yields a fresh object
        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(first, second, "Each invocation must produce a new instance");
    }

    @Test
    @DisplayName("Access protected makeNewInstance() via reflection without error")
    void testMakeNewInstanceViaReflectionNoException() throws Exception {
        // Obtain the protected method via reflection
        Method method = ImplicitModel.class.getDeclaredMethod("makeNewInstance");
        // allow access to protected method
        method.setAccessible(true);
        // Invoke on a regular instance
        ImplicitModel result = (ImplicitModel) method.invoke(modelUnderTest);
        // Verify the contract
        assertNotNull(result, "Reflection invocation should return a non‑null instance");
        assertEquals(ImplicitModel.class, result.getClass(), "Returned object's runtime type must be exactly ImplicitModel");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("reflectionExceptionProvider")
    @DisplayName("Reflection misuse should throw the expected exception")
    void testMakeNewInstanceReflectionExceptions(String description, ImplicitModel targetInstance, boolean setAccessible, Object[] arguments, Class<? extends Throwable> expectedException) throws Exception {
        // Obtain the method reference (protected)
        Method method = ImplicitModel.class.getDeclaredMethod("makeNewInstance");
        method.setAccessible(setAccessible);
        // WHEN invoking with the supplied parameters, THEN the expected exception is thrown
        Throwable thrown = assertThrows(expectedException, () -> {
            // Method.invoke may wrap checked exceptions in InvocationTargetException,
            // but for the cases we test the exception is thrown directly.
            method.invoke(targetInstance, arguments);
        }, "Expected " + expectedException.getSimpleName() + " for case: " + description);
        // For IllegalArgumentException and NullPointerException the thrown exception
        // is the one we expect directly.
        assertTrue(expectedException.isInstance(thrown), "Thrown exception should be of type " + expectedException.getSimpleName());
    }
}
