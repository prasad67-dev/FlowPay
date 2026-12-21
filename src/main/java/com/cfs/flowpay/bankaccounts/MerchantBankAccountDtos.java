package com.cfs.flowpay.bankaccounts;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class MerchantBankAccountDtos {

    public record Create(

            @NotBlank
            @Size(max = 100)
            String accountHolderName,

            @NotBlank
            @Size(max = 100)
            String bankName,

            @NotBlank
            @Pattern(regexp = "^[0-9]{9,18}$",
                    message = "Account number must contain 9 to 18 digits")
            String accountNumber,

            @NotBlank
            @Pattern(regexp = "^[A-Z]{4}0[A-Z0-9]{6}$",
                    message = "Invalid IFSC code")
            String ifscCode,

            @NotBlank
            @Pattern(regexp = "^(SAVINGS|CURRENT)$",
                    message = "Account type must be SAVINGS or CURRENT")
            String accountType

    ) {}


        public record Response(
                String id,
                String accountHolderName,
                String bankName,
                String maskedAccountNumber,
                String ifscCode,
                String accountType,
                boolean verified,
                boolean isDefault,
                boolean active,
                java.time.Instant createdAt
        ) {
                public static Response from(MerchantBankAccount account) {
                        String number = account.accountNumber;

                        String masked = "XXXX XXXX " +
                                number.substring(number.length() - 4);

                        return new Response(
                                account.id,
                                account.accountHolderName,
                                account.bankName,
                                masked,
                                account.ifscCode,
                                account.accountType,
                                account.verified,
                                account.isDefault,
                                account.active,
                                account.createdAt
                        );
                }
        }

}