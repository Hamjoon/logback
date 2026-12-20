package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_recallSafeConfiguration_19_SDTest {

    @Test
    public void testRecallSafeConfiguration() throws Exception {
        // Arrange: create a mock of the abstract configurator that calls real methods
        GenericXMLConfigurator configurator = Mockito.mock(GenericXMLConfigurator.class,
                                                            Mockito.CALLS_REAL_METHODS);

        // a Context is required for many configurator operations; a mock is sufficient here
        Context mockContext = Mockito.mock(Context.class);
        configurator.setContext(mockContext);

        // Prepare a mock Model to act as the safe configuration
        Model safeModel = Mockito.mock(Model.class);

        // Inject the mock Model into the private 'safeConfiguration' field via reflection
        Field safeConfigField = GenericXMLConfigurator.class.getDeclaredField("safeConfiguration");
        safeConfigField.setAccessible(true);
        safeConfigField.set(configurator, safeModel);

        // Act: recall the safe configuration
        Model recalled = configurator.recallSafeConfiguration();

        // Assert: the recalled model is the same instance we injected
        assertSame(
                "The recalled model should be the same as the safe configuration set earlier",
                safeModel,
                recalled
        );

        // Verify that the safe configuration has been cleared after recall
        Object afterRecall = safeConfigField.get(configurator);
        assertNull(
                "The safe configuration should be cleared (null) after recall",
                afterRecall
        );
    }
}
