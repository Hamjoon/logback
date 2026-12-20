package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StatusBase_add_1_STest {

    // Simple concrete implementation of the abstract StatusBase class.
    // It simply forwards the constructor arguments to the superclass.
    private static class TestStatus extends StatusBase {
        TestStatus(int level, String message, Throwable throwable) {
            // The fourth argument (origin) is set to null because the origin will be
            // assigned by the add(...) method when the status is attached to a parent.
            super(level, message, null, throwable);
        }
    }

    @Test
    public void testAdd() {
        // Arrange: create a parent status and a child status
        TestStatus parent = new TestStatus(0, "parent", null);
        TestStatus child = new TestStatus(1, "child", null);

        // Act: add the child to the parent
        parent.add(child);

        // Assert: the child should be present in the parent's children list
        assertThat(parent.getCopyOfStatusList(), hasItem(child));

        // Assert: the child's origin should be set to the parent
        assertThat(child.getOrigin(), is((Status) parent));
    }
}
