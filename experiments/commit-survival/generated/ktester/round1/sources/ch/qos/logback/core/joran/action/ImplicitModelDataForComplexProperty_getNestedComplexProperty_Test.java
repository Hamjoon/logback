package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ImplicitModelDataForComplexProperty_getNestedComplexProperty_Test {

    // -------------------------------------------------------------------------
    @Mock
    PropertySetter // parent bean used by the superclass
    mockParentBean;

    @Mock
    AggregationType // aggregation type used by the superclass
    mockAggregationType;

    // -------------------------------------------------------------------------
    ImplicitModelDataForComplexProperty imd;

    // -------------------------------------------------------------------------
    private static class Dummy {
        // No fields – the class exists solely to verify reference handling.
    }

    @BeforeEach
    void setupBeforeEach() {
        // The constructor of ImplicitModelDataForComplexProperty requires three arguments:
        //   PropertySetter parentBean, AggregationType aggregationType, String propertyName
        // The first two are mocked; the third can be any non‑null string.
        imd = new ImplicitModelDataForComplexProperty(mockParentBean, mockAggregationType, "testProperty");
    }

    /**
     * Provides all test scenarios described in the JSON specification.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>a description (used as the display name of the test case)</li>
     *   <li>a list of values that will be passed to {@code setNestedComplexProperty}
     *       in the order they appear</li>
     *   <li>a {@code Runnable} that performs any post‑set modification (may be {@code null})</li>
     *   <li>the expected object that {@code getNestedComplexProperty} should return</li>
     * </ul>
     */
//     private static Stream<Arguments> provideGetNestedComplexPropertyCases() {
//         // reusable mutable objects for the “same instance twice” and “post‑set modification” cases
//         List<String> sharedList = new ArrayList<>();
//         List<String> mutableList = new ArrayList<>();
//         return Stream.of(// 1. default – never set
//         arguments("Default state – never set", Collections.emptyList(), null, null), // 2. set a String
//         arguments("Set a String value", List.of("testString"), null, "testString"), // 3. set an Integer
//         arguments("Set an Integer value", List.of(42), null, 42), // 4. set null explicitly after a non‑null value
//         arguments("Explicitly set null after a previous value", List.of("prev", null), null, null), // 5. set a user‑defined POJO
//         arguments("Set a user‑defined POJO (Dummy)", List.of(new Dummy()), null, new Dummy()), // 6. set an empty ArrayList
//         arguments("Set an empty List implementation", List.of(new ArrayList<>()), null, new ArrayList<>()), // 7. set an empty HashMap
//         arguments("Set an empty Map implementation", List.of(new HashMap<>()), null, new HashMap<>()), // 8. set an enum constant
//         arguments("Set an AggregationType enum constant", List.of(AggregationType.AS_ONE), null, AggregationType.AS_ONE), // 9. set Boolean.TRUE
//         arguments("Set Boolean.TRUE", List.of(Boolean.TRUE), null, Boolean.TRUE), // 10. set a Double wrapper
//         arguments("Set a Double wrapper", List.of(Double.valueOf(3.14)), null, Double.valueOf(3.14)), // 11. call setter twice with different Strings – expect the second
//         arguments("Multiple setter calls with different Strings", List.of("first", "second"), null, "second"), // 12. set the same List instance twice – expect that instance
//         arguments("Set the same List instance twice", List.of(sharedList, sharedList), null, sharedList), // 13. mutable list modification after setting
//         arguments("Mutable List modified after being set", List.of(mutableList), (Runnable) () -> mutableList.add("element"), mutableList)).map(arg -> {
//             // Adjust the expected Dummy instance to be the *same* instance that is passed in
//             // (the provider creates a new Dummy for the expected slot, but we need the exact one
//             // that appears in the values list). This hack keeps the provider concise.
//             List<Object> values = (List<Object>) arg.get()[1];
//             Object expected = arg.get()[3];
//             if (expected instanceof Dummy) {
//                 // replace expected with the Dummy that is actually in the values list
//                 expected = values.get(0);
//                 return arguments(arg.get()[0], values, arg.get()[2], expected);
//             }
//             return arg;
//         });
//     }

    @Test
    void getNestedComplexProperty_ShouldReturnNull_WhenNeverSet() {
        // GIVEN – the object has just been constructed and no nested complex property has been assigned.
        // WHEN
        Object result = imd.getNestedComplexProperty();
        // THEN
        assertNull(result, "Expected nestedComplexProperty to be null before any setter call");
    }

    @Test
    void getNestedComplexProperty_ShouldReturnSameInstance_AsSetViaSetter() {
        // GIVEN
        // any non‑null object
        Object expected = new Object();
        imd.setNestedComplexProperty(expected);
        // WHEN
        Object actual = imd.getNestedComplexProperty();
        // THEN
        assertSame(expected, actual, "Getter should return the exact same instance that was supplied to the setter");
    }

    @Test
    void getNestedComplexProperty_ShouldReturnUpdatedValue_WhenSetterCalledMultipleTimes() {
        // GIVEN – first value
        Object first = new Object();
        imd.setNestedComplexProperty(first);
        assertSame(first, imd.getNestedComplexProperty(), "First setter call should be reflected by the getter");
        // AND – second value
        Object second = new Object();
        // WHEN
        imd.setNestedComplexProperty(second);
        Object result = imd.getNestedComplexProperty();
        // THEN
        assertSame(second, result, "Getter should reflect the most recent value supplied to the setter");
        assertNotSame(first, result, "The previous value should no longer be returned after being overwritten");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideGetNestedComplexPropertyCases")
    void getNestedComplexProperty_VariousScenarios(String description, List<Object> valuesToSet, Runnable postSetAction, Object expected) {
        // Apply each value to the setter in order.
        for (Object v : valuesToSet) {
            imd.setNestedComplexProperty(v);
        }
        // Perform any post‑set modification (e.g., mutating a list) if required.
        if (postSetAction != null) {
            postSetAction.run();
        }
        // Retrieve the value via the getter.
        Object actual = imd.getNestedComplexProperty();
        // Assertions – we use reference equality for mutable objects and the enum,
        // and value equality for immutable wrappers.
        if (expected == null) {
            assertNull(actual, description);
        } else if (expected instanceof List || expected instanceof Map || expected instanceof Dummy || expected instanceof AggregationType) {
            assertSame(expected, actual, description);
        } else {
            assertEquals(expected, actual, description);
        }
        // Additional check for the mutable‑list‑modification case:
        if (expected instanceof List && postSetAction != null) {
            // The list should contain the element added after the setter call.
            List<?> list = (List<?>) actual;
            assertTrue(list.contains("element"), "The mutable list should reflect modifications performed after it was set.");
        }
    }
}