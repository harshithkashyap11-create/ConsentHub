package com.consenthub.policy;

public record PolicyDecision(boolean allowed, String reason) {
    public static PolicyDecision allow() { return new PolicyDecision(true, "ALLOW"); }
    public static PolicyDecision deny(String reason) { return new PolicyDecision(false, reason); }
}
