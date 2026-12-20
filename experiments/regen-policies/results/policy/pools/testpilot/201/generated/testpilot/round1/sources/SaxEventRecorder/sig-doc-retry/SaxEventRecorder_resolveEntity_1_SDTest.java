package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import java.io.IOException;
import java.io.InputStream;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SaxEventRecorder_resolveEntity_1_SDTest {

    @Test
    public void testResolveEntity() throws SAXException, IOException {
        // -----------------------------------------------------------------
        // Arrange – create a mock Context and a mock StatusManager so we can
        // verify that the recorder logs a warning when an external entity is
        // requested.
        // -----------------------------------------------------------------
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // ContextAwareImpl is the concrete implementation used by SaxEventRecorder.
        // The constructor requires a Context and a name (any non‑null String).
        ContextAwareImpl contextAware = new ContextAwareImpl(mockContext, "test");

        // The class under test. SaxEventRecorder expects a Context, not a
        // ContextAwareImpl, so we pass the mock Context directly.
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);

        // -----------------------------------------------------------------
        // Act – invoke resolveEntity with a dummy external DTD URL.
        // -----------------------------------------------------------------
        String publicId = null;
        String systemId = "http://example.com/illegal.dtd";
        InputSource inputSource = recorder.resolveEntity(publicId, systemId);

        // -----------------------------------------------------------------
        // Assert – the method must return a non‑null InputSource whose
        // underlying stream is empty (i.e. no external DTD is read).
        // -----------------------------------------------------------------
        assertNotNull("InputSource must not be null", inputSource);

        // The implementation returns a ByteArrayInputStream containing zero bytes.
        InputStream byteStream = inputSource.getByteStream();
        assertNotNull("Byte stream must be non‑null", byteStream);
        assertEquals("Byte stream must be empty", -1, byteStream.read());

        // -----------------------------------------------------------------
        // Verify – a warning status should have been added to the status
        // manager indicating that external entities are disallowed.
        // -----------------------------------------------------------------
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, atLeastOnce()).add(statusCaptor.capture());

        boolean warningFound = statusCaptor.getAllValues().stream()
                .anyMatch(s -> s.getMessage().contains("External entity") &&
                               s.getMessage().contains("disallowed"));
        assertTrue("A warning about disallowed external entity should be logged", warningFound);
    }
}
