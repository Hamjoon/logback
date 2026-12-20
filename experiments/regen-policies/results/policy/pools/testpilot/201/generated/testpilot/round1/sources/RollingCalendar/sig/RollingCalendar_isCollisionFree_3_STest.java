package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link RollingCalendar#isCollisionFree()}.
 */
public class RollingCalendar_isCollisionFree_3_STest {

    @Test
    public void testIsCollisionFree() {
        // Mock a ContextAwareBase – RollingCalendar needs a context for its constructor.
        ContextAwareBase mockContext = Mockito.mock(ContextAwareBase.class);

        // Create the RollingCalendar instance.
        RollingCalendar rc = new RollingCalendar(mockContext);

        // 1. A date pattern that does NOT contain a '/' should be collision‑free.
        rc.setDatePattern("yyyy-MM-dd");
        assertTrue("Pattern without '/' should be collision‑free", rc.isCollisionFree());

        // 2. A date pattern that contains a '/' (i.e. creates sub‑directories) is NOT collision‑free.
        rc.setDatePattern("yyyy/MM/dd");
        assertFalse("Pattern with '/' should NOT be collision‑free", rc.isCollisionFree());
    }
}
