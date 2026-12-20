package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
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
        // Arrange – create a configurator with a context and a recorder that will act as the safe point.
        Context context = new ContextBase();
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(context);

        SaxEventRecorder recorder = new SaxEventRecorder();
        recorder.startRecording();                     // start capturing SAX events
        configurator.setSafeConfiguration(recorder);   // install the recorder as the safe‑configuration holder

        // A minimal, well‑formed Logback XML configuration.
        String xml = "<configuration></configuration>";
        ByteArrayInputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));

        // Act – parse the configuration; the recorder will capture the events.
        configurator.doConfigure(is);

        // Assert – the safe configuration can be recalled as a Model instance.
        Model model = configurator.recallSafeConfiguration();
        assertNotNull("The recalled model should not be null when a safe configuration exists", model);
        // The model's string representation should contain the root element name.
        assertThat("The model should represent the <configuration> element", model.toString(),
                Matchers.containsString("configuration"));
    }
}
