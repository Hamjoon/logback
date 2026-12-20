package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StatusBase#getOrigin()}.
 */
public class StatusBase_getOrigin_8_STest {

    @Test
    public void testGetOriginWhenNull() {
        // origin not supplied → should be null
        StatusBase status = new StatusBase(0, "test", null) {
            @Override
            public void add(Status status) {
                // no‑op for testing
            }
        };
        assertNull("Origin should be null when not provided", status.getOrigin());
    }

    @Test
    public void testGetOriginWithConcreteObject() {
        Object origin = new Object();
        StatusBase status = new StatusBase(0, "test", origin) {
            @Override
            public void add(Status status) {
                // no‑op for testing
            }
        };
        assertSame("Origin should be the same object that was set", origin, status.getOrigin());
    }

    @Test
    public void testGetOriginWithMockitoMock() {
        Object mockOrigin = Mockito.mock(Object.class);
        StatusBase status = new StatusBase(0, "test", mockOrigin) {
            @Override
            public void add(Status status) {
                // no‑op for testing
            }
        };
        assertSame("Origin should be the mock object that was set", mockOrigin, status.getOrigin());
    }
}
