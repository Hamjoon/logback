package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests that {@link DynamicConverter#addWarn(String)} correctly forwards the warning
 * to its internal {@link ContextAwareBase} (the {@code cab} field).
 */
public class DynamicConverter_addWarn_12_SBTest {

    /**
     * Concrete subclass of {@link DynamicConverter} that exposes the protected {@code cab}
     * field for inspection.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return null; // not needed for this test
        }

        /** Expose the internal ContextAwareBase so the test can inspect its status manager. */
        public ContextAwareBase getCab() {
            return this.cab;
        }
    }

    @Test
    public void testAddWarn() {
        // Arrange: create a concrete converter and give it a fresh context.
        TestDynamicConverter converter = new TestDynamicConverter();
        Context ctx = new ContextBase();
        converter.setContext(ctx);

        // Act: add a warning message.
        String warningMessage = "test warning message";
        converter.addWarn(warningMessage);

        // Assert: the warning should be recorded in the cab's status manager.
        List<Status> statusList = converter.getCab()
                                            .getStatusManager()
                                            .getCopyOfStatusList();

        // Exactly one status should have been added.
        assertThat(statusList, Matchers.hasSize(1));

        Status status = statusList.get(0);
        // It must be a WarnStatus with the same message we supplied.
        assertTrue("Status should be a WarnStatus", status instanceof WarnStatus);
        assertThat(status.getMessage(), Matchers.equalTo(warningMessage));
    }
}
