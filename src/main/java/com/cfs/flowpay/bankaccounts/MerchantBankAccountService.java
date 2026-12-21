package com.cfs.flowpay.bankaccounts;

import com.cfs.flowpay.common.ApiException;
import com.cfs.flowpay.common.Ids;
import com.cfs.flowpay.merchant.MerchantService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MerchantBankAccountService {

    private final MerchantBankAccountRepository repo;
    private final MerchantService merchants;

    public MerchantBankAccountService(
            MerchantBankAccountRepository repo,
            MerchantService merchants
    ) {
        this.repo = repo;
        this.merchants = merchants;
    }

    @Transactional
    public MerchantBankAccount create(
            String merchantId,
            MerchantBankAccountDtos.Create request
    ) {
        merchants.lock(merchantId);

        if (repo.existsByMerchantIdAndAccountNumber(
                merchantId,
                request.accountNumber()
        )) {
            throw ApiException.conflict(
                    "This bank account is already registered"
            );
        }

        MerchantBankAccount account = new MerchantBankAccount();

        account.id = Ids.next("mba");
        account.merchantId = merchantId;
        account.accountHolderName = request.accountHolderName();
        account.bankName = request.bankName();
        account.accountNumber = request.accountNumber();
        account.ifscCode = request.ifscCode();
        account.accountType = request.accountType();
        account.verified = false;
        account.isDefault = false;
        account.active = true;

        return repo.save(account);
    }

    public List<MerchantBankAccount> list(String merchantId) {
        return repo.findByMerchantIdOrderByCreatedAtDesc(merchantId)
                .stream()
                .filter(account -> account.active)
                .toList();
    }

    @Transactional
    public MerchantBankAccount verify(
            String merchantId,
            String accountId
    ) {
        MerchantBankAccount account = getAccount(merchantId, accountId);

        // Mock verification for portfolio demonstration
        account.verified = true;

        return repo.save(account);
    }

    @Transactional
    public MerchantBankAccount setDefault(
            String merchantId,
            String accountId
    ) {
        MerchantBankAccount selected = getAccount(merchantId, accountId);

        if (!selected.verified) {
            throw ApiException.conflict(
                    "Please verify the bank account first"
            );
        }

        List<MerchantBankAccount> accounts =
                repo.findByMerchantIdOrderByCreatedAtDesc(merchantId);

        for (MerchantBankAccount account : accounts) {
            account.isDefault = account.id.equals(accountId);
        }

        repo.saveAll(accounts);

        return selected;
    }

    public MerchantBankAccount getVerifiedAccount(
            String merchantId,
            String accountId
    ) {
        MerchantBankAccount account = getAccount(merchantId, accountId);

        if (!account.verified) {
            throw ApiException.conflict(
                    "Please verify the bank account before creating settlement"
            );
        }

        return account;
    }

    private MerchantBankAccount getAccount(
            String merchantId,
            String accountId
    ) {
        return repo.findByIdAndMerchantId(accountId, merchantId)
                .filter(account -> account.active)
                .orElseThrow(ApiException::missing
                );
    }
}