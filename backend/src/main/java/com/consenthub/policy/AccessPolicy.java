package com.consenthub.policy;

@FunctionalInterface
public interface AccessPolicy { PolicyDecision evaluate(PolicyContext context); }
