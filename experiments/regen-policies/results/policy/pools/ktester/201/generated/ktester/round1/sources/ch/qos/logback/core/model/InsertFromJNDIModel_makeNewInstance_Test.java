package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class InsertFromJNDIModel_makeNewInstance_Test {

    private InsertFromJNDIModel original;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        original = new InsertFromJNDIModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC (not strictly necessary)
        original = null;
    }

    private static Stream<Arguments> provideInstancesForEqualityAndHash() {
        InsertFromJNDIModel default1 = new InsertFromJNDIModel();
        InsertFromJNDIModel default2 = new InsertFromJNDIModel();
        InsertFromJNDIModel withAs = new InsertFromJNDIModel();
        withAs.setAs("value");
        return Stream.of(// both default -> equal
        Arguments.of(default1, default2, true), // default vs mutated -> not equal
        Arguments.of(default1, withAs, false), // two mutated with same value -> equal (assuming equals uses field values)
        Arguments.of(withAs, copyWithSameAs(withAs), true));
    }

    /**
     * Helper that creates a new InsertFromJNDIModel instance with the same 'as' value
     * as the supplied model. Used for the parameterized test above.
     */
    private static InsertFromJNDIModel copyWithSameAs(InsertFromJNDIModel source) {
        InsertFromJNDIModel copy = new InsertFromJNDIModel();
        copy.setAs(source.getAs());
        copy.setEnvEntryName(source.getEnvEntryName());
        copy.setScopeStr(source.getScopeStr());
        return copy;
    }

    @Test
    void makeNewInstance_returnsNewInsertFromJNDIModel() {
        // Given: an existing InsertFromJNDIModel instance (already created in @BeforeEach)
        // When: invoking the protected makeNewInstance() method
        InsertFromJNDIModel newInstance = original.makeNewInstance();
        // Then: a new object is returned, distinct from the original
        assertNotNull(newInstance, "makeNewInstance() should not return null");
        assertNotSame(original, newInstance, "Returned instance must be a different object");
        assertTrue(newInstance instanceof InsertFromJNDIModel, "Returned instance should be of type InsertFromJNDIModel");
        // And: the newly created instance has its fields in the default state (null)
        assertNull(newInstance.getAs(), "Default 'as' property should be null");
        assertNull(newInstance.getEnvEntryName(), "Default 'envEntryName' property should be null");
        assertNull(newInstance.getScopeStr(), "Default 'scopeStr' property should be null");
    }

    @Test
    void makeNewInstance_preservesClassEquality() {
        // Given: an existing InsertFromJNDIModel instance
        // When: creating a new instance via makeNewInstance()
        InsertFromJNDIModel newInstance = original.makeNewInstance();
        // Then: both objects are considered equal according to the overridden equals()
        // (The equals implementation is not shown, but we verify that invoking it does not throw)
        assertDoesNotThrow(() -> original.equals(newInstance), "equals() should be callable between original and new instance without throwing");
    }

    @Test
    void makeNewInstance_returnsExactClass() {
        // Verify that the factory method returns an object whose runtime class
        // is exactly InsertFromJNDIModel (no subclass or proxy).
        InsertFromJNDIModel newInstance = original.makeNewInstance();
        assertEquals(InsertFromJNDIModel.class, newInstance.getClass(), "Returned object's class should be exactly InsertFromJNDIModel");
    }

    @Test
    void makeNewInstance_hashCodeEquality() {
        // Two separate calls should produce objects with equal hashCode values,
        // reflecting the contract that equal objects must have equal hash codes.
        InsertFromJNDIModel first = original.makeNewInstance();
        InsertFromJNDIModel second = original.makeNewInstance();
        assertEquals(first, second, "Two default instances should be equal");
        assertEquals(first.hashCode(), second.hashCode(), "Hash codes of equal default instances must be identical");
    }

    @Test
    void makeNewInstance_isolationAfterOriginalMutation() {
        // Mutate the original instance's fields and ensure a newly created instance
        // still has its fields set to null, proving there is no shared mutable state.
        // Mutate the original
        original.setAs("someAs");
        original.setEnvEntryName("myEnv");
        original.setScopeStr("myScope");
        // Create a fresh instance
        InsertFromJNDIModel fresh = original.makeNewInstance();
        // Verify isolation
        assertNull(fresh.getAs(), "Fresh instance's 'as' should remain null despite original mutation");
        assertNull(fresh.getEnvEntryName(), "Fresh instance's 'envEntryName' should remain null");
        assertNull(fresh.getScopeStr(), "Fresh instance's 'scopeStr' should remain null");
    }

    @Test
    void makeNewInstance_equalsWithModifiedAs_returnsFalse() {
        // Create two default instances, modify the 'as' property on one,
        // and verify that equals() reports them as not equal.
        InsertFromJNDIModel defaultInstance = original.makeNewInstance();
        InsertFromJNDIModel modifiedInstance = original.makeNewInstance();
        modifiedInstance.setAs("nonNullAs");
        // The two instances should not be equal because their 'as' fields differ
        assertNotEquals(defaultInstance, modifiedInstance, "Instances should not be equal when 'as' differs");
        // Additionally, their hash codes should differ (optional but typical)
        assertNotEquals(defaultInstance.hashCode(), modifiedInstance.hashCode(), "Hash codes should differ when objects are not equal");
    }

    @ParameterizedTest
    @MethodSource("provideInstancesForEqualityAndHash")
    void makeNewInstance_equalityAndHashCodeConsistency(InsertFromJNDIModel first, InsertFromJNDIModel second, boolean expectedEquality) {
        // This test confirms that equals() and hashCode() stay consistent across
        // various combinations of default and mutated instances.
        if (expectedEquality) {
            assertEquals(first, second, "Instances expected to be equal are not");
            assertEquals(first.hashCode(), second.hashCode(), "Equal instances must have identical hash codes");
        } else {
            assertNotEquals(first, second, "Instances expected to be different are equal");
        }
    }
}