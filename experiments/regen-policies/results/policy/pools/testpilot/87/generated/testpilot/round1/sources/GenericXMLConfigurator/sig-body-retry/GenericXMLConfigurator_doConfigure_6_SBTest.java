package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.JoranConfigurator;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;
import static org.junit.Assert.fail;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@code GenericXMLConfigurator#doConfigure(InputStream)} method.
 * The test supplies a minimal, well‑formed Logback XML configuration and
 * verifies that no {@link JoranException} is thrown and that the context
 * does not contain any error‑level status messages after configuration.
 */
public class GenericXMLConfigurator_doConfigure_6_SBTest {

    @Test
    public void testDoConfigure() {
        // Arrange: create configurator with a fresh context
        JoranConfigurator configurator = new JoranConfigurator(); // concrete subclass
        Context context = new ContextBase();
        configurator.setContext(context);

        // Minimal valid Logback configuration XML
        String xml = "<configuration></configuration>";
        InputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));

        // Act & Assert: doConfigure must not throw a JoranException
        try {
            configurator.doConfigure(is);
        } catch (JoranException e) {
            fail("Unexpected JoranException thrown: " + e.getMessage());
        }

        // Verify: the highest status level after configuration should be INFO (no errors)
        assertThat(StatusUtil.getHighestLevel(context), is(Status.INFO));
    }
}
