package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Unit test for {@link DefaultProcessor#process(Model)}.
 *
 * The test verifies that when a {@link Model} supplies a {@link ModelHandlerFactoryMethod},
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
        DefaultProcessor processor = new DefaultProcessor();
        processor.setContext(mockContext);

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
        @SuppressWarnings("unchecked")
        ModelHandlerFactoryMethod<DummyComponent> factoryMethod = mock(ModelHandlerFactoryMethod.class);
        when(factoryMethod.getObject()).thenReturn(componentSpy);

        // ---------------------------------------------------------------
        // Arrange – mock the Model to return the factory method and no children
        // ---------------------------------------------------------------
        Model mockModel = mock(Model.class);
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
        // Additionally, ensure that the component's context is indeed the mockContext
        assertSame(mockContext, componentSpy.getContext());

        // Verify that the factory method was asked for its object exactly once
        verify(factoryMethod, times(1)).getObject();

        // Verify that the processor queried the model for its factory method
        verify(mockModel, times(1)).getModelHandlerFactoryMethod();
        // No children, so getChildren should be called (processor may call it)
        verify(mockModel, atLeastOnce()).getChildren();
    }
}
