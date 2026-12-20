package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.SocketAddress;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class AbstractSocketAppender_append_3_STest {

    @Test
    public void testAppend() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a transformer that simply returns the UTF‑8 bytes of the string
        @SuppressWarnings("unchecked")
        PreSerializationTransformer<String> transformer = Mockito.mock(PreSerializationTransformer.class);
        Mockito.when(transformer.transform("hello")).thenReturn("hello".getBytes(StandardCharsets.UTF_8));

        // a concrete (anonymous) subclass that disables real networking
        AbstractSocketAppender<String> appender = new AbstractSocketAppender<String>() {
            @Override
            protected void connect() {
                // no real socket connection
            }

            @Override
            public String getRemoteHost() {
                return "localhost";
            }

            @Override
            public int getPort() {
                return 0;
            }

            @Override
            public InetAddress getRemoteAddress() {
                return null;
            }

            @Override
            public SocketAddress getRemoteSocketAddress() {
                return null;
            }

            @Override
            public String getRemoteHostString() {
                return "localhost";
            }

            @Override
            public String getRemotePortString() {
                return "0";
            }

            @Override
            public String getRemoteAddressString() {
                return null;
            }

            @Override
            public String getRemoteSocketAddressString() {
                return null;
            }

            @Override
            protected PreSerializationTransformer<String> getPST() {
                // supply the mocked transformer
                return transformer;
            }
        };

        // prepare a ByteArrayOutputStream to capture what the appender writes
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // use reflection to set the private 'outputStream' field
        Field outField = AbstractSocketAppender.class.getDeclaredField("outputStream");
        outField.setAccessible(true);
        outField.set(appender, baos);

        // start the appender so that isStarted() returns true
        appender.start();

        // ----- act -----------------------------------------------------------
        appender.append("hello");

        // ----- assert --------------------------------------------------------
        String written = baos.toString(StandardCharsets.UTF_8.name());
        assertEquals("hello", written);
    }
}
