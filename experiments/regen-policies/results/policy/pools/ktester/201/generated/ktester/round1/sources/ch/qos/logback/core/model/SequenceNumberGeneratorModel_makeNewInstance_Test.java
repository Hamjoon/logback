package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

// retained from the original template
@ExtendWith(MockitoExtension.class)
class SequenceNumberGeneratorModel_makeNewInstance_Test {

    @Test
    void makeNewInstance_returnsNewSequenceNumberGeneratorModel() {
        // given
        SequenceNumberGeneratorModel original = new SequenceNumberGeneratorModel();
        // when
        SequenceNumberGeneratorModel newInstance = original.makeNewInstance();
        // then
        assertNotNull(newInstance, "makeNewInstance should not return null");
        assertNotSame(original, newInstance, "makeNewInstance should return a different instance than the caller");
        assertTrue(newInstance instanceof SequenceNumberGeneratorModel, "Returned object should be of type SequenceNumberGeneratorModel");
    }

    /**
     * Verify that two consecutive calls on the same object produce distinct instances.
     */
    @Test
    void makeNewInstance_twoConsecutiveCallsReturnDistinctObjects() {
        // given
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        // when
        SequenceNumberGeneratorModel first = model.makeNewInstance();
        SequenceNumberGeneratorModel second = model.makeNewInstance();
        // then
        assertNotNull(first, "First call must not return null");
        assertNotNull(second, "Second call must not return null");
        assertNotSame(first, second, "Each call should produce a fresh instance");
    }

    /**
     * Parameterized test that creates several instances in a loop and ensures all are distinct.
     *
     * @param iteration dummy value used only to repeat the test logic
     */
    @ParameterizedTest(name = "makeNewInstance creates distinct instance on iteration {0}")
    @ValueSource(ints = { 1, 2, 3, 4, 5 })
    void makeNewInstance_multipleCallsProduceDistinctObjects(int iteration) {
        // given
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        // when
        SequenceNumberGeneratorModel instanceA = model.makeNewInstance();
        SequenceNumberGeneratorModel instanceB = model.makeNewInstance();
        // then
        assertNotNull(instanceA, "Instance A must not be null");
        assertNotNull(instanceB, "Instance B must not be null");
        assertNotSame(instanceA, instanceB, "Iteration " + iteration + ": each call should return a new object");
        assertTrue(instanceA instanceof SequenceNumberGeneratorModel, "Iteration " + iteration + ": instanceA should be of correct type");
        assertTrue(instanceB instanceof SequenceNumberGeneratorModel, "Iteration " + iteration + ": instanceB should be of correct type");
    }
}