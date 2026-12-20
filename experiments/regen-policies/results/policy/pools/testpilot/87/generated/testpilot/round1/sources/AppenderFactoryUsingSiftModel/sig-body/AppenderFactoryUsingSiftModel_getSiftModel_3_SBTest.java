package ch.qos.logback.core.sift;

import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class AppenderFactoryUsingSiftModel_getSiftModel_3_SBTest {

    @Test
    public void testGetSiftModel() throws Exception {
        // Arrange: create the factory and a dummy SiftModel
        AppenderFactoryUsingSiftModel factory = new AppenderFactoryUsingSiftModel();
        SiftModel expectedModel = new SiftModel();

        // Use reflection to inject the expected model into the private field 'siftModel'
        Field siftModelField = AppenderFactoryUsingSiftModel.class.getDeclaredField("siftModel");
        siftModelField.setAccessible(true);
        siftModelField.set(factory, expectedModel);

        // Act: retrieve the model via the public getter
        Object actualModel = factory.getSiftModel();

        // Assert: the returned model should be the same instance we injected
        assertSame("The returned model should be the same instance set via reflection", expectedModel, actualModel);
        assertTrue("The returned model should be an instance of SiftModel", actualModel instanceof SiftModel);
    }
}
