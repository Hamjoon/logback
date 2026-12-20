package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_processModel_15_SBTest {

    @Test
    public void testProcessModel() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock a Context – only getConfigurationLock() is used inside processModel
        Context mockContext = Mockito.mock(Context.class);
        // a simple lock object for synchronization
        Object lock = new Object();
        Mockito.when(mockContext.getConfigurationLock()).thenReturn(lock);

        // create the configurator and inject the mocked context
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(mockContext);

        // use a mock Model – the actual content is irrelevant for this test
        Model mockModel = Mockito.mock(Model.class);

        // ----- act -----------------------------------------------------------
        configurator.processModel(mockModel);

        // ----- assert --------------------------------------------------------
        // via reflection obtain the private field 'modelInterpretationContext'
        Field micField = GenericXMLConfigurator.class.getDeclaredField("modelInterpretationContext");
        micField.setAccessible(true);
        Object mic = micField.get(configurator);
        assertNotNull("modelInterpretationContext should have been created", mic);

        // invoke getTopModel() on the ModelInterpretationContext instance
        Method getTopModel = mic.getClass().getMethod("getTopModel");
        Object topModel = getTopModel.invoke(mic);

        // the top model stored inside the context must be the same instance we passed
        assertSame("Top model should be the model supplied to processModel", mockModel, topModel);
    }
}
