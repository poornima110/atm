package com.example.atm;

import java.math.BigDecimal;

import jakarta.servlet.http.HttpSession;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AtmController {

    private final AccountRepository accounts;
    private final PasswordEncoder passwordEncoder;

    public AtmController(
            AccountRepository accounts,
            PasswordEncoder passwordEncoder) {
        this.accounts = accounts;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String register(
            @RequestParam String username,
            @RequestParam String pin,
            RedirectAttributes redirect) {

        username = username.trim();

        if (username.isBlank() || !pin.matches("\\d{4}")) {
            redirect.addFlashAttribute(
                    "error",
                    "Enter a username and a PIN containing exactly 4 digits.");
            return "redirect:/register";
        }

        if (accounts.findByUsername(username).isPresent()) {
            redirect.addFlashAttribute("error", "That username is already taken.");
            return "redirect:/register";
        }

        Account account = new Account(username, passwordEncoder.encode(pin));
        accounts.save(account);

        redirect.addFlashAttribute("message", "Account created. Please log in.");
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(
            @RequestParam String username,
            @RequestParam String pin,
            HttpSession session,
            RedirectAttributes redirect) {

        Account account = accounts.findByUsername(username.trim()).orElse(null);

        if (account == null || !passwordEncoder.matches(pin, account.getPinHash())) {
            redirect.addFlashAttribute("error", "Incorrect username or PIN.");
            return "redirect:/login";
        }

        session.setAttribute("accountId", account.getId());
        return "redirect:/atm";
    }

    @GetMapping("/atm")
    public String atm(HttpSession session, Model model) {
        Account account = getSignedInAccount(session);

        if (account == null) {
            return "redirect:/login";
        }

        model.addAttribute("account", account);
        return "atm";
    }

    @PostMapping("/deposit")
    public String deposit(
            @RequestParam BigDecimal amount,
            HttpSession session,
            RedirectAttributes redirect) {

        Account account = getSignedInAccount(session);
        if (account == null) {
            return "redirect:/login";
        }

        if (amount.signum() <= 0) {
            redirect.addFlashAttribute("error", "Amount must be greater than zero.");
        } else {
            account.setBalance(account.getBalance().add(amount));
            accounts.save(account);
            redirect.addFlashAttribute("message", "Deposit successful.");
        }

        return "redirect:/atm";
    }

    @PostMapping("/withdraw")
    public String withdraw(
            @RequestParam BigDecimal amount,
            HttpSession session,
            RedirectAttributes redirect) {

        Account account = getSignedInAccount(session);
        if (account == null) {
            return "redirect:/login";
        }

        if (amount.signum() <= 0) {
            redirect.addFlashAttribute("error", "Amount must be greater than zero.");
        } else if (amount.compareTo(account.getBalance()) > 0) {
            redirect.addFlashAttribute("error", "Insufficient funds.");
        } else {
            account.setBalance(account.getBalance().subtract(amount));
            accounts.save(account);
            redirect.addFlashAttribute("message", "Withdrawal successful.");
        }

        return "redirect:/atm";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    private Account getSignedInAccount(HttpSession session) {
        Object id = session.getAttribute("accountId");

        if (!(id instanceof Long accountId)) {
            return null;
        }

        return accounts.findById(accountId).orElse(null);
    }
}