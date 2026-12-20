package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;
import org.xml.sax.InputSource;

import java.io.StringReader;

import static org.junit.Assert.assertTrue;

/**
 * Test for {@link GenericXMLConfigurator#processModel(Model)}.
 */
public class GenericXMLConfigurator_processModel_16_STest {

    @Test
    public void testProcessModel() throws Exception {
        // ------------------------------------------------------------
        // 1. Prepare a very small XML configuration model.
        // ------------------------------------------------------------
        String xml = "<configuration></configuration>";
        SaxEventRecorder recorder = new SaxEventRecorder();
        recorder.record(new InputSource(new StringReader(xml)));
        Model model = recorder.getModel();

        // ------------------------------------------------------------
        // 2. Set up the configurator with a fresh context.
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(context);

        // ------------------------------------------------------------
        // 3. Invoke the method under test.
        // ------------------------------------------------------------
        configurator.processModel(model);

        // ------------------------------------------------------------
        // 4. Verify that processing completed without error status.
        //    The highest status level should be lower than ERROR.
        // ------------------------------------------------------------
        int highestLevel = StatusUtil.getHighestLevel(context);
        assertTrue("Expected no error status after processing the model", highestLevel < StatusUtil.ERROR);
    }
}
