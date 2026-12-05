package com.example.Project2.enums;

public enum APIResponseCode {
    SUCCESS("SUCCESS", "Thao tac thanh cong!"),
    // Validation & Request
    INVALID_REQUEST("INVALID_REQUEST", "Du lieu yeu cau khong hop le!"),
    INVALID_PIN("INVALID_PIN", "Ma PIN khong dung!"),
    INVALID_PASSWORD("INVALID_PASSWORD", "Mat khau khong dung!"),

    // Account
    ACCOUNT_NOT_FOUND("ACCOUNT_NOT_FOUND", "Khong tim thay tai khoan!"),
    ACCOUNT_ALREADY_EXISTS("ACCOUNT_ALREADY_EXISTS", "So tai khoan da ton tai!"),
    ACCOUNT_EMAIL_ALREADY_EXISTS("EMAIL_ALREADY_EXISTS", "Email da duoc su dung!"),
    ACCOUNT_BLOCKED("ACCOUNT_BLOCKED", "Tai khoan dang bi khoa!"),
    ACCOUNT_NOT_AUTHENTICATED("ACCOUNT_NOT_AUTHENTICATED", "Tai khoan chua xac thuc!"),
    IS_NULL("IS_NUNLL", "Gia tri rong!"),
    ACCOUNT_NOT_AVAILABLE("ACCOUNT_NOT_AVAILABLE", "Tai khoan khong kha dung!"),
    SPENDING_NOT_FOUND("SPENDING_NOT_FOUND", "Khong tim thay khoang tieu dung!"),


    // Card (Debit & Credit)
    CARD_NOT_FOUND("CARD_NOT_FOUND", "Khong tim thay the!"),
    CARD_NUMBER_ALREADY_EXISTS("CARD_NUMBER_ALREADY_EXISTS", "So the da ton tai!"),
    CARD_BLOCKED("CARD_BLOCKED", "The dang bi khoa!"),
    CARD_OVER_GRADE("CARD_OVER_GRADE", "The da o hang cao nhat!"),
    CARD_NOT_AVAILABLE("CARD_NOT_AVAILABLE", "The khong kha dung!"),
    OVER_BALANCE("OVER_BALANCE", "So du khong du de thuc hien giao dich!"),
    BELOW_MINBALANCE("BELOW_MINBALANCE", "So du thap hon muc toi thieu quy dinh!"),
    EXTREME_MAXLIMIT("EXTREME_MAXLIMIT", "Vuot qua han muc giao dich toi da!"),
    BELOW_MINLIMIT("BELOW_MINLIMIT", "Thap hon han muc giao dich toi thieu!"),
    EXTREME_DEBT_LIMIT("EXTREME_DEBT_LIMIT", "Vuot qua han muc tin dung cho phep!"),
    STILL_BALANCE("STILL_BALANCE", "The van con so du trong the!"),
    TOKEN_UNVALIDATE("TOKEN_UNVALIDATE","The token is unvalidate!"),


    // System / Fallback
    UNAUTHORIZED("UNAUTHORIZED", "Khong co quyen thuc hien!"),
    INTERNAL_ERROR("INTERNAL_ERROR", "Loi he thong, vui long thu lai sau!");


    private final String code;
    private final String message;

    APIResponseCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

}
