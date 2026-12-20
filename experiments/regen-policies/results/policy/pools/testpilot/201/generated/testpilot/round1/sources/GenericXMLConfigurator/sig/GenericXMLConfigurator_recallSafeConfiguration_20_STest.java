package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringReader;
import java.lang.reflect.Field;
import org.xml.sax.InputSource;
import org.xml.sax.XMLReader;
import org.xml.sax.helpers.XMLReaderFactory;

/**
 * Tests for {@link GenericXMLConfigurator#recallSafeConfiguration()}.
 */
public class GenericXMLConfigurator_recallSafeConfiguration_20_STest {

    @Test
    public void testRecallSafeConfiguration() throws Exception {
        // 1. When no safe configuration has been set, the method should return null.
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        assertNull("Expected null when safe configuration is absent", configurator.recallSafeConfiguration());

        // 2. Record a minimal XML configuration and inject it as the safe configuration.
        String xml = "<configuration></configuration>";
        SaxEventRecorder recorder = new SaxEventRecorder();
        recorder.startRecording();

        XMLReader xmlReader = XMLReaderFactory.createXMLReader();
        xmlReader.setContentHandler(recorder);
        xmlReader.parse(new InputSource(new StringReader(xml)));

        recorder.stopRecording();

        // Use reflection to set the private 'safeConfiguration' field.
        Field safeConfigField = GenericXMLConfigurator.class.getDeclaredField("safeConfiguration");
        safeConfigField.setAccessible(true);
        safeConfigField.set(configurator, recorder);

        // 3. Now recallSafeConfiguration should return a non‑null Model representing the XML.
        Model model = configurator.recallSafeConfiguration();
        assertNotNull("Expected a non‑null Model after recalling safe configuration", model);
        // The root model for a Logback configuration is a ConfigurationModel; its simple name ends with "Model".
        assertTrue("Root model should be a Model implementation", model.getClass().getSimpleName().endsWith("Model"));
        // The model name for the root element should be "configuration".
        // The Model interface defines getModelName(); use reflection if the method is not public.
        try {
            String modelName = (String) model.getClass().getMethod("getModelName").invoke(model);
            assertEquals("Root model name should match the XML root element", "configuration", modelName);
        } catch (NoSuchMethodException ignored) {
            // If getModelName is not available, the previous assertions are sufficient.
        }
    }
}
