package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

public class AppenderAttachableImpl_detachAppender_7_SBTest {

    @Test
    public void testDetachAppender() {
        // Create the object under test
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        // Create a mock appender
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = (Appender<String>) Mockito.mock(Appender.class);

        // 1. Detaching a null appender must return false
        // Cast null to the specific Appender type to avoid overload ambiguity
        assertFalse("Detaching null should return false",
                attachable.detachAppender((Appender<String>) null));

        // 2. Detaching an appender that has never been attached must return false
        assertFalse("Detaching non‑attached appender should return false",
                attachable.detachAppender(mockAppender));

        // 3. Attach the mock appender and then detach it – should succeed
        attachable.addAppender(mockAppender);
        assertTrue("Detaching an attached appender should return true",
                attachable.detachAppender(mockAppender));

        // 4. After successful detachment the internal list must be empty
        // The iterator() method is defined in the AppenderAttachable interface;
        // we cast to that interface to make the method visible to the compiler.
        assertThat("Appender list should be empty after detachment",
                ((AppenderAttachable<String>) attachable).iterator().hasNext(),
                is(false));

        // 5. Detaching the same appender again must return false
        assertFalse("Detaching an already detached appender should return false",
                attachable.detachAppender(mockAppender));
    }
}
