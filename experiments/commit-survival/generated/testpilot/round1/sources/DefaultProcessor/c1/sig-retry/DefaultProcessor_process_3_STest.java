package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Unit test for {@link DefaultProcessor#process(Model)}.
 *
 * The test verifies that when a {@link NamedComponentModel} supplies a {@link ModelHandlerFactoryMethod},
 * the object created by the factory method receives the same {@link Context} that is
 * set on the {@link DefaultProcessor}. This is the core responsibility of the
 * {@code DefaultProcessor}.
 */
public class DefaultProcessor_process_3_STest {

    @Test
    public void testProcess() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a mock Context and inject it into the processor
        // -----------------------------------------------------------------
        Context mockContext = mock(Context.class);
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        DefaultProcessor processor = new DefaultProcessor(mockContext, mic);

        // ---------------------------------------------------------------
        // Arrange – create a dummy component that should receive the Context
        // ---------------------------------------------------------------
        // We use a real subclass of ContextAwareBase so that setContext() is
        // a concrete method we can verify via a spy.
        class DummyComponent extends ContextAwareBase {
            // no additional behaviour required for the test
        }
        DummyComponent realComponent = new DummyComponent();
        DummyComponent componentSpy = spy(realComponent);

        // ---------------------------------------------------------------
        // Arrange – mock the ModelHandlerFactoryMethod to return the component
        // ---------------------------------------------------------------
        ModelHandlerFactoryMethod factoryMethod = mock(ModelHandlerFactoryMethod.class);
        when(factoryMethod.getObject()).thenReturn(componentSpy);

        // ---------------------------------------------------------------
        // Arrange – mock a NamedComponentModel to return the factory method
        // ---------------------------------------------------------------
        NamedComponentModel mockModel = mock(NamedComponentModel.class);
        when(mockModel.getModelHandlerFactoryMethod()).thenReturn(factoryMethod);
        // The processor iterates over children; we provide an empty list.
        when(mockModel.getChildren()).thenReturn(Collections.emptyList());

        // ---------------------------------------------------------------
        // Act – invoke the method under test
        // ---------------------------------------------------------------
        processor.process(mockModel);

        // ---------------------------------------------------------------
        // Assert – the component should have received the same Context
        // ---------------------------------------------------------------
        verify(componentSpy, times(1)).setContext(mockContext);
        assertSame(mockContext, componentSpy.getContext());

        // Verify that the factory method was asked for its object exactly once
        verify(factoryMethod, times(1)).getObject();

        // Verify that the processor queried the model for its factory method
        verify(mockModel, times(1)).getModelHandlerFactoryMethod();
        // The processor may call getChildren() even if there are none
        verify(mockModel, atLeastOnce()).getChildren();
    }
}
