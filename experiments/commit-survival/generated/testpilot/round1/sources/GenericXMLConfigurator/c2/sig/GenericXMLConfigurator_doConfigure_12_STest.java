package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.xml.sax.InputSource;

import java.io.StringReader;
import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

import static org.mockito.Mockito.*;

/**
 * Tests {@link GenericXMLConfigurator#doConfigure(InputSource)}.
 */
public class GenericXMLConfigurator_doConfigure_12_STest {

    @Test
    public void testDoConfigure() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a configurator with a mocked Context/StatusManager
        // -----------------------------------------------------------------
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();

        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        configurator.setContext(mockContext);

        // Simple, well‑formed XML that Logback can parse
        String xml = "<configuration></configuration>";
        InputSource inputSource = new InputSource(new StringReader(xml));

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        try {
            configurator.doConfigure(inputSource);
        } catch (JoranException e) {
            fail("doConfigure threw an unexpected JoranException: " + e.getMessage());
        }

        // -----------------------------------------------------------------
        // Assert – verify that the XML was recorded as SaxEvents
        // -----------------------------------------------------------------
        // The SaxEventRecorder is a private field; obtain it via reflection.
        Field recorderField = GenericXMLConfigurator.class.getDeclaredField("saxEventRecorder");
        recorderField.setAccessible(true);
        SaxEventRecorder recorder = (SaxEventRecorder) recorderField.get(configurator);
        assertNotNull("SaxEventRecorder should have been initialised", recorder);

        List<SaxEvent> events = recorder.getSaxEvents();
        assertNotNull("Recorded events list must not be null", events);
        // The simple configuration should generate at least a start‑element and an end‑element event.
        assertTrue("Expected at least two SAX events (start and end)", events.size() >= 2);

        // Verify that the first event corresponds to the <configuration> start element.
        SaxEvent first = events.get(0);
        assertEquals("Start element name mismatch", "configuration", first.getElementName());

        // Verify that the last event corresponds to the </configuration> end element.
        SaxEvent last = events.get(events.size() - 1);
        assertEquals("End element name mismatch", "configuration", last.getElementName());

        // -----------------------------------------------------------------
        // Verify that no error status was reported to the StatusManager
        // -----------------------------------------------------------------
        verify(mockStatusManager, never()).addError(any());
    }
}
