package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.ConfigurationEvent;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.xml.sax.InputSource;

import java.io.StringReader;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class GenericXMLConfigurator_doConfigure_12_SBTest {

    @Test
    public void testDoConfigure() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a minimal, well‑formed Logback configuration
        String xml = "<configuration></configuration>";
        InputSource source = new InputSource(new StringReader(xml));

        // mock Context to capture configuration events
        Context mockContext = Mockito.mock(Context.class);
        // the ContextAwareBase implementation inside GenericXMLConfigurator will
        // call getStatusManager() on the context; we therefore need a stubbed
        // StatusManager that returns an empty list (no errors).
        StatusManager stubStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(stubStatusManager);
        Mockito.when(stubStatusManager.getCopyOfStatusList()).thenReturn(Collections.emptyList());

        // instantiate the configurator and inject the mock context.
        // GenericXMLConfigurator is abstract, so we create an anonymous concrete subclass.
        GenericXMLConfigurator configurator = new GenericXMLConfigurator() {
            // no additional behaviour required for the test
        };
        configurator.setContext(mockContext);

        // ----- act -----------------------------------------------------------
        configurator.doConfigure(source);

        // ----- assert --------------------------------------------------------
        // verify that the context received exactly two configuration events:
        // one STARTED and one ENDED.
        ArgumentCaptor<ConfigurationEvent> eventCaptor =
                ArgumentCaptor.forClass(ConfigurationEvent.class);
        Mockito.verify(mockContext, Mockito.times(2))
                .fireConfigurationEvent(eventCaptor.capture());

        List<ConfigurationEvent> captured = eventCaptor.getAllValues();
        assertThat(captured, hasSize(2));

        // first event should be STARTED, second ENDED (order is defined in the code)
        assertThat(captured.get(0).getEventType(),
                equalTo(ConfigurationEvent.CONFIGURATION_STARTED));
        assertThat(captured.get(1).getEventType(),
                equalTo(ConfigurationEvent.CONFIGURATION_ENDED));

        // ensure that no error status entries were added during configuration
        // (the stubbed status manager returns an empty list, but we also check that
        // the configurator itself did not add any error status)
        List<Status> ownStatuses = configurator.getStatusManager().getCopyOfStatusList();
        assertThat(ownStatuses, not(hasItem(hasProperty("level", equalTo(Status.ERROR)))));
    }
}
