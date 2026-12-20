package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import org.junit.Test;
import static org.junit.Assert.fail;
import org.mockito.Mockito;

/**
 * Tests the {@code analyseDependencies(Model)} method of {@link DefaultProcessor}.
 * The method is {@code protected}, therefore we expose it via an anonymous subclass.
 */
public class DefaultProcessor_analyseDependencies_6_STest {

    @Test
    public void testAnalyseDependencies() {
        // Create an anonymous subclass that makes the protected method public
        DefaultProcessor processor = new DefaultProcessor() {
            public void exposeAnalyseDependencies(Model model) {
                analyseDependencies(model);
            }
        };

        // --------------------------------------------------------------------
        // 1. Model with a null ModelHandlerFactoryMethod – the method should
        //    simply return without throwing any exception.
        // --------------------------------------------------------------------
        Model modelWithNullFactory = Mockito.mock(Model.class);
        Mockito.when(modelWithNullFactory.getModelHandlerFactoryMethod()).thenReturn(null);
        try {
            processor.exposeAnalyseDependencies(modelWithNullFactory);
        } catch (Exception e) {
            fail("analyseDependencies threw an exception when the factory method was null: " + e);
        }

        // --------------------------------------------------------------------
        // 2. Model with a non‑null (mocked) ModelHandlerFactoryMethod – the method
        //    should still complete without throwing.  We do not assert any
        //    side‑effects because the internal contract of analyseDependencies
        //    is not part of the public API; we only verify that it tolerates a
        //    typical factory method object.
        // --------------------------------------------------------------------
        Model modelWithFactory = Mockito.mock(Model.class);
        ModelHandlerFactoryMethod mockFactory = Mockito.mock(ModelHandlerFactoryMethod.class);
        Mockito.when(modelWithFactory.getModelHandlerFactoryMethod()).thenReturn(mockFactory);
        try {
            processor.exposeAnalyseDependencies(modelWithFactory);
        } catch (Exception e) {
            fail("analyseDependencies threw an exception with a non‑null factory method: " + e);
        }
    }
}
