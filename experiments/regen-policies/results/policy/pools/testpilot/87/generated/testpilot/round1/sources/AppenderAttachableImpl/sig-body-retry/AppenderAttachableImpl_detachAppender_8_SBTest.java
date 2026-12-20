package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#detachAppender(String)}.
 * The single test method covers:
 * <ul>
 *   <li>successful detachment of an existing appender</li>
 *   <li>failure when the appender name does not exist</li>
 *   <li>failure when the supplied name is {@code null}</li>
 *   <li>idempotence – a second detachment attempt for the same name returns {@code false}</li>
 * </ul>
 */
public class AppenderAttachableImpl_detachAppender_8_SBTest {

    @Test
    public void testDetachAppender() {
        // Arrange: create an attachable and a mock appender named "app1"
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("app1");
        attachable.addAppender(mockAppender);

        // Act & Assert: detach the existing appender – should succeed
        assertTrue("Existing appender should be detached", attachable.detachAppender("app1"));

        // Subsequent attempts to detach the same name must fail (already removed)
        assertFalse("Detaching the same appender again should fail", attachable.detachAppender("app1"));

        // Detach with a null name – must return false
        assertFalse("Detaching with null name should return false", attachable.detachAppender((String) null));

        // Detach a name that was never added – must return false
        assertFalse("Detaching a non‑existent appender should return false", attachable.detachAppender("missing"));
    }
}
