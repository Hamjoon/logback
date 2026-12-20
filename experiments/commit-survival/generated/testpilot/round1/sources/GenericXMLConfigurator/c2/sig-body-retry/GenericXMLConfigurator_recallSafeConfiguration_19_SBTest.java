package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.InputStream;

/**
 * Test for {@link GenericXMLConfigurator#recallSafeConfiguration()}.
 *
 * The original test failed because {@code GenericXMLConfigurator} is abstract
 * and cannot be instantiated directly, and the constant {@code SAFE_JORAN_CONFIGURATION}
 * is not defined in that class.  The fix creates an anonymous concrete subclass
 * that implements the required abstract method and uses the literal key
 * {@code "SAFE_JORAN_CONFIGURATION"} which is the key used internally by
 * {@code recallSafeConfiguration()}.
 */
public class GenericXMLConfigurator_recallSafeConfiguration_19_SBTest {

    @Test
    public void testRecallSafeConfiguration() {
        // Arrange: create a mock Context and a concrete configurator instance
        Context mockContext = Mockito.mock(Context.class);
        GenericXMLConfigurator configurator = new GenericXMLConfigurator() {
            // The only abstract method in GenericXMLConfigurator; not needed for this test.
            @Override
            protected Model buildModel(InputStream is) {
                return null;
            }
        };
        configurator.setContext(mockContext);

        // Create a dummy Model to be returned by the context
        Model dummyModel = Mockito.mock(Model.class);

        // Stub the context to return the dummy model for the safe configuration key
        Mockito.when(mockContext.getObject("SAFE_JORAN_CONFIGURATION"))
               .thenReturn(dummyModel);

        // Act & Assert: first call should return the stored model
        Model firstResult = configurator.recallSafeConfiguration();
        assertSame("The returned model should be the one stored in the context",
                   dummyModel, firstResult);

        // Change the stub to simulate absence of a stored configuration
        Mockito.when(mockContext.getObject("SAFE_JORAN_CONFIGURATION"))
               .thenReturn(null);

        // Act & Assert: second call should return null when no safe configuration is present
        Model secondResult = configurator.recallSafeConfiguration();
        assertNull("When no safe configuration is stored, recallSafeConfiguration should return null",
                   secondResult);
    }
}
