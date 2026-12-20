package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ResilientOutputStreamBase_setContext_12_SBTest {

    @Test
    public void testSetContext() throws Exception {
        // Create a mock Context
        Context mockContext = Mockito.mock(Context.class);

        // Obtain a real‑method mock of the abstract class so that the actual
        // setContext implementation is executed.
        ResilientOutputStreamBase ros = Mockito.mock(ResilientOutputStreamBase.class,
                                                    Mockito.CALLS_REAL_METHODS);

        // --------------------------------------------------------------------
        // 1) Verify that a non‑null context is stored correctly.
        // --------------------------------------------------------------------
        ros.setContext(mockContext);

        Field ctxField = ResilientOutputStreamBase.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        Object stored = ctxField.get(ros);
        assertSame("The context field should contain the instance passed to setContext",
                   mockContext, stored);

        // --------------------------------------------------------------------
        // 2) Verify that passing null clears the field.
        // --------------------------------------------------------------------
        ros.setContext(null);
        assertNull("The context field should be null after setting a null context",
                   ctxField.get(ros));
    }
}
