package ch.qos.logback.core.sift;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.spi.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link AppenderFactoryUsingSiftModel#getSiftModel()}.
 */
public class AppenderFactoryUsingSiftModel_getSiftModel_3_SBTest {

    @Test
    public void testGetSiftModel() throws Exception {
        // Arrange: create the required constructor arguments
        ModelInterpretationContext mockContext = Mockito.mock(ModelInterpretationContext.class);
        Model mockModel = Mockito.mock(SiftModel.class);
        String name = "testFactory";

        // Use the constructor that the class actually defines
        AppenderFactoryUsingSiftModel<?> factory =
                new AppenderFactoryUsingSiftModel<>(mockContext, mockModel, name);

        // Use reflection to inject the mock into the private 'siftModel' field
        // (this also demonstrates that the getter returns whatever is stored there)
        Field siftModelField = AppenderFactoryUsingSiftModel.class.getDeclaredField("siftModel");
        siftModelField.setAccessible(true);
        siftModelField.set(factory, mockModel);

        // Act: retrieve the model via the public getter
        Model returnedModel = factory.getSiftModel();

        // Assert: the returned instance must be the same one we injected
        assertSame("getSiftModel should return the model that was set", mockModel, returnedModel);
    }
}
