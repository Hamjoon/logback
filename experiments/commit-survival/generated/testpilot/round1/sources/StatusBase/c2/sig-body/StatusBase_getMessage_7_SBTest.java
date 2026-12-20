package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.List;

public class StatusBase_getMessage_7_SBTest {

    @Test
    public void testGetMessage() {
        // Test with a non‑null message
        StatusBase statusWithMessage = new StatusBase(0, "test message", null) {
            @Override
            public void add(Status status) {
                // no‑op for this test
            }

            @Override
            public List<Status> getCopyOfStatusList() {
                return Collections.emptyList();
            }
        };
        assertEquals("test message", statusWithMessage.getMessage());

        // Test with a null message
        StatusBase statusWithNullMessage = new StatusBase(0, null, null) {
            @Override
            public void add(Status status) {
                // no‑op for this test
            }

            @Override
            public List<Status> getCopyOfStatusList() {
                return Collections.emptyList();
            }
        };
        assertNull(statusWithNullMessage.getMessage());
    }
}
