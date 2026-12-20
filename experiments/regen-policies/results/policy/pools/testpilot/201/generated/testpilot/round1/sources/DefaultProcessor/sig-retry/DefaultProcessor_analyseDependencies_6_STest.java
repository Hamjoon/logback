package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Test for {@link DefaultProcessor#analyseDependencies(Model)}.
 * The test simply verifies that the protected method can be invoked
 * on a minimal {@link Model} instance without throwing an exception.
 */
public class DefaultProcessor_analyseDependencies_6_STest {

    @Test
    public void testAnalyseDependencies() {
        try {
            // Mock the required constructor arguments
            Context dummyContext = Mockito.mock(Context.class);
            ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);

            // Create a concrete instance of DefaultProcessor using the required constructor
            DefaultProcessor processor = new DefaultProcessor(dummyContext, mic);

            // Build a very small model hierarchy – a NamedComponentModel is a concrete Model subclass
            NamedComponentModel model = new NamedComponentModel();
            model.setName("testComponent");

            // Use reflection to access the protected method
            Method analyseMethod = DefaultProcessor.class
                    .getDeclaredMethod("analyseDependencies", Model.class);
            analyseMethod.setAccessible(true);

            // Invoke the method – the test passes if no exception is thrown
            analyseMethod.invoke(processor, model);

            // If we reach this point the method behaved as expected
            assertTrue(true);
        } catch (Exception e) {
            // Any exception means the test has failed
            fail("Invocation of analyseDependencies threw an exception: " + e);
        }
    }
}
