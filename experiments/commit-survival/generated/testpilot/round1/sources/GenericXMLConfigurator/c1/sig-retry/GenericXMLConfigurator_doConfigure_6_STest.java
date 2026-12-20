package ch.qos.logback.core.joran;

import ch.qos.logback.classic.joran.JoranConfigurator;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_doConfigure_6_STest {

    @Test
    public void testDoConfigure() throws JoranException {
        // Arrange: a minimal, well‑formed Logback XML configuration
        String xml = "<configuration></configuration>";
        InputStream is = new ByteArrayInputStream(xml.getBytes());

        // Use a real Context so we can inspect the status manager after configuration
        ContextBase context = new ContextBase();

        // JoranConfigurator is a concrete subclass of GenericXMLConfigurator
        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(context);

        // Act: invoke the method under test
        configurator.doConfigure(is);

        // Assert: no error status should have been recorded
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        boolean hasError = statusList.stream().anyMatch(s -> s instanceof ErrorStatus);
        assertFalse("Configuration should not produce any ErrorStatus entries", hasError);
    }
}
