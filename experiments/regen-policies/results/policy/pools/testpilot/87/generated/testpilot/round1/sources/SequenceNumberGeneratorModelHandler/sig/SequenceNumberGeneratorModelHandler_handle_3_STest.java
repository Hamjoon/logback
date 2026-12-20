package ch.qos.logback.core.model.processor;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;

public class SequenceNumberGeneratorModelHandler_handle_3_STest {

    /**
     * A test SequenceNumberGenerator that records its instantiation and whether {@code start()}
     * has been invoked. It also inherits the normal {@code BasicSequenceNumberGenerator}
     * behaviour so we can verify that the configured start value is honoured.
     */
    public static class TestSeqGen extends BasicSequenceNumberGenerator {
        static TestSeqGen lastInstance;
        boolean started = false;

        public TestSeqGen() {
            // capture the instance created by the handler
            lastInstance = this;
        }

        @Override
        public void start() {
            started = true;
            super.start();
        }
    }

    @Test
    public void testHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a real Context (ContextBase) is sufficient for the handler
        Context context = new ContextBase();

        // mock the ModelInterpretationContext – we only need getContext()
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.getContext()).thenReturn(context);

        // build a SequenceNumberGeneratorModel that points to our test class
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        model.setClazz(TestSeqGen.class.getName()); // fully‑qualified name of the inner class
        model.setStart("5");                       // we want the generator to start at 5

        // ----- act -----------------------------------------------------------
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler();
        handler.handle(mic, model);

        // ----- assert ---------------------------------------------------------
        // the handler should have instantiated our TestSeqGen
        TestSeqGen gen = TestSeqGen.lastInstance;
        assertNotNull("The SequenceNumberGenerator should have been instantiated", gen);

        // start() must have been called by the handler
        assertTrue("The generator's start() method should have been invoked", gen.started);

        // the generator must have received the same Context instance
        assertSame("The generator's context should be the one supplied by the MIC",
                context, gen.getContext());

        // the configured start value (5) should be honoured – the first call to getNext()
        // returns the start value.
        assertEquals("The generator should start counting from the configured value",
                5L, gen.getNext());
    }
}
