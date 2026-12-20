package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EventEvaluatorModel_makeNewInstance_Test {

    /**
     * Simple concrete subclass that exposes the protected {@code makeNewInstance}.
     */
    private static class TestableEventEvaluatorModel extends EventEvaluatorModel {

        /**
         * Calls the protected method from the superclass.
         */
        EventEvaluatorModel invokeMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    void makeNewInstance_returnsANewEventEvaluatorModelInstance() {
        // given
        TestableEventEvaluatorModel original = new TestableEventEvaluatorModel();
        // when
        EventEvaluatorModel newInstance = original.invokeMakeNewInstance();
        // then
        assertNotNull(newInstance, "makeNewInstance should not return null");
        assertNotSame(original, newInstance, "makeNewInstance should return a different instance than the original");
        assertTrue(newInstance instanceof EventEvaluatorModel, "Returned object should be an instance of EventEvaluatorModel");
        assertEquals(EventEvaluatorModel.class, newInstance.getClass(), "Returned object should be exactly of type EventEvaluatorModel");
    }
}
