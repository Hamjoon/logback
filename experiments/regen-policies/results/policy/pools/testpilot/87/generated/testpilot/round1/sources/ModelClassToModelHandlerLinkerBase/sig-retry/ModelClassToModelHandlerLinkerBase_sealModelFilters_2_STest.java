package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.ModelClassToModelHandlerLinkerBase;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.conditional.ElseModelHandler;
import ch.qos.logback.core.model.processor.conditional.IfModelHandler;
import ch.qos.logback.core.model.processor.conditional.ThenModelHandler;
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
     * The superclass requires a {@link Context} instance, so we forward a mock
     * context to the super‑constructor.
     */
    private static class TestableLinker extends ModelClassToModelHandlerLinkerBase {
        TestableLinker(Context context) {
            super(context);
        }

        void invokeSealModelFilters(DefaultProcessor processor) {
            sealModelFilters(processor);
        }
    }

    @Test
    public void testSealModelFilters() {
        // Arrange: a mock Context, a mock DefaultProcessor and the testable linker.
        Context mockContext = mock(Context.class);
        DefaultProcessor mockProcessor = mock(DefaultProcessor.class);
        TestableLinker linker = new TestableLinker(mockContext);

        // Act: invoke the protected method via the subclass.
        linker.invokeSealModelFilters(mockProcessor);

        // Assert: verify that the expected model‑handler pairs were registered.
        // The {@code addModelHandler} method is generic; using the raw {@code any()}
        // matcher avoids generic‑type‑resolution problems.
        verify(mockProcessor).addModelHandler(eq(IfModel.class), any());
        verify(mockProcessor).addModelHandler(eq(ThenModel.class), any());
        verify(mockProcessor).addModelHandler(eq(ElseModel.class), any());

        // No other interactions should have occurred.
        verifyNoMoreInteractions(mockProcessor);
    }
}
