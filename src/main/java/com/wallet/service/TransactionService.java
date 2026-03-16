package com.wallet.service;

import com.wallet.model.Transaction;
import com.wallet.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
public class TransactionService {

    private static final int MAX_DESCRIPTION_LENGTH = 255;

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public Transaction saveTransaction(Transaction transaction) {
        if (transaction == null) {
            throw new IllegalArgumentException("Transaction payload is required.");
        }

        String userName = normalizeValue(transaction.getUserName(), "User name");
        String walletId = normalizeValue(transaction.getWalletId(), "Wallet ID");
        String transactionType = normalizeTransactionType(transaction.getTransactionType());
        double amount = normalizeAmount(transaction.getAmount());
        String description = normalizeDescription(transaction.getDescription());

        List<Transaction> walletTransactions = transactionRepository.findByWalletId(walletId);
        ensureWalletBelongsToUser(walletTransactions, userName);

        double currentBalance = calculateBalance(walletTransactions);
        if ("DEBIT".equals(transactionType) && amount > currentBalance) {
            throw new IllegalArgumentException("Insufficient balance for this debit transaction.");
        }

        Transaction toSave = new Transaction();
        toSave.setUserName(userName);
        toSave.setWalletId(walletId);
        toSave.setTransactionType(transactionType);
        toSave.setAmount(roundTo2(amount));
        toSave.setDescription(description);
        toSave.setTransactionTime(LocalDateTime.now());

        return transactionRepository.save(toSave);
    }

    @Transactional(readOnly = true)
    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAllByOrderByTransactionTimeDesc();
    }

    @Transactional(readOnly = true)
    public double getBalance(String walletId) {
        if (walletId == null || walletId.trim().isEmpty()) {
            return 0.0;
        }
        List<Transaction> walletTransactions = transactionRepository.findByWalletId(walletId.trim());
        return roundTo2(calculateBalance(walletTransactions));
    }

    private void ensureWalletBelongsToUser(List<Transaction> walletTransactions, String userName) {
        if (walletTransactions.isEmpty()) {
            return;
        }

        boolean walletOwnedByDifferentUser = walletTransactions.stream()
                .map(Transaction::getUserName)
                .filter(existingUser -> existingUser != null && !existingUser.trim().isEmpty())
                .anyMatch(existingUser -> !existingUser.equalsIgnoreCase(userName));

        if (walletOwnedByDifferentUser) {
            throw new IllegalArgumentException("Wallet ID is already associated with a different user.");
        }
    }

    private double calculateBalance(List<Transaction> transactions) {
        double creditTotal = transactions.stream()
                .filter(tx -> "CREDIT".equalsIgnoreCase(tx.getTransactionType()))
                .map(Transaction::getAmount)
                .filter(value -> value != null)
                .mapToDouble(Double::doubleValue)
                .sum();

        double debitTotal = transactions.stream()
                .filter(tx -> "DEBIT".equalsIgnoreCase(tx.getTransactionType()))
                .map(Transaction::getAmount)
                .filter(value -> value != null)
                .mapToDouble(Double::doubleValue)
                .sum();

        return creditTotal - debitTotal;
    }

    private String normalizeValue(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        return value.trim();
    }

    private String normalizeDescription(String description) {
        String normalized = normalizeValue(description, "Description");
        if (normalized.length() > MAX_DESCRIPTION_LENGTH) {
            throw new IllegalArgumentException("Description must be 255 characters or fewer.");
        }
        return normalized;
    }

    private double normalizeAmount(Double amount) {
        if (amount == null) {
            throw new IllegalArgumentException("Amount is required.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than 0.");
        }
        return amount;
    }

    private String normalizeTransactionType(String type) {
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Transaction type is required.");
        }

        String normalizedType = type.trim().toUpperCase(Locale.ROOT);
        if (!"CREDIT".equals(normalizedType) && !"DEBIT".equals(normalizedType)) {
            throw new IllegalArgumentException("Type must be CREDIT or DEBIT.");
        }

        return normalizedType;
    }

    private double roundTo2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
