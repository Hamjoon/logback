package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class EventEvaluatorModel_makeNewInstance_Test {

    private TestableEventEvaluatorModel modelUnderTest;

    /**
     * Simple subclass that makes the protected method public for the test.
     */
    private static class TestableEventEvaluatorModel extends EventEvaluatorModel {

        @Override
        public EventEvaluatorModel makeNewInstance() {
            // Call the original protected implementation
            return super.makeNewInstance();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        modelUnderTest = new TestableEventEvaluatorModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC; not strictly necessary.
        modelUnderTest = null;
    }

    @Test
    void makeNewInstance_returnsNonNullInstanceOfSameType() {
        // given – modelUnderTest is already instantiated in @BeforeEach
        // when
        EventEvaluatorModel newInstance = modelUnderTest.makeNewInstance();
        // then
        assertNotNull(newInstance, "makeNewInstance should not return null");
        assertInstanceOf(EventEvaluatorModel.class, newInstance, "Returned object should be an instance of EventEvaluatorModel");
        // The new instance must be a different object than the original one.
        assertNotSame(modelUnderTest, newInstance, "makeNewInstance should create a distinct object");
    }

    /**
     * The method must return an object whose concrete class is exactly {@link EventEvaluatorModel},
     * not the test subclass. This ensures the factory method does not accidentally return
     * a subclass instance.
     */
    @Test
    void makeNewInstance_returnsExactEventEvaluatorModelClass() {
        // when
        EventEvaluatorModel newInstance = modelUnderTest.makeNewInstance();
        // then
        assertEquals(EventEvaluatorModel.class, newInstance.getClass(), "makeNewInstance should return an object of exact type EventEvaluatorModel");
    }

    /**
     * Repeatedly invoke {@code makeNewInstance()} and verify that each call yields a distinct object.
     * This guards against accidental caching or singleton behaviour.
     */
    @RepeatedTest(3)
    void makeNewInstance_multipleCalls_returnDistinctInstances(RepetitionInfo repetitionInfo) {
        // when
        EventEvaluatorModel first = modelUnderTest.makeNewInstance();
        EventEvaluatorModel second = modelUnderTest.makeNewInstance();
        // then
        assertNotSame(first, second, "Each call to makeNewInstance must produce a new distinct instance (repetition " + repetitionInfo.getCurrentRepetition() + ")");
        assertNotSame(modelUnderTest, first, "Returned instance must not be the same as the original modelUnderTest");
    }
}
