package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link RollingPolicyBase#getParentsRawFileProperty()}.
 */
public class RollingPolicyBase_getParentsRawFileProperty_10_SBTest {

    @Test
    public void testGetParentsRawFileProperty() {
        // Arrange: create a mock FileAppender that returns a known rawFileProperty value.
        @SuppressWarnings("unchecked")
        FileAppender<Object> mockAppender = Mockito.mock(FileAppender.class);
        Mockito.when(mockAppender.rawFileProperty()).thenReturn("myRawFile");

        // Create a concrete instance of the abstract RollingPolicyBase.
        RollingPolicyBase policy = new RollingPolicyBase() {
            @Override
            public void start() {
                // no‑op
            }

            @Override
            public void stop() {
                // no‑op
            }

            @Override
            public boolean isStarted() {
                return true;
            }
        };

        // Inject the mocked parent.
        policy.setParent(mockAppender);

        // Act: invoke the method under test.
        String actual = policy.getParentsRawFileProperty();

        // Assert: the returned value should be the one supplied by the mock.
        assertEquals("myRawFile", actual);
    }
}
