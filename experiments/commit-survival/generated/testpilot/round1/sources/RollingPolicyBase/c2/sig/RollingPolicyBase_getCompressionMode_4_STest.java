package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

public class RollingPolicyBase_getCompressionMode_4_STest {

    @Test
    public void testGetCompressionMode() {
        // ----- default (no pattern) -----
        RollingPolicyBase defaultPolicy = Mockito.mock(RollingPolicyBase.class, Mockito.CALLS_REAL_METHODS);
        defaultPolicy.setContext(new ContextBase());
        assertEquals(CompressionMode.NONE, defaultPolicy.getCompressionMode());

        // ----- .gz suffix -----
        RollingPolicyBase gzPolicy = Mockito.mock(RollingPolicyBase.class, Mockito.CALLS_REAL_METHODS);
        gzPolicy.setContext(new ContextBase());
        gzPolicy.setFileNamePattern(new FileNamePattern("log-%d{yyyy-MM-dd}.gz", gzPolicy.getContext()));
        assertEquals(CompressionMode.GZ, gzPolicy.getCompressionMode());

        // ----- .zip suffix -----
        RollingPolicyBase zipPolicy = Mockito.mock(RollingPolicyBase.class, Mockito.CALLS_REAL_METHODS);
        zipPolicy.setContext(new ContextBase());
        zipPolicy.setFileNamePattern(new FileNamePattern("log-%d{yyyy-MM-dd}.zip", zipPolicy.getContext()));
        assertEquals(CompressionMode.ZIP, zipPolicy.getCompressionMode());

        // ----- no compression suffix (e.g., .txt) -----
        RollingPolicyBase txtPolicy = Mockito.mock(RollingPolicyBase.class, Mockito.CALLS_REAL_METHODS);
        txtPolicy.setContext(new ContextBase());
        txtPolicy.setFileNamePattern(new FileNamePattern("log-%d{yyyy-MM-dd}.txt", txtPolicy.getContext()));
        assertEquals(CompressionMode.NONE, txtPolicy.getCompressionMode());
    }
}
