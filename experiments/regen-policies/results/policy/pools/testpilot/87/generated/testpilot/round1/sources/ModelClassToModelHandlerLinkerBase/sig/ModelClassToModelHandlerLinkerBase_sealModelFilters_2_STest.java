package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.ModelClassToModelHandlerLinkerBase;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.conditional.ElseModelHandler;
import ch.qos.logback.core.model.processor.conditional.IfModelHandler;
import ch.qos.logback.core.model.processor.conditional.ThenModelHandler;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the protected {@code sealModelFilters(DefaultProcessor)} method of
 * {@link ModelClassToModelHandlerLinkerBase}. The test creates a concrete
 * subclass that exposes the method, invokes it with a Mockito mock of
 * {@link DefaultProcessor}, and verifies that the expected model‑handler
 * registrations are performed.
 */
public class ModelClassToModelHandlerLinkerBase_sealModelFilters_2_STest {

    /**
     * Concrete subclass exposing the protected {@code sealModelFilters} method.
     */
    private static class TestableLinker extends ModelClassToModelHandlerLinkerBase {
        void invokeSealModelFilters(DefaultProcessor processor) {
            sealModelFilters(processor);
        }
    }

    @Test
    public void testSealModelFilters() {
        // Arrange: a mock DefaultProcessor and the testable linker.
        DefaultProcessor mockProcessor = mock(DefaultProcessor.class);
        TestableLinker linker = new TestableLinker();

        // Act: invoke the protected method via the subclass.
        linker.invokeSealModelFilters(mockProcessor);

        // Assert: verify that the expected model‑handler pairs were registered.
        // The method name in DefaultProcessor that registers a handler is
        // assumed to be {@code addModelHandler(Class, Object)}.
        verify(mockProcessor).addModelHandler(eq(IfModel.class), any(IfModelHandler.class));
        verify(mockProcessor).addModelHandler(eq(ThenModel.class), any(ThenModelHandler.class));
        verify(mockProcessor).addModelHandler(eq(ElseModel.class), any(ElseModelHandler.class));

        // No other interactions should have occurred.
        verifyNoMoreInteractions(mockProcessor);
    }
}
