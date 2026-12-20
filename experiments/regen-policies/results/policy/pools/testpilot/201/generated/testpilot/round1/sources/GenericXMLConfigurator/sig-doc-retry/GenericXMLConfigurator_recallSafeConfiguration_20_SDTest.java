package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link GenericXMLConfigurator#recallSafeConfiguration()}.
 */
public class GenericXMLConfigurator_recallSafeConfiguration_20_SDTest {

    @Test
    public void testRecallSafeConfiguration() throws Exception {
        // Arrange – create a concrete configurator with a context.
        Context context = new ContextBase();
        JoranConfigurator configurator = new JoranConfigurator(); // concrete subclass of GenericXMLConfigurator
        configurator.setContext(context);

        // A minimal, well‑formed Logback XML configuration.
        String xml = "<configuration></configuration>";
        ByteArrayInputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));

        // Act – parse the configuration.
        configurator.doConfigure(is);

        // Install a dummy safe‑configuration model.
        Model dummyModel = new Model() {
            @Override
            public String toString() {
                return "<configuration/>";
            }
        };
        configurator.setSafeConfiguration(dummyModel);

        // Assert – the safe configuration can be recalled as a Model instance.
        Model model = configurator.recallSafeConfiguration();
        assertNotNull("The recalled model should not be null when a safe configuration exists", model);
        assertThat("The model should represent the <configuration> element", model.toString(),
                Matchers.containsString("configuration"));
    }
}
