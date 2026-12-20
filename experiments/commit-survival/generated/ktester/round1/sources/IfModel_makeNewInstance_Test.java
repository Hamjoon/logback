package ch.qos.logback.core.model.conditional;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.model.Model;

@ExtendWith(MockitoExtension.class)
class IfModel_makeNewInstance_Test {

    private IfModel original;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh IfModel for each test.
        original = new IfModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        original = null;
    }

    @Test
    void makeNewInstance_returnsDistinctDefaultIfModel() {
        // when
        IfModel newInstance = original.makeNewInstance();
        // then
        assertNotNull(newInstance, "makeNewInstance() should not return null");
        assertNotSame(original, newInstance, "The new instance must be a different object");
        assertTrue(newInstance instanceof IfModel, "The returned object must be an IfModel");
        // Verify default state – the class does not initialise these fields,
        // so they should be null.
        assertNull(newInstance.getCondition(), "Condition should be null on a freshly created IfModel");
        assertNull(newInstance.getBranchState(), "BranchState should be null on a freshly created IfModel");
    }

    /**
     * Verify that {@code makeNewInstance()} returns a non‑null object.
     */
    @Test
    void makeNewInstance_returnsNonNull() {
        // when
        IfModel newInstance = original.makeNewInstance();
        // then
        assertNotNull(newInstance, "makeNewInstance() should not return null");
    }

    /**
     * Verify that the newly created instance is a different reference from the source.
     */
    @Test
    void makeNewInstance_returnsDifferentReference() {
        // when
        IfModel newInstance = original.makeNewInstance();
        // then
        assertNotSame(original, newInstance, "The new instance must be a different object reference");
    }

    /**
     * Verify that the returned object is an {@link IfModel} (and therefore also a {@link Model}).
     */
    @Test
    void makeNewInstance_returnsCorrectType() {
        // when
        IfModel newInstance = original.makeNewInstance();
        // then
        assertTrue(newInstance instanceof IfModel, "The returned object must be an instance of IfModel");
        assertTrue(newInstance instanceof Model, "Because IfModel extends Model, the returned object must also be a Model");
    }

    /**
     * Verify that the {@code condition} field is {@code null} on a freshly created instance.
     */
    @Test
    void makeNewInstance_conditionIsNullByDefault() {
        // when
        IfModel newInstance = original.makeNewInstance();
        // then
        assertNull(newInstance.getCondition(), "Condition should be null on a freshly created IfModel");
    }

    /**
     * Verify that the {@code branchState} field is {@code null} on a freshly created instance.
     */
    @Test
    void makeNewInstance_branchStateIsNullByDefault() {
        // when
        IfModel newInstance = original.makeNewInstance();
        // then
        assertNull(newInstance.getBranchState(), "BranchState should be null on a freshly created IfModel");
    }

    /**
     * A convenience test that aggregates all expectations in a single execution.
     * This mirrors the original single‑test implementation while still keeping
     * the individual tests above for fine‑grained reporting.
     */
    @Test
    void makeNewInstance_aggregatedVerification() {
        // when
        IfModel newInstance = original.makeNewInstance();
        // then – aggregate all assertions
        assertAll("Aggregated makeNewInstance checks", () -> assertNotNull(newInstance, "Instance should not be null"), () -> assertNotSame(original, newInstance, "Instance must be a different reference"), () -> assertTrue(newInstance instanceof IfModel, "Instance must be an IfModel"), () -> assertTrue(newInstance instanceof Model, "Instance must also be a Model"), () -> assertNull(newInstance.getCondition(), "Condition should be null"), () -> assertNull(newInstance.getBranchState(), "BranchState should be null"));
    }
}