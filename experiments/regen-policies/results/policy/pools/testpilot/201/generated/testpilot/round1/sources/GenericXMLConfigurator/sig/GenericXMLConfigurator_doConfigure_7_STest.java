package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_doConfigure_7_STest {

    @Test
    public void testDoConfigure() throws JoranException {
        // Arrange: a minimal, well‑formed Logback configuration XML
        String xml = "<configuration></configuration>";
        InputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));

        // Set up a fresh Logback context and the configurator under test
        ContextBase context = new ContextBase();
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(context);

        // Act: invoke the method under test
        configurator.doConfigure(is, null);

        // Assert: no error‑level statuses should have been recorded
        StatusManager sm = context.getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();

        // The list may contain INFO/DEBUG messages, but must not contain any ERROR or higher
        for (Status status : statusList) {
            assertTrue(
                "Unexpected error status: " + status,
                status.getLevel() < Status.ERROR
            );
        }

        // Additionally, verify that the configurator's interpretation context was created
        // (a non‑null object map indicates successful initialization)
        assertNotNull(
            "Interpretation context should have been created",
            configurator.getInterpretationContext()
        );
    }
}
