package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.spi.Status;
import org.junit.Test;

import java.io.File;
import java.io.PrintWriter;
import java.net.URL;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_doConfigure_2_STest {

    @Test
    public void testDoConfigure() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a minimal, well‑formed Logback XML configuration file.
        // -----------------------------------------------------------------
        File tmpFile = File.createTempFile("logback-test-", ".xml");
        tmpFile.deleteOnExit();
        try (PrintWriter pw = new PrintWriter(tmpFile, "UTF-8")) {
            pw.println("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
            pw.println("<configuration>");
            pw.println("  <!-- no explicit rules, just an empty configuration -->");
            pw.println("</configuration>");
        }
        URL configUrl = tmpFile.toURI().toURL();

        // -----------------------------------------------------------------
        // 2. Build the infrastructure required by JoranConfigurator.
        // -----------------------------------------------------------------
        Context context = new ContextBase();                     // a concrete Context implementation
        JoranConfigurator configurator = new JoranConfigurator(); // concrete subclass of GenericXMLConfigurator
        configurator.setContext(context);
        configurator.setRuleStore(new SimpleRuleStore(context)); // SimpleRuleStore needs a Context

        // -----------------------------------------------------------------
        // 3. Invoke the method under test.
        // -----------------------------------------------------------------
        configurator.doConfigure(configUrl);

        // -----------------------------------------------------------------
        // 4. Verify that a Model has been built and that the root element is
        //    the expected <configuration> element.
        // -----------------------------------------------------------------
        // In Logback versions prior to 1.4 the Model is reachable via the
        // InterpretationContext held by the configurator.
        SaxEventInterpretationContext ic = (SaxEventInterpretationContext) configurator.getInterpretationContext();
        Model model = ic.getModel();
        assertNotNull("The configurator should have produced a Model instance", model);
        assertEquals("Root element name should be 'configuration'",
                "configuration", model.getElementPath().getElementName());

        // -----------------------------------------------------------------
        // 5. Ensure that no error status entries were recorded during parsing.
        // -----------------------------------------------------------------
        int highestLevel = StatusUtil.getHighestLevel(context.getStatusManager());
        // Any level >= WARN indicates a problem; successful parsing stays below WARN.
        assertTrue("Parsing should not have produced WARN/ERROR statuses",
                highestLevel < Status.WARN);
    }
}
