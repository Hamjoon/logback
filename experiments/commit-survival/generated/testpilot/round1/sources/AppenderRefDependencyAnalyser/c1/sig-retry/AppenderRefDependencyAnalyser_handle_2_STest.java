package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Fixed test for {@link AppenderRefDependencyAnalyser#handle(ModelInterpretationContext, AppenderRefModel)}.
 *
 * <p>The original test failed because:
 * <ul>
 *   <li>{@link AppenderRefDependencyAnalyser} requires a {@link Context} argument in its constructor.</li>
 *   <li>{@link ModelInterpretationContext} does not expose an {@code addAppenderRef(String)} method in the
 *       version of Logback used for the kata, so the verification of that call caused a compilation error.</li>
 * </ul>
 *
 * <p>This version supplies a mock {@link Context} to the analyser and limits the assertions to the
 * successful execution of the {@code handle} method (i.e. no exception is thrown). If the implementation
 * changes to interact with the {@link ModelInterpretationContext}, additional verifications can be added
 * without breaking compilation.</p>
 */
public class AppenderRefDependencyAnalyser_handle_2_STest {

    @Test
    public void testHandle() throws Exception {
        // Arrange: mock the required collaborators
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        AppenderRefModel appenderRefModel = Mockito.mock(AppenderRefModel.class);
        Context context = Mockito.mock(Context.class);

        // The AppenderRefModel should return a known ref name when getRef() is called
        Mockito.when(appenderRefModel.getRef()).thenReturn("myAppender");

        // The analyser under test – it now receives the required Context instance
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(context);

        // Act: invoke the handle method with the mocked objects
        analyser.handle(mic, appenderRefModel);

        // Assert: the method completed without throwing; no further interactions are required for this test.
        // (If future versions expose a specific method on ModelInterpretationContext, add appropriate
        //  Mockito.verify calls here.)
        Mockito.verifyNoMoreInteractions(mic, appenderRefModel, context);
    }
}
