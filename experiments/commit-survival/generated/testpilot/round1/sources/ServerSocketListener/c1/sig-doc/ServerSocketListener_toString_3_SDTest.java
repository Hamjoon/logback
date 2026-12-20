package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ServerSocketListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ServerSocketListener_toString_3_SDTest {

    @Test
    public void testToString() {
        int testPort = 12345;
        ServerSocketListener listener = new ServerSocketListener(testPort);
        String result = listener.toString();

        assertNotNull("toString() must not return null", result);
        assertThat("toString() should contain the class name and the configured port",
                result,
                Matchers.allOf(
                        Matchers.startsWith("ServerSocketListener"),
                        Matchers.containsString(String.valueOf(testPort))
                ));
    }
}
