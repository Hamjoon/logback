package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.JoranConfigurator;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_doConfigure_6_STest {

    @Test
    public void testDoConfigure() throws JoranException {
        // Minimal, well‑formed Logback configuration XML.
        String xml = "<configuration></configuration>";
        InputStream is = new ByteArrayInputStream(xml.getBytes());

        // Use a real Context implementation so that status handling works.
        ContextBase context = new ContextBase();

        // Create a concrete configurator (JoranConfigurator) and wire the context.
        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(context);

        // The method under test – it should complete without throwing.
        configurator.doConfigure(is);

        // Verify that no error statuses were recorded during configuration.
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        boolean hasError = statusList.stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR);
        assertFalse("Configuration should not produce any error status", hasError);
    }
}
