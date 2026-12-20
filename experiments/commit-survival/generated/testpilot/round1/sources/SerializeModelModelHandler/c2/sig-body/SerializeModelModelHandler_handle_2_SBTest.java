package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import org.mockito.Mockito;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests {@link SerializeModelModelHandler#handle(ch.qos.logback.core.model.processor.ModelInterpretationContext, Model)}.
 */
public class SerializeModelModelHandler_handle_2_SBTest {

    // A thin test‑specific subclass that captures the interactions we want to verify.
    private static class TestHandler extends SerializeModelModelHandler {
        String writtenFile;
        Model writtenModel;
        String infoMessage;

        @Override
        protected void writeModel(String file, Model model) {
            this.writtenFile = file;
            this.writtenModel = model;
        }

        @Override
        protected void addInfo(String msg) {
            this.infoMessage = msg;
        }

        @Override
        protected void addWarn(String msg) {
            // no‑op for the purpose of this test
        }
    }

    @Test
    public void testHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Mock the interpretation context
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Model topModel = Mockito.mock(Model.class);
        SerializeModelModel serializeModel = Mockito.mock(SerializeModelModel.class);

        // configuratorHint == null → we go into the normal flow
        Mockito.when(mic.getConfiguratorHint()).thenReturn(null);
        // top model is present
        Mockito.when(mic.getTopModel()).thenReturn(topModel);
        // subst() just returns its argument (no variable substitution needed)
        Mockito.when(mic.subst(Mockito.anyString()))
               .thenAnswer(invocation -> invocation.getArgument(0));
        // No explicit file attribute → default file name must be generated
        Mockito.when(serializeModel.getFile()).thenReturn(null);

        // Handler under test
        TestHandler handler = new TestHandler();
        // a dummy Context is required by the base class; a mock is sufficient
        Context dummyContext = Mockito.mock(Context.class);
        handler.setContext(dummyContext);

        // ----- act -----------------------------------------------------------
        handler.handle(mic, serializeModel);

        // ----- assert --------------------------------------------------------
        // The handler should have attempted to write the model
        assertNotNull("writeModel should have been called with a file name", handler.writtenFile);
        // The generated file name must start with the expected prefix and end with the expected suffix
        assertTrue("File name should start with 'logback-'", handler.writtenFile.startsWith("logback-"));
        assertTrue("File name should end with the model config extension ('.xml')",
                handler.writtenFile.endsWith(".xml"));
        // The model passed to writeModel must be the top model from the context
        assertSame("The model written should be the top model from the context", topModel, handler.writtenModel);
        // An informational message about using the default destination must have been logged
        assertNotNull("An info message should have been recorded", handler.infoMessage);
        assertThat(handler.infoMessage,
                Matchers.containsString("For model serialization, using default file destination"));
    }
}
