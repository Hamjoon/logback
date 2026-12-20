package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class RollingPolicyBase_getParentsRawFileProperty_10_SBTest {

    @Test
    public void testGetParentsRawFileProperty() {
        // Arrange: create a mock FileAppender that returns a known rawFileProperty value
        @SuppressWarnings("unchecked")
        FileAppender<Object> mockAppender = (FileAppender<Object>) Mockito.mock(FileAppender.class);
        Mockito.when(mockAppender.rawFileProperty()).thenReturn("CUSTOM_FILE");

        // Act: instantiate a concrete RollingPolicyBase and set the mocked parent
        RollingPolicyBase policy = new RollingPolicyBase() {
            @Override
            public void rollover() {
                // no‑op for test
            }

            @Override
            public String getActiveFileName() {
                // dummy implementation required by the abstract class
                return "active.log";
            }
        };
        policy.setParent(mockAppender);
        String actual = policy.getParentsRawFileProperty();

        // Assert: the method should delegate to the parent’s rawFileProperty()
        assertEquals("CUSTOM_FILE", actual);
        Mockito.verify(mockAppender).rawFileProperty();
    }
}
