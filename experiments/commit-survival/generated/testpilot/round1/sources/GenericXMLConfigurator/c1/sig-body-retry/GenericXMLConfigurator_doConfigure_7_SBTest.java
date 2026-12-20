package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests the {@code GenericXMLConfigurator#doConfigure(InputStream, String)} method.
 * The test supplies a minimal, well‑formed XML configuration and verifies that
 * the configurator processes it without emitting any error status entries.
 */
public class GenericXMLConfigurator_doConfigure_7_SBTest {

    @Test
    public void testDoConfigure() throws Exception {
        // Arrange: a minimal, valid Logback configuration
        String xml = "<configuration></configuration>";
        InputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));

        // Set up a context and a configurator with a simple rule store
        ContextBase context = new ContextBase();

        // GenericXMLConfigurator is abstract; use its concrete subclass JoranConfigurator
        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(context);
        configurator.setRuleStore(new SimpleRuleStore(context));

        // Act: invoke the method under test
        configurator.doConfigure(is, "testSystemId");

        // Assert: no error statuses should have been recorded
        StatusManager sm = context.getStatusManager();
        List<Status> errorStatuses = new ArrayList<>();
        for (Status s : sm.getCopyOfStatusList()) {
            if (s.getLevel() == Status.ERROR) {
                errorStatuses.add(s);
            }
        }
        assertThat("Configuration should not produce error statuses", errorStatuses, empty());
    }
}
