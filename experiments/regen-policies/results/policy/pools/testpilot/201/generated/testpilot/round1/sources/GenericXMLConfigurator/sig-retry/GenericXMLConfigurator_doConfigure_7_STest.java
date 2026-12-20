package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_doConfigure_7_STest {

    /**
     * Concrete subclass that makes {@link GenericXMLConfigurator} instantiable for the test
     * and exposes the protected {@code getInterpretationContext()} method.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addInstanceRules(RuleStore ruleStore) {
            // No additional rules are required for this minimal test configuration.
        }

        /** Expose the protected interpretation context for verification. */
        public InterpretationContext getInterpretationContextPublic() {
            return super.getInterpretationContext();
        }
    }

    @Test
    public void testDoConfigure() throws JoranException {
        // Arrange: a minimal, well‑formed Logback configuration XML
        String xml = "<configuration></configuration>";
        InputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));

        // Set up a fresh Logback context and the configurator under test
        ContextBase context = new ContextBase();
        TestConfigurator configurator = new TestConfigurator();
        configurator.setContext(context);

        // Act: invoke the method under test
        configurator.doConfigure(is, null);

        // Assert: no error‑level statuses should have been recorded
        StatusManager sm = context.getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();

        // The list may contain INFO/DEBUG messages, but must not contain any ERROR or higher
        for (Status status : statusList) {
            assertTrue(
                "Unexpected error status: " + status,
                status.getLevel() < Status.ERROR
            );
        }

        // Additionally, verify that the configurator's interpretation context was created
        // (a non‑null object indicates successful initialization)
        assertNotNull(
            "Interpretation context should have been created",
            configurator.getInterpretationContextPublic()
        );
    }
}
