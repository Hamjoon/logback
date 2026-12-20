package ch.qos.logback.core.sift;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Test class for {@link AppenderFactoryUsingSiftModel#getSiftModel()}.
 */
public class AppenderFactoryUsingSiftModel_getSiftModel_3_SBTest {

    @Test
    public void testGetSiftModel() throws Exception {
        // Mock the required constructor arguments.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Model parentModel = Mockito.mock(Model.class);
        String name = "testFactory";

        // Create the factory instance using the proper constructor.
        @SuppressWarnings("unchecked")
        AppenderFactoryUsingSiftModel<?> factory = new AppenderFactoryUsingSiftModel<>(mic, parentModel, name);

        // By default the sift model should be null.
        assertNull("Expected siftModel to be null before any injection", factory.getSiftModel());

        // Prepare a concrete SiftModel instance.
        SiftModel expectedModel = new SiftModel();

        // Inject the model into the private field 'siftModel' via reflection.
        Field siftModelField = AppenderFactoryUsingSiftModel.class.getDeclaredField("siftModel");
        siftModelField.setAccessible(true);
        siftModelField.set(factory, expectedModel);

        // Verify that getSiftModel returns the injected instance.
        Model actualModel = factory.getSiftModel();
        assertSame("getSiftModel should return the model that was injected", expectedModel, actualModel);
    }
}
