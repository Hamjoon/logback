package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class SaxEventRecorder_resolveEntity_1_SBTest {

    @Test
    public void testResolveEntity() throws SAXException, IOException {
        // ------------------------------------------------------------
        // Arrange – mock a Context and its StatusManager so we can
        // capture the warnings emitted by SaxEventRecorder.
        // ------------------------------------------------------------
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // SaxEventRecorder extends ContextAwareBase, therefore we can
        // set the mocked Context on it.
        SaxEventRecorder recorder = new SaxEventRecorder();
        recorder.setContext(mockContext);

        // ------------------------------------------------------------
        // Act – invoke the method under test.
        // ------------------------------------------------------------
        String publicId = "public-id";
        String systemId = "system-id";
        InputSource source = recorder.resolveEntity(publicId, systemId);

        // ------------------------------------------------------------
        // Assert – the InputSource must contain a single space character.
        // ------------------------------------------------------------
        assertNotNull("InputSource must not be null", source);
        InputStream is = source.getByteStream();
        assertNotNull("InputStream inside InputSource must not be null", is);
        byte[] bytes = is.readAllBytes();
        assertEquals("InputSource must contain exactly one byte", 1, bytes.length);
        assertEquals("The byte must be a space character", ' ', bytes[0]);

        // ------------------------------------------------------------
        // Assert – three warning messages must have been added to the
        // StatusManager with the expected contents.
        // ------------------------------------------------------------
        // Capture the Status objects that were added.
        @SuppressWarnings("unchecked")
        org.mockito.ArgumentCaptor<Status> captor = org.mockito.ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(3)).add(captor.capture());

        List<Status> captured = captor.getAllValues();
        assertThat("Exactly three warnings should be recorded", captured, hasSize(3));

        // Verify each expected warning appears (order is not important).
        boolean docTypeWarn = captured.stream()
                .anyMatch(s -> s.getMessage() != null && s.getMessage().contains("Document Type Declaration"));
        boolean disallowedWarn = captured.stream()
                .anyMatch(s -> s.getMessage() != null && s.getMessage().contains("disallowed"));
        boolean returningWarn = captured.stream()
                .anyMatch(s -> s.getMessage() != null && s.getMessage().contains("returning contents"));

        assertTrue("Warning about Document Type Declaration must be present", docTypeWarn);
        assertTrue("Warning about disallowed external DTD must be present", disallowedWarn);
        assertTrue("Warning about returning contents must be present", returningWarn);
    }
}
