package ch.qos.logback.core.sift;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderFactoryUsingSiftModel#getSiftModel()}.
 */
public class AppenderFactoryUsingSiftModel_getSiftModel_3_SBTest {

    @Test
    @SuppressWarnings("unchecked")
    public void testGetSiftModel() throws Exception {
        // Mock the required constructor arguments
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Model dummyParentModel = Mockito.mock(Model.class);
        String name = "testFactory";

        // Create the factory under test using the proper constructor
        AppenderFactoryUsingSiftModel<Object> factory =
                new AppenderFactoryUsingSiftModel<>(mic, dummyParentModel, name);

        // 1. By default the siftModel field should be null
        assertNull("siftModel should be null before any assignment", factory.getSiftModel());

        // 2. Inject a concrete SiftModel instance via reflection
        SiftModel injectedModel = new SiftModel();
        Field siftModelField = AppenderFactoryUsingSiftModel.class.getDeclaredField("siftModel");
        siftModelField.setAccessible(true);
        siftModelField.set(factory, injectedModel);

        // Verify that getSiftModel returns the exact instance we injected
        Model returnedModel = factory.getSiftModel();
        assertSame("getSiftModel should return the injected model instance", injectedModel, returnedModel);
    }
}
