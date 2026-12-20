package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.ModelClassToModelHandlerLinkerBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.conditional.ElseModelHandler;
import ch.qos.logback.core.model.processor.conditional.IfModelHandler;
import ch.qos.logback.core.model.processor.conditional.ThenModelHandler;
import ch.qos.logback.core.sift.SiftModelHandler;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.processor.ImportModelHandler;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.processor.PropertyModelHandler;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.ArgumentCaptor;
import static org.mockito.Mockito.*;

public class ModelClassToModelHandlerLinkerBase_sealModelFilters_2_STest {

    /** Concrete subclass exposing the protected method for testing. */
    private static class TestLinker extends ModelClassToModelHandlerLinkerBase {
        TestLinker(Context ctx) {
            super(ctx);
        }

        void callSeal(DefaultProcessor dp) {
            sealModelFilters(dp);
        }
    }

    @Test
    public void testSealModelFilters() {
        // Arrange
        Context mockContext = mock(Context.class);
        DefaultProcessor mockProcessor = mock(DefaultProcessor.class);

        // Act
        new TestLinker(mockContext).callSeal(mockProcessor);

        // Assert – verify that a representative set of model‑handler pairs were added.
        verify(mockProcessor, atLeastOnce())
                .addModelHandler(eq(IfModel.class), any());

        verify(mockProcessor, atLeastOnce())
                .addModelHandler(eq(ThenModel.class), any());

        verify(mockProcessor, atLeastOnce())
                .addModelHandler(eq(ElseModel.class), any());

        verify(mockProcessor, atLeastOnce())
                .addModelHandler(eq(ImportModel.class), any());

        verify(mockProcessor, atLeastOnce())
                .addModelHandler(eq(PropertyModel.class), any());

        verify(mockProcessor, atLeastOnce())
                .addModelHandler(eq(SiftModel.class), any());

        // Capture all registrations to ensure a plausible total number.
        ArgumentCaptor<Class<?>> classCaptor = ArgumentCaptor.forClass(Class.class);
        ArgumentCaptor<Object> handlerCaptor = ArgumentCaptor.forClass(Object.class);
        verify(mockProcessor, atLeast(10)).addModelHandler(classCaptor.capture(), handlerCaptor.capture());

        // The captured classes should contain the ones we verified above.
        assertThat(classCaptor.getAllValues(), Matchers.hasItems(
                IfModel.class,
                ThenModel.class,
                ElseModel.class,
                ImportModel.class,
                PropertyModel.class,
                SiftModel.class
        ));
    }
}
