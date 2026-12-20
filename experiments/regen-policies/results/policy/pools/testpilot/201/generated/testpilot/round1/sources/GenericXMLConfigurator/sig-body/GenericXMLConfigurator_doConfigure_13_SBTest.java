package ch.qos.logback.core.joran;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.ConfigurationEvent;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.Context;
import ch.qos.logback.core.spi.Status;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.xml.sax.InputSource;

import java.io.StringReader;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.*;

public class GenericXMLConfigurator_doConfigure_13_SBTest {

    @Test
    public void testDoConfigure() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // instantiate the configurator and inject the mocked context
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(mockContext);

        // a minimal, well‑formed XML that Logback can parse
        String xml = "<configuration></configuration>";
        InputSource inputSource = new InputSource(new StringReader(xml));

        // ----- act -----------------------------------------------------------
        try {
            configurator.doConfigure(inputSource);
        } catch (JoranException je) {
            fail("doConfigure threw an unexpected JoranException: " + je.getMessage());
        }

        // ----- assert --------------------------------------------------------
        // 1. verify that a configuration‑started event was fired
        ArgumentCaptor<ConfigurationEvent> eventCaptor = ArgumentCaptor.forClass(ConfigurationEvent.class);
        verify(mockContext, atLeastOnce()).fireConfigurationEvent(eventCaptor.capture());

        List<ConfigurationEvent> capturedEvents = eventCaptor.getAllValues();
        assertThat("At least one configuration event should be fired",
                capturedEvents, not(empty()));

        // 2. verify that a successful end event was fired
        boolean hasSuccessEnd = capturedEvents.stream()
                .anyMatch(e -> e.getType() == ConfigurationEvent.Type.END_SUCCESS);
        assertThat("A successful configuration end event must be present", hasSuccessEnd, is(true));

        // 3. verify that no warning about an empty SAX event list was added
        verify(mockStatusManager, never()).add(argThat((Status s) ->
                s.getLevel() == Status.WARN && s.getMessage().contains("Empty sax event list")));

        // 4. verify that no error about an empty model stack was added
        verify(mockStatusManager, never()).add(argThat((Status s) ->
                s.getLevel() == Status.ERROR && s.getMessage().contains("EMPTY_MODEL_STACK")));
    }
}
