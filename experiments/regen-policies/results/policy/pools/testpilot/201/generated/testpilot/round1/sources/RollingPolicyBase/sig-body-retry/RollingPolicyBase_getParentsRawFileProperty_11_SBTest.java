package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link RollingPolicyBase#getParentsRawFileProperty()}.
 */
public class RollingPolicyBase_getParentsRawFileProperty_11_SBTest {

    @Test
    public void testGetParentsRawFileProperty() {
        // Arrange: create a mock FileAppender that returns a known raw file property
        @SuppressWarnings("unchecked")
        FileAppender<Object> mockAppender = Mockito.mock(FileAppender.class);
        Mockito.when(mockAppender.rawFileProperty()).thenReturn("myRawFileProperty");

        // Create a concrete instance of the abstract RollingPolicyBase
        RollingPolicyBase rollingPolicy = new RollingPolicyBase() {
            @Override
            public void start() { /* no‑op */ }

            @Override
            public void stop() { /* no‑op */ }

            @Override
            public void rollover() { /* no‑op */ }

            // Required abstract method from RollingPolicyBase
            @Override
            public String getActiveFileName() {
                // Not needed for this test; returning null is sufficient
                return null;
            }
        };
        // Set the mocked parent
        rollingPolicy.setParent(mockAppender);

        // Act: invoke the method under test
        String actual = rollingPolicy.getParentsRawFileProperty();

        // Assert: the returned value matches the mock's stubbed value
        assertEquals("myRawFileProperty", actual);
        // Verify that the mock's method was indeed called
        Mockito.verify(mockAppender).rawFileProperty();
    }
}
