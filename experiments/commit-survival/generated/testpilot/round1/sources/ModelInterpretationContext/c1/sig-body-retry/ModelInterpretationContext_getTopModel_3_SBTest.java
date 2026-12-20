package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getTopModel_3_SBTest {

    @Test
    public void testGetTopModel() throws Exception {
        // Arrange: create a mock Model that will be used as the top model
        Model mockTopModel = Mockito.mock(Model.class);

        // Create a ModelInterpretationContext instance without invoking its constructor.
        // Using CALLS_REAL_METHODS makes the mock behave like a real object for non‑stubbed methods.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class, Mockito.CALLS_REAL_METHODS);

        // Inject the mock top model into the private field "topModel"
        Field topModelField = ModelInterpretationContext.class.getDeclaredField("topModel");
        topModelField.setAccessible(true);
        topModelField.set(mic, mockTopModel);

        // Act: retrieve the top model via the public getter
        Model returnedModel = mic.getTopModel();

        // Assert: the returned model should be the same instance we injected
        assertSame("getTopModel should return the injected top model", mockTopModel, returnedModel);
    }
}
