package com.unifiedteststudio.etltestingide.etl.mismatch;

public class MismatchRecord {
    public String sourceCol;
    public String targetCol;
    public String expectedVal;
    public String actualVal;

    public MismatchRecord(String s, String t, String e, String a) {
        sourceCol = s;
        targetCol = t;
        expectedVal = e;
        actualVal = a;
    }
}