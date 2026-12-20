package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusUtil;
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

        // Create the configurator and wire the context.
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(context);

        // The method under test – it should complete without throwing.
        configurator.doConfigure(is);

        // Verify that no error statuses were recorded during configuration.
        List<Status> statusList = StatusUtil.getStatusList(context);
        boolean hasError = statusList.stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR);
        assertFalse("Configuration should not produce any error status", hasError);
    }
}
