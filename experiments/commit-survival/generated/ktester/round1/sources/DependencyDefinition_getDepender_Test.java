package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class DependencyDefinition_getDepender_Test {

    @Mock
    Model // mock for the Model dependency
    mockModel;

    // system under test
    DependencyDefinition dependencyDefinition;

    @BeforeEach
    void setupBeforeEach() {
        // Create a DependencyDefinition instance using the mocked Model.
        // The dependee string can be any arbitrary value; it is not relevant for getDepender().
        dependencyDefinition = new DependencyDefinition(mockModel, "someDependee");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC and avoid accidental reuse.
        dependencyDefinition = null;
    }

    /**
     * Supplies arguments for {@link #getDepender_reassignmentScenarios}.
     */
    private static Stream<Arguments> reassignmentScenarios() {
        // Distinct mock instances for clarity
        Model modelA = mock(Model.class);
        Model modelB = mock(Model.class);
        return Stream.of(Arguments.of("After a non‑null Model has been assigned, setting the field to null should return null.", // initialDepender
        modelA, // newDepender
        null, // expectedResult
        null), Arguments.of("Reassigning from Model A to a different Model B should return Model B.", modelA, modelB, modelB), Arguments.of("Re‑assigning the same Model instance should keep the reference unchanged.", modelA, modelA, modelA));
    }

    @Test
    void getDepender_returnsModelProvidedInConstructor() {
        // Given: a DependencyDefinition created in @BeforeEach with mockModel
        // When: we call getDepender()
        Model result = dependencyDefinition.getDepender();
        // Then: the returned Model should be the same instance that was passed to the constructor
        assertSame(mockModel, result, "getDepender() should return the exact Model instance supplied to the constructor");
    }

    @Test
    void getDepender_returnsNullWhenConstructedWithNullModel() {
        // Given: a DependencyDefinition constructed with a null Model
        DependencyDefinition ddWithNull = new DependencyDefinition(null, "anyDependee");
        // When: we call getDepender()
        Model result = ddWithNull.getDepender();
        // Then: the result should be null
        assertNull(result, "getDepender() should return null when the DependencyDefinition was constructed with a null Model");
    }

    /**
     * Scenario: a newly created instance (constructor receives null) has never had its
     * {@code depender} field assigned – the getter must return {@code null}.
     */
    @Test
    void getDepender_returnsNullWhenFieldNeverAssigned() throws Exception {
        // Construct with null (field is initially null)
        DependencyDefinition dd = new DependencyDefinition(null, "unused");
        // No explicit assignment – we verify the getter returns null
        assertNull(dd.getDepender(), "When the depender field has never been assigned, getDepender() must return null");
    }

    /**
     * Scenario: after construction with a null {@code depender}, we assign a non‑null Model
     * directly to the package‑private field. The getter should now return that exact instance.
     */
    @Test
    void getDepender_returnsAssignedModelAfterDirectFieldWrite() throws Exception {
        // Start with a null depender
        DependencyDefinition dd = new DependencyDefinition(null, "unused");
        // Assign the mock model via reflection (demonstrates handling of a private field)
        Field field = DependencyDefinition.class.getDeclaredField("depender");
        field.setAccessible(true);
        field.set(dd, mockModel);
        // Verify that the getter now returns the assigned mock
        assertSame(mockModel, dd.getDepender(), "After assigning a non‑null Model to the depender field, getDepender() must return that instance");
    }

    /**
     * Parameterised tests for reassignment scenarios:
     * <ul>
     *   <li>initial non‑null → null</li>
     *   <li>initial non‑null → different non‑null</li>
     *   <li>initial non‑null → same instance</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("reassignmentScenarios")
    void getDepender_reassignmentScenarios(String description, Model initialDepender, Model newDepender, Model expectedResult) throws Exception {
        // Initialise with the first model (may be null)
        DependencyDefinition dd = new DependencyDefinition(initialDepender, "unused");
        // Reassign the field to the new value via direct access (same package)
        // package‑private field – direct access is legal
        dd.depender = newDepender;
        // Verify that the getter reflects the latest assignment
        assertSame(expectedResult, dd.getDepender(), () -> "Reassignment test failed: " + description);
    }
}
