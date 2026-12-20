package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AppenderRefModel_makeNewInstance_Test {

    private AppenderRefModel original;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        original = new AppenderRefModel();
        // Give the original a non‑null ref to ensure the new instance does not inherit it
        original.setRef("someRef");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up references
        original = null;
    }

    @Test
    void makeNewInstance_returnsFreshAppenderRefModel() {
        // when
        AppenderRefModel newInstance = original.makeNewInstance();
        // then
        assertNotNull(newInstance, "makeNewInstance should not return null");
        assertNotSame(original, newInstance, "makeNewInstance should return a new object, not the original");
        assertInstanceOf(AppenderRefModel.class, newInstance, "Returned object must be of type AppenderRefModel");
        assertNull(newInstance.getRef(), "New instance should have default ref value (null)");
    }

    /**
     * Verify that changes to the original after the call do not affect
     * the previously created instance.
     */
    @Test
    void newInstance_isIndependentFromOriginalAfterModification() {
        // given
        AppenderRefModel newInstance = original.makeNewInstance();
        // when: modify original's ref
        original.setRef("myAppender");
        // then: the new instance must still have a null ref
        assertNull(newInstance.getRef(), "New instance's ref must remain null even after original is modified");
    }

    /**
     * The original and the newly created instance must not be equal
     * because their internal state (ref) differs.
     */
    @Test
    void original_andNewInstance_areNotEqual() {
        AppenderRefModel newInstance = original.makeNewInstance();
        assertNotEquals(original, newInstance, "Objects with different ref values should not be equal");
    }

    /**
     * Objects with different state should have different hash codes.
     */
    @Test
    void original_andNewInstance_haveDifferentHashCodes() {
        AppenderRefModel newInstance = original.makeNewInstance();
        assertNotEquals(original.hashCode(), newInstance.hashCode(), "Hash codes should differ for objects with different ref values");
    }

    /**
     * Repeated calls must each produce a distinct object.
     */
    @Test
    void multipleCalls_returnDistinctObjects() {
        AppenderRefModel first = original.makeNewInstance();
        AppenderRefModel second = original.makeNewInstance();
        AppenderRefModel third = original.makeNewInstance();
        assertAll(() -> assertNotSame(first, second, "First and second instances must be different"), () -> assertNotSame(first, third, "First and third instances must be different"), () -> assertNotSame(second, third, "Second and third instances must be different"));
    }

    /**
     * Parameterized version of the distinct‑object test to demonstrate
     * usage of @ParameterizedTest. The same assertion is executed for
     * several invocation counts.
     */
    @ParameterizedTest
    @ValueSource(ints = { 2, 3, 5 })
    void makeNewInstance_multipleCalls_eachIsDistinct(int count) {
        AppenderRefModel[] instances = new AppenderRefModel[count];
        for (int i = 0; i < count; i++) {
            instances[i] = original.makeNewInstance();
        }
        // Verify that no two instances are the same reference
        for (int i = 0; i < count; i++) {
            for (int j = i + 1; j < count; j++) {
                assertNotSame(instances[i], instances[j], String.format("Instance %d and %d should be distinct", i, j));
            }
        }
    }
}