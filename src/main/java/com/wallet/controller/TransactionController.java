package com.wallet.controller;

import com.wallet.model.Transaction;
import com.wallet.service.TransactionService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping("/")
    public String showHome(Model model) {
        if (!model.containsAttribute("transaction")) {
            model.addAttribute("transaction", new Transaction());
        }

        model.addAttribute("transactions", transactionService.getAllTransactions());
        return "index";
    }

    @PostMapping("/save")
    public String saveTransaction(@ModelAttribute("transaction") Transaction transaction,
                                  RedirectAttributes redirectAttributes) {
        try {
            transactionService.saveTransaction(transaction);
            redirectAttributes.addFlashAttribute("successMessage", "Transaction saved successfully.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            redirectAttributes.addFlashAttribute("transaction", transaction);
        } catch (DataIntegrityViolationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Invalid transaction data. Please check your inputs and try again.");
            redirectAttributes.addFlashAttribute("transaction", transaction);
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Unexpected error while saving transaction. Please try again.");
            redirectAttributes.addFlashAttribute("transaction", transaction);
        }

        return "redirect:/";
    }
}
