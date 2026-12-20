package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class AppenderAttachableImpl_addAppender_1_SBTest {

    @Test
    public void testAddAppender() {
        // create the object under test
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // -----------------------------------------------------------------
        // 1) verify that a null argument is rejected with IllegalArgumentException
        // -----------------------------------------------------------------
        try {
            attachable.addAppender(null);
            fail("Expected IllegalArgumentException when adding a null appender");
        } catch (IllegalArgumentException e) {
            // expected – nothing to do
        }

        // -----------------------------------------------------------------
        // 2) add a mock appender and verify that it is stored
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = Mockito.mock(Appender.class);
        attachable.addAppender(mockAppender);

        COWArrayList<Appender<Object>> list = getAppenderList(attachable);
        assertEquals("Appender list should contain exactly one element after first add", 1, list.size());
        assertSame("Stored appender should be the same instance that was added", mockAppender, list.get(0));

        // -----------------------------------------------------------------
        // 3) add the same appender again – the list must still contain only one element
        // -----------------------------------------------------------------
        attachable.addAppender(mockAppender);
        list = getAppenderList(attachable);
        assertEquals("Adding the same appender again must not duplicate it", 1, list.size());
    }

    /**
     * Helper that uses reflection to obtain the protected {@code appenderList}
     * field from {@link AppenderAttachableImpl}. This avoids depending on any
     * public accessor that might change in future versions.
     */
    @SuppressWarnings("unchecked")
    private static COWArrayList<Appender<Object>> getAppenderList(AppenderAttachableImpl<Object> attachable) {
        try {
            java.lang.reflect.Field f = AppenderAttachableImpl.class.getDeclaredField("appenderList");
            f.setAccessible(true);
            return (COWArrayList<Appender<Object>>) f.get(attachable);
        } catch (Exception e) {
            throw new AssertionError("Unable to access appenderList via reflection", e);
        }
    }
}
