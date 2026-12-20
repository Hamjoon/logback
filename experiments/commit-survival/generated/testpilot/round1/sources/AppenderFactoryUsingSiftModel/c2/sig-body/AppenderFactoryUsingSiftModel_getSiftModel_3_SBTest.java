package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.ParamModelHandler;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.AppenderModelHandler;
import ch.qos.logback.core.model.processor.ImplicitModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.PropertyModelHandler;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Test class for {@link AppenderFactoryUsingSiftModel#getSiftModel()}.
 */
public class AppenderFactoryUsingSiftModel_getSiftModel_3_SBTest {

    @Test
    public void testGetSiftModel() throws Exception {
        // Create the factory instance.
        AppenderFactoryUsingSiftModel factory = new AppenderFactoryUsingSiftModel();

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
