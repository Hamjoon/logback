package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.net.Socket;
import java.lang.reflect.Constructor;

/**
 * Tests the {@code write(byte[],int,int)} method of {@link SyslogOutputStream}.
 * The test creates a mocked {@link Socket} whose {@link Socket#getOutputStream()}
 * returns a mocked {@link OutputStream}.  The {@code SyslogOutputStream} instance
 * is created via reflection (the constructor that accepts a {@code Socket} is
 * package‑private in Logback).  The test then verifies that a call to
 * {@code write(byte[],int,int)} is correctly delegated to the underlying
 * {@code OutputStream}.
 */
public class SyslogOutputStream_write_1_STest {

    @Test
    public void testWrite() throws Exception {
        // Arrange – sample data and offsets
        byte[] data = "HelloSyslog".getBytes("UTF-8"); // 11 bytes
        int offset = 2; // points to 'l' in "Hello..."
        int len = 5;    // "lloSy"

        // Mock the underlying OutputStream and Socket
        OutputStream mockOut = Mockito.mock(OutputStream.class);
        Socket mockSocket = Mockito.mock(Socket.class);
        Mockito.when(mockSocket.getOutputStream()).thenReturn(mockOut);

        // SyslogOutputStream has a package‑private constructor that takes a Socket.
        // Use reflection to instantiate it with the mocked socket.
        Constructor<SyslogOutputStream> ctor =
                SyslogOutputStream.class.getDeclaredConstructor(Socket.class);
        ctor.setAccessible(true);
        SyslogOutputStream syslogOut = ctor.newInstance(mockSocket);

        // Act – invoke the method under test
        syslogOut.write(data, offset, len);

        // Assert – verify delegation to the mocked OutputStream
        Mockito.verify(mockOut, Mockito.times(1)).write(data, offset, len);
        Mockito.verifyNoMoreInteractions(mockOut);
    }
}
