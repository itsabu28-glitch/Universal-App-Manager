package com.itsabu.universalappmanager;

import org.junit.Test;
import static org.junit.Assert.*;

public class IntegrityVerifierTest {
    @Test public void calculatesKnownSha256() throws Exception {
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
                IntegrityVerifier.sha256("abc".getBytes("UTF-8")));
    }

    @Test public void comparesDigestCaseInsensitively() {
        assertTrue(IntegrityVerifier.equalsDigest("AABB", "aabb"));
    }

    @Test public void rejectsNullDigest() {
        assertFalse(IntegrityVerifier.equalsDigest(null, "aabb"));
        assertFalse(IntegrityVerifier.equalsDigest("aabb", null));
    }

    @Test public void rejectsDifferentDigest() {
        assertFalse(IntegrityVerifier.equalsDigest("aabb", "aabc"));
    }
}
