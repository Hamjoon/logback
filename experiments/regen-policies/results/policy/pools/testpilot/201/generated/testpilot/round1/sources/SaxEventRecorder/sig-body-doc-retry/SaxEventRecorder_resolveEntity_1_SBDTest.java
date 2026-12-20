package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.xml.sax.InputSource;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SaxEventRecorder_resolveEntity_1_SBDTest {

    @Test
    public void testResolveEntity() throws IOException {
        // Arrange: create a recorder with a context that can capture status messages
        ContextBase context = new ContextBase();
        // SaxEventRecorder does not have a no‑arg constructor; use the constructor that accepts a Context
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        // The context is already set via the constructor, but calling setContext again is harmless
        recorder.setContext(context);

        // Act: invoke the method under test
        InputSource source = recorder.resolveEntity("somePublicId", "someSystemId");

        // Assert: the returned InputSource must contain a single space character
        assertNotNull("InputSource should not be null", source);
        try (InputStream is = source.getByteStream()) {
            assertNotNull("ByteStream should not be null", is);
            byte[] bytes = is.readAllBytes();
            String content = new String(bytes, StandardCharsets.UTF_8);
            assertEquals("Returned content should be a single space", " ", content);
        }

        // Assert: three warning messages must have been added to the status manager
        assertThat("Exactly three status entries expected",
                context.getStatusManager().getCopyOfStatusList(),
                hasSize(3));

        // Verify each warning message contains the expected text
        assertThat(context.getStatusManager().getCopyOfStatusList().get(0).getMessage(),
                containsString("Document Type Declaration (DOCTYPE) with external file reference is"));
        assertThat(context.getStatusManager().getCopyOfStatusList().get(1).getMessage(),
                containsString("disallowed to prevent Server-Side Request Forgery (SSRF) attacks."));
        assertThat(context.getStatusManager().getCopyOfStatusList().get(2).getMessage(),
                containsString("returning contents of SYSTEM someSystemId as a white space"));
    }
}
