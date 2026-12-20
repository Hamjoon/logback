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

@ExtendWith(MockitoExtension.class)
class ImplicitModelDataForComplexProperty_setNestedComplexProperty_Test {

    // ----- Mocks ------------------------------------------------------------
    @Mock
    PropertySetter // parent bean used only by the constructor
    mockParentBean;

    @Mock
    AggregationType // aggregation type used only by the constructor
    mockAggregationType;

    // ----- Object under test ------------------------------------------------
    ImplicitModelDataForComplexProperty underTest;

    /**
     * Simple dummy class used to verify that custom objects are stored unchanged.
     */
    static class Dummy {
        // No fields – identity is sufficient for the test
    }

    /**
     * Subclass of {@link Dummy} to test polymorphic handling.
     */
    static class SubDummy extends Dummy {
        // No additional behaviour – existence of the subclass is what matters
    }

    @BeforeEach
    void setupBeforeEach() {
        // The constructor needs a parent bean, an aggregation type and a property name.
        // For the purpose of testing setNestedComplexProperty we only need a valid instance.
        underTest = new ImplicitModelDataForComplexProperty(mockParentBean, mockAggregationType, "someProperty");
    }

    /**
     * Provides a stream of arguments:
     * <ul>
     *   <li>description – a readable description shown in the test name.</li>
     *   <li>inputs – a list of objects that will be passed sequentially to the setter.</li>
     *   <li>expected – the value that should be returned by the getter after the last call.</li>
     * </ul>
     */
    private static Stream<Arguments> provideSetNestedComplexPropertyCases() {
        Dummy dummy1 = new Dummy();
        Dummy dummy2 = new Dummy();
        SubDummy subDummy = new SubDummy();
        int[] intArray = new int[] { 1, 2, 3 };
        List<String> stringList = Arrays.asList("alpha", "beta");
        StringBuilder sb = new StringBuilder("initial");
        return Stream.of(// String value
        Arguments.of("Assign a non‑null String value", List.of("sampleString"), "sampleString"), // Integer (autoboxed)
        Arguments.of("Assign an Integer value", List.of(123), 123), // Null assignment
        Arguments.of("Assign null", List.of((Object) null), null), // Overwrite with second String
        Arguments.of("Overwrite with a second String value", List.of("firstValue", "secondValue"), "secondValue"), // Boolean true
        Arguments.of("Assign Boolean true", List.of(true), true), // Boolean false
        Arguments.of("Assign Boolean false", List.of(false), false), // Custom Dummy instance
        Arguments.of("Assign a Dummy instance", List.of(dummy1), dummy1), // int array
        Arguments.of("Assign an int[] array", List.of(intArray), intArray), // List<String>
        Arguments.of("Assign a List<String>", List.of(stringList), stringList), // Two Dummy instances, second should win
        Arguments.of("Overwrite with a second Dummy instance", List.of(dummy1, dummy2), dummy2), // Subclass instance
        Arguments.of("Assign a SubDummy (subclass of Dummy)", List.of(subDummy), subDummy));
    }

    @Test
    @DisplayName("nestedComplexProperty is null before any setter call")
    void nestedComplexPropertyIsInitiallyNull() {
        assertNull(underTest.getNestedComplexProperty(), "nestedComplexProperty should be null before setNestedComplexProperty is invoked");
    }

    @Test
    @DisplayName("setNestedComplexProperty stores the provided object")
    void setNestedComplexPropertyStoresValue() {
        // Arrange
        Object expected = new Object();
        // Act
        underTest.setNestedComplexProperty(expected);
        // Assert
        Object actual = underTest.getNestedComplexProperty();
        assertSame(expected, actual, "setNestedComplexProperty should store the exact object instance provided");
    }

    @Test
    @DisplayName("setNestedComplexProperty can replace a previously set value")
    void setNestedComplexPropertyReplacesPreviousValue() {
        // Arrange
        Object first = new Object();
        Object second = new Object();
        underTest.setNestedComplexProperty(first);
        assertSame(first, underTest.getNestedComplexProperty(), "First value should be stored correctly");
        // Act
        underTest.setNestedComplexProperty(second);
        // Assert
        assertSame(second, underTest.getNestedComplexProperty(), "Second call should replace the previously stored value");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideSetNestedComplexPropertyCases")
    @DisplayName("setNestedComplexProperty handles various input types")
    void setNestedComplexPropertyHandlesVariousTypes(String description, List<Object> inputs, Object expected) {
        // Apply each input sequentially
        for (Object input : inputs) {
            underTest.setNestedComplexProperty(input);
        }
        Object actual = underTest.getNestedComplexProperty();
        // Assertions depend on the type of the expected value
        if (expected == null) {
            assertNull(actual, description);
        } else if (expected instanceof int[]) {
            assertTrue(actual instanceof int[], description);
            assertArrayEquals((int[]) expected, (int[]) actual, description);
        } else if (expected instanceof List) {
            assertTrue(actual instanceof List, description);
            assertEquals(expected, actual, description);
        } else if (expected instanceof Dummy) {
            // Dummy does not override equals, so we verify reference identity
            assertSame(expected, actual, description);
        } else if (expected instanceof StringBuilder) {
            // For completeness – this case is handled separately in a dedicated test
            assertSame(expected, actual, description);
        } else {
            // For immutable wrapper types (String, Integer, Boolean, etc.) value equality is sufficient
            assertEquals(expected, actual, description);
        }
    }

    @Test
    @DisplayName("Mutable object (StringBuilder) reflects external modifications after assignment")
    void mutableObjectReferenceIsPreserved() {
        // Arrange – create a mutable StringBuilder and set it
        StringBuilder builder = new StringBuilder("initial");
        underTest.setNestedComplexProperty(builder);
        // Act – mutate the original builder after it has been stored
        builder.append("modified");
        // Assert – the getter should return the same instance, therefore the change is visible
        Object retrieved = underTest.getNestedComplexProperty();
        assertSame(builder, retrieved, "Getter should return the exact same StringBuilder instance");
        assertEquals("initialmodified", ((StringBuilder) retrieved).toString(), "Mutations performed on the original object must be visible via the getter");
    }
}
