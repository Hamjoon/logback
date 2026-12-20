package ch.qos.logback.core.model;

import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import org.junit.jupiter.api.Test;

class SiftModel_makeNewInstance_Test {

    /**
     * Simple subclass exposing the protected method for testing purposes.
     */
    private static class TestableSiftModel extends SiftModel {

        /**
         * Calls the protected {@code makeNewInstance()} of {@link SiftModel}.
         */
        SiftModel invokeMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    void makeNewInstance_returnsNewSiftModelInstance() {
        // given
        TestableSiftModel original = new TestableSiftModel();
        // when
        SiftModel newInstance = original.invokeMakeNewInstance();
        // then
        assertNotNull(newInstance, "The created instance should not be null");
        assertNotSame(original, newInstance, "makeNewInstance should return a different object than the caller");
        assertEquals(SiftModel.class, newInstance.getClass(), "The returned object should be exactly of type SiftModel");
    }

    /**
     * Ensure that an anonymous subclass of {@link SiftModel} which inherits the
     * protected method still receives a proper {@link SiftModel} instance.
     *
     * The anonymous subclass exposes the method via a public wrapper.
     */
//     @Test
//     void makeNewInstance_viaAnonymousSubclass_returnsProperInstance() {
//         // given: an anonymous subclass that simply forwards the call
//         SiftModel anonymous = new SiftModel() {
// 
//             /**
//              * Public wrapper to expose the protected method.
//              */
//             public SiftModel invokeMakeNewInstance() {
//                 return super.makeNewInstance();
//             }
//         };
//         // when: invoke the public wrapper via reflection (the compile‑time type SiftModel
//         // does not declare the method)
//         Method method = anonymous.getClass().getMethod("invokeMakeNewInstance");
//         SiftModel newInstance = (SiftModel) method.invoke(anonymous);
//         // then
//         assertNotNull(newInstance, "The created instance should not be null");
//         assertEquals(SiftModel.class, newInstance.getClass(), "The returned object should be exactly of type SiftModel");
//         // The anonymous instance itself is also a SiftModel, but we expect a *new* one
//         assertNotSame(anonymous, newInstance, "The new instance should not be the same reference as the anonymous subclass instance");
//     }
}