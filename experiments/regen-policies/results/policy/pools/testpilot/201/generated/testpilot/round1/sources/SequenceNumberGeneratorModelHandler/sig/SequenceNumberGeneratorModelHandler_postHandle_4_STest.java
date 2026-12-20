package ch.qos.logback.core.model.processor;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.SequenceNumberGeneratorModelHandler;
import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link SequenceNumberGeneratorModelHandler#postHandle(ModelInterpretationContext, Model)}.
 */
public class SequenceNumberGeneratorModelHandler_postHandle_4_STest {

    @Test
    public void testPostHandle() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a real Context and ModelInterpretationContext
        // ------------------------------------------------------------
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // ------------------------------------------------------------
        // Arrange – build a SequenceNumberGeneratorModel with the required attributes
        // ------------------------------------------------------------
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        model.setName("myGen");
        model.setClass(BasicSequenceNumberGenerator.class.getName());

        // ------------------------------------------------------------
        // Act – invoke the handler
        // ------------------------------------------------------------
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler();
        handler.postHandle(mic, model);

        // ------------------------------------------------------------
        // Assert – the generator should be stored in the MIC's object map
        // ------------------------------------------------------------
        Object stored = mic.getObjectMap().get("myGen");
        assertNotNull("Generator should be stored in the object map under its name", stored);
        assertTrue("Stored object must implement SequenceNumberGenerator",
                stored instanceof SequenceNumberGenerator);

        SequenceNumberGenerator generator = (SequenceNumberGenerator) stored;

        // ------------------------------------------------------------
        // Assert – the concrete type must be BasicSequenceNumberGenerator
        // ------------------------------------------------------------
        assertThat(generator, Matchers.instanceOf(BasicSequenceNumberGenerator.class));

        BasicSequenceNumberGenerator basicGen = (BasicSequenceNumberGenerator) generator;

        // ------------------------------------------------------------
        // Assert – the generator's context must be the same as the one we supplied
        // ------------------------------------------------------------
        assertSame("Generator's context should be the same as the MIC's context",
                context, basicGen.getContext());

        // ------------------------------------------------------------
        // Assert – the generator must have been started by the handler
        // ------------------------------------------------------------
        assertTrue("Generator should be started after postHandle", basicGen.isStarted());
    }
}
