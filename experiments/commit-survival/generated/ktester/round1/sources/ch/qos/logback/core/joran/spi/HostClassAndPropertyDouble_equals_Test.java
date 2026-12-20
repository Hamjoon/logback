package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class HostClassAndPropertyDouble_equals_Test {

    private HostClassAndPropertyDouble baseInstance;

    private HostClassAndPropertyDouble sameInstance;

    private HostClassAndPropertyDouble differentHostClass;

    private HostClassAndPropertyDouble differentPropertyName;

    private HostClassAndPropertyDouble bothNullFields;

    private HostClassAndPropertyDouble bothNullFieldsCopy;

    @BeforeEach
    void setupBeforeEach() {
        // Base instance with non‑null fields
        baseInstance = new HostClassAndPropertyDouble(String.class, "property");
        // same reference
        sameInstance = baseInstance;
        // Different host class but same property name
        differentHostClass = new HostClassAndPropertyDouble(Integer.class, "property");
        // Same host class but different property name
        differentPropertyName = new HostClassAndPropertyDouble(String.class, "otherProperty");
        // Both fields null
        bothNullFields = new HostClassAndPropertyDouble(null, null);
        bothNullFieldsCopy = new HostClassAndPropertyDouble(null, null);
    }

    /**
     * Provides the arguments for {@link #equals_variousScenarios(String, Object, boolean)}.
     *
     * <p>Each {@code Arguments} entry corresponds to a test case described in the
     * supplied JSON.  The objects are constructed on‑the‑fly to keep the provider
     * self‑contained.</p>
     *
     * @return a stream of arguments for the parameterized test
     */
    Stream<Arguments> equalsProvider() {
        return Stream.of(// identity check – same reference
        Arguments.of("same reference (identity)", sameInstance, true), // null argument
        Arguments.of("null argument", null, false), // different runtime class
        Arguments.of("different runtime class (String)", "some string", false), // current hostClass null, other non‑null
        Arguments.of("current hostClass null, other non‑null", new HostClassAndPropertyDouble(null, "prop"), false), // current hostClass non‑null, other null
        Arguments.of("current hostClass non‑null, other null", new HostClassAndPropertyDouble(String.class, "prop"), false), // both hostClass non‑null but different classes
        Arguments.of("different hostClass values (String vs Integer)", new HostClassAndPropertyDouble(Integer.class, "prop"), false), // same hostClass, other propertyName null
        Arguments.of("other propertyName null while this is non‑null", new HostClassAndPropertyDouble(String.class, null), false), // this propertyName null, other non‑null
        Arguments.of("this propertyName null while other is non‑null", new HostClassAndPropertyDouble(null, "prop"), false), // both hostClass equal, propertyName differs
        Arguments.of("different propertyName values", new HostClassAndPropertyDouble(String.class, "different"), false), // both fields null – should be equal
        Arguments.of("both fields null", new HostClassAndPropertyDouble(null, null), true), // identical non‑null fields – should be equal
        Arguments.of("identical non‑null fields", new HostClassAndPropertyDouble(String.class, "prop"), true));
    }

    @Test
    void equals_sameReference_returnsTrue() {
        assertTrue(baseInstance.equals(sameInstance));
    }

    @Test
    void equals_nullObject_returnsFalse() {
        assertFalse(baseInstance.equals(null));
    }

    @Test
    void equals_differentClass_returnsFalse() {
        assertFalse(baseInstance.equals("some string"));
    }

    @Test
    void equals_allFieldsEqual_returnsTrue() {
        HostClassAndPropertyDouble copy = new HostClassAndPropertyDouble(String.class, "property");
        assertTrue(baseInstance.equals(copy));
        // also test symmetry
        assertTrue(copy.equals(baseInstance));
    }

    @Test
    void equals_differentHostClass_returnsFalse() {
        assertFalse(baseInstance.equals(differentHostClass));
    }

    @Test
    void equals_differentPropertyName_returnsFalse() {
        assertFalse(baseInstance.equals(differentPropertyName));
    }

    @Test
    void equals_bothFieldsNull_returnsTrue() {
        assertTrue(bothNullFields.equals(bothNullFieldsCopy));
        // symmetry check
        assertTrue(bothNullFieldsCopy.equals(bothNullFields));
    }

    @Test
    void equals_oneHostClassNull_otherNotNull_returnsFalse() {
        HostClassAndPropertyDouble withNullHost = new HostClassAndPropertyDouble(null, "property");
        assertFalse(withNullHost.equals(baseInstance));
        assertFalse(baseInstance.equals(withNullHost));
    }

    @Test
    void equals_onePropertyNameNull_otherNotNull_returnsFalse() {
        HostClassAndPropertyDouble withNullProp = new HostClassAndPropertyDouble(String.class, null);
        assertFalse(withNullProp.equals(baseInstance));
        assertFalse(baseInstance.equals(withNullProp));
    }

    /**
     * Parameterized test that covers all JSON‑defined scenarios for the
     * {@code equals(Object)} method.
     *
     * @param description human‑readable description of the scenario
     * @param other       the object to compare with {@code baseInstance}
     * @param expected    the expected result of {@code baseInstance.equals(other)}
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("equalsProvider")
    void equals_variousScenarios(String description, Object other, boolean expected) {
        // Act
        boolean actual = baseInstance.equals(other);
        // Assert
        assertEquals(expected, actual, () -> "Failed scenario: " + description);
    }

    /**
     * Additional explicit tests for symmetry and hash‑code contract.
     */
    @Test
    void equals_symmetry_and_hashCode_consistency() {
        // Symmetry when both objects are equal
        HostClassAndPropertyDouble copy = new HostClassAndPropertyDouble(String.class, "prop");
        assertTrue(baseInstance.equals(copy));
        assertTrue(copy.equals(baseInstance));
        // Hash codes must be equal for equal objects (as per Object contract)
        assertEquals(baseInstance.hashCode(), copy.hashCode());
        // Symmetry when both fields are null
        assertTrue(bothNullFields.equals(bothNullFieldsCopy));
        assertTrue(bothNullFieldsCopy.equals(bothNullFields));
        assertEquals(bothNullFields.hashCode(), bothNullFieldsCopy.hashCode());
    }
}