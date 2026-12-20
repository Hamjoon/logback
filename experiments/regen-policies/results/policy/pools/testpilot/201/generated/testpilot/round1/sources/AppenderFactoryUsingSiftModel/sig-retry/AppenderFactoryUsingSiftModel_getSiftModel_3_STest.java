package ch.qos.logback.core.sift;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelInterpretationContext;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;

import static org.junit.Assert.*;

public class AppenderFactoryUsingSiftModel_getSiftModel_3_STest {

    @Test
    public void testGetSiftModel() {
        // Arrange – create the factory under test.
        // The constructor of AppenderFactoryUsingSiftModel requires a ModelInterpretationContext,
        // a parent Model and a name.  For the purpose of this unit test we can safely pass
        // null for the context (it is not used in the getSiftModel implementation) and a
        // minimal anonymous Model instance as the parent.
        Model parentModel = new Model() {};
        AppenderFactoryUsingSiftModel factory =
                new AppenderFactoryUsingSiftModel(null, parentModel, "testFactory");

        // Act – obtain the sift model.
        Model siftModel = factory.getSiftModel();

        // Assert – the model must be non‑null and of the expected type.
        assertNotNull("getSiftModel() must not return null", siftModel);
        assertTrue("Returned model should be a SiftModel", siftModel instanceof SiftModel);

        // The SiftModel should contain at least one child (the appender definition).
        // The getChildren() method is defined in the base Model class, so we cast to Model
        // to access it.
        Model siftAsModel = (Model) siftModel;
        assertFalse("SiftModel should contain child elements", siftAsModel.getChildren().isEmpty());
    }
}
