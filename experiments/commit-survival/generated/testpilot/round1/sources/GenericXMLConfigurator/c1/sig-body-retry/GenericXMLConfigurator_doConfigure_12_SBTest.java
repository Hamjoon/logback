package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.InputSource;

import java.io.StringReader;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class GenericXMLConfigurator_doConfigure_12_SBTest {

    @Test
    public void testDoConfigure() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a minimal, well‑formed Logback XML configuration.
        // -----------------------------------------------------------------
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                + "<configuration>\n"
                + "</configuration>";

        InputSource inputSource = new InputSource(new StringReader(xml));

        // -----------------------------------------------------------------
        // 2. Create a real Context (spied) so we can verify fireConfigurationEvent.
        // -----------------------------------------------------------------
        ContextBase realContext = new ContextBase();
        Context context = Mockito.spy(realContext);

        // -----------------------------------------------------------------
        // 3. Initialise the configurator with the context and a simple rule store.
        // -----------------------------------------------------------------
        GenericXMLConfigurator configurator = new GenericXMLConfigurator() {
            // GenericXMLConfigurator is abstract; provide a minimal implementation.
            @Override
            protected ch.qos.logback.core.joran.spi.Configuration getDefaultConfiguration() {
                // No default configuration is required for this test.
                return null;
            }
        };
        configurator.setContext(context);
        configurator.setRuleStore(new SimpleRuleStore(context));

        // -----------------------------------------------------------------
        // 4. Execute the method under test.
        // -----------------------------------------------------------------
        configurator.doConfigure(inputSource);

        // -----------------------------------------------------------------
        // 5. Verify that configuration start and end events were fired.
        // -----------------------------------------------------------------
        Mockito.verify(context, Mockito.times(2))
                .fireConfigurationEvent(Mockito.any(ConfigurationEvent.class));

        // -----------------------------------------------------------------
        // 6. Verify that no error statuses were recorded.
        // -----------------------------------------------------------------
        assertThat(context.getStatusManager().getCopyOfStatusList(),
                not(hasItem(hasProperty("level", equalTo(ch.qos.logback.core.status.Status.ERROR)))));

        // -----------------------------------------------------------------
        // 7. Verify that an INFO status about registering a safe fallback point
        //    was added (this is emitted when no XML parsing errors occurred).
        // -----------------------------------------------------------------
        boolean hasSafeConfigInfo = context.getStatusManager().getCopyOfStatusList().stream()
                .anyMatch(s -> s.getLevel() == ch.qos.logback.core.status.Status.INFO
                        && s.getMessage().contains("Registering current configuration as safe fallback point"));
        assertTrue("Expected info about safe fallback configuration", hasSafeConfigInfo);
    }
}
