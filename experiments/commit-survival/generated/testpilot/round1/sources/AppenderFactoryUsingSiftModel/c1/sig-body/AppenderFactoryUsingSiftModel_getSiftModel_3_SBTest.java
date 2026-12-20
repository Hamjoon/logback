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
 * Tests for {@link AppenderFactoryUsingSiftModel#getSiftModel()}.
 */
public class AppenderFactoryUsingSiftModel_getSiftModel_3_SBTest {

    @Test
    public void testGetSiftModel() throws Exception {
        // Create the factory under test
        AppenderFactoryUsingSiftModel factory = new AppenderFactoryUsingSiftModel();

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
