import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PropertyWrapperForScripts_setPropertyContainers_Test {

//     private PropertyWrapperForScripts wrapper;

    @Mock
//     private PropertyContainer localMock;

    @Mock
//     private PropertyContainer contextMock;

//     class SubLocalContainer implements PropertyContainer {
    }

//     class SubContextContainer implements PropertyContainer {
    }

    // Simple subclass implementations used in some test cases
//     class SubLocalContainer implements PropertyContainer {
    }

//     class SubContextContainer implements PropertyContainer {
    }

//     class SubLocalContainer implements PropertyContainer {
    }

//     class SubContextContainer implements PropertyContainer {
    }

    // Simple subclass implementations used in some test cases
    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the class under test before each test.
//         wrapper = new PropertyWrapperForScripts();
        // Mockito will initialise the @Mock fields (localMock, contextMock) automatically.
    }

    /**
     * Supplies all combinations described in the JSON test specification.
     */
//     private static Stream<Arguments> setPropertyContainersCases() {
//         // Distinct mocks for each distinct identifier
//         PropertyContainer mockLocalContainer1 = mock(PropertyContainer.class);
//         PropertyContainer mockContextContainer1 = mock(PropertyContainer.class);
//         PropertyContainer mockContextContainer2 = mock(PropertyContainer.class);
//         PropertyContainer mockLocalContainer3 = mock(PropertyContainer.class);
//         PropertyContainer mockLocalContainer4 = mock(PropertyContainer.class);
//         PropertyContainer mockContextContainer4 = mock(PropertyContainer.class);
//         // Shared mock used for both parameters
//         PropertyContainer sharedMockContainer = mock(PropertyContainer.class);
//         // Additional distinct mocks
//         PropertyContainer mockLocalContainerA = mock(PropertyContainer.class);
//         PropertyContainer mockContextContainerA = mock(PropertyContainer.class);
//         PropertyContainer mockContextContainerB = mock(PropertyContainer.class);
//         // Subclass instances – they implement PropertyContainer directly
//         class SubLocalContainer implements PropertyContainer {
//         }
//         class SubContextContainer implements PropertyContainer {
//         }
//         PropertyContainer subclassLocalContainer = new SubLocalContainer();
//         PropertyContainer subclassContextContainer = new SubContextContainer();
//         // ---- group: setPropertyContainers ----
//         // ---- group: setPropertyContainers_additional ----
//         return Stream.of(Arguments.of(mockLocalContainer1, mockContextContainer1, "Both parameters non‑null (mockLocalContainer1 / mockContextContainer1)"), Arguments.of(null, mockContextContainer2, "Local null, context non‑null (mockContextContainer2)"), Arguments.of(mockLocalContainer3, null, "Local non‑null (mockLocalContainer3), context null"), Arguments.of(null, null, "Both parameters null"), Arguments.of(mockLocalContainer4, mockContextContainer4, "Second invocation with different non‑null instances (mockLocalContainer4 / mockContextContainer4)"), Arguments.of(sharedMockContainer, sharedMockContainer, "Both parameters reference the same non‑null instance (sharedMockContainer)"), Arguments.of(mockLocalContainerA, mockContextContainerA, "Baseline distinct non‑null containers (mockLocalContainerA / mockContextContainerA)"), Arguments.of(null, null, "Second call with both null – clears previous values"), Arguments.of(null, mockContextContainerB, "Only context non‑null after a null‑null call (mockContextContainerB)"), Arguments.of(subclassLocalContainer, subclassContextContainer, "Both parameters are subclass instances of PropertyContainer"));
//     }

    @Test
    void setPropertyContainers_assignsBothContainers() {
        // GIVEN
        // (Mocks are already prepared by Mockito)
        // WHEN
        wrapper.setPropertyContainers(localMock, contextMock);
        // THEN
        assertSame(localMock, wrapper.local, "The 'local' field should reference the supplied PropertyContainer");
        assertSame(contextMock, wrapper.context, "The 'context' field should reference the supplied PropertyContainer");
    }

    @Test
    void setPropertyContainers_acceptsNullValues() {
        // WHEN
        wrapper.setPropertyContainers(null, null);
        // THEN
        assertNull(wrapper.local, "The 'local' field should be null when null is supplied");
        assertNull(wrapper.context, "The 'context' field should be null when null is supplied");
    }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("setPropertyContainersCases")
//     void setPropertyContainers_matrix(PropertyContainer local, PropertyContainer context, String description) {
//         // WHEN
//         wrapper.setPropertyContainers(local, context);
//         // THEN – verify each field individually
//         if (local == null) {
//             assertNull(wrapper.local, "Expected 'local' to be null for case: " + description);
//         } else {
//             assertSame(local, wrapper.local, "Expected 'local' to reference the supplied instance for case: " + description);
//         }
//         if (context == null) {
//             assertNull(wrapper.context, "Expected 'context' to be null for case: " + description);
//         } else {
//             assertSame(context, wrapper.context, "Expected 'context' to reference the supplied instance for case: " + description);
//         }
//     }

//     @Test
//     void setPropertyContainers_overwritesPreviousValues() {
//         // First invocation – establish an initial state
//         PropertyContainer firstLocal = mock(PropertyContainer.class);
//         PropertyContainer firstContext = mock(PropertyContainer.class);
//         wrapper.setPropertyContainers(firstLocal, firstContext);
//         // Second invocation – different instances
//         PropertyContainer secondLocal = mock(PropertyContainer.class);
//         PropertyContainer secondContext = mock(PropertyContainer.class);
//         wrapper.setPropertyContainers(secondLocal, secondContext);
//         // The wrapper must now hold the second pair, not the first.
//         assertSame(secondLocal, wrapper.local, "After a second call, 'local' should reference the newest instance");
//         assertSame(secondContext, wrapper.context, "After a second call, 'context' should reference the newest instance");
//     }
}