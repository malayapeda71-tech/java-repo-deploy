package com.retirementtrust.model;

/** All money-movement event types recorded in the transaction ledger. */
public enum TransactionType {
    DEPOSIT,
    SIP,
    INTEREST,
    WITHDRAWAL,
    PENALTY
}
