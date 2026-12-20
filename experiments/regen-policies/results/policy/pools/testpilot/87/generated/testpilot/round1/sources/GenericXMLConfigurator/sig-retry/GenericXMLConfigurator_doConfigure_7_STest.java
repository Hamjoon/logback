package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.classic.joran.JoranConfigurator;   // concrete implementation
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_doConfigure_7_STest {

    @Test
    public void testDoConfigure() throws Exception {
        // a minimal, well‑formed Logback configuration
        String xml = "<configuration></configuration>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));

        // set up the configurator with a real context
        GenericXMLConfigurator configurator = new JoranConfigurator(); // concrete subclass
        configurator.setContext(new ContextBase());

        // the method under test – it must not throw
        configurator.doConfigure(is, "test-config.xml");

        // -----------------------------------------------------------------
        // Verify that a model was built (the private field 'model' should be non‑null)
        // -----------------------------------------------------------------
        Field modelField = GenericXMLConfigurator.class.getDeclaredField("model");
        modelField.setAccessible(true);
        Object model = modelField.get(configurator);
        assertNotNull("The model should have been created by doConfigure()", model);

        // -----------------------------------------------------------------
        // Verify that the context did not record any error status entries
        // -----------------------------------------------------------------
        List<Status> statusList = configurator.getContext()
                                               .getStatusManager()
                                               .getCopyOfStatusList();
        for (Status status : statusList) {
            assertNotEquals("No error status should be present after successful configuration",
                    Status.ERROR, status.getLevel());
        }
    }
}
