package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import static org.junit.Assert.assertNull;

/**
 * Tests the {@link IncludeAction#end(SaxEventInterpretationContext, String)} method.
 *
 * The test creates a temporary, minimal Logback configuration file, pushes an {@link IncludeModel}
 * containing the file name onto a {@link SaxEventInterpretationContext}, and then invokes {@code end}.
 * The expectation is that no {@link ActionException} is thrown and the included configuration is
 * processed successfully.
 */
public class IncludeAction_end_2_STest {

    /**
     * A very small stub implementation of {@link SaxEventInterpreter}. All methods are no‑ops because
     * the {@link IncludeAction} under test does not depend on any interpreter behaviour for this
     * particular scenario.
     */
    private static class DummyInterpreter implements SaxEventInterpreter {
        @Override public void addImplicitModel(Object model) {}
        @Override public void addModel(Object model) {}
        @Override public void addModel(Object model, int i) {}
        @Override public void addModel(Object model, String s) {}
        @Override public void addModel(Object model, String s, int i) {}
    }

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
        SaxEventInterpreter interpreter = new DummyInterpreter();
        SaxEventInterpretationContext seic = new SaxEventInterpretationContext(context, interpreter);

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
        // The action needs a context; normally the interpreter would set it, but we do it manually.
        action.setContext(context);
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
