package app;

import Service.BankService;
import Service.impl.BankServiceimpl;
import domain.Transaction;

import java.util.List;
import java.util.Scanner;
import Exception.AccountNotFoundException;
import Exception.InsufficientBalance;

public class Main {
    public static void main(String[] args) {
        Scanner sc=new Scanner(System.in);
        BankService bankService=new BankServiceimpl();
        boolean running=true;
        while(running){
        System.out.println("!!!!WELCOME TO CONSOLE BANK!!!!");
        System.out.println("""
                1)OPEN ACCOUNT
                2)DEPOSIT MONEY
                3)WITHDRAW MONEY
                4)TRANSFER
                5)ACCOUNT STATEMENT
                6)LIST ACCOUNT
                7)SEARCH ACCOUNT BY CUSTOMER NAMES
                8)EXIT
                """);
        System.out.println("ENTER YOUR CHOICE");
        int ch=sc.nextInt();
        System.out.println("CHOICE:"+ch);
        switch(ch){
            case 1-> openAccount(sc,bankService);
            case 2-> deposit(sc,bankService);
            case 3-> withdraw(sc,bankService);
            case 4-> transfer(sc,bankService);
            case 5-> accountStatement(sc,bankService);
            case 6-> listAccount(sc,bankService);
            case 7-> searchAccountByCustomerNames(sc,bankService);
            case 8->running=false;


        }
        }

    }

    private static void openAccount(Scanner sc, BankService bankService) {
        System.out.println("Enter Customer name");
        String name=sc.next().trim();
        System.out.println("Enter Customer email");
        String email=sc.next().toLowerCase().trim();
        System.out.println("Account type(Saving/Current)");
        String accType=sc.next().trim();
        System.out.println("Initial Balance");
        String amount=sc.next().trim();
        Double initial= Double.parseDouble(amount);
        String string = bankService.openAccount(name,email, 0.0, accType);
        if(initial>0){
            bankService.deposit(string,initial,"Initial Amount deposited");
        }

        System.out.println("ACCOUNT OPENED"+string);


    }

    private static void deposit(Scanner sc,BankService bankService) {
        System.out.println("Enter the Account Number");
        String accountNumber=sc.next().trim();
        System.out.println("enter the amount to be deposited");
        Double amount=sc.nextDouble();
        bankService.deposit(accountNumber,amount,"deposit");
        System.out.println("!!!Amount deposited!!!");


    }

    private static void withdraw(Scanner sc, BankService bankService) {
        System.out.println("Enter the Account Number");
        String accountNumber=sc.next().trim();
        System.out.println("Enter Amount to be withdrawn");
        Double amount=sc.nextDouble();
        try {
            bankService.withdraw(accountNumber,amount
            );
        } catch (AccountNotFoundException e) {
            throw new RuntimeException(e);
        } catch (InsufficientBalance insufficientBalance) {
            throw new RuntimeException(insufficientBalance);
        }
    }

    private static void transfer(Scanner sc,BankService bankService) {
        System.out.println("ENTER THE ACCOUNT NUMBER OF THE SENDER");
        String senderAccount=sc.next().trim();
        System.out.println("ENTER THE ACCOUNT NUMBER OF THE RECEIVER");
        String receiverAccount=sc.next().trim();
        System.out.println("ENTER THE AMOUNT TO BE TRANSFERED");
        Double amount=sc.nextDouble();
        bankService.transfer(senderAccount,receiverAccount,amount,"transfered");
        System.out.println("!!MONEY TRANSFERRED!!");
    }

    private static void accountStatement(Scanner sc, BankService bankService) {
        System.out.println("Enter the Account Number");
        String account=sc.next().trim();
        List<Transaction> transactionList=bankService.getStatement(account);
        transactionList.forEach(x-> System.out.println(x.getAmount()+"   |    "+x.getType()+"  |   "+x.getId()+"   |   "+x.getTimestamp()));
    }

    private static void listAccount(Scanner sc,BankService bankService) {
        bankService.listAccounts().forEach(a -> {
            System.out.println(a.getAccountNumber() + "    |    " + a.getAccountType() + "     |     " + a.getBalance());
        });
    }


    private static void searchAccountByCustomerNames(Scanner sc, BankService bankService) {
        System.out.println("Enter the customer name");
        String name=sc.next().trim();
       bankService.searchByName(name).forEach((a)-> System.out.println(a.getAccountNumber()+"  |  "+a.getAccountType()));


    }
}
