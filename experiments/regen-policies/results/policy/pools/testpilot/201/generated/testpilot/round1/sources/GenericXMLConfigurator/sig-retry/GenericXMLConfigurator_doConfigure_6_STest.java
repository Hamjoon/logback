package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.JoranConfigurator;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.Assert.assertFalse;

/**
 * Tests {@link GenericXMLConfigurator#doConfigure(java.io.InputStream)}.
 */
public class GenericXMLConfigurator_doConfigure_6_STest {

    @Test
    public void testDoConfigure() throws Exception {
        // Arrange: a minimal, well‑formed Logback configuration XML
        String xml = "<configuration></configuration>";
        InputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));

        // Set up a fresh context and configurator
        ContextBase context = new ContextBase();
        JoranConfigurator configurator = new JoranConfigurator(); // concrete subclass
        configurator.setContext(context);

        // Act: invoke the method under test
        configurator.doConfigure(is);

        // Assert: no error statuses should have been recorded in the context
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        boolean hasError = statusList.stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR);
        assertFalse("Configuration should not produce error statuses", hasError);
    }
}
