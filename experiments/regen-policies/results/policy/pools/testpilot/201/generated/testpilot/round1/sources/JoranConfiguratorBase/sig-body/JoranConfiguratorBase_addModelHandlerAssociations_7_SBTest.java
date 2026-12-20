package ch.qos.logback.core.joran;

import ch.qos.logback.core.model.processor.DefaultProcessor;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class JoranConfiguratorBase_addModelHandlerAssociations_7_SBTest {

    @Test
    public void testAddModelHandlerAssociations() throws Exception {
        // Create a real (or mock) instance of JoranConfiguratorBase.
        // If the class is abstract, Mockito will create a concrete mock that calls real methods.
        JoranConfiguratorBase configurator = Mockito.mock(JoranConfiguratorBase.class, Mockito.CALLS_REAL_METHODS);

        // Mock the DefaultProcessor – we only care that the method does not interact with it.
        DefaultProcessor mockProcessor = Mockito.mock(DefaultProcessor.class);

        // Obtain the protected method via reflection and make it accessible.
        Method addModelHandlerAssociations = JoranConfiguratorBase.class
                .getDeclaredMethod("addModelHandlerAssociations", DefaultProcessor.class);
        addModelHandlerAssociations.setAccessible(true);

        // Invoke the method. It should complete without throwing any exception.
        addModelHandlerAssociations.invoke(configurator, mockProcessor);

        // Verify that the method performed no interactions with the processor (it is a no‑op in this version).
        Mockito.verifyZeroInteractions(mockProcessor);
    }
}
