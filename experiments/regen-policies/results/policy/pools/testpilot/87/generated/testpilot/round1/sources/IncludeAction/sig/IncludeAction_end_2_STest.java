package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Tests the {@link IncludeAction#end(SaxEventInterpretationContext, String)} method.
 *
 * The test creates a temporary, minimal Logback configuration file, pushes an {@link IncludeModel}
 * containing the file name onto a {@link SaxEventInterpretationContext}, and then invokes {@code end}.
 * The expectation is that no {@link ActionException} is thrown and the included configuration is
 * processed successfully.
 */
public class IncludeAction_end_2_STest {

    @Test
    public void testEnd() throws IOException, ActionException, JoranException {
        // --------------------------------------------------------------------
        // 1. Create a temporary, minimal Logback configuration file.
        // --------------------------------------------------------------------
        File tempConfig = File.createTempFile("logback-test-", ".xml");
        tempConfig.deleteOnExit();
        try (FileWriter fw = new FileWriter(tempConfig)) {
            fw.write("<configuration></configuration>");
        }

        // --------------------------------------------------------------------
        // 2. Set up the Logback context and the interpretation context.
        // --------------------------------------------------------------------
        ContextBase context = new ContextBase();
        SaxEventInterpretationContext seic = new SaxEventInterpretationContext(context);

        // --------------------------------------------------------------------
        // 3. Create an IncludeModel, set the file attribute and push it onto the
        //    interpretation context's model stack (the same way the parser would).
        // --------------------------------------------------------------------
        IncludeModel includeModel = new IncludeModel();
        includeModel.setFile(tempConfig.getAbsolutePath());
        seic.pushModel(includeModel);

        // --------------------------------------------------------------------
        // 4. Invoke the method under test.
        // --------------------------------------------------------------------
        IncludeAction action = new IncludeAction();
        // The method should complete without throwing an exception.
        action.end(seic, "include");

        // --------------------------------------------------------------------
        // 5. Verify that the model stack has been cleaned up (the IncludeModel
        //    should have been popped).  The peekModel() method returns null
        //    when the stack is empty.
        // --------------------------------------------------------------------
        assertNull("Model stack should be empty after end()", seic.peekModel());
    }
}
