package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#detachAppender(String)}.
 */
public class AppenderAttachableImpl_detachAppender_8_SBDTest {

    @Test
    public void testDetachAppender() {
        // Arrange: create an attachable and two mock appenders.
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        @SuppressWarnings("unchecked")
        Appender<Object> appenderA = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(appenderA.getName()).thenReturn("A");

        @SuppressWarnings("unchecked")
        Appender<Object> appenderB = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(appenderB.getName()).thenReturn("B");

        // Add both appenders.
        attachable.addAppender(appenderA);
        attachable.addAppender(appenderB);

        // Act & Assert: remove an existing appender.
        boolean removedA = attachable.detachAppender("A");
        assertTrue("Appender with name \"A\" should be removed", removedA);

        // Only appender B should remain.
        Iterable<Appender<Object>> remainingIterables = () -> attachable.iteratorForAppenders();
        assertThat(remainingIterables, iterableWithSize(1));
        assertEquals("B", attachable.iteratorForAppenders().next().getName());

        // Act & Assert: attempt to remove a non‑existent appender.
        boolean removedC = attachable.detachAppender("C");
        assertFalse("Detaching a non‑existent appender should return false", removedC);
        // List size must stay unchanged.
        assertThat(remainingIterables, iterableWithSize(1));

        // Act & Assert: null name should be ignored.
        // Cast null to String to avoid overload ambiguity.
        boolean removedNull = attachable.detachAppender((String) null);
        assertFalse("Detaching with a null name should return false", removedNull);
        assertThat(remainingIterables, iterableWithSize(1));
    }
}
