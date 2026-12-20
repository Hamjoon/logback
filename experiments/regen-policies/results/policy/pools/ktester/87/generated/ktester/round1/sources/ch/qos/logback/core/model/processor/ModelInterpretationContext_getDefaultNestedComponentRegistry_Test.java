import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import java.util.Map;
import java.util.Stack;
import ch.qos.logback.core.Context;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getDefaultNestedComponentRegistry_Test {

    // mock of the required Context dependency
    @Mock
    Context mockContext;

    // instance under test
//     ModelInterpretationContext mic;

    /**
     * Simple component class used in registration‑related tests (kept for completeness).
     */
    static class MyComponent {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ModelInterpretationContext for each test case
//         mic = new ModelInterpretationContext(mockContext);
    }

    @Test
    void getDefaultNestedComponentRegistry_ShouldReturnNonNullInstance() {
        // When
        DefaultNestedComponentRegistry registry = mic.getDefaultNestedComponentRegistry();
        // Then
        assertNotNull(registry, "The returned DefaultNestedComponentRegistry should not be null");
        assertTrue(registry instanceof DefaultNestedComponentRegistry, "The returned object should be an instance of DefaultNestedComponentRegistry");
    }

    @Test
    void getDefaultNestedComponentRegistry_ShouldReturnSameInstanceOnRepeatedCalls() {
        // When
        DefaultNestedComponentRegistry firstCall = mic.getDefaultNestedComponentRegistry();
        DefaultNestedComponentRegistry secondCall = mic.getDefaultNestedComponentRegistry();
        // Then
        assertSame(firstCall, secondCall, "Multiple invocations should return the same DefaultNestedComponentRegistry instance");
    }

//     @Test
//     void copyConstructor_ShouldCreateDistinctDefaultNestedComponentRegistry() {
//         // Given: an original MIC
//         ModelInterpretationContext original = new ModelInterpretationContext(mockContext);
//         DefaultNestedComponentRegistry originalRegistry = original.getDefaultNestedComponentRegistry();
//         // When: we create a copy via the copy‑constructor
//         ModelInterpretationContext copy = new ModelInterpretationContext(original);
//         DefaultNestedComponentRegistry copyRegistry = copy.getDefaultNestedComponentRegistry();
//         // Then: the registries should be distinct objects (the copy duplicates the content)
//         assertNotSame(originalRegistry, copyRegistry, "The copy constructor should duplicate the DefaultNestedComponentRegistry, not share the same instance");
//         assertNotNull(copyRegistry, "The duplicated registry in the copy should not be null");
//     }

    /* --------------------------------------------------------------
     1. Non‑null instance
    --------------------------------------------------------------
     */
    @Test
    @DisplayName("getDefaultNestedComponentRegistry() returns a non‑null instance")
    void getDefaultNestedComponentRegistry_ShouldReturnNonNull() {
        // When
        DefaultNestedComponentRegistry registry = mic.getDefaultNestedComponentRegistry();
        // Then
        assertNotNull(registry, "The registry must not be null");
    }

    /* --------------------------------------------------------------
     3. Concrete type verification
    --------------------------------------------------------------
     */
    @Test
    @DisplayName("Returned object is of type DefaultNestedComponentRegistry")
    void getDefaultNestedComponentRegistry_ShouldBeInstanceOfExpectedClass() {
        // When
        Object registry = mic.getDefaultNestedComponentRegistry();
        // Then
        assertTrue(registry instanceof DefaultNestedComponentRegistry, "Returned object should be an instance of DefaultNestedComponentRegistry");
    }

    /* --------------------------------------------------------------
     5. No side‑effects on other internal state
    --------------------------------------------------------------
     */
    @Test
    @DisplayName("Calling getDefaultNestedComponentRegistry() does not alter other MIC state")
    void getDefaultNestedComponentRegistry_ShouldNotChangeOtherState() {
        // Capture the initial state of observable fields
        Stack<Object> initialObjectStack = mic.getObjectStack();
        int initialObjectStackSize = initialObjectStack.size();
        Map<String, Object> initialObjectMap = mic.getObjectMap();
        int initialObjectMapSize = initialObjectMap.size();
        // When
        mic.getDefaultNestedComponentRegistry();
        // Then – ensure none of the captured sizes have changed
        assertEquals(initialObjectStackSize, mic.getObjectStack().size(), "Object stack size must remain unchanged after calling the getter");
        assertEquals(initialObjectMapSize, mic.getObjectMap().size(), "Object map size must remain unchanged after calling the getter");
    }
}