package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.status.ConfigurationEvent;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

public class GenericXMLConfigurator_doConfigure_7_STest {

    @Test
    public void testDoConfigure() throws JoranException {
        // Arrange – a minimal, well‑formed Logback XML configuration
        String xml = "<configuration></configuration>";
        InputStream is = new ByteArrayInputStream(xml.getBytes());

        // Use a real ContextBase so we can inspect the status manager after configuration
        ContextBase context = new ContextBase();

        // The configurator under test
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(context);

        // Act – invoke the method under test
        configurator.doConfigure(is, "test-config.xml");

        // Assert – the configuration should have produced a ConfigurationEvent
        // and must not have recorded any error‑level statuses.
        StatusManager sm = context.getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();

        // At least one ConfigurationEvent should be present
        assertThat("A ConfigurationEvent should be recorded",
                statusList, hasItem(instanceOf(ConfigurationEvent.class)));

        // No status with level ERROR should be present
        boolean hasError = statusList.stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR);
        assertFalse("No error level statuses should be recorded", hasError);
    }
}
