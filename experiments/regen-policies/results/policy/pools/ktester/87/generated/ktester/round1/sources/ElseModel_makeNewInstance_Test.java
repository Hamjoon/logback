package ch.qos.logback.core.model.conditional;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ElseModel_makeNewInstance_Test {

    private ElseModel elseModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        elseModel = new ElseModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        elseModel = null;
    }

    @Test
    void makeNewInstance_returnsNewElseModelInstance() {
        // given – elseModel is already instantiated in @BeforeEach
        // when
        ElseModel newInstance = elseModel.makeNewInstance();
        // then
        assertNotNull(newInstance, "The created instance should not be null");
        assertNotSame(elseModel, newInstance, "makeNewInstance should return a new object, not the same instance");
        assertEquals(ElseModel.class, newInstance.getClass(), "The returned object should be of type ElseModel");
    }

    /**
     * Group: makeNewInstance_ReturnsNonNullInstance
     * Verifies that the method never returns {@code null}.
     */
    @Test
    @DisplayName("makeNewInstance() should return a non‑null ElseModel instance")
    void makeNewInstance_ReturnsNonNullInstance() {
        // when
        ElseModel newInstance = elseModel.makeNewInstance();
        // then
        assertNotNull(newInstance, "The created instance should not be null");
    }

    /**
     * Group: makeNewInstance_ReturnsInstanceOfElseModel
     * Checks that the runtime type of the returned object is {@link ElseModel}.
     */
    @Test
    @DisplayName("makeNewInstance() should return an object of type ElseModel")
    void makeNewInstance_ReturnsInstanceOfElseModel() {
        // when
        ElseModel newInstance = elseModel.makeNewInstance();
        // then
        assertEquals(ElseModel.class, newInstance.getClass(), "The returned object should be of type ElseModel");
    }

    /**
     * Group: makeNewInstance_ReturnsDistinctInstance
     * Ensures that a new object is created for each call (different reference).
     */
    @Test
    @DisplayName("makeNewInstance() should return a distinct instance from the caller")
    void makeNewInstance_ReturnsDistinctInstance() {
        // when
        ElseModel newInstance = elseModel.makeNewInstance();
        // then
        assertNotSame(elseModel, newInstance, "makeNewInstance should return a new object, not the same instance");
    }

    /**
     * Group: makeNewInstance_MultipleCallsProduceIndependentObjects
     * Calls the method twice and checks that both results are different objects.
     */
    @Test
    @DisplayName("Two successive makeNewInstance() calls should produce independent objects")
    void makeNewInstance_MultipleCallsProduceIndependentObjects() {
        // when
        ElseModel firstInstance = elseModel.makeNewInstance();
        ElseModel secondInstance = elseModel.makeNewInstance();
        // then
        assertNotNull(firstInstance, "First instance should not be null");
        assertNotNull(secondInstance, "Second instance should not be null");
        assertNotSame(firstInstance, secondInstance, "Each call to makeNewInstance should produce a distinct object");
    }
}