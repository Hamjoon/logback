package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class ContextAwareBase_getDeclaredOrigin_Test {

    private ContextAwareBase defaultInstance;

    private ContextAwareBase customInstance;

    @Mock
    private ContextAware // used for the second constructor
    declaredOriginMock;

    /* --------------------------------------------------------------------- *
     *  Simple POJO used in the custom‑object test case
     * --------------------------------------------------------------------- */
    private static final class CustomOrigin {

        private final int id;

        CustomOrigin(int id) {
            this.id = id;
        }

        @Override
        public String toString() {
            return "CustomOrigin{id=" + id + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (needed for @Mock fields when not using
        // the MockitoExtension's automatic injection, but keeping it explicit).
        MockitoAnnotations.openMocks(this);
        // Instance created with the no‑arg constructor – declaredOrigin should be `this`.
        defaultInstance = new ContextAwareBase();
        // Instance created with the constructor that accepts a ContextAware origin.
        customInstance = new ContextAwareBase(declaredOriginMock);
    }

    /* --------------------------------------------------------------------- *
     *  Helper to mutate the final declaredOrigin field via reflection
     * --------------------------------------------------------------------- */
    private static void setDeclaredOriginViaReflection(ContextAwareBase instance, Object newOrigin) {
        try {
            Field field = ContextAwareBase.class.getDeclaredField("declaredOrigin");
            field.setAccessible(true);
            field.set(instance, newOrigin);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to set declaredOrigin via reflection", e);
        }
    }

    @Test
    @DisplayName("getDeclaredOrigin() returns the instance itself when using the default constructor")
    void testGetDeclaredOrigin_DefaultConstructor() {
        // Act
        Object origin = defaultInstance.getDeclaredOrigin();
        // Assert
        assertSame(defaultInstance, origin, "When ContextAwareBase is created with the default constructor, getDeclaredOrigin() should return the instance itself.");
    }

    @Test
    @DisplayName("getDeclaredOrigin() returns the supplied ContextAware when using the parameterised constructor")
    void testGetDeclaredOrigin_WithDeclaredOrigin() {
        // Act
        Object origin = customInstance.getDeclaredOrigin();
        // Assert
        assertSame(declaredOriginMock, origin, "When ContextAwareBase is created with a ContextAware argument, getDeclaredOrigin() should return that argument.");
    }

    @Test
    @DisplayName("getDeclaredOrigin() returns the assigned String object")
    void testGetDeclaredOrigin_ReturnsAssignedString() {
        // Arrange
        ContextAwareBase instance = new ContextAwareBase();
        String originString = "originString";
        setDeclaredOriginViaReflection(instance, originString);
        // Act
        Object result = instance.getDeclaredOrigin();
        // Assert
        assertSame(originString, result, "The method should return the exact same String instance that was set as declaredOrigin.");
    }

    @Test
    @DisplayName("getDeclaredOrigin() returns null when declaredOrigin is explicitly set to null")
    void testGetDeclaredOrigin_ReturnsNullWhenOriginIsNull() {
        // Arrange
        ContextAwareBase instance = new ContextAwareBase();
        setDeclaredOriginViaReflection(instance, null);
        // Act
        Object result = instance.getDeclaredOrigin();
        // Assert
        assertNull(result, "When declaredOrigin is set to null, getDeclaredOrigin() must return null.");
    }

    @Test
    @DisplayName("getDeclaredOrigin() returns the same Integer instance")
    void testGetDeclaredOrigin_ReturnsSameIntegerInstance() {
        // Arrange
        ContextAwareBase instance = new ContextAwareBase();
        Integer intOrigin = Integer.valueOf(42);
        setDeclaredOriginViaReflection(instance, intOrigin);
        // Act
        Object result = instance.getDeclaredOrigin();
        // Assert
        assertSame(intOrigin, result, "The method should return the exact same Integer instance that was stored.");
    }

    @Test
    @DisplayName("getDeclaredOrigin() returns mutable List reference and reflects modifications")
    void testGetDeclaredOrigin_ReturnsMutableObjectReference() {
        // Arrange
        ContextAwareBase instance = new ContextAwareBase();
        List<String> mutableList = new ArrayList<>();
        mutableList.add("first");
        mutableList.add("second");
        setDeclaredOriginViaReflection(instance, mutableList);
        // Act
        @SuppressWarnings("unchecked")
        List<String> returnedList = (List<String>) instance.getDeclaredOrigin();
        // mutate via the returned reference
        returnedList.add("third");
        // Assert
        assertEquals(3, mutableList.size(), "Modifying the list obtained from getDeclaredOrigin() must affect the original field, proving that the reference is not a copy.");
        assertEquals(List.of("first", "second", "third"), mutableList, "The list content should reflect the mutation performed through the returned reference.");
    }

    @Test
    @DisplayName("getDeclaredOrigin() returns custom object identity")
    void testGetDeclaredOrigin_ReturnsCustomObjectIdentity() {
        // Arrange
        ContextAwareBase instance = new ContextAwareBase();
        CustomOrigin custom = new CustomOrigin(7);
        setDeclaredOriginViaReflection(instance, custom);
        // Act
        Object result = instance.getDeclaredOrigin();
        // Assert
        assertSame(custom, result, "The method must return the exact same CustomOrigin instance that was set.");
        assertEquals("CustomOrigin{id=7}", result.toString(), "The toString() of the returned object should match the custom implementation.");
    }
}
