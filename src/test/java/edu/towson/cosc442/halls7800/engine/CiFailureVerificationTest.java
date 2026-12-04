package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.fail;

import org.junit.jupiter.api.Test;

class CiFailureVerificationTest {

    @Test
    void intentionalFailureForCiVerification() {
        fail("Intentional failure to verify CI failure handling.");
    }
}
