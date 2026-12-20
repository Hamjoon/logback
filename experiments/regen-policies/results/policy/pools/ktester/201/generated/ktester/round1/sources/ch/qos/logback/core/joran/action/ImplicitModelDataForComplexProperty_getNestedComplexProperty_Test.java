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
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ImplicitModelDataForComplexProperty_getNestedComplexProperty_Test {

    /**
     * Mocked dependency required by the constructor of the class under test.
     */
    @Mock
    PropertySetter parentBeanMock;

    /**
     * Mocked aggregation type – its concrete value is irrelevant for the getter test.
     */
    @Mock
    AggregationType aggregationTypeMock;

    /**
     * Instance of the class under test.
     */
    ImplicitModelDataForComplexProperty imd;

    /**
     * Simple holder for a single parameterized test case.
     */
    private static class TestCase {

        final String description;

        final Consumer<ImplicitModelDataForComplexProperty> setup;

        final Object expected;

        TestCase(String description, Consumer<ImplicitModelDataForComplexProperty> setup, Object expected) {
            this.description = description;
            this.setup = setup;
            this.expected = expected;
        }

        @Override
        public String toString() {
            // JUnit uses this for the display name of the parameterized test.
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The constructor needs a property name; any non‑null string is acceptable.
        String propertyName = "dummyProperty";
        imd = new ImplicitModelDataForComplexProperty(parentBeanMock, aggregationTypeMock, propertyName);
    }

    /**
     * Supplies all test cases for {@link #getNestedComplexProperty_variousScenarios(TestCase)}.
     *
     * @return a stream of {@link Arguments} each wrapping a {@link TestCase}
     */
    static Stream<Arguments> nestedComplexPropertyCases() {
        // 1. Default – no setter call, expect null.
        TestCase defaultCase = new TestCase("Getter returns null when no nested complex property has been set", imd -> {
            /* no setter invocation */
        }, null);
        // 2. Simple String value.
        TestCase stringCase = new TestCase("Getter returns the exact String instance that was set via the setter", imd -> imd.setNestedComplexProperty("simpleString"), "simpleString");
        // 3. Mutable collection (ArrayList) – we keep a reference to compare identity.
        List<String> arrayList = new ArrayList<>();
        TestCase listCase = new TestCase("Getter returns the same ArrayList instance that was stored", imd -> imd.setNestedComplexProperty(arrayList), arrayList);
        // 4. Explicit null after a previous non‑null value.
        TestCase nullOverrideCase = new TestCase("Getter returns null after setNestedComplexProperty(null) overrides a previous value", imd -> {
            imd.setNestedComplexProperty("tempValue");
            imd.setNestedComplexProperty(null);
        }, null);
        return Stream.of(Arguments.of(defaultCase), Arguments.of(stringCase), Arguments.of(listCase), Arguments.of(nullOverrideCase));
    }

    @Test
    @DisplayName("Getter returns null when no nested complex property has been set")
    void getNestedComplexProperty_returnsNullByDefault() {
        // When the object is freshly created, the nested property should be null.
        assertNull(imd.getNestedComplexProperty(), "Expected nestedComplexProperty to be null before any setter call");
    }

    @Test
    @DisplayName("Getter returns the object that was set via the public setter")
    void getNestedComplexProperty_returnsValueSetBySetter() {
        // Arrange: create a distinct object to be stored.
        Object expected = new Object();
        // Act: set the nested complex property using the public setter.
        imd.setNestedComplexProperty(expected);
        // Assert: the getter must return the exact same instance.
        Object actual = imd.getNestedComplexProperty();
        assertSame(expected, actual, "Getter should return the same instance that was supplied to the setter");
    }

    /**
     * Parameterized test that executes every scenario described in the JSON test cases.
     *
     * @param tc a container object holding the description, the setup actions and the expected result
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("nestedComplexPropertyCases")
    void getNestedComplexProperty_variousScenarios(TestCase tc) {
        // Apply the scenario‑specific setup (e.g., invoke the setter with a particular value).
        tc.setup.accept(imd);
        // Retrieve the value via the getter under test.
        Object actual = imd.getNestedComplexProperty();
        // Verify the result – use {@code assertSame} for non‑null values to ensure identity,
        // and {@code assertNull} when the expected value is {@code null}.
        if (tc.expected == null) {
            assertNull(actual, tc.description);
        } else {
            assertSame(tc.expected, actual, tc.description);
        }
    }
}
