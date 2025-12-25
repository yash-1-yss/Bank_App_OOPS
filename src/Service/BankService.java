package Service;

import domain.Account;
import domain.Transaction;

import Exception.AccountNotFoundException;
import java.util.List;
import Exception.InsufficientBalance;
import Exception.ValidationException;
public interface BankService {
    String openAccount(String name, String email, Double amount,String accountType);
    List<Account> listAccounts();

    void deposit(String accountNumber, Double amount, String note) throws AccountNotFoundException;

    void withdraw(String accountNumber, Double amount) throws AccountNotFoundException, InsufficientBalance;

    void transfer(String senderAccount, String receiverAccount, Double amount, String note) throws AccountNotFoundException, ValidationException;

    List<Transaction> getStatement(String account) throws AccountNotFoundException;

    List<Account> searchByName(String name);

}
