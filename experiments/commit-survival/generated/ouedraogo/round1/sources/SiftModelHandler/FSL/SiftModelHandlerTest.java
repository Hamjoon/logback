package ch.qos.logback.core.sift;
import ch.qos.logback.core.model.Model;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SiftModelHandlerTest {

    /**
     * A thin wrapper around {@link SiftModelHandler} that captures calls to
     * {@code addError(String)}.  The original implementation stores the message
     * in the {@link ch.qos.logback.core.spi.StatusManager} obtained from the
     * {@link Context}.  By overriding the method we avoid having to create a
     * full {@code Context} implementation while still being able to assert on
     * the error messages produced by the handler.
     */
    private static class TestableSiftModelHandler extends SiftModelHandler {
        private final List<String> errors = new ArrayList<>();

        public TestableSiftModelHandler(Context context) {
            super(context);
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }

        public List<String> getErrors() {
            return errors;
        }
    }

    /**
     * Helper that creates a {@link ModelInterpretationContext} with a {@code null}
     * {@link Context}.  The handler never accesses the context directly – it only
     * uses the object stack – so a null context is sufficient for the tests.
     */
    private ModelInterpretationContext newMic() {
        return new ModelInterpretationContext((Context) null);
    }

    @Test
    public void testHandle_NoAppenderModelsAddsError() throws ModelHandlerException {
        // Arrange
        TestableSiftModelHandler handler = new TestableSiftModelHandler(null);
        ModelInterpretationContext mic = newMic();

        // A SiftModel with **no** sub‑models.
        SiftModel siftModel = new SiftModel();

        // Act
        handler.handle(mic, siftModel);

        // Assert
        List<String> errors = handler.getErrors();
        assertEquals("Exactly one error should be recorded", 1, errors.size());
        assertTrue("Error message should mention missing nested appenders",
                errors.get(0).contains("No nested appenders found within the <sift> element"));
        assertTrue("Model must be marked as skipped", siftModel.isSkipped());
    }

    @Test
    public void testHandle_MultipleAppenderModelsAddsError() throws ModelHandlerException {
        // Arrange
        TestableSiftModelHandler handler = new TestableSiftModelHandler(null);
        ModelInterpretationContext mic = newMic();

        // A SiftModel containing two AppenderModel instances.
        SiftModel siftModel = new SiftModel();
        siftModel.addSubModel(new AppenderModel());
        siftModel.addSubModel(new AppenderModel());

        // Act
        handler.handle(mic, siftModel);

        // Assert
        List<String> errors = handler.getErrors();
        assertEquals("Exactly one error should be recorded", 1, errors.size());
        String expectedFragment = "Only and only one appender can be nested the <sift> element in SiftingAppender. See also ";
        assertTrue("Error message should contain the ONE_AND_ONLY_ONE_URL fragment",
                errors.get(0).contains(expectedFragment));
        assertTrue("Error should contain the constant URL",
                errors.get(0).contains(SiftModelHandler.ONE_AND_ONLY_ONE_URL));
        assertTrue("Model must be marked as skipped", siftModel.isSkipped());
    }

    @Test
    public void testHandle_ExactlyOneAppenderButUnexpectedObjectAddsError() throws ModelHandlerException {
        // Arrange
        TestableSiftModelHandler handler = new TestableSiftModelHandler(null);
        ModelInterpretationContext mic = newMic();

        // Push an object that is *not* a SiftingAppenderBase.
        String unexpected = "I am not a SiftingAppenderBase";
        mic.pushObject(unexpected);

        // SiftModel with exactly one AppenderModel.
        SiftModel siftModel = new SiftModel();
        siftModel.addSubModel(new AppenderModel());

        // Act
        handler.handle(mic, siftModel);

        // Assert
        List<String> errors = handler.getErrors();
        assertEquals("Exactly one error should be recorded", 1, errors.size());
        String expectedMsg = "Unexpected object " + unexpected;
        assertEquals("Error message should match the unexpected object message", expectedMsg, errors.get(0));
        assertTrue("Model must be marked as skipped", siftModel.isSkipped());
    }

    @Test
    public void testComputeAppenderModelCountCountsOnlyAppenderModels() throws Exception {
        // This test uses reflection to call the private helper method
        // {@code computeAppenderModelCount} and verifies that it counts only
        // instances of {@link AppenderModel}.

        // Arrange
        TestableSiftModelHandler handler = new TestableSiftModelHandler(null);
        SiftModel siftModel = new SiftModel();

        // Add a mixture of models: two AppenderModel and one generic Model.
        siftModel.addSubModel(new AppenderModel());
        siftModel.addSubModel(new AppenderModel());

        // A plain Model (cannot be instantiated directly because Model is concrete,
        // so we use an anonymous subclass).
        Model genericModel = new Model() {};
        siftModel.addSubModel(genericModel);

        // Use reflection to make the private method accessible.
        java.lang.reflect.Method method = SiftModelHandler.class
                .getDeclaredMethod("computeAppenderModelCount", SiftModel.class);
        method.setAccessible(true);

        // Act
        long count = (Long) method.invoke(handler, siftModel);

        // Assert
        assertEquals("Only the two AppenderModel instances should be counted", 2L, count);
    }
}
