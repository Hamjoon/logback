package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.NOPSiftModelHandler;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class NOPSiftModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws ModelHandlerException {
        // Arrange: create the handler and mock collaborators
        NOPSiftModelHandler handler = new NOPSiftModelHandler();
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        Model model = mock(Model.class);

        // Act: invoke the method under test
        handler.handle(mic, model);

        // Assert: the method should be a no‑op – no interactions with the mocks and no exception
        verifyZeroInteractions(mic, model);
    }
}
