package com.kosign.lrep.web;

import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * Refuses to start the server on anything but a loopback address (ADR-001 Decision 4, REQ-NF-SEC-001). Without an
 * explicit {@code server.address} Tomcat would listen on every interface, so a missing value is refused too.
 */
public final class LoopbackBindingGuard {

    /**
     * @param address the configured {@code server.address}
     * @throws IllegalStateException when the address is missing or not loopback
     */
    public void verify(String address) {
        if (address == null || address.isBlank()) {
            throw new IllegalStateException("server.address must be set to 127.0.0.1 (loopback only).");
        }
        InetAddress a;
        try {
            // numeric literals only: a host name would need a DNS lookup that could point anywhere
            if (!address.matches("[0-9.]+|\\[?[0-9a-fA-F:]+]?")) {
                throw new IllegalStateException("server.address must be a loopback IP address, not a host name.");
            }
            a = InetAddress.getByName(address.replace("[", "").replace("]", ""));
        } catch (UnknownHostException e) {
            throw new IllegalStateException("server.address is not a valid IP address.");
        }
        if (!a.isLoopbackAddress()) {
            throw new IllegalStateException("server.address must be a loopback address; LREP listens on this machine only.");
        }
    }
}
