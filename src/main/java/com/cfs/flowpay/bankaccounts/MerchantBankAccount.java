package com.cfs.flowpay.bankaccounts;

import com.cfs.flowpay.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
        name = "merchant_bank_accounts",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"merchantId", "accountNumber"}
                )
        }
)
public class MerchantBankAccount extends BaseEntity {

    @Column(nullable = false, length = 48)
    public String merchantId;

    @Column(nullable = false, length = 100)
    public String accountHolderName;

    @Column(nullable = false, length = 100)
    public String bankName;

    @Column(nullable = false, length = 30)
    public String accountNumber;

    @Column(nullable = false, length = 15)
    public String ifscCode;

    @Column(nullable = false, length = 20)
    public String accountType;

    @Column(nullable = false)
    public boolean verified = false;

    @Column(nullable = false)
    public boolean isDefault = false;

    @Column(nullable = false)
    public boolean active = true;
}