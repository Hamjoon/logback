package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StatusBase_add_1_STest {

    // Simple concrete implementation of the abstract StatusBase class
    private static class TestStatus extends StatusBase {
        private final int level;
        private final String message;
        private final Throwable throwable;
        private Status origin;

        TestStatus(int level, String message, Throwable throwable) {
            this.level = level;
            this.message = message;
            this.throwable = throwable;
        }

        @Override
        public int getLevel() {
            return level;
        }

        @Override
        public String getMessage() {
            return message;
        }

        @Override
        public Throwable getThrowable() {
            return throwable;
        }

        @Override
        public void setOrigin(Status origin) {
            this.origin = origin;
        }

        @Override
        public Status getOrigin() {
            return origin;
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
