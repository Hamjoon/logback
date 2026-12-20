package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.Interpreter;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_doConfigure_3_SBTest {

    @Test
    public void testDoConfigure() throws IOException, JoranException {
        // 1. create a minimal, well‑formed Logback XML configuration file
        File tmp = File.createTempFile("logback-test-", ".xml");
        tmp.deleteOnExit();
        try (FileWriter fw = new FileWriter(tmp)) {
            fw.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            fw.write("<configuration>\n");
            fw.write("</configuration>\n");
        }

        // 2. prepare a Logback context and attach it to the configurator
        Context context = new ContextBase();

        // GenericXMLConfigurator is abstract – create a minimal concrete subclass
        GenericXMLConfigurator configurator = new GenericXMLConfigurator() {
            @Override
            protected Interpreter buildInterpreter() {
                // the interpreter needs the current context
                return new Interpreter(context);
            }
        };
        configurator.setContext(context);

        // 3. invoke the method under test – it should complete without throwing
        configurator.doConfigure(tmp.getAbsolutePath());

        // 4. verify that the context did not record any error‑level statuses
        StatusManager sm = context.getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();
        for (Status s : statusList) {
            assertNotEquals("Unexpected error status after configuration: " + s.getMessage(),
                    Status.ERROR, s.getLevel());
        }

        // 5. (optional) ensure at least one INFO status was produced, indicating successful parsing
        boolean hasInfo = statusList.stream().anyMatch(s -> s.getLevel() == Status.INFO);
        assertTrue("Expected at least one INFO status after successful configuration", hasInfo);
    }
}
