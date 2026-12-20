package ch.qos.logback.core.sift;

import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.joran.spi.Model;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AppenderFactoryUsingSiftModel_getSiftModel_3_SBTest {

    @Test
    public void testGetSiftModel() throws Exception {
        // Arrange: create the factory using a constructor that matches the real class signature.
        // The constructor requires a ModelInterpretationContext, a Model and a String.
        // For the purpose of this unit test we can safely pass nulls because the test only
        // exercises the getter/setter behaviour via reflection.
        @SuppressWarnings("unchecked")
        AppenderFactoryUsingSiftModel factory = new AppenderFactoryUsingSiftModel(
                (ModelInterpretationContext) null,
                (Model) null,
                null);

        // Create a dummy SiftModel instance that we will inject.
        SiftModel expectedModel = new SiftModel();

        // Use reflection to inject the expected model into the private field 'siftModel'.
        Field siftModelField = AppenderFactoryUsingSiftModel.class.getDeclaredField("siftModel");
        siftModelField.setAccessible(true);
        siftModelField.set(factory, expectedModel);

        // Act: retrieve the model via the public getter.
        Object actualModel = factory.getSiftModel();

        // Assert: the returned model should be the same instance we injected.
        assertSame("The returned model should be the same instance set via reflection",
                expectedModel, actualModel);
        assertTrue("The returned model should be an instance of SiftModel",
                actualModel instanceof SiftModel);
    }
}
