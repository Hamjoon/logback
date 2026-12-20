package ch.qos.logback.core.sift;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;

import static org.junit.Assert.*;

public class AppenderFactoryUsingSiftModel_getSiftModel_3_STest {

    @Test
    public void testGetSiftModel() {
        // Arrange – create the factory under test
        AppenderFactoryUsingSiftModel factory = new AppenderFactoryUsingSiftModel();

        // Act – obtain the sift model
        Model siftModel = factory.getSiftModel();

        // Assert – the model must be non‑null and of the expected type
        assertNotNull("getSiftModel() must not return null", siftModel);
        assertTrue("Returned model should be a SiftModel", siftModel instanceof SiftModel);

        // The SiftModel should contain at least one child (the appender definition)
        // This also verifies that the internal model building logic has been executed.
        SiftModel sm = (SiftModel) siftModel;
        assertFalse("SiftModel should contain child elements", sm.getChildren().isEmpty());
    }
}
