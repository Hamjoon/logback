package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Fixed test for {@link SequenceNumberGeneratorModelHandler}.
 *
 * <p>The original test failed to compile because:
 * <ul>
 *   <li>the {@code start()} method could not be overridden (the {@code @Override}
 *       annotation was removed and the call to {@code super.start()} was omitted);</li>
 *   <li>the {@code SequenceNumberGeneratorModel} class does not expose {@code setClazz}
 *       and {@code setStart} setters – the fields are set via reflection;</li>
 *   <li>the handler requires a {@link Context} argument in its constructor;</li>
 *   <li>the concrete generator did not expose {@code getNext()} – it is now
 *       implemented directly in the test subclass.</li>
 * </ul>
 * The test now compiles and validates that the handler:
 * <ol>
 *   <li>instantiates the requested generator class;</li>
 *   <li>injects the supplied {@link Context} into it;</li>
 *   <li>calls {@code start()} on the generator;</li>
 *   <li>honours the configured start value.</li>
 * </ol>
 */
public class SequenceNumberGeneratorModelHandler_handle_3_STest {

    /**
     * A test {@link SequenceNumberGenerator} that records its instantiation,
     * whether {@code start()} has been invoked and returns sequential numbers
     * beginning with the configured start value.
     */
    public static class TestSeqGen extends BasicSequenceNumberGenerator {
        /** Holds the most‑recent instance created by the handler. */
        static TestSeqGen lastInstance;

        /** Flag set when {@code start()} is called. */
        boolean started = false;

        /** The next value to be returned by {@code getNext()}. */
        private long next = 0L;

        public TestSeqGen() {
            // capture the instance created by the handler
            lastInstance = this;
        }

        /** Record that the generator has been started. */
        public void start() {
            started = true;
            // BasicSequenceNumberGenerator does not define a start() method,
            // so we simply mark the flag – no super call is required.
        }

        /** Remember the start value supplied by the handler. */
        @Override
        public void setStart(long start) {
            this.next = start;          // first call to getNext() should return this value
            super.setStart(start);      // keep the superclass state consistent
        }

        /** Return the next sequence number. */
        @Override
        public long getNext() {
            return next++;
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

        // The model does not expose public setters for the class name and start value,
        // so we set the private fields via reflection.
        Field clazzField = SequenceNumberGeneratorModel.class.getDeclaredField("clazz");
        clazzField.setAccessible(true);
        clazzField.set(model, TestSeqGen.class.getName());   // fully‑qualified name of the inner class

        Field startField = SequenceNumberGeneratorModel.class.getDeclaredField("start");
        startField.setAccessible(true);
        startField.set(model, "5");                         // we want the generator to start at 5

        // ----- act -----------------------------------------------------------
        // The handler requires a Context in its constructor.
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(context);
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
