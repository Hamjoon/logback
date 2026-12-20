package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.JoranConfigurator;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.xml.sax.InputSource;

import java.io.StringReader;
import java.util.List;

import static org.junit.Assert.assertTrue;

/**
 * Tests the {@code GenericXMLConfigurator#doConfigure(InputSource)} method.
 *
 * The test supplies an empty XML document. According to the implementation,
 * this should result in a warning with the message "Empty sax event list"
 * and the method should return without throwing an exception.
 */
public class GenericXMLConfigurator_doConfigure_13_SBTest {

    @Test
    public void testDoConfigure() throws Exception {
        // Arrange: a Logback context and a configurator with a minimal rule store.
        ContextBase context = new ContextBase();
        JoranConfigurator configurator = new JoranConfigurator(); // concrete subclass of GenericXMLConfigurator
        configurator.setContext(context);
        configurator.setRuleStore(new SimpleRuleStore(context));

        // An empty XML document (no characters at all).
        InputSource emptySource = new InputSource(new StringReader(""));

        // Act: invoke the method under test.
        configurator.doConfigure(emptySource);

        // Assert: the context should contain a WARN status with the expected message.
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();

        boolean foundWarning = statusList.stream()
                .anyMatch(s -> s.getLevel() == Status.WARN &&
                        s.getMessage() != null &&
                        s.getMessage().contains("Empty sax event list"));

        assertTrue("Expected a WARN status containing 'Empty sax event list'", foundWarning);
    }
}
