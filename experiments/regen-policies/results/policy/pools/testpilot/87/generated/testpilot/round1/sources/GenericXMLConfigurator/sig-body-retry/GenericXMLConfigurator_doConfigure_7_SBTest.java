package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code GenericXMLConfigurator#doConfigure(InputStream, String)} method.
 * The test supplies a minimal, well‑formed Logback configuration XML and verifies that
 * the configurator completes without throwing an exception and does not record any
 * error status entries in the context.
 *
 * <p>Fixes applied:
 * <ul>
 *   <li>Use the concrete {@code JoranConfigurator} (a subclass of {@code GenericXMLConfigurator})
 *       because {@code GenericXMLConfigurator} is abstract.</li>
 *   <li>Pass the {@code ContextBase} instance to {@code SimpleRuleStore}'s constructor,
 *       which requires a {@code Context} argument.</li>
 * </ul>
 * </p>
 */
public class GenericXMLConfigurator_doConfigure_7_SBTest {

    @Test
    public void testDoConfigure() throws JoranException {
        // Minimal valid Logback configuration XML
        String xml = "<configuration></configuration>";
        InputStream input = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));

        // Set up the configurator with a real Context and a simple RuleStore
        JoranConfigurator configurator = new JoranConfigurator(); // concrete subclass
        ContextBase context = new ContextBase();
        configurator.setContext(context);
        configurator.setRuleStore(new SimpleRuleStore(context)); // constructor needs Context

        // Invoke the method under test – it should complete without exception
        configurator.doConfigure(input, "testSystemId");

        // Verify that no error statuses were added to the context
        assertEquals("Expected no error statuses after successful configuration",
                0, context.getStatusManager().getCount());
    }
}
