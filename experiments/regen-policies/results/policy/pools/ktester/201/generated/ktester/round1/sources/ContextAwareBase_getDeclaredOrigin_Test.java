package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class ContextAwareBase_getDeclaredOrigin_Test {

    /**
     * Instance created with the default constructor.
     */
    private ContextAwareBase defaultInstance;

    /**
     * Instance created with a supplied {@link ContextAware} origin.
     */
    private ContextAwareBase customInstance;

    /**
     * Mocked {@link ContextAware} used as the declared origin for {@code customInstance}.
     */
    @Mock
    private ContextAware mockOrigin;

    /**
     * Simple user‑defined class used in the “custom object” test case.
     */
    static class TestOrigin {

        private final String id;

        TestOrigin(String id) {
            this.id = id;
        }

        @Override
        public String toString() {
            return "TestOrigin{id='" + id + "'}";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create an instance using the no‑arg constructor.
        defaultInstance = new ContextAwareBase();
        // Create an instance using the constructor that receives a declared origin.
        customInstance = new ContextAwareBase(mockOrigin);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset references to help GC and avoid accidental cross‑test contamination.
        defaultInstance = null;
        customInstance = null;
    }

    /**
     * Helper that forcibly sets the final {@code declaredOrigin} field via reflection.
     *
     * @param instance the {@link ContextAwareBase} whose field should be modified
     * @param newValue the value to assign to {@code declaredOrigin}
     */
    private static void setDeclaredOriginViaReflection(ContextAwareBase instance, Object newValue) {
        try {
            Field field = ContextAwareBase.class.getDeclaredField("declaredOrigin");
            field.setAccessible(true);
            // Remove the final modifier (works on most JVMs for test purposes)
            field.set(instance, newValue);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new AssertionError("Unable to set declaredOrigin via reflection", e);
        }
    }

    @Test
    @DisplayName("Default constructor should set declaredOrigin to the instance itself")
    void defaultConstructorReturnsSelf() {
        // When
        Object origin = defaultInstance.getDeclaredOrigin();
        // Then
        assertSame(defaultInstance, origin, "The declared origin of an instance created with the default constructor should be the instance itself.");
    }

    @Test
    @DisplayName("Constructor with ContextAware should return the supplied origin")
    void constructorWithDeclaredOriginReturnsProvided() {
        // When
        Object origin = customInstance.getDeclaredOrigin();
        // Then
        assertSame(mockOrigin, origin, "The declared origin should be the ContextAware object supplied to the constructor.");
    }

    @Test
    @DisplayName("Declared origin set to null should be returned as null")
    void declaredOriginIsNull() {
        // Arrange: start with a default instance and overwrite the field with null
        setDeclaredOriginViaReflection(defaultInstance, null);
        // Act
        Object origin = defaultInstance.getDeclaredOrigin();
        // Assert
        assertNull(origin, "When declaredOrigin is explicitly set to null, getDeclaredOrigin() must return null.");
    }

    @Test
    @DisplayName("Declared origin set to a String should return the same String instance")
    void declaredOriginIsString() {
        // Arrange
        String expected = "origin-string";
        setDeclaredOriginViaReflection(defaultInstance, expected);
        // Act
        Object origin = defaultInstance.getDeclaredOrigin();
        // Assert
        assertSame(expected, origin, "The returned object must be the exact same String instance that was set as declaredOrigin.");
    }

    @Test
    @DisplayName("Declared origin set to a custom object should return that object")
    void declaredOriginIsCustomObject() {
        // Arrange
        TestOrigin expected = new TestOrigin("custom-id");
        setDeclaredOriginViaReflection(defaultInstance, expected);
        // Act
        Object origin = defaultInstance.getDeclaredOrigin();
        // Assert
        assertSame(expected, origin, "The returned object must be the exact same custom object that was set as declaredOrigin.");
    }

    @Test
    @DisplayName("Declared origin set to an Integer wrapper should return the same Integer")
    void declaredOriginIsIntegerWrapper() {
        // Arrange
        Integer expected = Integer.valueOf(42);
        setDeclaredOriginViaReflection(defaultInstance, expected);
        // Act
        Object origin = defaultInstance.getDeclaredOrigin();
        // Assert
        assertSame(expected, origin, "The returned object must be the exact same Integer instance that was set as declaredOrigin.");
    }
}
