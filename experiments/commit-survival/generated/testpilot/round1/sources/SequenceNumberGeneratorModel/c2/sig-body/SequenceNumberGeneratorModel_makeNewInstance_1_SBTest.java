package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SequenceNumberGeneratorModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an original instance
        SequenceNumberGeneratorModel original = new SequenceNumberGeneratorModel();

        // Act: invoke the protected makeNewInstance method (accessible because the test is in the same package)
        SequenceNumberGeneratorModel newInstance = original.makeNewInstance();

        // Assert: a new, non‑null instance of the correct type is returned and it is not the same object as the original
        assertNotNull("makeNewInstance should not return null", newInstance);
        assertThat("Returned object should be a SequenceNumberGeneratorModel",
                newInstance, Matchers.instanceOf(SequenceNumberGeneratorModel.class));
        assertNotSame("makeNewInstance should return a different object", original, newInstance);
    }
}
