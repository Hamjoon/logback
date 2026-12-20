package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.AppenderRefModelHandler;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Unit test for {@link AppenderRefModelHandler#handle(ModelInterpretationContext, Model)}.
 * The test verifies that when the object on top of the interpretation stack implements
 * {@link AppenderAttachable}, the handler delegates to {@code attachRefencedAppenders}
 * with the correct arguments.
 */
public class AppenderRefModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the interpretation context to return an AppenderAttachable on peekObject()
        ModelInterpretationContext interpContext = Mockito.mock(ModelInterpretationContext.class);
        @SuppressWarnings("unchecked")
        AppenderAttachable<Appender<Context>> appenderAttachable = Mockito.mock(AppenderAttachable.class);
        Mockito.when(interpContext.peekObject()).thenReturn(appenderAttachable);

        // Mock the model that will be passed to the handler
        AppenderRefModel appenderRefModel = Mockito.mock(AppenderRefModel.class);

        // Mock a Context required by the handler's constructor
        Context context = Mockito.mock(Context.class);

        // Spy the handler so we can verify the protected method call
        AppenderRefModelHandler handler = Mockito.spy(new AppenderRefModelHandler(context));

        // Stub the protected method to do nothing (avoid side‑effects) and allow verification
        Mockito.doNothing()
                .when(handler)
                .attachRefencedAppenders(Mockito.eq(interpContext),
                                         Mockito.eq(appenderRefModel),
                                         Mockito.eq(appenderAttachable));

        // ----- Act -----------------------------------------------------------
        handler.handle(interpContext, appenderRefModel);

        // ----- Assert --------------------------------------------------------
        // Verify that attachRefencedAppenders was invoked exactly once with the expected arguments
        Mockito.verify(handler, Mockito.times(1))
                .attachRefencedAppenders(interpContext, appenderRefModel, appenderAttachable);
    }
}
