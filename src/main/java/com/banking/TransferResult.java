package com.banking;

/** Rezultatet e mundshme të një transferi, në një vend të vetëm. */
public final class TransferResult {

    public static final String SUCCESS = "SUCCESS";
    public static final String INVALID_AMOUNT = "INVALID_AMOUNT";
    public static final String SAME_ACCOUNT = "SAME_ACCOUNT";
    public static final String SOURCE_ACCOUNT_NOT_FOUND = "SOURCE_ACCOUNT_NOT_FOUND";
    public static final String DESTINATION_ACCOUNT_NOT_FOUND = "DESTINATION_ACCOUNT_NOT_FOUND";
    public static final String INSUFFICIENT_FUNDS = "INSUFFICIENT_FUNDS";
    public static final String TRANSFER_FAILED = "TRANSFER_FAILED";

    private TransferResult() {
    }
}
