import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DefaultNestedComponentRegistry_findDefaultComponentType_Test {

//     private DefaultNestedComponentRegistry registry;

    class SubHouse extends House {
    }

    /**
     * Simple host class used in the tests.
     */
    static class House {
        // No behaviour required – just a marker type.
    }

    /**
     * Dummy component class – no behaviour needed for the tests.
     */
    static class Window {
        // No behaviour required.
    }

//     class SubHouse extends House {
    }

    /**
     * A subclass of {@link House} used in some tests.
     */
    @BeforeEach
    void setupBeforeEach() {
//         registry = new DefaultNestedComponentRegistry();
    }

    @Test
    void smoke() {
        String propertyName = "window";
        registry.add(House.class, propertyName, Window.class);
        Class<?> result = registry.findDefaultComponentType(House.class, propertyName);
        assertEquals(Window.class, result);
    }

    @Test
    void absent() {
        registry.add(House.class, "a", Window.class);
        Class<?> result = registry.findDefaultComponentType(House.class, "other");
        assertNull(result);
    }

    @Test
    void caseInsensitiveLookup() {
        // Register with lower‑case name
        registry.add(House.class, "window", Window.class);
        // Query with mixed case – the method lower‑cases internally
        Class<?> result = registry.findDefaultComponentType(House.class, "WiNdOw");
        assertEquals(Window.class, result);
    }

    @Test
    void lookupThroughSuperclass() {
        // Register for the superclass (House)
        registry.add(House.class, "window", Window.class);
        // Define a subclass of House inside the test
        class SubHouse extends House {
        }
        Class<?> result = registry.findDefaultComponentType(SubHouse.class, "window");
        assertEquals(Window.class, result);
    }

    @Test
    void noMatchWhenSuperclassNotRegistered() {
        // Register for a different class (Object)
        registry.add(Object.class, "window", Window.class);
        // Use a property name that is not registered for House
        Class<?> result = registry.findDefaultComponentType(House.class, "nonexistent");
        assertNull(result);
    }

    /**
     * Verify that passing a {@code null} {@code propertyName} leads to a
     * {@link NullPointerException}. The implementation calls {@code propertyName.toLowerCase()}
     * without a null check.
     */
    @Test
    void testFindDefaultComponentType_NullPropertyName() {
        Class<?> hostClass = String.class;
        String nullPropertyName = null;
        assertThrows(NullPointerException.class, () -> registry.findDefaultComponentType(hostClass, nullPropertyName), "Expected NullPointerException when propertyName is null");
    }
}