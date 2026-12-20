package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_sanityCheck_16_SBDTest {

    @Test
    public void testSanityCheck() throws Exception {
        // Arrange: a mock Model and a configurator with a fresh Context
        Model mockModel = Mockito.mock(Model.class);
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        Context context = new ContextBase();
        configurator.setContext(context);

        // Act: invoke the protected sanityCheck method via reflection
        Method sanityCheckMethod = GenericXMLConfigurator.class
                .getDeclaredMethod("sanityCheck", Model.class);
        sanityCheckMethod.setAccessible(true);
        sanityCheckMethod.invoke(configurator, mockModel);

        // Assert: the default implementation does nothing – no status messages should be recorded
        assertTrue("No status messages should be added by the default sanityCheck",
                context.getStatusManager().getCopyOfStatusList().isEmpty());
    }
}
