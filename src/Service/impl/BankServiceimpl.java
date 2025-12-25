package Service.impl;

import Repository.AccountRepository;
import Repository.CustomerRepository;
import Repository.TransactionRepository;
import Service.BankService;
import domain.Account;
import domain.Customer;
import domain.Transaction;
import domain.Type;

import Exception.AccountNotFoundException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import Exception.InsufficientBalance;
import Exception.ValidationException;
import util.Validation;

public class BankServiceimpl implements BankService {
    private final AccountRepository accountRepository=new AccountRepository();
    private final TransactionRepository transactionRepository=new TransactionRepository();
    private final CustomerRepository customerRepository=new CustomerRepository();
    private final Validation<String> validateName=name->{
        if(name==null || name.isBlank()) throw new ValidationException("name is required");
    };
    private final Validation<String> validateEmail=email->{
        if(email==null || !email.contains("@")) throw new ValidationException("email is required");

    };
    private final Validation<String> validateType=type->{

        if(type==null || !type.contains("SAVINGS") || !type.contains("CURRENT")) throw new ValidationException("not the correct type");
    };

    @Override
    public String openAccount(String name, String email,Double amount, String type) {
        validateName.validateString(name);
        validateEmail.validateString(email);
        validateType.validateString(type);

        String customerID= UUID.randomUUID().toString();
//        String AccountNumber=UUID.randomUUID().toString();
        String AccountNumber = getAccountNumber(accountRepository);

        Account account=new Account(AccountNumber,customerID,amount,type);
        Customer customer=new Customer(customerID,name,email);
        customerRepository.save(customer);
        //Save the data
        accountRepository.save(account);
        return AccountNumber;
    }

    @Override
    public List<Account> listAccounts() {
//        AccountRepository accountRepository=new AccountRepository();
        return accountRepository.findAll().stream().toList();
    }

    @Override
    public void deposit(String accountNumber, Double amount, String note) throws AccountNotFoundException {
        Account account=accountRepository.findByNumber(accountNumber).orElseThrow(()->new AccountNotFoundException("Account not Found"));
        account.setBalance(account.getBalance() + amount);
        Transaction transaction=new Transaction(UUID.randomUUID().toString(),accountNumber,amount, LocalDateTime.now(),note, Type.DEPOSIT);
        transactionRepository.add(transaction);

    }

    @Override
    public void withdraw(String accountNumber, Double amount) throws AccountNotFoundException, InsufficientBalance {
        Account account=accountRepository.findByNumber(accountNumber).orElseThrow(()->new AccountNotFoundException("Account not found"));
        if(amount<account.getBalance()){
            account.setBalance(account.getBalance()-amount);
            Transaction transaction=new Transaction(UUID.randomUUID().toString(),accountNumber,amount,LocalDateTime.now(),"withdrawn",Type.WITHDRAW);
            transactionRepository.add(transaction);
            System.out.println("!!!Amount Withdrawn!!!");
        }else{
            throw new InsufficientBalance("Gareeb Insufficient Balance");
        }
    }

    @Override
    public void transfer(String senderAccount, String receiverAccount, Double amount, String note) throws AccountNotFoundException,ValidationException {
        if(senderAccount.equals(receiverAccount)){
            throw new ValidationException("cannot be transferred and received by the same account");
        }
        Account sender=accountRepository.findByNumber(senderAccount).orElseThrow(()->new AccountNotFoundException("Sender's Account not found"));
        Account receiver=accountRepository.findByNumber(receiverAccount).orElseThrow(()->new AccountNotFoundException("receiver's Account not found"));
        if(amount< sender.getBalance()) {
            sender.setBalance(sender.getBalance() - amount);
            receiver.setBalance(receiver.getBalance() + amount);
            Transaction transactionS=new Transaction(UUID.randomUUID().toString(),senderAccount,amount,LocalDateTime.now(),note,Type.TRANSFER_OUT);
            Transaction transactionR=new Transaction(UUID.randomUUID().toString(),receiverAccount,amount,LocalDateTime.now(),note,Type.TRANSFER_IN);
            transactionRepository.add(transactionR);
            transactionRepository.add(transactionS);
        }else{
            throw new RuntimeException("Insufficient balance");
        }

    }

    @Override
    public List<Transaction> getStatement(String accountNumber) throws AccountNotFoundException {
        Account account=accountRepository.findByNumber(accountNumber).orElseThrow(()->new AccountNotFoundException("Account not found"));

        return (transactionRepository.getAll(account).stream().toList());
    }

    @Override
    public List<Account> searchByName(String name) {
        String query=(name==null)?"":name.toLowerCase();
        List<Account> result=new ArrayList<>();
        for (Customer c:customerRepository.findAll()){
            if(c.getName().toLowerCase().contains(name)){
                result.addAll(accountRepository.findByCustomerId(c.getId()));

            }

        }
        result.sort(Comparator.comparing(Account::getAccountNumber));
        return result;

    }

    private static String getAccountNumber(AccountRepository accountRepository) {
        int temp= accountRepository.findAll().size()+1;
        return String.format("AC%06d",temp);
    }
}
