package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.InputSource;
import org.xml.sax.XMLReader;
import org.xml.sax.helpers.XMLReaderFactory;

import java.io.StringReader;
import java.lang.reflect.Field;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.assertNotNull;

/**
 * Test for {@link GenericXMLConfigurator#recallSafeConfiguration()}.
 */
public class GenericXMLConfigurator_recallSafeConfiguration_20_SDTest {

    @Test
    public void testRecallSafeConfiguration() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a very small XML configuration and record its SAX events.
        // -----------------------------------------------------------------
        String xml = "<configuration><property name=\"test\" value=\"123\"/></configuration>";
        SaxEventRecorder recorder = new SaxEventRecorder();
        XMLReader xmlReader = XMLReaderFactory.createXMLReader();
        xmlReader.setContentHandler(recorder);
        xmlReader.parse(new InputSource(new StringReader(xml)));
        List<SaxEvent> recordedEvents = recorder.getSaxEventList();

        // -----------------------------------------------------------------
        // 2. Create a GenericXMLConfigurator and inject the recorded events as
        //    the "safe configuration" using reflection (the field is private).
        // -----------------------------------------------------------------
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        // a) give it a (mock) Context – required by ContextAwareBase
        Context mockContext = Mockito.mock(Context.class);
        configurator.setContext(mockContext);

        // b) inject the safe‑configuration list
        Field safeConfigField = GenericXMLConfigurator.class.getDeclaredField("safeConfiguration");
        safeConfigField.setAccessible(true);
        safeConfigField.set(configurator, recordedEvents);

        // -----------------------------------------------------------------
        // 3. Invoke the method under test.
        // -----------------------------------------------------------------
        Model model = configurator.recallSafeConfiguration();

        // -----------------------------------------------------------------
        // 4. Verify that a non‑null model is returned and that it reflects the
        //    original XML (the root element name should be "configuration").
        // -----------------------------------------------------------------
        assertNotNull("The recalled model must not be null", model);
        // The Model's toString() contains a representation of the XML tree.
        assertThat("The model should contain the root element <configuration>",
                model.toString(), containsString("<configuration"));
    }
}
