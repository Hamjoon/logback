package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class NamedComponentModel_equals_Test {

    private NamedComponentModel modelA;

    private NamedComponentModel modelB;

    @BeforeEach
    void setupBeforeEach() {
        modelA = new NamedComponentModel();
        modelB = new NamedComponentModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC – not strictly necessary but keeps the
        // template symmetrical.
        modelA = null;
        modelB = null;
    }

    /**
     * Supplies the different name‑related scenarios required by the JSON
     * specification and the original test class.
     *
     * <ul>
     *   <li>Both names equal → {@code true}</li>
     *   <li>Names differ → {@code false}</li>
     *   <li>Other object is a subclass → {@code false}</li>
     *   <li>Other object is a plain {@code Object} → {@code false}</li>
     * </ul>
     */
    private static Stream<Arguments> provideNameBasedEqualityScenarios() {
        // Helper instances
        NamedComponentModel a = new NamedComponentModel();
        NamedComponentModel b = new NamedComponentModel();
        // 1. Same name, same class
        a.setName("component-1");
        b.setName("component-1");
        Arguments sameName = Arguments.of("Both NamedComponentModel instances have identical names", a, b, true);
        // 2. Different name, same class
        NamedComponentModel c = new NamedComponentModel();
        NamedComponentModel d = new NamedComponentModel();
        c.setName("first");
        d.setName("second");
        Arguments diffName = Arguments.of("Instances have different names", c, d, false);
        // 3. Subclass instance (getClass() differs)
        NamedComponentModel base = new NamedComponentModel();
        base.setName("subclass-test");
        NamedComponentModel subclassInstance = new NamedComponentModel() {
        };
        subclassInstance.setName("subclass-test");
        Arguments subclass = Arguments.of("Other object is a subclass of NamedComponentModel", base, subclassInstance, false);
        // 4. Completely unrelated object (fails super.equals)
        NamedComponentModel e = new NamedComponentModel();
        e.setName("irrelevant");
        Object unrelated = new Object();
        Arguments unrelatedObj = Arguments.of("Other object is of a different runtime class (Object)", e, unrelated, false);
        return Stream.of(sameName, diffName, subclass, unrelatedObj);
    }

    @Test
    @DisplayName("equals should be true for the same instance (reflexivity)")
    void testEqualsSameInstance() {
        assertTrue(modelA.equals(modelA), "An object must be equal to itself (reflexivity)");
    }

    @Test
    @DisplayName("equals should be true when names are equal and super.equals is true")
    void testEqualsSameName() {
        String commonName = "component-1";
        modelA.setName(commonName);
        modelB.setName(commonName);
        // Assuming ComponentModel's equals does not reject these two fresh instances,
        // the result should be true because the names match.
        assertTrue(modelA.equals(modelB), "Objects with the same name and compatible super state should be equal");
        // Symmetry check
        assertTrue(modelB.equals(modelA), "Equality must be symmetric");
    }

    @Test
    @DisplayName("equals should be false when names differ")
    void testEqualsDifferentName() {
        modelA.setName("first");
        modelB.setName("second");
        assertFalse(modelA.equals(modelB), "Objects with different names must not be equal");
    }

    @Test
    @DisplayName("equals should be false when compared with null")
    void testEqualsNull() {
        assertFalse(modelA.equals(null), "Object must not be equal to null");
    }

    @Test
    @DisplayName("equals should be false when other object has a different runtime class")
    void testEqualsDifferentClass() {
        // completely unrelated class
        Object other = new Object();
        assertFalse(modelA.equals(other), "Objects of different classes must not be equal");
    }

    @Test
    @DisplayName("equals should be false when other object is a subclass of NamedComponentModel")
    void testEqualsSubclass() {
        // Create an anonymous subclass that does not add any state.
        NamedComponentModel subclassInstance = new NamedComponentModel() {
        };
        subclassInstance.setName(modelA.getName());
        // The getClass() check in equals must cause inequality.
        assertFalse(modelA.equals(subclassInstance), "Objects of a subclass must not be equal because getClass() differs");
    }

    /* --------------------------------------------------------------
     *  2. Equality / inequality based on the {@code name} property
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideNameBasedEqualityScenarios")
    @DisplayName("equals should behave correctly for various name configurations")
    void testEqualsNameBased(String description, NamedComponentModel left, Object right, boolean expected) {
        assertEquals(expected, left.equals(right), description);
        // When equality is expected, also verify symmetry.
        if (expected && right instanceof NamedComponentModel) {
            assertEquals(true, ((NamedComponentModel) right).equals(left), "Symmetry check failed for: " + description);
        }
    }

    /* --------------------------------------------------------------
     *  4. Defensive test for superclass behavior with a non‑ComponentModel
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("equals should be false when super.equals rejects a non‑ComponentModel")
    void testEqualsNonComponentModel() {
        // The superclass (ComponentModel) is expected to return false for an
        // object that does not extend ComponentModel. Using a String satisfies
        // this condition.
        assertFalse(modelA.equals("just a string"), "equals must return false when the argument is not a ComponentModel");
    }
}