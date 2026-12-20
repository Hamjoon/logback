package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.sift.SiftProcessor;
import org.junit.Test;

import static org.junit.Assert.*;

public class AppenderFactoryUsingSiftModelTest {

    /**
     * Helper method that builds a minimal {@link ModelInterpretationContext}
     * backed by a real {@link ContextBase}.  The method also creates an empty
     * {@link Model} that can be used as a sift model.
     */
    private ModelInterpretationContext createParentMic() {
        Context context = new ContextBase();
        return new ModelInterpretationContext(context);
    }

    /**
     * Helper that creates a very simple sift model – just an empty {@link SiftModel}
     * instance.  The content of the model is irrelevant for the tests that verify
     * the behaviour of {@link AppenderFactoryUsingSiftModel} itself.
     */
    private Model createSimpleSiftModel() {
        SiftModel siftModel = new SiftModel();
        siftModel.setTag("sift");
        return siftModel;
    }

    /**
     * Verify that the constructor stores a *duplicate* of the supplied sift model.
     * The duplicate must be a different object (reference) but must contain the
     * same structural data (tag, sub‑models, …).
     */
    @Test
    public void testConstructorCopiesSiftModel() {
        Model original = createSimpleSiftModel();
        Model sub = new Model();
        sub.setTag("sub");
        original.addSubModel(sub);

        ModelInterpretationContext parentMic = createParentMic();
        String discriminatingKey = "testKey";

        AppenderFactoryUsingSiftModel<Object> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, original, discriminatingKey);

        // The stored model must not be the same reference…
        Model stored = factory.getSiftModel();
        assertNotSame("Factory must store a duplicate of the original model", original, stored);

        // …but it must contain the same tag and sub‑model structure.
        assertEquals("Tag must be preserved in the duplicate", original.getTag(), stored.getTag());
        assertEquals("Number of sub‑models must be preserved",
                original.getSubModels().size(), stored.getSubModels().size());
        assertEquals("Sub‑model tag must be preserved",
                original.getSubModels().get(0).getTag(),
                stored.getSubModels().get(0).getTag());
    }

    /**
     * The {@code getSiftingModelProcessor} method must return a non‑null
     * {@link SiftProcessor} whose internal {@link ModelInterpretationContext}
     * is correctly initialised (i.e. it is not the same object as the parent
     * mic and it overrides {@code hasDependers} to always return {@code true}).
     */
    @Test
    public void testGetSiftingModelProcessorCreatesProcessor() {
        ModelInterpretationContext parentMic = createParentMic();
        Model siftModel = createSimpleSiftModel();
        AppenderFactoryUsingSiftModel<Object> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, siftModel, "key");

        SiftProcessor<Object> processor = factory.getSiftingModelProcessor("someValue");
        assertNotNull("Processor must not be null", processor);

        // The processor must hold a ModelInterpretationContext that is *different*
        // from the parent one (a copy is created in the method under test).
        ModelInterpretationContext childMic = processor.getModelInterpretationContext();
        assertNotSame("Child MIC must be a different instance from parent", parentMic, childMic);

        // The overridden hasDependers method always returns true – we can verify it
        // indirectly by calling it and expecting true.
        assertTrue("hasDependers must return true for any argument",
                childMic.hasDependers("anyName"));
    }

    /**
     * When the sift model does **not** define any {@code <appender>} element,
     * {@code buildAppender} must return {@code null}.  The test uses the minimal
     * empty sift model created by {@link #createSimpleSiftModel()}.
     */
    @Test
    public void testBuildAppenderReturnsNullWhenNoAppenderDefined() throws JoranException {
        ModelInterpretationContext parentMic = createParentMic();
        Model emptySiftModel = createSimpleSiftModel(); // no AppenderModel inside

        AppenderFactoryUsingSiftModel<Object> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, emptySiftModel, "key");

        Context context = new ContextBase();
        Appender<Object> appender = factory.buildAppender(context, "value");

        assertNull("When no <appender> is defined, buildAppender should return null", appender);
    }

    /**
     * Passing a {@code null} discriminating value leads to a {@link NullPointerException}
     * when the implementation tries to add the substitution property.  This test
     * confirms that the exception is thrown and therefore validates the error
     * handling path.
     */
    @Test(expected = NullPointerException.class)
    public void testBuildAppenderThrowsExceptionOnNullDiscriminatingValue() throws JoranException {
        ModelInterpretationContext parentMic = createParentMic();
        Model siftModel = createSimpleSiftModel();

        AppenderFactoryUsingSiftModel<Object> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, siftModel, "key");

        Context context = new ContextBase();
        // The method is expected to throw NPE because discriminatingValue is null.
        factory.buildAppender(context, null);
    }

    /**
     * Verify that {@code getSiftModel} simply returns the internal model
     * (the duplicate created in the constructor).  The test also checks that
     * subsequent modifications of the returned model do **not** affect the
     * original model supplied to the constructor – proving that the internal
     * state is isolated.
     */
    @Test
    public void testGetSiftModelIsolation() {
        Model original = createSimpleSiftModel();
        ModelInterpretationContext parentMic = createParentMic();
        AppenderFactoryUsingSiftModel<Object> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, original, "key");

        Model retrieved = factory.getSiftModel();

        // Change the retrieved model – it must not impact the original.
        retrieved.setTag("changed");
        assertNotEquals("Changing the retrieved model must not affect the original",
                original.getTag(), retrieved.getTag());
    }
}
