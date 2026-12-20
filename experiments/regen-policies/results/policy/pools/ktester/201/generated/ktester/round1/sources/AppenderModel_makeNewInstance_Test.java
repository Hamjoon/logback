package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AppenderModel_makeNewInstance_Test {

    @Test
    void makeNewInstance_returnsNewAppenderModelInstance() {
        // given: an existing AppenderModel instance
        AppenderModel original = new AppenderModel();
        // when: makeNewInstance is invoked
        AppenderModel newInstance = original.makeNewInstance();
        // then: a non‑null, distinct AppenderModel instance is returned
        assertNotNull(newInstance, "The new instance should not be null");
        assertTrue(newInstance instanceof AppenderModel, "The returned object should be of type AppenderModel");
        assertNotSame(original, newInstance, "The new instance should be a different object from the original");
    }
}
