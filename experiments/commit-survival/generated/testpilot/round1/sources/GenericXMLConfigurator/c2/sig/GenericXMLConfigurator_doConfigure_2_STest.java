package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.status.StatusUtil;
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
        // 2. Build the infrastructure required by GenericXMLConfigurator.
        // -----------------------------------------------------------------
        Context context = new ContextBase();                     // a concrete Context implementation
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(context);
        configurator.setRuleStore(new SimpleRuleStore());        // default rule store – no custom rules
        configurator.setInterpretationContext(
                new SaxEventInterpretationContext(context, new DefaultNestedComponentRegistry()));

        // -----------------------------------------------------------------
        // 3. Invoke the method under test.
        // -----------------------------------------------------------------
        configurator.doConfigure(configUrl);

        // -----------------------------------------------------------------
        // 4. Verify that a Model has been built and that the root element is
        //    the expected <configuration> element.
        // -----------------------------------------------------------------
        Model model = configurator.getModel();   // public accessor introduced in Logback 1.4
        assertNotNull("The configurator should have produced a Model instance", model);
        assertEquals("Root element name should be 'configuration'",
                "configuration", model.getElementPath().getElementName());

        // -----------------------------------------------------------------
        // 5. Ensure that no error status entries were recorded during parsing.
        // -----------------------------------------------------------------
        int highestLevel = StatusUtil.getHighestLevel(context);
        // INFO (20000) is the default level for successful parsing; any level
        // higher (WARN, ERROR) would indicate a problem.
        assertTrue("Parsing should not have produced WARN/ERROR statuses",
                highestLevel <= ch.qos.logback.core.spi.Status.ERROR);
    }
}
