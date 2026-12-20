package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ViewStatusMessagesServletBase_abbreviatedOrigin_6_STest {

    @Test
    public void testAbbreviatedOrigin() {
        // Create a real‑method mock of the abstract servlet base class
        ViewStatusMessagesServletBase servlet = Mockito.mock(
                ViewStatusMessagesServletBase.class,
                Mockito.CALLS_REAL_METHODS);

        // 1. Origin is null → should return null (the current implementation returns null)
        Status nullOriginStatus = Mockito.mock(Status.class);
        Mockito.when(nullOriginStatus.getOrigin()).thenReturn(null);
        assertNull("When origin is null the method should return null", servlet.abbreviatedOrigin(nullOriginStatus));

        // 2. Origin without a dot → should be returned unchanged
        Status simpleOriginStatus = Mockito.mock(Status.class);
        Mockito.when(simpleOriginStatus.getOrigin()).thenReturn("MyClass");
        assertEquals("MyClass", servlet.abbreviatedOrigin(simpleOriginStatus));

        // 3. Origin with package qualifiers → should be abbreviated to the simple class name
        Status dottedOriginStatus = Mockito.mock(Status.class);
        Mockito.when(dottedOriginStatus.getOrigin()).thenReturn("com.example.MyClass");
        assertEquals("MyClass", servlet.abbreviatedOrigin(dottedOriginStatus));
    }
}
