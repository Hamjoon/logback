package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.MockInitialContextFactory;
import ch.qos.logback.core.testUtil.MockInitialContext;
import org.junit.Test;
import org.mockito.Mockito;

import javax.naming.Context;
import java.util.Hashtable;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class MockInitialContextFactory_getInitialContext_2_SBTest {

    @Test
    public void testGetInitialContext() throws Exception {
        // Arrange: create a mock MockInitialContext (which implements Context) and inject it
        // into the factory's static field "mic". Using the concrete type avoids the
        // IllegalArgumentException that occurs when trying to assign a generic Context mock.
        MockInitialContext mockContext = Mockito.mock(MockInitialContext.class);

        Field micField = MockInitialContextFactory.class.getDeclaredField("mic");
        micField.setAccessible(true);
        // the field is static, so the target object is null
        micField.set(null, mockContext);

        // Act: call getInitialContext with an empty environment
        MockInitialContextFactory factory = new MockInitialContextFactory();
        Hashtable<String, String> env = new Hashtable<>();
        Context returnedContext = factory.getInitialContext(env);

        // Assert: the returned context is the same mock we injected
        assertNotNull("Returned context should not be null", returnedContext);
        assertSame("Returned context should be the injected mock", mockContext, returnedContext);

        // Also verify that subsequent calls return the same instance
        Context secondCall = factory.getInitialContext(new Hashtable<>());
        assertSame("Subsequent calls should return the same context instance", mockContext, secondCall);
    }
}
